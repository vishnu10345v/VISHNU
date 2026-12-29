package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.AuditLogEntity
import com.example.data.local.HostelEntity
import com.example.data.local.MenuEntity
import com.example.data.local.SelectionEntity
import com.example.data.local.UserEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.COLLEGE_EMAIL_DOMAIN
import com.example.data.model.DailyMealBreakdown
import com.example.data.model.HostelMealSummary
import com.example.data.model.MealChoice
import com.example.data.model.MealCountStats
import com.example.data.model.MealType
import com.example.data.model.StudentSelectionRow
import com.example.data.model.UserRole
import com.example.data.security.PasswordHasher
import com.example.util.DateTimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.util.UUID

class HostelFoodRepository(
    context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "hostel_food_session",
        Context.MODE_PRIVATE
    )

    private val userDao = db.userDao()
    private val hostelDao = db.hostelDao()
    private val menuDao = db.menuDao()
    private val selectionDao = db.selectionDao()
    private val auditLogDao = db.auditLogDao()

    private val _sessionUid = MutableStateFlow(prefs.getString(KEY_SESSION_UID, null))
    val sessionUid = _sessionUid.asStateFlow()

    val hasSuperAdmin: Flow<Boolean> = userDao.observeSuperAdminCount().combine(flowOf(Unit)) { c, _ -> c > 0 }
    val allHostels: Flow<List<HostelEntity>> = hostelDao.observeAllHostels()
    val activeHostels: Flow<List<HostelEntity>> = hostelDao.observeActiveHostels()
    val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val recentAuditLogs: Flow<List<AuditLogEntity>> = auditLogDao.observeRecentLogs()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = _sessionUid.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else userDao.observeUserById(uid)
    }

    fun observeMenu(hostelId: String, date: String): Flow<MenuEntity?> =
        menuDao.observeMenu(hostelId, date)

    fun observeStudentSelection(studentUid: String, date: String): Flow<SelectionEntity?> =
        selectionDao.observeStudentSelection(studentUid, date)

    fun observeStudentHistory(studentUid: String): Flow<List<SelectionEntity>> =
        selectionDao.observeStudentHistory(studentUid)

    fun observeHostelRows(hostelId: String, date: String): Flow<List<StudentSelectionRow>> {
        return combine(
            userDao.observeStudentsByHostel(hostelId),
            selectionDao.observeHostelSelectionsForDate(hostelId, date),
            hostelDao.observeAllHostels()
        ) { students, selections, hostels ->
            val hostelName = hostels.firstOrNull { it.id == hostelId }?.name ?: "Unassigned"
            val selectionMap = selections.associateBy { it.studentUid }
            students
                .filter { ApprovalStatus.fromName(it.approvalStatus) != ApprovalStatus.DEACTIVATED }
                .map { student ->
                    val sel = selectionMap[student.uid]
                    StudentSelectionRow(
                        studentUid = student.uid,
                        name = student.name,
                        email = student.email,
                        rollNumber = student.rollNumber,
                        hostelId = hostelId,
                        hostelName = hostelName,
                        approvalStatus = ApprovalStatus.fromName(student.approvalStatus),
                        hasSubmitted = sel != null,
                        breakfast = sel?.let { MealChoice.fromName(it.breakfast) } ?: MealChoice.NONE,
                        lunch = sel?.let { MealChoice.fromName(it.lunch) } ?: MealChoice.NONE,
                        snacks = sel?.let { MealChoice.fromName(it.snacks) } ?: MealChoice.NONE,
                        dinner = sel?.let { MealChoice.fromName(it.dinner) } ?: MealChoice.NONE,
                        updatedAt = sel?.updatedAt
                    )
                }
        }
    }

    fun observeAllStudentRows(date: String): Flow<List<StudentSelectionRow>> {
        return combine(
            userDao.observeUsersByRole(UserRole.STUDENT.name),
            selectionDao.observeAllSelectionsForDate(date),
            hostelDao.observeAllHostels()
        ) { students, selections, hostels ->
            val hostelMap = hostels.associateBy { it.id }
            val selectionMap = selections.associateBy { it.studentUid }
            students
                .filter { ApprovalStatus.fromName(it.approvalStatus) != ApprovalStatus.DEACTIVATED }
                .map { student ->
                    val sel = selectionMap[student.uid]
                    val hostelName = hostelMap[student.hostelId]?.name ?: "Unassigned"
                    StudentSelectionRow(
                        studentUid = student.uid,
                        name = student.name,
                        email = student.email,
                        rollNumber = student.rollNumber,
                        hostelId = student.hostelId ?: "",
                        hostelName = hostelName,
                        approvalStatus = ApprovalStatus.fromName(student.approvalStatus),
                        hasSubmitted = sel != null,
                        breakfast = sel?.let { MealChoice.fromName(it.breakfast) } ?: MealChoice.NONE,
                        lunch = sel?.let { MealChoice.fromName(it.lunch) } ?: MealChoice.NONE,
                        snacks = sel?.let { MealChoice.fromName(it.snacks) } ?: MealChoice.NONE,
                        dinner = sel?.let { MealChoice.fromName(it.dinner) } ?: MealChoice.NONE,
                        updatedAt = sel?.updatedAt
                    )
                }
        }
    }

    fun observeHostelSummaries(date: String): Flow<List<HostelMealSummary>> {
        return combine(
            hostelDao.observeAllHostels(),
            userDao.observeAllUsers(),
            selectionDao.observeAllSelectionsForDate(date)
        ) { hostels, users, selections ->
            val selectionsByHostel = selections.groupBy { it.hostelId }
            hostels.map { hostel ->
                val hostelStudents = users.filter {
                    UserRole.fromName(it.role) == UserRole.STUDENT &&
                        it.hostelId == hostel.id &&
                        ApprovalStatus.fromName(it.approvalStatus) == ApprovalStatus.APPROVED
                }
                val wardens = users.filter {
                    UserRole.fromName(it.role) == UserRole.WARDEN &&
                        it.hostelId == hostel.id &&
                        ApprovalStatus.fromName(it.approvalStatus) == ApprovalStatus.APPROVED
                }.map { it.name }
                val hostelSelections = selectionsByHostel[hostel.id].orEmpty()
                    .associateBy { it.studentUid }
                HostelMealSummary(
                    hostelId = hostel.id,
                    hostelName = hostel.name,
                    hostelCode = hostel.code,
                    isActive = hostel.active,
                    wardenNames = wardens,
                    breakdown = computeBreakdown(hostelStudents, hostelSelections)
                )
            }
        }
    }

    // --- Authentication & Onboarding ---

    suspend fun bootstrapFirstSuperAdmin(
        name: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()
        if (!isCollegeEmail(cleanEmail)) {
            return@withContext Result.failure(IllegalArgumentException("Email must end with $COLLEGE_EMAIL_DOMAIN."))
        }
        if (password.length < 8) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 8 characters."))
        }
        if (userDao.countSuperAdmins() > 0) {
            return@withContext Result.failure(IllegalStateException("Super Admin account has already been initialized."))
        }
        val hashed = PasswordHasher.hashPassword(password)
        val now = System.currentTimeMillis()
        val admin = UserEntity(
            uid = "admin_${UUID.randomUUID()}",
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = UserRole.SUPER_ADMIN.name,
            hostelId = null,
            approvalStatus = ApprovalStatus.APPROVED.name,
            emailVerified = true,
            createdAt = now,
            updatedAt = now
        )
        runCatching {
            userDao.insertUser(admin)
            recordAudit(admin, "BOOTSTRAP_SUPER_ADMIN", "USER", admin.uid, "Initialized first Super Admin account ($cleanEmail)")
            setSession(admin.uid)
            admin
        }
    }

    suspend fun registerStudent(
        name: String,
        email: String,
        rollNumber: String,
        hostelId: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()
        val cleanRoll = rollNumber.trim().uppercase()
        if (!isCollegeEmail(cleanEmail)) {
            return@withContext Result.failure(IllegalArgumentException("Only $COLLEGE_EMAIL_DOMAIN college emails are allowed."))
        }
        if (cleanRoll.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter your college roll number."))
        }
        if (hostelId.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Select your assigned hostel."))
        }
        if (password.length < 8) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 8 characters."))
        }
        val hostel = hostelDao.getHostelById(hostelId)
            ?: return@withContext Result.failure(IllegalArgumentException("Selected hostel does not exist."))
        if (!hostel.active) {
            return@withContext Result.failure(IllegalArgumentException("Selected hostel is currently inactive."))
        }
        if (userDao.getUserByEmail(cleanEmail) != null) {
            return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val hashed = PasswordHasher.hashPassword(password)
        val now = System.currentTimeMillis()
        val student = UserEntity(
            uid = "stu_${UUID.randomUUID()}",
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = UserRole.STUDENT.name,
            hostelId = hostelId,
            approvalStatus = ApprovalStatus.PENDING.name,
            emailVerified = false,
            rollNumber = cleanRoll,
            createdAt = now,
            updatedAt = now
        )
        runCatching {
            userDao.insertUser(student)
            recordAudit(student, "REGISTER_STUDENT", "USER", student.uid, "Student registered for ${hostel.name} ($cleanRoll)")
            setSession(student.uid)
            student
        }
    }

    suspend fun signIn(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (!isCollegeEmail(cleanEmail)) {
            return@withContext Result.failure(IllegalArgumentException("Use your official $COLLEGE_EMAIL_DOMAIN email address."))
        }
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return@withContext Result.failure(IllegalArgumentException("No account found for this email."))
        if (!PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)) {
            return@withContext Result.failure(IllegalArgumentException("Incorrect email or password."))
        }
        if (ApprovalStatus.fromName(user.approvalStatus) == ApprovalStatus.DEACTIVATED) {
            return@withContext Result.failure(IllegalStateException("This account has been deactivated by an administrator."))
        }
        setSession(user.uid)
        Result.success(user)
    }

    suspend fun resetPasswordLocal(email: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (!isCollegeEmail(cleanEmail)) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid $COLLEGE_EMAIL_DOMAIN email."))
        }
        if (newPassword.length < 8) {
            return@withContext Result.failure(IllegalArgumentException("New password must be at least 8 characters."))
        }
        val user = userDao.getUserByEmail(cleanEmail)
            ?: return@withContext Result.failure(IllegalArgumentException("No account found for this email."))
        val hashed = PasswordHasher.hashPassword(newPassword)
        val updated = user.copy(
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            updatedAt = System.currentTimeMillis()
        )
        runCatching {
            userDao.updateUser(updated)
            recordAudit(updated, "RESET_PASSWORD", "USER", updated.uid, "Password reset completed for $cleanEmail")
        }
    }

    fun signOut() {
        setSession(null)
    }

    suspend fun verifyCurrentUserEmail(): Result<Unit> = withContext(Dispatchers.IO) {
        val actor = requireSessionUser() ?: return@withContext Result.failure(IllegalStateException("Not signed in."))
        runCatching {
            userDao.updateUser(actor.copy(emailVerified = true, updatedAt = System.currentTimeMillis()))
            recordAudit(actor, "VERIFY_EMAIL", "USER", actor.uid, "Marked college email verified (${actor.email})")
        }
    }

    // --- Student Meal Selection ---

    suspend fun saveMealSelection(
        date: String,
        breakfast: MealChoice,
        lunch: MealChoice,
        snacks: MealChoice,
        dinner: MealChoice
    ): Result<SelectionEntity> = withContext(Dispatchers.IO) {
        val student = requireSessionUser() ?: return@withContext Result.failure(IllegalStateException("Sign in required."))
        if (UserRole.fromName(student.role) != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Only students can submit meal selections."))
        }
        if (ApprovalStatus.fromName(student.approvalStatus) != ApprovalStatus.APPROVED) {
            return@withContext Result.failure(SecurityException("Your account must be approved before selecting meals."))
        }
        val hostelId = student.hostelId
            ?: return@withContext Result.failure(IllegalStateException("No hostel assigned to your account."))
        val menu = menuDao.getMenu(hostelId, date)
            ?: return@withContext Result.failure(IllegalStateException("Menu has not been published for this date yet."))
        if (!menu.published) {
            return@withContext Result.failure(IllegalStateException("Menu is currently a draft and not open for selection."))
        }

        val now = System.currentTimeMillis()
        val existing = selectionDao.getStudentSelection(student.uid, date)

        // Enforce meal-specific deadlines: locked meals preserve their previous value
        val resolvedBreakfast = if (now <= menu.breakfastDeadlineMs) breakfast.name else existing?.breakfast ?: MealChoice.NONE.name
        val resolvedLunch = if (now <= menu.lunchDeadlineMs) lunch.name else existing?.lunch ?: MealChoice.NONE.name
        val resolvedSnacks = if (now <= menu.snacksDeadlineMs) snacks.name else existing?.snacks ?: MealChoice.NONE.name
        val resolvedDinner = if (now <= menu.dinnerDeadlineMs) dinner.name else existing?.dinner ?: MealChoice.NONE.name

        val allLocked = now > menu.breakfastDeadlineMs &&
            now > menu.lunchDeadlineMs &&
            now > menu.snacksDeadlineMs &&
            now > menu.dinnerDeadlineMs
        if (allLocked) {
            return@withContext Result.failure(IllegalStateException("All meal deadlines for $date have passed."))
        }

        val record = SelectionEntity(
            id = SelectionEntity.deterministicId(student.uid, date),
            studentUid = student.uid,
            hostelId = hostelId,
            date = date,
            breakfast = resolvedBreakfast,
            lunch = resolvedLunch,
            snacks = resolvedSnacks,
            dinner = resolvedDinner,
            submittedAt = existing?.submittedAt ?: now,
            updatedAt = now
        )
        runCatching {
            selectionDao.upsertSelection(record)
            record
        }
    }

    // --- Menu & Deadline Management (Warden / Super Admin) ---

    suspend fun upsertMenu(
        hostelId: String,
        date: String,
        breakfastItems: String,
        lunchItems: String,
        snacksItems: String,
        dinnerItems: String,
        breakfastDeadlineMs: Long,
        lunchDeadlineMs: Long,
        snacksDeadlineMs: Long,
        dinnerDeadlineMs: Long,
        published: Boolean
    ): Result<MenuEntity> = withContext(Dispatchers.IO) {
        val actor = requireSessionUser() ?: return@withContext Result.failure(IllegalStateException("Sign in required."))
        val role = UserRole.fromName(actor.role)
        if (role == UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Students cannot edit menus."))
        }
        if (role == UserRole.WARDEN && actor.hostelId != hostelId) {
            return@withContext Result.failure(SecurityException("Wardens can only edit menus for their assigned hostel."))
        }
        val hostel = hostelDao.getHostelById(hostelId)
            ?: return@withContext Result.failure(IllegalArgumentException("Hostel not found."))

        val menu = MenuEntity(
            id = MenuEntity.deterministicId(hostelId, date),
            hostelId = hostelId,
            date = date,
            breakfastItems = breakfastItems.trim(),
            lunchItems = lunchItems.trim(),
            snacksItems = snacksItems.trim(),
            dinnerItems = dinnerItems.trim(),
            breakfastDeadlineMs = breakfastDeadlineMs,
            lunchDeadlineMs = lunchDeadlineMs,
            snacksDeadlineMs = snacksDeadlineMs,
            dinnerDeadlineMs = dinnerDeadlineMs,
            published = published,
            updatedByUid = actor.uid,
            updatedAt = System.currentTimeMillis()
        )
        runCatching {
            menuDao.upsertMenu(menu)
            recordAudit(
                actor,
                if (published) "PUBLISH_MENU" else "SAVE_MENU_DRAFT",
                "MENU",
                menu.id,
                "${hostel.name} menu updated for $date"
            )
            menu
        }
    }

    suspend fun copyPreviousDayMenu(hostelId: String, targetDate: String): Result<MenuEntity> = withContext(Dispatchers.IO) {
        val prevDate = DateTimeUtils.shiftDateKey(targetDate, -1)
        val prev = menuDao.getMenu(hostelId, prevDate)
            ?: return@withContext Result.failure(IllegalStateException("No menu found for $prevDate to copy."))
        val (bh, bm) = DateTimeUtils.extractHourAndMinute(prev.breakfastDeadlineMs)
        val (lh, lm) = DateTimeUtils.extractHourAndMinute(prev.lunchDeadlineMs)
        val (sh, sm) = DateTimeUtils.extractHourAndMinute(prev.snacksDeadlineMs)
        val (dh, dm) = DateTimeUtils.extractHourAndMinute(prev.dinnerDeadlineMs)
        upsertMenu(
            hostelId = hostelId,
            date = targetDate,
            breakfastItems = prev.breakfastItems,
            lunchItems = prev.lunchItems,
            snacksItems = prev.snacksItems,
            dinnerItems = prev.dinnerItems,
            breakfastDeadlineMs = DateTimeUtils.deadlineForDate(targetDate, bh, bm),
            lunchDeadlineMs = DateTimeUtils.deadlineForDate(targetDate, lh, lm),
            snacksDeadlineMs = DateTimeUtils.deadlineForDate(targetDate, sh, sm),
            dinnerDeadlineMs = DateTimeUtils.deadlineForDate(targetDate, dh, dm),
            published = true
        )
    }

    // --- Hostel Management (Super Admin) ---

    suspend fun createHostel(
        name: String,
        code: String,
        blockType: String,
        capacity: Int
    ): Result<HostelEntity> = withContext(Dispatchers.IO) {
        val actor = requireSuperAdmin().getOrElse { return@withContext Result.failure(it) }
        val cleanName = name.trim()
        val cleanCode = code.trim()
        if (capacity <= 0) return@withContext Result.failure(IllegalArgumentException("Capacity must be positive."))
        val now = System.currentTimeMillis()
        val hostel = HostelEntity(
            id = "hst_${UUID.randomUUID()}",
            name = cleanName,
            code = cleanCode,
            blockType = blockType,
            capacity = capacity,
            active = true,
            createdAt = now,
            updatedAt = now
        )
        runCatching {
            hostelDao.insertHostel(hostel)
            recordAudit(actor, "CREATE_HOSTEL", "HOSTEL", hostel.id, "Created hostel $cleanName ($cleanCode)")
            hostel
        }
    }

    suspend fun updateHostel(
        id: String,
        name: String,
        code: String,
        blockType: String,
        capacity: Int,
        active: Boolean
    ): Result<HostelEntity> = withContext(Dispatchers.IO) {
        val actor = requireSuperAdmin().getOrElse { return@withContext Result.failure(it) }
        val existing = hostelDao.getHostelById(id)
            ?: return@withContext Result.failure(IllegalArgumentException("Hostel not found."))
        val cleanName = name.trim()
        val cleanCode = code.trim()
        if (capacity <= 0) return@withContext Result.failure(IllegalArgumentException("Capacity must be positive."))
        val updated = existing.copy(
            name = cleanName,
            code = cleanCode,
            blockType = blockType,
            capacity = capacity,
            active = active,
            updatedAt = System.currentTimeMillis()
        )
        runCatching {
            hostelDao.updateHostel(updated)
            recordAudit(
                actor,
                if (existing.active != active) (if (active) "ACTIVATE_HOSTEL" else "DEACTIVATE_HOSTEL") else "UPDATE_HOSTEL",
                "HOSTEL",
                id,
                "Updated hostel $cleanName ($cleanCode), active=$active"
            )
            updated
        }
    }

    // --- Warden & Student Management (Super Admin) ---

    suspend fun createWarden(
        name: String,
        email: String,
        hostelId: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val actor = requireSuperAdmin().getOrElse { return@withContext Result.failure(it) }
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (!isCollegeEmail(cleanEmail)) {
            return@withContext Result.failure(IllegalArgumentException("Warden email must end with $COLLEGE_EMAIL_DOMAIN."))
        }
        if (password.length < 8) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 8 characters."))
        }
        val hostel = hostelDao.getHostelById(hostelId)
            ?: return@withContext Result.failure(IllegalArgumentException("Select a valid hostel."))
        if (userDao.getUserByEmail(cleanEmail) != null) {
            return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
        }
        val hashed = PasswordHasher.hashPassword(password)
        val now = System.currentTimeMillis()
        val warden = UserEntity(
            uid = "wrd_${UUID.randomUUID()}",
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            role = UserRole.WARDEN.name,
            hostelId = hostelId,
            approvalStatus = ApprovalStatus.APPROVED.name,
            emailVerified = true,
            createdAt = now,
            updatedAt = now
        )
        runCatching {
            userDao.insertUser(warden)
            recordAudit(actor, "CREATE_WARDEN", "USER", warden.uid, "Assigned warden $cleanName to ${hostel.name}")
            warden
        }
    }

    suspend fun updateUserApproval(targetUid: String, status: ApprovalStatus): Result<Unit> = withContext(Dispatchers.IO) {
        val actor = requireSuperAdmin().getOrElse { return@withContext Result.failure(it) }
        val target = userDao.getUserById(targetUid)
            ?: return@withContext Result.failure(IllegalArgumentException("User not found."))
        if (target.uid == actor.uid && status != ApprovalStatus.APPROVED) {
            return@withContext Result.failure(IllegalArgumentException("You cannot deactivate your own Super Admin account."))
        }
        runCatching {
            userDao.updateUser(target.copy(approvalStatus = status.name, updatedAt = System.currentTimeMillis()))
            recordAudit(actor, "SET_USER_${status.name}", "USER", target.uid, "${target.name} (${target.email}) -> ${status.displayLabel}")
        }
    }

    suspend fun reassignUserHostel(targetUid: String, hostelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val actor = requireSuperAdmin().getOrElse { return@withContext Result.failure(it) }
        val target = userDao.getUserById(targetUid)
            ?: return@withContext Result.failure(IllegalArgumentException("User not found."))
        val hostel = hostelDao.getHostelById(hostelId)
            ?: return@withContext Result.failure(IllegalArgumentException("Hostel not found."))
        runCatching {
            userDao.updateUser(target.copy(hostelId = hostelId, updatedAt = System.currentTimeMillis()))
            recordAudit(actor, "ASSIGN_HOSTEL", "USER", target.uid, "Assigned ${target.name} to ${hostel.name}")
        }
    }

    suspend fun logExport(scopeDescription: String, date: String) = withContext(Dispatchers.IO) {
        val actor = requireSessionUser() ?: return@withContext
        recordAudit(actor, "EXPORT_CSV", "REPORT", date, "Exported CSV report: $scopeDescription ($date)")
    }

    private suspend fun requireSessionUser(): UserEntity? {
        val uid = _sessionUid.value ?: return null
        return userDao.getUserById(uid)
    }

    private suspend fun requireSuperAdmin(): Result<UserEntity> {
        val actor = requireSessionUser()
            ?: return Result.failure(IllegalStateException("Sign in required."))
        if (UserRole.fromName(actor.role) != UserRole.SUPER_ADMIN) {
            return Result.failure(SecurityException("Only Super Admin can perform this action."))
        }
        return Result.success(actor)
    }

    private suspend fun recordAudit(
        actor: UserEntity,
        action: String,
        targetType: String,
        targetId: String,
        details: String
    ) {
        auditLogDao.insertLog(
            AuditLogEntity(
                actorUid = actor.uid,
                actorName = actor.name,
                actorRole = actor.role,
                action = action,
                targetType = targetType,
                targetId = targetId,
                details = details,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private fun setSession(uid: String?) {
        prefs.edit().apply {
            if (uid == null) remove(KEY_SESSION_UID) else putString(KEY_SESSION_UID, uid)
            apply()
        }
        _sessionUid.value = uid
    }

    companion object {
        private const val KEY_SESSION_UID = "active_user_uid"

        fun isCollegeEmail(email: String): Boolean {
            val clean = email.trim().lowercase()
            return clean.endsWith(COLLEGE_EMAIL_DOMAIN) &&
                clean.substringBefore("@").isNotBlank() &&
                !clean.contains(" ")
        }

        fun computeBreakdown(
            approvedStudents: List<UserEntity>,
            selectionsByStudent: Map<String, SelectionEntity>
        ): DailyMealBreakdown {
            val total = approvedStudents.size
            var notSubmitted = 0
            var bfEat = 0; var bfSkip = 0; var bfNone = 0
            var lnEat = 0; var lnSkip = 0; var lnNone = 0
            var snEat = 0; var snSkip = 0; var snNone = 0
            var dnEat = 0; var dnSkip = 0; var dnNone = 0

            approvedStudents.forEach { stu ->
                val sel = selectionsByStudent[stu.uid]
                if (sel == null) {
                    notSubmitted++
                    bfNone++; lnNone++; snNone++; dnNone++
                } else {
                    when (MealChoice.fromName(sel.breakfast)) {
                        MealChoice.EAT -> bfEat++
                        MealChoice.SKIP -> bfSkip++
                        MealChoice.NONE -> bfNone++
                    }
                    when (MealChoice.fromName(sel.lunch)) {
                        MealChoice.EAT -> lnEat++
                        MealChoice.SKIP -> lnSkip++
                        MealChoice.NONE -> lnNone++
                    }
                    when (MealChoice.fromName(sel.snacks)) {
                        MealChoice.EAT -> snEat++
                        MealChoice.SKIP -> snSkip++
                        MealChoice.NONE -> snNone++
                    }
                    when (MealChoice.fromName(sel.dinner)) {
                        MealChoice.EAT -> dnEat++
                        MealChoice.SKIP -> dnSkip++
                        MealChoice.NONE -> dnNone++
                    }
                }
            }
            return DailyMealBreakdown(
                totalStudents = total,
                notSubmittedCount = notSubmitted,
                breakfast = MealCountStats(bfEat, bfSkip, bfNone),
                lunch = MealCountStats(lnEat, lnSkip, lnNone),
                snacks = MealCountStats(snEat, snSkip, snNone),
                dinner = MealCountStats(dnEat, dnSkip, dnNone)
            )
        }
    }
}
