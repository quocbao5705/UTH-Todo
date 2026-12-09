package com.example.uthtodo.domain.model

/** Nhóm công việc. [apiValue] là giá trị API của thầy trả về ("study" / "life"). */
enum class Category(val label: String, val apiValue: String) {
    STUDY("Học tập", "study"),
    LIFE("Cuộc sống", "life");

    companion object {
        fun fromApi(value: String?): Category =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: STUDY
    }
}

/** Mức ưu tiên. [apiValue] khớp với API: "low" / "medium" / "high". */
enum class Priority(val label: String, val apiValue: String, val weight: Int) {
    LOW("Thấp", "low", 0),
    MEDIUM("Vừa", "medium", 1),
    HIGH("Cao", "high", 2);

    companion object {
        fun fromApi(value: String?): Priority =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}
