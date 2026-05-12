package com.tripmanager.domain.model

enum class ActivityType {
    TRANSPORT,
    FOOD,
    SIGHTSEEING,
    ACCOMMODATION,
    OTHER
}

data class Activity(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val time: String? = null,
    val type: ActivityType = ActivityType.OTHER,
    val order: Int = 0
)

data class ItineraryDay(
    val id: String = "",
    val dayNumber: Int = 1,
    val activities: List<Activity> = emptyList()
)
