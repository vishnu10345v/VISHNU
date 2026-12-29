package com.example.ui.student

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MenuEntity
import com.example.data.local.SelectionEntity
import com.example.data.local.UserEntity
import com.example.data.model.MealChoice
import com.example.data.model.MealType
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.DateSelectorBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MealChoiceBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.mealIcon
import com.example.ui.theme.EatGreen
import com.example.ui.theme.EatGreenBorder
import com.example.ui.theme.EatGreenContainer
import com.example.ui.theme.LockedSlate
import com.example.ui.theme.LockedSlateContainer
import com.example.ui.theme.SkipRed
import com.example.ui.theme.SkipRedBorder
import com.example.ui.theme.SkipRedContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.DateTimeUtils
import kotlinx.coroutines.delay

private enum class StudentTab(val labelRes: Int) {
    MEALS(R.string.nav_meals),
    HISTORY(R.string.nav_history),
    PROFILE(R.string.nav_profile)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboard(
    user: UserEntity,
    hostelName: String,
    selectedDate: String,
    menu: MenuEntity?,
    savedSelection: SelectionEntity?,
    history: List<SelectionEntity>,
    isBusy: Boolean,
    onShiftDate: (Int) -> Unit,
    onPickDate: (String) -> Unit,
    onSaveChoices: (MealChoice, MealChoice, MealChoice, MealChoice) -> Unit,
    onVerifyEmail: () -> Unit,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableStateOf(StudentTab.MEALS) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        val navContent: @Composable () -> Unit = {
            if (isExpanded) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        AppLogoBadge(size = 40.dp, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
                    },
                    modifier = Modifier.fillMaxHeight()
                ) {
                    StudentTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    when (tab) {
                                        StudentTab.MEALS -> Icons.Outlined.RestaurantMenu
                                        StudentTab.HISTORY -> Icons.Outlined.History
                                        StudentTab.PROFILE -> Icons.Outlined.Person
                                    },
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }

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
                                Text(
                                    text = hostelName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${user.name}${if (user.rollNumber.isNotBlank()) " • ${user.rollNumber}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("student_sign_out_button")
                        ) {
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
                        StudentTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        when (tab) {
                                            StudentTab.MEALS -> Icons.Outlined.RestaurantMenu
                                            StudentTab.HISTORY -> Icons.Outlined.History
                                            StudentTab.PROFILE -> Icons.Outlined.Person
                                        },
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) navContent()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (activeTab) {
                        StudentTab.MEALS -> StudentMealsTab(
                            selectedDate = selectedDate,
                            menu = menu,
                            savedSelection = savedSelection,
                            isBusy = isBusy,
                            onShiftDate = onShiftDate,
                            onPickDate = onPickDate,
                            onSaveChoices = onSaveChoices
                        )
                        StudentTab.HISTORY -> StudentHistoryTab(history = history)
                        StudentTab.PROFILE -> StudentProfileTab(
                            user = user,
                            hostelName = hostelName,
                            onVerifyEmail = onVerifyEmail,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentMealsTab(
    selectedDate: String,
    menu: MenuEntity?,
    savedSelection: SelectionEntity?,
    isBusy: Boolean,
    onShiftDate: (Int) -> Unit,
    onPickDate: (String) -> Unit,
    onSaveChoices: (MealChoice, MealChoice, MealChoice, MealChoice) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    var breakfast by remember(selectedDate, savedSelection?.updatedAt) {
        mutableStateOf(savedSelection?.let { MealChoice.fromName(it.breakfast) } ?: MealChoice.NONE)
    }
    var lunch by remember(selectedDate, savedSelection?.updatedAt) {
        mutableStateOf(savedSelection?.let { MealChoice.fromName(it.lunch) } ?: MealChoice.NONE)
    }
    var snacks by remember(selectedDate, savedSelection?.updatedAt) {
        mutableStateOf(savedSelection?.let { MealChoice.fromName(it.snacks) } ?: MealChoice.NONE)
    }
    var dinner by remember(selectedDate, savedSelection?.updatedAt) {
        mutableStateOf(savedSelection?.let { MealChoice.fromName(it.dinner) } ?: MealChoice.NONE)
    }

    val isPublished = menu != null && menu.published
    val breakfastLocked = menu != null && nowMs > menu.breakfastDeadlineMs
    val lunchLocked = menu != null && nowMs > menu.lunchDeadlineMs
    val snacksLocked = menu != null && nowMs > menu.snacksDeadlineMs
    val dinnerLocked = menu != null && nowMs > menu.dinnerDeadlineMs
    val allLocked = menu != null && breakfastLocked && lunchLocked && snacksLocked && dinnerLocked

    val selectedCount = listOf(breakfast, lunch, snacks, dinner).count { it != MealChoice.NONE }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxSize(),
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

        if (!isPublished) {
            item {
                EmptyStateView(
                    title = "Menu Not Published Yet",
                    message = "Your warden or admin has not published the meal menu for ${DateTimeUtils.formatDisplayDate(selectedDate)} yet.",
                    icon = Icons.Outlined.RestaurantMenu
                )
            }
        } else {
            item {
                Surface(
                    color = if (savedSelection != null) EatGreenContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (savedSelection != null) EatGreenBorder else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (savedSelection != null) Icons.Outlined.CheckCircle else Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = if (savedSelection != null) EatGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (savedSelection != null) {
                                    "Saved: $selectedCount of 4 meals selected"
                                } else {
                                    "Choose EAT or SKIP for each meal"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (savedSelection != null) EatGreen else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (savedSelection != null) {
                                    "Last updated ${DateTimeUtils.formatTimestamp(savedSelection.updatedAt)}"
                                } else {
                                    "Selections lock automatically after each meal deadline."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (savedSelection != null) EatGreen else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                MealSelectionCard(
                    mealType = MealType.BREAKFAST,
                    menuItems = menu.breakfastItems,
                    deadlineMs = menu.breakfastDeadlineMs,
                    nowMs = nowMs,
                    choice = breakfast,
                    isLocked = breakfastLocked,
                    onSelect = { breakfast = it }
                )
            }
            item {
                MealSelectionCard(
                    mealType = MealType.LUNCH,
                    menuItems = menu.lunchItems,
                    deadlineMs = menu.lunchDeadlineMs,
                    nowMs = nowMs,
                    choice = lunch,
                    isLocked = lunchLocked,
                    onSelect = { lunch = it }
                )
            }
            item {
                MealSelectionCard(
                    mealType = MealType.SNACKS,
                    menuItems = menu.snacksItems,
                    deadlineMs = menu.snacksDeadlineMs,
                    nowMs = nowMs,
                    choice = snacks,
                    isLocked = snacksLocked,
                    onSelect = { snacks = it }
                )
            }
            item {
                MealSelectionCard(
                    mealType = MealType.DINNER,
                    menuItems = menu.dinnerItems,
                    deadlineMs = menu.dinnerDeadlineMs,
                    nowMs = nowMs,
                    choice = dinner,
                    isLocked = dinnerLocked,
                    onSelect = { dinner = it }
                )
            }

            item {
                Button(
                    onClick = { onSaveChoices(breakfast, lunch, snacks, dinner) },
                    enabled = !isBusy && !allLocked,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_all_choices_button")
                ) {
                    Icon(
                        imageVector = if (allLocked) Icons.Outlined.Lock else Icons.Outlined.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (allLocked) "All Deadlines Passed" else stringResource(R.string.action_save_choices),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun MealSelectionCard(
    mealType: MealType,
    menuItems: String,
    deadlineMs: Long,
    nowMs: Long,
    choice: MealChoice,
    isLocked: Boolean,
    onSelect: (MealChoice) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (choice != MealChoice.NONE) 1.5.dp else 1.dp,
            color = when {
                isLocked -> LockedSlateContainer
                choice == MealChoice.EAT -> EatGreenBorder
                choice == MealChoice.SKIP -> SkipRedBorder
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = mealIcon(mealType),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = mealType.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = if (isLocked) LockedSlate else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Deadline ${DateTimeUtils.formatTime(deadlineMs)} • ${DateTimeUtils.formatTimeRemaining(deadlineMs, nowMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isLocked) LockedSlate else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (isLocked) {
                    StatusPill(stringResource(R.string.label_locked), LockedSlateContainer, LockedSlate)
                } else {
                    MealChoiceBadge(choice)
                }
            }

            Spacer(Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = menuItems.ifBlank { "Menu items not listed." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val eatSelected = choice == MealChoice.EAT
                val skipSelected = choice == MealChoice.SKIP

                Button(
                    onClick = { onSelect(MealChoice.EAT) },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (eatSelected) EatGreen else EatGreenContainer,
                        contentColor = if (eatSelected) Color.White else EatGreen,
                        disabledContainerColor = if (eatSelected) EatGreen.copy(alpha = 0.45f) else LockedSlateContainer,
                        disabledContentColor = if (eatSelected) Color.White else LockedSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("meal_${mealType.name.lowercase()}_eat")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.label_eat), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onSelect(MealChoice.SKIP) },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (skipSelected) SkipRed else SkipRedContainer,
                        contentColor = if (skipSelected) Color.White else SkipRed,
                        disabledContainerColor = if (skipSelected) SkipRed.copy(alpha = 0.45f) else LockedSlateContainer,
                        disabledContentColor = if (skipSelected) Color.White else LockedSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("meal_${mealType.name.lowercase()}_skip")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.label_skip), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StudentHistoryTab(history: List<SelectionEntity>) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Submission History", style = MaterialTheme.typography.titleLarge)
            Text(
                "Your previous daily meal selections.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (history.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No selections recorded yet",
                    message = "Once you save your meal choices, they will appear here.",
                    icon = Icons.Outlined.History
                )
            }
        } else {
            items(history, key = { it.id }) { sel ->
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
                            Text(
                                text = DateTimeUtils.formatDisplayDate(sel.date),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = DateTimeUtils.formatTimestamp(sel.updatedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HistoryMealItem("Breakfast", MealChoice.fromName(sel.breakfast))
                            HistoryMealItem("Lunch", MealChoice.fromName(sel.lunch))
                            HistoryMealItem("Snacks", MealChoice.fromName(sel.snacks))
                            HistoryMealItem("Dinner", MealChoice.fromName(sel.dinner))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMealItem(label: String, choice: MealChoice) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        MealChoiceBadge(choice)
    }
}

@Composable
private fun StudentProfileTab(
    user: UserEntity,
    hostelName: String,
    onVerifyEmail: () -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 560.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(user.name, style = MaterialTheme.typography.headlineSmall)
                    Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileDetailRow("Role", "Student")
                    ProfileDetailRow("Roll Number", user.rollNumber.ifBlank { "—" })
                    ProfileDetailRow("Hostel", hostelName)
                    ProfileDetailRow("Approval Status", "Approved")
                    ProfileDetailRow(
                        "Email Verification",
                        if (user.emailVerified) "Verified" else "Not Verified"
                    )
                }
            }
        }

        if (!user.emailVerified) {
            item {
                Surface(
                    color = WarningAmberContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Verify your college email address for account security.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber
                        )
                        Button(onClick = onVerifyEmail, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Icon(Icons.Outlined.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Mark Email Verified")
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_sign_out))
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
