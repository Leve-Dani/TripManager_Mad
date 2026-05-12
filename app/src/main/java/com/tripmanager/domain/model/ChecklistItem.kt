package com.tripmanager.domain.model

data class ChecklistItem(
    val id: String = "",
    val title: String = "",
    val checked: Boolean = false,
    val assignedTo: String? = null,
    val assignedToName: String? = null,
    val category: String = "General"
)
