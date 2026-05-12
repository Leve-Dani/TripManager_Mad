package com.tripmanager.domain.repository

import com.tripmanager.domain.model.Trip
import com.tripmanager.domain.model.ItineraryDay
import com.tripmanager.domain.model.ChecklistItem
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun getTrips(userId: String): Flow<List<Trip>>
    fun getTripById(tripId: String): Flow<Trip?>
    
    suspend fun createTrip(trip: Trip): Result<String>
    suspend fun updateTrip(trip: Trip): Result<Unit>
    suspend fun deleteTrip(tripId: String): Result<Unit>
    suspend fun joinTripByInviteCode(userId: String, inviteCode: String): Result<Unit>
    suspend fun leaveTrip(userId: String, tripId: String): Result<Unit>
    
    // Itinerary
    fun getItinerary(tripId: String): Flow<List<ItineraryDay>>
    suspend fun addItineraryDay(tripId: String, day: ItineraryDay): Result<Unit>
    
    // Checklist
    fun getChecklist(tripId: String): Flow<List<ChecklistItem>>
    suspend fun addChecklistItem(tripId: String, item: ChecklistItem): Result<Unit>
    suspend fun updateChecklistItem(tripId: String, item: ChecklistItem): Result<Unit>
    suspend fun deleteChecklistItem(tripId: String, itemId: String): Result<Unit>
}
