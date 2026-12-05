package com.example.data.model

enum class SubscriptionPlan(
    val id: String,
    val title: String,
    val priceRupees: Int,
    val validityLabel: String,
    val durationMillis: Long,
    val buttonText: String,
    val accessDescription: String
) {
    NONE(
        id = "NONE",
        title = "No Active Plan",
        priceRupees = 0,
        validityLabel = "Locked",
        durationMillis = 0L,
        buttonText = "Pehle Plan Lo",
        accessDescription = "Saare Board Papers locked hain"
    ),
    DAILY_19(
        id = "DAILY_19",
        title = "Daily Plan",
        priceRupees = 19,
        validityLabel = "1 Day (24 Hours)",
        durationMillis = 24L * 60L * 60L * 1000L,
        buttonText = "1 Din Ka Plan - Rs. 19",
        accessDescription = "All Board Papers - Class 10th, 11th, 12th - All Boards"
    ),
    MONTHLY_49(
        id = "MONTHLY_49",
        title = "Monthly Plan",
        priceRupees = 49,
        validityLabel = "1 Month (30 Days)",
        durationMillis = 30L * 24L * 60L * 60L * 1000L,
        buttonText = "1 Mahine Ka Plan - Rs. 49",
        accessDescription = "All Board Papers + Guess Paper + Topper Copy + Model Paper"
    );

    fun canAccessPaperType(paperType: String): Boolean {
        return when (this) {
            NONE -> false
            DAILY_19 -> paperType !in listOf("Guess Paper", "Topper Copy", "Model Paper")
            MONTHLY_49 -> true
        }
    }

    companion object {
        fun fromId(id: String): SubscriptionPlan =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

object AgroConstants {
    const val FAMPAY_UPI_ID = "7302605350@fam"

    val ALL_BOARDS = listOf(
        "UP Board (Prayagraj)",
        "Bihar Board (BSEB)",
        "Rajasthan Board (RBSE)",
        "MP Board (MPBSE)",
        "Haryana Board (HBSE)",
        "Punjab Board (PSEB)",
        "Uttarakhand Board (UBSE)",
        "Chhattisgarh Board (CGBSE)",
        "Jharkhand Board (JAC)",
        "CBSE Board",
        "All Other State Boards"
    )

    val CLASS_LEVELS = listOf("10th", "11th", "12th")

    val YEARS = listOf(2025, 2024, 2023, 2022, 2021, 2020, 2019)

    val PAPER_TYPES = listOf(
        "Original Paper",
        "Solved Paper",
        "Answer Key",
        "Topper Copy",
        "Guess Paper",
        "Model Paper"
    )

    val MEDIUMS = listOf("Hindi", "English")
}

data class DailyTrafficPoint(
    val dayLabel: String,
    val studentCount: Int
)

data class BscAgNote(
    val id: String,
    val semester: String,
    val subjectCode: String,
    val title: String,
    val subtitleHinglish: String,
    val readTimeMinutes: Int,
    val keyTopics: List<String>,
    val contentHinglish: String
)

data class MandiRate(
    val id: String,
    val cropName: String,
    val hindiName: String,
    val mandiName: String,
    val state: String,
    val minPrice: Int,
    val maxPrice: Int,
    val modalPrice: Int,
    val changePercent: Double,
    val updatedAt: String
)

data class SarkariScheme(
    val id: String,
    val title: String,
    val shortTag: String,
    val benefitHighlight: String,
    val summaryHinglish: String,
    val eligibility: List<String>,
    val documentsRequired: List<String>,
    val applySteps: List<String>,
    val portalUrl: String
)

data class VviQuestion(
    val id: String,
    val board: String,
    val classLevel: String,
    val chapter: String,
    val marks: Int,
    val questionHinglish: String,
    val answerHint: String,
    val repeatYears: String
)

data class GuessPaperChapter(
    val chapterNo: Int,
    val chapterName: String,
    val probabilityPercent: Int,
    val expectedMarks: Int,
    val keyQuestions: List<String>
)

data class ModelExamQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
