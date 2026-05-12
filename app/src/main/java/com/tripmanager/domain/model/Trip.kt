package com.tripmanager.domain.model

import java.util.Date

data class Trip(
    val id: String = "",
    val name: String = "",
    val destination: String = "",
    val coverPhotoUrl: String? = null,
    val startDate: Date = Date(),
    val endDate: Date = Date(),
    val description: String = "",
    val status: TripStatus = TripStatus.PLANNING,
    val organizerId: String = "",
    val inviteCode: String = "",
    val members: List<String> = emptyList()
)

enum class TripStatus {
    PLANNING, CONFIRMED, ONGOING, COMPLETED
}
