package com.example.ui.admin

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AuditLogEntity
import com.example.data.local.HostelEntity
import com.example.data.local.MenuEntity
import com.example.data.local.UserEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.COLLEGE_EMAIL_DOMAIN
import com.example.data.model.DailyMealBreakdown
import com.example.data.model.HostelMealSummary
import com.example.data.model.MealCountStats
import com.example.data.model.MealType
import com.example.data.model.StudentSelectionRow
import com.example.data.model.UserRole
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.DateSelectorBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KpiCard
import com.example.ui.components.MealStatsCard
import com.example.ui.components.MenuEditorPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentSelectionsTablePanel
import com.example.ui.theme.EatGreen
import com.example.ui.theme.EatGreenContainer
import com.example.ui.theme.LockedSlate
import com.example.ui.theme.LockedSlateContainer
import com.example.ui.theme.SkipRed
import com.example.ui.theme.SkipRedContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.CsvExporter
import com.example.util.DateTimeUtils

private enum class AdminTab(val labelRes: Int) {
    OVERVIEW(R.string.nav_overview),
    HOSTELS(R.string.nav_hostels),
    USERS(R.string.nav_users),
    MENUS(R.string.nav_menus),
    REPORTS(R.string.nav_reports)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(
    currentUser: UserEntity,
    selectedDate: String,
    hostels: List<HostelEntity>,
    users: List<UserEntity>,
    summaries: List<HostelMealSummary>,
    allStudentRows: List<StudentSelectionRow>,
    adminMenuHostelId: String?,
    adminTargetMenu: MenuEntity?,
    auditLogs: List<AuditLogEntity>,
    onShiftDate: (Int) -> Unit,
    onPickDate: (String) -> Unit,
    onSelectMenuHostel: (String) -> Unit,
    onCreateHostel: (String, String, String, Int, () -> Unit) -> Unit,
    onUpdateHostel: (String, String, String, String, Int, Boolean, () -> Unit) -> Unit,
    onCreateWarden: (String, String, String, String, () -> Unit) -> Unit,
    onUpdateUserApproval: (String, ApprovalStatus) -> Unit,
    onReassignUserHostel: (String, String) -> Unit,
    onSaveMenu: (String, String, String, String, String, Long, Long, Long, Long, Boolean) -> Unit,
    onCopyPreviousMenu: (String) -> Unit,
    onCsvResult: (Boolean, String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var showHostelDialog by remember { mutableStateOf(false) }
    var editingHostel by remember { mutableStateOf<HostelEntity?>(null) }
    var showWardenDialog by remember { mutableStateOf(false) }
    var reassignTarget by remember { mutableStateOf<UserEntity?>(null) }
    var reportMode by remember { mutableStateOf("SUMMARY") } // SUMMARY | STUDENTS | AUDIT

    val combinedBreakdown = remember(summaries) {
        DailyMealBreakdown(
            totalStudents = summaries.sumOf { it.breakdown.totalStudents },
            notSubmittedCount = summaries.sumOf { it.breakdown.notSubmittedCount },
            breakfast = MealCountStats(
                summaries.sumOf { it.breakdown.breakfast.eat },
                summaries.sumOf { it.breakdown.breakfast.skip },
                summaries.sumOf { it.breakdown.breakfast.notSelected }
            ),
            lunch = MealCountStats(
                summaries.sumOf { it.breakdown.lunch.eat },
                summaries.sumOf { it.breakdown.lunch.skip },
                summaries.sumOf { it.breakdown.lunch.notSelected }
            ),
            snacks = MealCountStats(
                summaries.sumOf { it.breakdown.snacks.eat },
                summaries.sumOf { it.breakdown.snacks.skip },
                summaries.sumOf { it.breakdown.snacks.notSelected }
            ),
            dinner = MealCountStats(
                summaries.sumOf { it.breakdown.dinner.eat },
                summaries.sumOf { it.breakdown.dinner.skip },
                summaries.sumOf { it.breakdown.dinner.notSelected }
            )
        )
    }

    val totalStudents = users.count { UserRole.fromName(it.role) == UserRole.STUDENT }
    val pendingStudents = users.count {
        UserRole.fromName(it.role) == UserRole.STUDENT && ApprovalStatus.fromName(it.approvalStatus) == ApprovalStatus.PENDING
    }
    val totalWardens = users.count { UserRole.fromName(it.role) == UserRole.WARDEN }

    var pendingCsvType by remember { mutableStateOf("SUMMARY") }
    val buildSummaryCsv = { CsvExporter.buildSummaryReportCsv(selectedDate, summaries) }
    val buildStudentsCsv = { CsvExporter.buildStudentReportCsv(selectedDate, "All Hostels", allStudentRows) }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val content = if (pendingCsvType == "SUMMARY") buildSummaryCsv() else buildStudentsCsv()
            val result = CsvExporter.writeCsvToUri(context, uri, content)
            if (result.isSuccess) onCsvResult(true, "CSV report saved ($selectedDate).")
            else onCsvResult(false, result.exceptionOrNull()?.message ?: "Failed to save CSV.")
        }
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
                                Text("Super Admin", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    currentUser.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_sign_out_button")) {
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
                        AdminTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(adminIcon(tab), contentDescription = stringResource(tab.labelRes)) },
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
                        AdminTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(adminIcon(tab), contentDescription = stringResource(tab.labelRes)) },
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
                        modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeTab == AdminTab.OVERVIEW || activeTab == AdminTab.MENUS || activeTab == AdminTab.REPORTS) {
                            item {
                                DateSelectorBar(
                                    dateKey = selectedDate,
                                    onPrevious = { onShiftDate(-1) },
                                    onNext = { onShiftDate(1) },
                                    onPickDate = onPickDate
                                )
                            }
                        }

                        when (activeTab) {
                            AdminTab.OVERVIEW -> {
                                item {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        KpiCard("Total Students", totalStudents.toString(), "$pendingStudents pending approval", icon = Icons.Outlined.Groups, modifier = Modifier.weight(1f))
                                        KpiCard("Hostels", hostels.size.toString(), "${hostels.count { it.active }} active", icon = Icons.Outlined.Apartment, modifier = Modifier.weight(1f))
                                    }
                                }
                                item {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        KpiCard("Wardens", totalWardens.toString(), "Assigned managers", icon = Icons.Outlined.SupervisorAccount, modifier = Modifier.weight(1f))
                                        KpiCard(
                                            "Not Submitted",
                                            combinedBreakdown.notSubmittedCount.toString(),
                                            "of ${combinedBreakdown.totalStudents} approved",
                                            accentColor = if (combinedBreakdown.notSubmittedCount > 0) WarningAmber else EatGreen,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                item {
                                    SectionHeader("Combined College Meal Counts", "All active hostels for $selectedDate")
                                }
                                item { MealStatsCard(MealType.BREAKFAST, combinedBreakdown.breakfast, combinedBreakdown.totalStudents) }
                                item { MealStatsCard(MealType.LUNCH, combinedBreakdown.lunch, combinedBreakdown.totalStudents) }
                                item { MealStatsCard(MealType.SNACKS, combinedBreakdown.snacks, combinedBreakdown.totalStudents) }
                                item { MealStatsCard(MealType.DINNER, combinedBreakdown.dinner, combinedBreakdown.totalStudents) }

                                item { SectionHeader("Hostel-wise Breakdown", "Tap Hostels tab to manage blocks") }
                                if (summaries.isEmpty()) {
                                    item {
                                        EmptyStateView(
                                            title = "No hostels created yet",
                                            message = "Open the Hostels tab to add your first college hostel block.",
                                            icon = Icons.Outlined.Apartment
                                        )
                                    }
                                } else {
                                    items(summaries, key = { it.hostelId }) { summary ->
                                        HostelSummaryCard(summary)
                                    }
                                }
                            }

                            AdminTab.HOSTELS -> {
                                item {
                                    SectionHeader(
                                        title = "Hostel Management",
                                        subtitle = "Add, edit, activate, or deactivate college hostels",
                                        trailing = {
                                            Button(
                                                onClick = { editingHostel = null; showHostelDialog = true },
                                                modifier = Modifier.height(48.dp).testTag("add_hostel_button")
                                            ) {
                                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Add Hostel")
                                            }
                                        }
                                    )
                                }
                                if (hostels.isEmpty()) {
                                    item {
                                        EmptyStateView(
                                            title = "No hostels yet",
                                            message = "Add your college hostels first so wardens and students can be assigned.",
                                            icon = Icons.Outlined.Apartment
                                        )
                                    }
                                } else {
                                    items(hostels, key = { it.id }) { hostel ->
                                        val sCount = users.count { UserRole.fromName(it.role) == UserRole.STUDENT && it.hostelId == hostel.id }
                                        val wNames = users.filter { UserRole.fromName(it.role) == UserRole.WARDEN && it.hostelId == hostel.id }.map { it.name }
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text("${hostel.name} (${hostel.code})", style = MaterialTheme.typography.titleSmall)
                                                        StatusPill(
                                                            text = if (hostel.active) "ACTIVE" else "INACTIVE",
                                                            containerColor = if (hostel.active) EatGreenContainer else LockedSlateContainer,
                                                            contentColor = if (hostel.active) EatGreen else LockedSlate
                                                        )
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        "${hostel.blockType} • Capacity ${hostel.capacity} • $sCount students",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        "Warden(s): ${if (wNames.isEmpty()) "Unassigned" else wNames.joinToString(", ")}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = { editingHostel = hostel; showHostelDialog = true }) {
                                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit hostel")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            AdminTab.USERS -> {
                                item {
                                    AdminUsersSection(
                                        users = users,
                                        hostels = hostels,
                                        onAddWardenClick = { showWardenDialog = true },
                                        onApprove = { onUpdateUserApproval(it, ApprovalStatus.APPROVED) },
                                        onDeactivate = { onUpdateUserApproval(it, ApprovalStatus.DEACTIVATED) },
                                        onReassign = { reassignTarget = it }
                                    )
                                }
                            }

                            AdminTab.MENUS -> {
                                if (hostels.isEmpty()) {
                                    item {
                                        EmptyStateView(
                                            title = "Create a hostel first",
                                            message = "Menus and deadlines are published per hostel."
                                        )
                                    }
                                } else {
                                    val resolvedHostel = hostels.firstOrNull { it.id == adminMenuHostelId } ?: hostels.first()
                                    item {
                                        SectionHeader("Menu & Deadlines", "Select a hostel to edit daily meals and cutoff times")
                                    }
                                    item {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(hostels, key = { it.id }) { h ->
                                                FilterChip(
                                                    selected = h.id == resolvedHostel.id,
                                                    onClick = { onSelectMenuHostel(h.id) },
                                                    label = { Text("${h.name} (${h.code})") }
                                                )
                                            }
                                        }
                                    }
                                    item {
                                        MenuEditorPanel(
                                            hostelId = resolvedHostel.id,
                                            hostelName = resolvedHostel.name,
                                            dateKey = selectedDate,
                                            existingMenu = adminTargetMenu,
                                            onPublish = { b, l, s, d, bd, ld, sd, dd, pub ->
                                                onSaveMenu(resolvedHostel.id, b, l, s, d, bd, ld, sd, dd, pub)
                                            },
                                            onCopyPrevious = { onCopyPreviousMenu(resolvedHostel.id) }
                                        )
                                    }
                                }
                            }

                            AdminTab.REPORTS -> {
                                item {
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        listOf("SUMMARY" to "Summary", "STUDENTS" to "Students", "AUDIT" to "Audit Log")
                                            .forEachIndexed { idx, (key, label) ->
                                                SegmentedButton(
                                                    selected = reportMode == key,
                                                    onClick = { reportMode = key },
                                                    shape = SegmentedButtonDefaults.itemShape(idx, 3)
                                                ) {
                                                    Text(label)
                                                }
                                            }
                                    }
                                }
                                when (reportMode) {
                                    "SUMMARY" -> {
                                        item {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        pendingCsvType = "SUMMARY"
                                                        saveCsvLauncher.launch("college_food_summary_$selectedDate.csv")
                                                    },
                                                    modifier = Modifier.weight(1f).height(48.dp)
                                                ) {
                                                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Save Summary CSV")
                                                }
                                                Button(
                                                    onClick = {
                                                        CsvExporter.shareCsvText(
                                                            context,
                                                            "College Hostel Food Summary ($selectedDate)",
                                                            buildSummaryCsv()
                                                        )
                                                        onCsvResult(true, "Opened share sheet for summary CSV.")
                                                    },
                                                    modifier = Modifier.weight(1f).height(48.dp)
                                                ) {
                                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Share CSV")
                                                }
                                            }
                                        }
                                        items(summaries, key = { it.hostelId }) { HostelSummaryCard(it) }
                                    }
                                    "STUDENTS" -> {
                                        item {
                                            StudentSelectionsTablePanel(
                                                rows = allStudentRows,
                                                showHostelColumn = true,
                                                onSaveCsv = {
                                                    pendingCsvType = "STUDENTS"
                                                    saveCsvLauncher.launch("all_hostels_students_$selectedDate.csv")
                                                },
                                                onShareCsv = {
                                                    CsvExporter.shareCsvText(
                                                        context,
                                                        "All Hostels Student Selections ($selectedDate)",
                                                        buildStudentsCsv()
                                                    )
                                                    onCsvResult(true, "Opened share sheet for student report CSV.")
                                                }
                                            )
                                        }
                                    }
                                    else -> {
                                        if (auditLogs.isEmpty()) {
                                            item {
                                                EmptyStateView(
                                                    title = "No audit logs yet",
                                                    message = "Administrative actions are recorded here automatically.",
                                                    icon = Icons.Outlined.History
                                                )
                                            }
                                        } else {
                                            items(auditLogs, key = { it.id }) { log ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text(log.action, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                                            Text(
                                                                DateTimeUtils.formatTimestamp(log.timestamp),
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(log.details, style = MaterialTheme.typography.bodySmall)
                                                        Text(
                                                            "By ${log.actorName} (${log.actorRole})",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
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

    if (showHostelDialog) {
        HostelFormDialog(
            existing = editingHostel,
            onDismiss = { showHostelDialog = false },
            onSave = { name, code, blockType, capacity, active ->
                val target = editingHostel
                if (target == null) {
                    onCreateHostel(name, code, blockType, capacity) { showHostelDialog = false }
                } else {
                    onUpdateHostel(target.id, name, code, blockType, capacity, active) { showHostelDialog = false }
                }
            }
        )
    }

    if (showWardenDialog) {
        AddWardenDialog(
            hostels = hostels.filter { it.active },
            onDismiss = { showWardenDialog = false },
            onCreate = { name, email, hostelId, password ->
                onCreateWarden(name, email, hostelId, password) { showWardenDialog = false }
            }
        )
    }

    if (reassignTarget != null) {
        val target = reassignTarget!!
        ReassignHostelDialog(
            user = target,
            hostels = hostels,
            onDismiss = { reassignTarget = null },
            onConfirm = { newHostelId ->
                onReassignUserHostel(target.uid, newHostelId)
                reassignTarget = null
            }
        )
    }
}

@Composable
private fun HostelSummaryCard(summary: HostelMealSummary) {
    val b = summary.breakdown
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${summary.hostelName} (${summary.hostelCode})", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${b.totalStudents} students • ${b.notSubmittedCount} pending • Warden: ${summary.wardenNames.joinToString().ifBlank { "None" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (summary.isActive) "ACTIVE" else "INACTIVE",
                    containerColor = if (summary.isActive) EatGreenContainer else LockedSlateContainer,
                    contentColor = if (summary.isActive) EatGreen else LockedSlate
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MealCompactStat("Breakfast", b.breakfast)
                MealCompactStat("Lunch", b.lunch)
                MealCompactStat("Snacks", b.snacks)
                MealCompactStat("Dinner", b.dinner)
            }
        }
    }
}

@Composable
private fun MealCompactStat(label: String, stats: MealCountStats) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("E:${stats.eat}", style = MaterialTheme.typography.bodySmall, color = EatGreen, fontWeight = FontWeight.SemiBold)
        Text("S:${stats.skip}", style = MaterialTheme.typography.bodySmall, color = SkipRed, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AdminUsersSection(
    users: List<UserEntity>,
    hostels: List<HostelEntity>,
    onAddWardenClick: () -> Unit,
    onApprove: (String) -> Unit,
    onDeactivate: (String) -> Unit,
    onReassign: (UserEntity) -> Unit
) {
    var userTab by remember { mutableStateOf("PENDING") } // PENDING | STUDENTS | WARDENS
    var query by remember { mutableStateOf("") }
    val hostelMap = remember(hostels) { hostels.associateBy { it.id } }

    val filtered = remember(users, userTab, query) {
        val q = query.trim().lowercase()
        users.filter { u ->
            val role = UserRole.fromName(u.role)
            val status = ApprovalStatus.fromName(u.approvalStatus)
            val tabMatch = when (userTab) {
                "PENDING" -> role == UserRole.STUDENT && status == ApprovalStatus.PENDING
                "STUDENTS" -> role == UserRole.STUDENT
                "WARDENS" -> role == UserRole.WARDEN
                else -> true
            }
            val searchMatch = q.isEmpty() ||
                u.name.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.rollNumber.lowercase().contains(q)
            tabMatch && searchMatch
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = "Students & Wardens",
            subtitle = "Approve students, assign hostels, and add wardens",
            trailing = {
                Button(
                    onClick = onAddWardenClick,
                    enabled = hostels.any { it.active },
                    modifier = Modifier.height(48.dp).testTag("add_warden_button")
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Warden")
                }
            }
        )

        val pendingCount = users.count {
            UserRole.fromName(it.role) == UserRole.STUDENT && ApprovalStatus.fromName(it.approvalStatus) == ApprovalStatus.PENDING
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("PENDING" to "Pending ($pendingCount)", "STUDENTS" to "Students", "WARDENS" to "Wardens")
                .forEachIndexed { idx, (key, label) ->
                    SegmentedButton(
                        selected = userTab == key,
                        onClick = { userTab = key },
                        shape = SegmentedButtonDefaults.itemShape(idx, 3)
                    ) {
                        Text(label)
                    }
                }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search name, email, or roll no.") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (filtered.isEmpty()) {
            EmptyStateView(
                title = "No users found",
                message = when (userTab) {
                    "PENDING" -> "All student registrations have been reviewed."
                    "WARDENS" -> "Use the + Warden button above to assign hostel wardens."
                    else -> "No students match your current filter."
                }
            )
        } else {
            filtered.forEach { u ->
                val status = ApprovalStatus.fromName(u.approvalStatus)
                val hostelName = hostelMap[u.hostelId]?.name ?: "Unassigned"
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    buildString {
                                        if (u.rollNumber.isNotBlank()) append("${u.rollNumber} • ")
                                        append(u.email)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Hostel: $hostelName • ${if (u.emailVerified) "Email verified" else "Unverified"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            StatusPill(
                                text = when (status) {
                                    ApprovalStatus.APPROVED -> "APPROVED"
                                    ApprovalStatus.PENDING -> "PENDING"
                                    ApprovalStatus.DEACTIVATED -> "INACTIVE"
                                },
                                containerColor = when (status) {
                                    ApprovalStatus.APPROVED -> EatGreenContainer
                                    ApprovalStatus.PENDING -> WarningAmberContainer
                                    ApprovalStatus.DEACTIVATED -> SkipRedContainer
                                },
                                contentColor = when (status) {
                                    ApprovalStatus.APPROVED -> EatGreen
                                    ApprovalStatus.PENDING -> WarningAmber
                                    ApprovalStatus.DEACTIVATED -> SkipRed
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (status != ApprovalStatus.APPROVED) {
                                Button(
                                    onClick = { onApprove(u.uid) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onDeactivate(u.uid) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Deactivate", color = SkipRed)
                                }
                            }
                            OutlinedButton(
                                onClick = { onReassign(u) },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hostel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HostelFormDialog(
    existing: HostelEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var blockType by remember { mutableStateOf(existing?.blockType ?: "Boys") }
    var capacityText by remember { mutableStateOf((existing?.capacity ?: 200).toString()) }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Hostel" else "Edit Hostel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; err = null },
                    label = { Text("Hostel Name") },
                    placeholder = { Text("e.g., Cauvery Block A") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; err = null },
                    label = { Text("Short Code") },
                    placeholder = { Text("e.g., CBA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Boys", "Girls", "Co-Ed").forEach { type ->
                        FilterChip(
                            selected = blockType == type,
                            onClick = { blockType = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Capacity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (existing != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hostel Active", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
                if (err != null) {
                    Text(err!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cap = capacityText.toIntOrNull() ?: 0
                when {
                    cap <= 0 -> err = "Enter a positive capacity."
                    else -> onSave(name, code, blockType, cap, active)
                }
            }) {
                Text(if (existing == null) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWardenDialog(
    hostels: List<HostelEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedHostelId by remember { mutableStateOf(hostels.firstOrNull()?.id ?: "") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Hostel Warden") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; err = null },
                    label = { Text("Warden Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; err = null },
                    label = { Text("Email ($COLLEGE_EMAIL_DOMAIN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = dropdownOpen,
                    onExpandedChange = { dropdownOpen = !dropdownOpen }
                ) {
                    val label = hostels.firstOrNull { it.id == selectedHostelId }?.name ?: "Select Hostel"
                    OutlinedTextField(
                        value = label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Hostel") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dropdownOpen) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }) {
                        hostels.forEach { h ->
                            DropdownMenuItem(
                                text = { Text("${h.name} (${h.code})") },
                                onClick = { selectedHostelId = h.id; dropdownOpen = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; err = null },
                    label = { Text("Temporary Password (min 8 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    !email.trim().lowercase().endsWith(COLLEGE_EMAIL_DOMAIN) -> err = "Must end with $COLLEGE_EMAIL_DOMAIN."
                    selectedHostelId.isBlank() -> err = "Select a hostel."
                    password.length < 8 -> err = "Password must be at least 8 characters."
                    else -> onCreate(name, email, selectedHostelId, password)
                }
            }) {
                Text("Create Warden")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ReassignHostelDialog(
    user: UserEntity,
    hostels: List<HostelEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selected by remember { mutableStateOf(user.hostelId ?: hostels.firstOrNull()?.id ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Hostel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select hostel for ${user.name}:", style = MaterialTheme.typography.bodySmall)
                hostels.forEach { h ->
                    FilterChip(
                        selected = selected == h.id,
                        onClick = { selected = h.id },
                        label = { Text("${h.name} (${h.code})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (selected.isNotBlank()) onConfirm(selected) }) {
                Text("Assign")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun adminIcon(tab: AdminTab) = when (tab) {
    AdminTab.OVERVIEW -> Icons.Outlined.Dashboard
    AdminTab.HOSTELS -> Icons.Outlined.Apartment
    AdminTab.USERS -> Icons.Outlined.People
    AdminTab.MENUS -> Icons.Outlined.RestaurantMenu
    AdminTab.REPORTS -> Icons.Outlined.Assessment
}
