package com.example.ui.warden

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MenuEntity
import com.example.data.local.UserEntity
import com.example.data.model.DailyMealBreakdown
import com.example.data.model.MealType
import com.example.data.model.StudentSelectionRow
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.DateSelectorBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KpiCard
import com.example.ui.components.MealStatsCard
import com.example.ui.components.MenuEditorPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudentSelectionsTablePanel
import com.example.ui.theme.EatGreen
import com.example.ui.theme.SkipRed
import com.example.ui.theme.WarningAmber
import com.example.util.CsvExporter

private enum class WardenTab(val labelRes: Int) {
    OVERVIEW(R.string.nav_overview),
    STUDENTS(R.string.nav_students),
    MENU(R.string.nav_menu),
    REPORTS(R.string.nav_reports)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardenDashboard(
    user: UserEntity,
    hostelName: String,
    selectedDate: String,
    breakdown: DailyMealBreakdown,
    rows: List<StudentSelectionRow>,
    menu: MenuEntity?,
    onShiftDate: (Int) -> Unit,
    onPickDate: (String) -> Unit,
    onSaveMenu: (
        hostelId: String,
        breakfastItems: String,
        lunchItems: String,
        snacksItems: String,
        dinnerItems: String,
        breakfastDeadlineMs: Long,
        lunchDeadlineMs: Long,
        snacksDeadlineMs: Long,
        dinnerDeadlineMs: Long,
        published: Boolean
    ) -> Unit,
    onCopyPreviousMenu: (String) -> Unit,
    onCsvResult: (Boolean, String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(WardenTab.OVERVIEW) }
    val hostelId = user.hostelId ?: ""

    val buildCsv = {
        CsvExporter.buildStudentReportCsv(
            date = selectedDate,
            scopeTitle = hostelName,
            rows = rows
        )
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val result = CsvExporter.writeCsvToUri(context, uri, buildCsv())
            if (result.isSuccess) onCsvResult(true, "CSV report saved for $hostelName ($selectedDate).")
            else onCsvResult(false, result.exceptionOrNull()?.message ?: "Failed to save CSV.")
        }
    }

    val triggerSaveCsv = {
        val safeName = hostelName.lowercase().replace(Regex("[^a-z0-9]+"), "_")
        createCsvLauncher.launch("hostel_food_${safeName}_$selectedDate.csv")
    }
    val triggerShareCsv = {
        CsvExporter.shareCsvText(
            context,
            "Hostel Food Report - $hostelName ($selectedDate)",
            buildCsv()
        )
        onCsvResult(true, "Opened share sheet for $hostelName report.")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isExpanded) {
                                AppLogoBadge(size = 34.dp)
                                Spacer(Modifier.width(10.dp))
                            }
                            Column {
                                Text("Warden • $hostelName", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    user.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("warden_sign_out_button")) {
                            Icon(Icons.Outlined.Logout, contentDescription = stringResource(R.string.cd_sign_out))
                        }
                    }
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        WardenTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(wardenIcon(tab), contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            AppLogoBadge(size = 40.dp, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        WardenTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(wardenIcon(tab), contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 860.dp).fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            DateSelectorBar(
                                dateKey = selectedDate,
                                onPrevious = { onShiftDate(-1) },
                                onNext = { onShiftDate(1) },
                                onPickDate = onPickDate
                            )
                        }

                        if (hostelId.isBlank()) {
                            item {
                                EmptyStateView(
                                    title = "No Hostel Assigned",
                                    message = "Ask the Super Admin to assign your warden account to a hostel."
                                )
                            }
                        } else {
                            when (activeTab) {
                                WardenTab.OVERVIEW -> {
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            KpiCard(
                                                title = "Total Students",
                                                value = breakdown.totalStudents.toString(),
                                                subtitle = "Approved in $hostelName",
                                                icon = Icons.Outlined.Groups,
                                                modifier = Modifier.weight(1f)
                                            )
                                            KpiCard(
                                                title = "Not Submitted",
                                                value = breakdown.notSubmittedCount.toString(),
                                                subtitle = "Pending response",
                                                accentColor = if (breakdown.notSubmittedCount > 0) WarningAmber else EatGreen,
                                                icon = Icons.Outlined.HourglassTop,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    item {
                                        SectionHeader(
                                            title = "Live Meal Counts",
                                            subtitle = "Updates automatically as students submit choices"
                                        )
                                    }
                                    item { MealStatsCard(MealType.BREAKFAST, breakdown.breakfast, breakdown.totalStudents) }
                                    item { MealStatsCard(MealType.LUNCH, breakdown.lunch, breakdown.totalStudents) }
                                    item { MealStatsCard(MealType.SNACKS, breakdown.snacks, breakdown.totalStudents) }
                                    item { MealStatsCard(MealType.DINNER, breakdown.dinner, breakdown.totalStudents) }
                                }
                                WardenTab.STUDENTS -> {
                                    item {
                                        SectionHeader(
                                            title = "Student Selections",
                                            subtitle = "Search and filter by meal or submission status"
                                        )
                                    }
                                    item {
                                        StudentSelectionsTablePanel(
                                            rows = rows,
                                            onSaveCsv = triggerSaveCsv,
                                            onShareCsv = triggerShareCsv,
                                            showHostelColumn = false
                                        )
                                    }
                                }
                                WardenTab.MENU -> {
                                    item {
                                        MenuEditorPanel(
                                            hostelId = hostelId,
                                            hostelName = hostelName,
                                            dateKey = selectedDate,
                                            existingMenu = menu,
                                            onPublish = { b, l, s, d, bd, ld, sd, dd, pub ->
                                                onSaveMenu(hostelId, b, l, s, d, bd, ld, sd, dd, pub)
                                            },
                                            onCopyPrevious = { onCopyPreviousMenu(hostelId) }
                                        )
                                    }
                                }
                                WardenTab.REPORTS -> {
                                    item {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text("Export Hostel Meal Report", style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    "Generates an Excel-compatible UTF-8 CSV file with all student-wise meal choices for $hostelName on $selectedDate.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = triggerSaveCsv,
                                                        modifier = Modifier.weight(1f).height(48.dp)
                                                    ) {
                                                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(stringResource(R.string.action_export_csv))
                                                    }
                                                    Button(
                                                        onClick = triggerShareCsv,
                                                        modifier = Modifier.weight(1f).height(48.dp)
                                                    ) {
                                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(stringResource(R.string.action_share_csv))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    item {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("Daily Totals Summary", style = MaterialTheme.typography.titleSmall)
                                                MealType.entries.forEach { meal ->
                                                    val st = breakdown.forMeal(meal)
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(meal.label, style = MaterialTheme.typography.bodyMedium)
                                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                            Text("EAT: ${st.eat}", style = MaterialTheme.typography.bodySmall, color = EatGreen)
                                                            Text("SKIP: ${st.skip}", style = MaterialTheme.typography.bodySmall, color = SkipRed)
                                                            Text("Pending: ${st.notSelected}", style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun wardenIcon(tab: WardenTab) = when (tab) {
    WardenTab.OVERVIEW -> Icons.Outlined.Dashboard
    WardenTab.STUDENTS -> Icons.Outlined.People
    WardenTab.MENU -> Icons.Outlined.RestaurantMenu
    WardenTab.REPORTS -> Icons.Outlined.Assessment
}
