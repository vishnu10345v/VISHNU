package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY name ASC")
    fun observeUsersByRole(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE hostelId = :hostelId AND role = 'STUDENT' ORDER BY name ASC")
    fun observeStudentsByHostel(hostelId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUserById(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN'")
    suspend fun countSuperAdmins(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'SUPER_ADMIN'")
    fun observeSuperAdminCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface HostelDao {
    @Query("SELECT * FROM hostels ORDER BY name ASC")
    fun observeAllHostels(): Flow<List<HostelEntity>>

    @Query("SELECT * FROM hostels WHERE active = 1 ORDER BY name ASC")
    fun observeActiveHostels(): Flow<List<HostelEntity>>

    @Query("SELECT * FROM hostels WHERE id = :id LIMIT 1")
    suspend fun getHostelById(id: String): HostelEntity?

    @Query("SELECT * FROM hostels WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getHostelByCode(code: String): HostelEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHostel(hostel: HostelEntity)

    @Update
    suspend fun updateHostel(hostel: HostelEntity)
}

@Dao
interface MenuDao {
    @Query("SELECT * FROM menus WHERE hostelId = :hostelId AND date = :date LIMIT 1")
    fun observeMenu(hostelId: String, date: String): Flow<MenuEntity?>

    @Query("SELECT * FROM menus WHERE hostelId = :hostelId AND date = :date LIMIT 1")
    suspend fun getMenu(hostelId: String, date: String): MenuEntity?

    @Query("SELECT * FROM menus WHERE date = :date")
    fun observeMenusForDate(date: String): Flow<List<MenuEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMenu(menu: MenuEntity)
}

@Dao
interface SelectionDao {
    @Query("SELECT * FROM selections WHERE studentUid = :studentUid AND date = :date LIMIT 1")
    fun observeStudentSelection(studentUid: String, date: String): Flow<SelectionEntity?>

    @Query("SELECT * FROM selections WHERE studentUid = :studentUid AND date = :date LIMIT 1")
    suspend fun getStudentSelection(studentUid: String, date: String): SelectionEntity?

    @Query("SELECT * FROM selections WHERE studentUid = :studentUid ORDER BY date DESC")
    fun observeStudentHistory(studentUid: String): Flow<List<SelectionEntity>>

    @Query("SELECT * FROM selections WHERE hostelId = :hostelId AND date = :date")
    fun observeHostelSelectionsForDate(hostelId: String, date: String): Flow<List<SelectionEntity>>

    @Query("SELECT * FROM selections WHERE date = :date")
    fun observeAllSelectionsForDate(date: String): Flow<List<SelectionEntity>>

    @Query("SELECT * FROM selections WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getSelectionsInRange(startDate: String, endDate: String): List<SelectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSelection(selection: SelectionEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 250")
    fun observeRecentLogs(): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertLog(log: AuditLogEntity)
}
