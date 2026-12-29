package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FreeBreakfast
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MenuEntity
import com.example.data.model.MealChoice
import com.example.data.model.MealCountStats
import com.example.data.model.MealType
import com.example.data.model.StudentSelectionRow
import com.example.ui.theme.EatGreen
import com.example.ui.theme.EatGreenContainer
import com.example.ui.theme.LockedSlate
import com.example.ui.theme.LockedSlateContainer
import com.example.ui.theme.SkipRed
import com.example.ui.theme.SkipRedContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.DateTimeUtils
import java.util.Calendar

fun mealIcon(mealType: MealType): ImageVector = when (mealType) {
    MealType.BREAKFAST -> Icons.Outlined.FreeBreakfast
    MealType.LUNCH -> Icons.Outlined.LunchDining
    MealType.SNACKS -> Icons.Outlined.Fastfood
    MealType.DINNER -> Icons.Outlined.Restaurant
}

@Composable
fun AppLogoBadge(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.hostel_food_icon_1797769620668),
        contentDescription = stringResource(R.string.cd_app_logo),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
    )
}

@Composable
fun LocalModeNoticeBanner(modifier: Modifier = Modifier) {
    Surface(
        color = WarningAmberContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.local_mode_notice),
            style = MaterialTheme.typography.bodySmall,
            color = WarningAmber,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MealChoiceBadge(choice: MealChoice) {
    when (choice) {
        MealChoice.EAT -> StatusPill("EAT", EatGreenContainer, EatGreen)
        MealChoice.SKIP -> StatusPill("SKIP", SkipRedContainer, SkipRed)
        MealChoice.NONE -> StatusPill("PENDING", LockedSlateContainer, LockedSlate)
    }
}

@Composable
fun DateSelectorBar(
    dateKey: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("date_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_prev_date),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        val cal = DateTimeUtils.parseDateKey(dateKey)
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply {
                                    set(y, m, d, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                onPickDate(DateTimeUtils.formatDateKey(picked.timeInMillis))
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("date_picker_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_pick_date),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = DateTimeUtils.relativeLabel(dateKey),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = DateTimeUtils.formatDisplayDate(dateKey),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("date_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_next_date),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (icon != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MealStatsCard(
    mealType: MealType,
    stats: MealCountStats,
    totalStudents: Int,
    modifier: Modifier = Modifier
) {
    val denominator = totalStudents.coerceAtLeast(1)
    val eatRatio = (stats.eat.toFloat() / denominator).coerceIn(0f, 1f)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = mealIcon(mealType),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = mealType.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${stats.eat + stats.skip} / $totalStudents responded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChipBox("EAT", stats.eat.toString(), EatGreenContainer, EatGreen, Modifier.weight(1f))
                StatChipBox("SKIP", stats.skip.toString(), SkipRedContainer, SkipRed, Modifier.weight(1f))
                StatChipBox("PENDING", stats.notSelected.toString(), LockedSlateContainer, LockedSlate, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { eatRatio },
                color = EatGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun StatChipBox(
    label: String,
    count: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun EmptyStateView(
    title: String,
    message: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StudentSelectionsTablePanel(
    rows: List<StudentSelectionRow>,
    onSaveCsv: () -> Unit,
    onShareCsv: () -> Unit,
    showHostelColumn: Boolean = false,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMeal by remember { mutableStateOf<MealType?>(null) }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL | SUBMITTED | NOT_SUBMITTED | EAT | SKIP

    val filtered = remember(rows, searchQuery, selectedMeal, statusFilter) {
        val q = searchQuery.trim().lowercase()
        rows.filter { row ->
            val matchesQuery = q.isEmpty() ||
                row.name.lowercase().contains(q) ||
                row.email.lowercase().contains(q) ||
                row.rollNumber.lowercase().contains(q) ||
                row.hostelName.lowercase().contains(q)
            val matchesStatus = when (statusFilter) {
                "SUBMITTED" -> row.hasSubmitted
                "NOT_SUBMITTED" -> !row.hasSubmitted
                "EAT" -> selectedMeal?.let { row.choiceFor(it) == MealChoice.EAT }
                    ?: listOf(row.breakfast, row.lunch, row.snacks, row.dinner).any { it == MealChoice.EAT }
                "SKIP" -> selectedMeal?.let { row.choiceFor(it) == MealChoice.SKIP }
                    ?: listOf(row.breakfast, row.lunch, row.snacks, row.dinner).any { it == MealChoice.SKIP }
                else -> true
            }
            matchesQuery && matchesStatus
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search name, email, roll no.") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.cd_search)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                listOf(
                    "ALL" to "All (${rows.size})",
                    "NOT_SUBMITTED" to "Not Submitted (${rows.count { !it.hasSubmitted }})",
                    "SUBMITTED" to "Submitted (${rows.count { it.hasSubmitted }})",
                    "EAT" to "EAT",
                    "SKIP" to "SKIP"
                )
            ) { (key, label) ->
                FilterChip(
                    selected = statusFilter == key,
                    onClick = { statusFilter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedMeal == null,
                    onClick = { selectedMeal = null },
                    label = { Text("All Meals") }
                )
            }
            items(MealType.entries) { meal ->
                FilterChip(
                    selected = selectedMeal == meal,
                    onClick = { selectedMeal = if (selectedMeal == meal) null else meal },
                    label = { Text(meal.shortLabel) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSaveCsv,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_csv_button")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_csv))
            }
            Button(
                onClick = onShareCsv,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_csv_button")
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_share_csv))
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                title = "No matching students",
                message = "Try adjusting your search or filters, or wait for students to be approved."
            )
        } else {
            Text(
                text = "Showing ${filtered.size} student${if (filtered.size == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            filtered.forEach { row ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildString {
                                        if (row.rollNumber.isNotBlank()) append("${row.rollNumber} • ")
                                        append(row.email)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (showHostelColumn) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = row.hostelName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            StatusPill(
                                text = if (row.hasSubmitted) "SUBMITTED" else "MISSING",
                                containerColor = if (row.hasSubmitted) EatGreenContainer else WarningAmberContainer,
                                contentColor = if (row.hasSubmitted) EatGreen else WarningAmber
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(10.dp))
                        if (selectedMeal != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedMeal!!.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                MealChoiceBadge(row.choiceFor(selectedMeal!!))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MealMiniCell("B", row.breakfast)
                                MealMiniCell("L", row.lunch)
                                MealMiniCell("S", row.snacks)
                                MealMiniCell("D", row.dinner)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealMiniCell(shortLabel: String, choice: MealChoice) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        MealChoiceBadge(choice)
    }
}

@Composable
fun MenuEditorPanel(
    hostelId: String,
    hostelName: String,
    dateKey: String,
    existingMenu: MenuEntity?,
    onPublish: (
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
    onCopyPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var breakfastItems by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableStateOf(existingMenu?.breakfastItems ?: "")
    }
    var lunchItems by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableStateOf(existingMenu?.lunchItems ?: "")
    }
    var snacksItems by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableStateOf(existingMenu?.snacksItems ?: "")
    }
    var dinnerItems by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableStateOf(existingMenu?.dinnerItems ?: "")
    }

    var breakfastDeadline by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableLongStateOf(
            existingMenu?.breakfastDeadlineMs ?: DateTimeUtils.deadlineForDate(dateKey, 7, 30)
        )
    }
    var lunchDeadline by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableLongStateOf(
            existingMenu?.lunchDeadlineMs ?: DateTimeUtils.deadlineForDate(dateKey, 11, 30)
        )
    }
    var snacksDeadline by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableLongStateOf(
            existingMenu?.snacksDeadlineMs ?: DateTimeUtils.deadlineForDate(dateKey, 15, 30)
        )
    }
    var dinnerDeadline by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableLongStateOf(
            existingMenu?.dinnerDeadlineMs ?: DateTimeUtils.deadlineForDate(dateKey, 18, 30)
        )
    }
    var published by remember(hostelId, dateKey, existingMenu?.updatedAt) {
        mutableStateOf(existingMenu?.published ?: true)
    }

    LaunchedEffect(hostelId, dateKey, existingMenu) {
        if (existingMenu != null) {
            breakfastItems = existingMenu.breakfastItems
            lunchItems = existingMenu.lunchItems
            snacksItems = existingMenu.snacksItems
            dinnerItems = existingMenu.dinnerItems
            breakfastDeadline = existingMenu.breakfastDeadlineMs
            lunchDeadline = existingMenu.lunchDeadlineMs
            snacksDeadline = existingMenu.snacksDeadlineMs
            dinnerDeadline = existingMenu.dinnerDeadlineMs
            published = existingMenu.published
        }
    }

    fun openTimePicker(currentMs: Long, onPicked: (Long) -> Unit) {
        val (h, m) = DateTimeUtils.extractHourAndMinute(currentMs)
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onPicked(DateTimeUtils.deadlineForDate(dateKey, hourOfDay, minute))
            },
            h,
            m,
            false
        ).show()
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hostelName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (existingMenu != null) {
                        if (existingMenu.published) "Published for $dateKey" else "Draft saved for $dateKey"
                    } else "Not yet created for $dateKey",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onCopyPrevious,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Prev")
            }
        }

        MealMenuEditorCard(
            mealType = MealType.BREAKFAST,
            itemsText = breakfastItems,
            onItemsChange = { breakfastItems = it },
            deadlineMs = breakfastDeadline,
            onPickDeadline = { openTimePicker(breakfastDeadline) { breakfastDeadline = it } }
        )
        MealMenuEditorCard(
            mealType = MealType.LUNCH,
            itemsText = lunchItems,
            onItemsChange = { lunchItems = it },
            deadlineMs = lunchDeadline,
            onPickDeadline = { openTimePicker(lunchDeadline) { lunchDeadline = it } }
        )
        MealMenuEditorCard(
            mealType = MealType.SNACKS,
            itemsText = snacksItems,
            onItemsChange = { snacksItems = it },
            deadlineMs = snacksDeadline,
            onPickDeadline = { openTimePicker(snacksDeadline) { snacksDeadline = it } }
        )
        MealMenuEditorCard(
            mealType = MealType.DINNER,
            itemsText = dinnerItems,
            onItemsChange = { dinnerItems = it },
            deadlineMs = dinnerDeadline,
            onPickDeadline = { openTimePicker(dinnerDeadline) { dinnerDeadline = it } }
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Publish to Students", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "When enabled, students can view this menu and submit choices before each deadline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(checked = published, onCheckedChange = { published = it })
            }
        }

        Button(
            onClick = {
                onPublish(
                    breakfastItems,
                    lunchItems,
                    snacksItems,
                    dinnerItems,
                    breakfastDeadline,
                    lunchDeadline,
                    snacksDeadline,
                    dinnerDeadline,
                    published
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("publish_menu_button")
        ) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_publish_menu))
        }
    }
}

@Composable
private fun MealMenuEditorCard(
    mealType: MealType,
    itemsText: String,
    onItemsChange: (String) -> Unit,
    deadlineMs: Long,
    onPickDeadline: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = mealIcon(mealType),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(mealType.label, style = MaterialTheme.typography.titleSmall)
                }
                OutlinedButton(
                    onClick = onPickDeadline,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateTimeUtils.formatTime(deadlineMs), style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = itemsText,
                onValueChange = onItemsChange,
                label = { Text("Menu items (comma separated)") },
                placeholder = { Text("e.g., Idli, Sambar, Coconut Chutney, Coffee") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
