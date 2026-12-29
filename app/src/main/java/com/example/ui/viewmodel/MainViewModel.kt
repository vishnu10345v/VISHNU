package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuditLogEntity
import com.example.data.local.HostelEntity
import com.example.data.local.MenuEntity
import com.example.data.local.SelectionEntity
import com.example.data.local.UserEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.DailyMealBreakdown
import com.example.data.model.HostelMealSummary
import com.example.data.model.MealChoice
import com.example.data.model.StudentSelectionRow
import com.example.data.model.UserRole
import com.example.data.repository.HostelFoodRepository
import com.example.util.DateTimeUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiFeedback {
    data class Success(val message: String) : UiFeedback
    data class Error(val message: String) : UiFeedback
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: HostelFoodRepository = HostelFoodRepository(application)
) : AndroidViewModel(application) {

    private val _selectedDate = MutableStateFlow(DateTimeUtils.todayKey())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _adminMenuHostelId = MutableStateFlow<String?>(null)
    val adminMenuHostelId: StateFlow<String?> = _adminMenuHostelId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedback = MutableSharedFlow<UiFeedback>(extraBufferCapacity = 4)
    val feedback = _feedback.asSharedFlow()

    val hasSuperAdmin: StateFlow<Boolean> = repository.hasSuperAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val allHostels: StateFlow<List<HostelEntity>> = repository.allHostels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeHostels: StateFlow<List<HostelEntity>> = repository.activeHostels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.recentAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val studentMenu: StateFlow<MenuEntity?> = combine(currentUser, _selectedDate) { user, date ->
        user?.hostelId to date
    }.flatMapLatest { (hostelId, date) ->
        if (hostelId.isNullOrBlank()) flowOf(null) else repository.observeMenu(hostelId, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val studentSelection: StateFlow<SelectionEntity?> = combine(currentUser, _selectedDate) { user, date ->
        user?.uid to date
    }.flatMapLatest { (uid, date) ->
        if (uid.isNullOrBlank()) flowOf(null) else repository.observeStudentSelection(uid, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val studentHistory: StateFlow<List<SelectionEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null || UserRole.fromName(user.role) != UserRole.STUDENT) flowOf(emptyList())
            else repository.observeStudentHistory(user.uid)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val wardenRows: StateFlow<List<StudentSelectionRow>> = combine(currentUser, _selectedDate) { user, date ->
        user?.hostelId to date
    }.flatMapLatest { (hostelId, date) ->
        if (hostelId.isNullOrBlank()) flowOf(emptyList()) else repository.observeHostelRows(hostelId, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val wardenBreakdown: StateFlow<DailyMealBreakdown> = combine(currentUser, _selectedDate) { user, date ->
        user?.hostelId to date
    }.flatMapLatest { (hostelId, date) ->
        if (hostelId.isNullOrBlank()) flowOf(emptyList())
        else repository.observeHostelSummaries(date).map { list ->
            list.filter { it.hostelId == hostelId }
        }
    }.map { list -> list.firstOrNull()?.breakdown ?: DailyMealBreakdown() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DailyMealBreakdown())

    val allStudentRows: StateFlow<List<StudentSelectionRow>> = _selectedDate
        .flatMapLatest { date -> repository.observeAllStudentRows(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val hostelSummaries: StateFlow<List<HostelMealSummary>> = _selectedDate
        .flatMapLatest { date -> repository.observeHostelSummaries(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val adminTargetMenu: StateFlow<MenuEntity?> = combine(
        _adminMenuHostelId,
        allHostels,
        _selectedDate
    ) { selectedId, hostels, date ->
        val resolvedId = selectedId ?: hostels.firstOrNull()?.id
        resolvedId to date
    }.flatMapLatest { (hostelId, date) ->
        if (hostelId.isNullOrBlank()) flowOf(null) else repository.observeMenu(hostelId, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setSelectedDate(dateKey: String) {
        _selectedDate.value = dateKey
    }

    fun shiftDate(daysDelta: Int) {
        _selectedDate.value = DateTimeUtils.shiftDateKey(_selectedDate.value, daysDelta)
    }

    fun selectAdminMenuHostel(hostelId: String) {
        _adminMenuHostelId.value = hostelId
    }

    // --- Auth Actions ---

    fun bootstrapFirstSuperAdmin(name: String, email: String, password: String) {
        runAction("Super Admin account created.") {
            repository.bootstrapFirstSuperAdmin(name, email, password)
        }
    }

    fun registerStudent(name: String, email: String, rollNumber: String, hostelId: String, password: String) {
        runAction("Account created! Waiting for administrator approval.") {
            repository.registerStudent(name, email, rollNumber, hostelId, password)
        }
    }

    fun signIn(email: String, password: String) {
        runAction(null) {
            repository.signIn(email, password)
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.resetPasswordLocal(email, newPassword)
            _isBusy.value = false
            result.onSuccess {
                _feedback.tryEmit(UiFeedback.Success("Password updated successfully."))
                onSuccess()
            }.onFailure { err ->
                _feedback.tryEmit(UiFeedback.Error(err.message ?: "Failed to reset password."))
            }
        }
    }

    fun verifyEmail() {
        runAction("College email marked as verified.") {
            repository.verifyCurrentUserEmail()
        }
    }

    fun signOut() {
        repository.signOut()
        _selectedDate.value = DateTimeUtils.todayKey()
    }

    // --- Student Actions ---

    fun saveMealSelection(
        breakfast: MealChoice,
        lunch: MealChoice,
        snacks: MealChoice,
        dinner: MealChoice
    ) {
        runAction("Your meal selections for ${DateTimeUtils.relativeLabel(_selectedDate.value)} have been saved.") {
            repository.saveMealSelection(_selectedDate.value, breakfast, lunch, snacks, dinner)
        }
    }

    // --- Menu Actions ---

    fun saveMenu(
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
    ) {
        runAction(if (published) "Menu and deadlines published." else "Menu draft saved.") {
            repository.upsertMenu(
                hostelId = hostelId,
                date = _selectedDate.value,
                breakfastItems = breakfastItems,
                lunchItems = lunchItems,
                snacksItems = snacksItems,
                dinnerItems = dinnerItems,
                breakfastDeadlineMs = breakfastDeadlineMs,
                lunchDeadlineMs = lunchDeadlineMs,
                snacksDeadlineMs = snacksDeadlineMs,
                dinnerDeadlineMs = dinnerDeadlineMs,
                published = published
            )
        }
    }

    fun copyPreviousDayMenu(hostelId: String) {
        runAction("Previous day's menu copied to ${DateTimeUtils.relativeLabel(_selectedDate.value)}.") {
            repository.copyPreviousDayMenu(hostelId, _selectedDate.value)
        }
    }

    // --- Admin Actions ---

    fun createHostel(name: String, code: String, blockType: String, capacity: Int, onDone: () -> Unit) {
        runActionWithCallback("Hostel '$name' created.", onDone) {
            repository.createHostel(name, code, blockType, capacity)
        }
    }

    fun updateHostel(id: String, name: String, code: String, blockType: String, capacity: Int, active: Boolean, onDone: () -> Unit) {
        runActionWithCallback("Hostel '$name' updated.", onDone) {
            repository.updateHostel(id, name, code, blockType, capacity, active)
        }
    }

    fun createWarden(name: String, email: String, hostelId: String, password: String, onDone: () -> Unit) {
        runActionWithCallback("Warden '$name' added and assigned.", onDone) {
            repository.createWarden(name, email, hostelId, password)
        }
    }

    fun updateUserApproval(targetUid: String, status: ApprovalStatus) {
        runAction("Updated account status to ${status.displayLabel}.") {
            repository.updateUserApproval(targetUid, status)
        }
    }

    fun reassignUserHostel(targetUid: String, hostelId: String) {
        runAction("Hostel assignment updated.") {
            repository.reassignUserHostel(targetUid, hostelId)
        }
    }

    fun logCsvExport(scope: String) {
        viewModelScope.launch {
            repository.logExport(scope, _selectedDate.value)
        }
    }

    fun emitFeedback(feedback: UiFeedback) {
        _feedback.tryEmit(feedback)
    }

    private fun <T> runAction(successMessage: String?, block: suspend () -> Result<T>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                if (successMessage != null) _feedback.tryEmit(UiFeedback.Success(successMessage))
            }.onFailure { err ->
                _feedback.tryEmit(UiFeedback.Error(err.message ?: "Operation failed."))
            }
        }
    }

    private fun <T> runActionWithCallback(
        successMessage: String,
        onDone: () -> Unit,
        block: suspend () -> Result<T>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                _feedback.tryEmit(UiFeedback.Success(successMessage))
                onDone()
            }.onFailure { err ->
                _feedback.tryEmit(UiFeedback.Error(err.message ?: "Operation failed."))
            }
        }
    }
}
