package com.example.data.model

const val COLLEGE_EMAIL_DOMAIN = "@velhightech.com"

enum class UserRole(val displayLabel: String) {
    SUPER_ADMIN("Super Admin"),
    WARDEN("Hostel Warden"),
    STUDENT("Student");

    companion object {
        fun fromName(value: String): UserRole =
            entries.firstOrNull { it.name == value } ?: STUDENT
    }
}

enum class ApprovalStatus(val displayLabel: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    DEACTIVATED("Deactivated");

    companion object {
        fun fromName(value: String): ApprovalStatus =
            entries.firstOrNull { it.name == value } ?: PENDING
    }
}

enum class MealType(val label: String, val shortLabel: String, val defaultHour: Int, val defaultMinute: Int) {
    BREAKFAST("Breakfast", "Breakfast", 7, 30),
    LUNCH("Lunch", "Lunch", 11, 30),
    SNACKS("Evening Snacks", "Snacks", 15, 30),
    DINNER("Dinner", "Dinner", 18, 30)
}

enum class MealChoice(val label: String) {
    EAT("EAT"),
    SKIP("SKIP"),
    NONE("NOT SELECTED");

    companion object {
        fun fromName(value: String): MealChoice =
            entries.firstOrNull { it.name == value } ?: NONE
    }
}

data class MealCountStats(
    val eat: Int = 0,
    val skip: Int = 0,
    val notSelected: Int = 0
) {
    val total: Int get() = eat + skip + notSelected
}

data class DailyMealBreakdown(
    val totalStudents: Int = 0,
    val notSubmittedCount: Int = 0,
    val breakfast: MealCountStats = MealCountStats(),
    val lunch: MealCountStats = MealCountStats(),
    val snacks: MealCountStats = MealCountStats(),
    val dinner: MealCountStats = MealCountStats()
) {
    fun forMeal(mealType: MealType): MealCountStats = when (mealType) {
        MealType.BREAKFAST -> breakfast
        MealType.LUNCH -> lunch
        MealType.SNACKS -> snacks
        MealType.DINNER -> dinner
    }
}

data class HostelMealSummary(
    val hostelId: String,
    val hostelName: String,
    val hostelCode: String,
    val isActive: Boolean,
    val wardenNames: List<String>,
    val breakdown: DailyMealBreakdown
)

data class StudentSelectionRow(
    val studentUid: String,
    val name: String,
    val email: String,
    val rollNumber: String,
    val hostelId: String,
    val hostelName: String,
    val approvalStatus: ApprovalStatus,
    val hasSubmitted: Boolean,
    val breakfast: MealChoice,
    val lunch: MealChoice,
    val snacks: MealChoice,
    val dinner: MealChoice,
    val updatedAt: Long?
) {
    fun choiceFor(mealType: MealType): MealChoice = when (mealType) {
        MealType.BREAKFAST -> breakfast
        MealType.LUNCH -> lunch
        MealType.SNACKS -> snacks
        MealType.DINNER -> dinner
    }
}
