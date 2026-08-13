package com.koasac.flowra.domain.model

/** The three list filters shown on the home screen. */
enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
}
