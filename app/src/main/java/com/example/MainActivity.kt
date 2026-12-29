package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ApprovalStatus
import com.example.data.model.UserRole
import com.example.ui.admin.AdminDashboard
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.PendingApprovalScreen
import com.example.ui.student.StudentDashboard
import com.example.ui.theme.EatGreen
import com.example.ui.theme.HostelFoodTheme
import com.example.ui.theme.SkipRed
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiFeedback
import com.example.ui.warden.WardenDashboard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HostelFoodTheme {
                HostelFoodRootApp()
            }
        }
    }
}

@Composable
fun HostelFoodRootApp(viewModel: MainViewModel = viewModel()) {
    val hasSuperAdmin by viewModel.hasSuperAdmin.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allHostels by viewModel.allHostels.collectAsStateWithLifecycle()
    val activeHostels by viewModel.activeHostels.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val studentMenu by viewModel.studentMenu.collectAsStateWithLifecycle()
    val studentSelection by viewModel.studentSelection.collectAsStateWithLifecycle()
    val studentHistory by viewModel.studentHistory.collectAsStateWithLifecycle()

    val wardenRows by viewModel.wardenRows.collectAsStateWithLifecycle()
    val wardenBreakdown by viewModel.wardenBreakdown.collectAsStateWithLifecycle()

    val allStudentRows by viewModel.allStudentRows.collectAsStateWithLifecycle()
    val hostelSummaries by viewModel.hostelSummaries.collectAsStateWithLifecycle()
    val adminMenuHostelId by viewModel.adminMenuHostelId.collectAsStateWithLifecycle()
    val adminTargetMenu by viewModel.adminTargetMenu.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val lastFeedbackIsError = remember { androidx.compose.runtime.mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { event ->
            when (event) {
                is UiFeedback.Success -> {
                    lastFeedbackIsError.value = false
                    snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Short)
                }
                is UiFeedback.Error -> {
                    lastFeedbackIsError.value = true
                    snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Long)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val user = currentUser
        when {
            user == null -> {
                AuthScreen(
                    hasSuperAdmin = hasSuperAdmin,
                    activeHostels = activeHostels,
                    isBusy = isBusy,
                    onSignIn = viewModel::signIn,
                    onRegisterStudent = viewModel::registerStudent,
                    onBootstrapSuperAdmin = viewModel::bootstrapFirstSuperAdmin,
                    onResetPassword = viewModel::resetPassword
                )
            }
            ApprovalStatus.fromName(user.approvalStatus) != ApprovalStatus.APPROVED -> {
                val hostelName = allHostels.firstOrNull { it.id == user.hostelId }?.name ?: "Unassigned"
                PendingApprovalScreen(
                    user = user,
                    hostelName = hostelName,
                    onVerifyEmail = viewModel::verifyEmail,
                    onSignOut = viewModel::signOut
                )
            }
            else -> {
                val hostelName = allHostels.firstOrNull { it.id == user.hostelId }?.name ?: "Unassigned Hostel"
                when (UserRole.fromName(user.role)) {
                    UserRole.STUDENT -> StudentDashboard(
                        user = user,
                        hostelName = hostelName,
                        selectedDate = selectedDate,
                        menu = studentMenu,
                        savedSelection = studentSelection,
                        history = studentHistory,
                        isBusy = isBusy,
                        onShiftDate = viewModel::shiftDate,
                        onPickDate = viewModel::setSelectedDate,
                        onSaveChoices = viewModel::saveMealSelection,
                        onVerifyEmail = viewModel::verifyEmail,
                        onSignOut = viewModel::signOut
                    )
                    UserRole.WARDEN -> WardenDashboard(
                        user = user,
                        hostelName = hostelName,
                        selectedDate = selectedDate,
                        breakdown = wardenBreakdown,
                        rows = wardenRows,
                        menu = studentMenu,
                        onShiftDate = viewModel::shiftDate,
                        onPickDate = viewModel::setSelectedDate,
                        onSaveMenu = viewModel::saveMenu,
                        onCopyPreviousMenu = viewModel::copyPreviousDayMenu,
                        onCsvResult = { success, msg ->
                            if (success) {
                                viewModel.logCsvExport(hostelName)
                                viewModel.emitFeedback(UiFeedback.Success(msg))
                            } else {
                                viewModel.emitFeedback(UiFeedback.Error(msg))
                            }
                        },
                        onSignOut = viewModel::signOut
                    )
                    UserRole.SUPER_ADMIN -> AdminDashboard(
                        currentUser = user,
                        selectedDate = selectedDate,
                        hostels = allHostels,
                        users = allUsers,
                        summaries = hostelSummaries,
                        allStudentRows = allStudentRows,
                        adminMenuHostelId = adminMenuHostelId,
                        adminTargetMenu = adminTargetMenu,
                        auditLogs = auditLogs,
                        onShiftDate = viewModel::shiftDate,
                        onPickDate = viewModel::setSelectedDate,
                        onSelectMenuHostel = viewModel::selectAdminMenuHostel,
                        onCreateHostel = viewModel::createHostel,
                        onUpdateHostel = viewModel::updateHostel,
                        onCreateWarden = viewModel::createWarden,
                        onUpdateUserApproval = viewModel::updateUserApproval,
                        onReassignUserHostel = viewModel::reassignUserHostel,
                        onSaveMenu = viewModel::saveMenu,
                        onCopyPreviousMenu = viewModel::copyPreviousDayMenu,
                        onCsvResult = { success, msg ->
                            if (success) {
                                viewModel.logCsvExport("All Hostels")
                                viewModel.emitFeedback(UiFeedback.Success(msg))
                            } else {
                                viewModel.emitFeedback(UiFeedback.Error(msg))
                            }
                        },
                        onSignOut = viewModel::signOut
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 88.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = if (lastFeedbackIsError.value) SkipRed else EatGreen,
                contentColor = Color.White
            )
        }
    }
}
