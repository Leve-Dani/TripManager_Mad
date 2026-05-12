package com.tripmanager.data.remote

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObjects
import com.tripmanager.domain.model.ChecklistItem
import com.tripmanager.domain.model.ItineraryDay
import com.tripmanager.domain.model.Trip
import com.tripmanager.domain.repository.TripRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseTripRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : TripRepository {

    override fun getTrips(userId: String): Flow<List<Trip>> = callbackFlow {
        // Query trips where user is organizer OR a member
        val query = firestore.collection("trips")
            .where(
                Filter.or(
                    Filter.equalTo("organizerId", userId),
                    Filter.arrayContains("members", userId)
                )
            )

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(snapshot.toObjects<Trip>())
            }
        }
        awaitClose { listener.remove() }
    }

    override fun getTripById(tripId: String): Flow<Trip?> = callbackFlow {
        val docRef = firestore.collection("trips").document(tripId)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(snapshot.toObject(Trip::class.java))
            }
        }
        awaitClose { listener.remove() }
    }

    override suspend fun createTrip(trip: Trip): Result<String> {
        return try {
            val docRef = firestore.collection("trips").document()
            // Ensure members list is initialized with just the organizer
            val newTrip = trip.copy(id = docRef.id, members = listOf(trip.organizerId))
            docRef.set(newTrip).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTrip(trip: Trip): Result<Unit> {
        return try {
            firestore.collection("trips").document(trip.id).set(trip).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTrip(tripId: String): Result<Unit> {
        return try {
            firestore.collection("trips").document(tripId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun joinTripByInviteCode(userId: String, inviteCode: String): Result<Unit> {
        return try {
            val query = firestore.collection("trips")
                .whereEqualTo("inviteCode", inviteCode)
                .get()
                .await()
            
            if (query.isEmpty) throw Exception("Invalid invite code")
            
            val tripDoc = query.documents.first()
            tripDoc.reference.update("members", FieldValue.arrayUnion(userId)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun leaveTrip(userId: String, tripId: String): Result<Unit> {
        return try {
            firestore.collection("trips").document(tripId)
                .update("members", FieldValue.arrayRemove(userId)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getItinerary(tripId: String): Flow<List<ItineraryDay>> = callbackFlow {
        val query = firestore.collection("trips").document(tripId)
            .collection("itinerary")
            .orderBy("dayNumber", Query.Direction.ASCENDING)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(snapshot.toObjects<ItineraryDay>())
            }
        }
        awaitClose { listener.remove() }
    }

    override suspend fun addItineraryDay(tripId: String, day: ItineraryDay): Result<Unit> {
        return try {
            val docId = "day_${day.dayNumber}"
            firestore.collection("trips").document(tripId)
                .collection("itinerary").document(docId).set(day.copy(id = docId)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getChecklist(tripId: String): Flow<List<ChecklistItem>> = callbackFlow {
        val query = firestore.collection("trips").document(tripId)
            .collection("checklist")

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(snapshot.toObjects<ChecklistItem>())
            }
        }
        awaitClose { listener.remove() }
    }

    override suspend fun addChecklistItem(tripId: String, item: ChecklistItem): Result<Unit> {
        return try {
            val docRef = firestore.collection("trips").document(tripId)
                .collection("checklist").document()
            docRef.set(item.copy(id = docRef.id)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateChecklistItem(tripId: String, item: ChecklistItem): Result<Unit> {
        return try {
            firestore.collection("trips").document(tripId)
                .collection("checklist").document(item.id).set(item).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteChecklistItem(tripId: String, itemId: String): Result<Unit> {
        return try {
            firestore.collection("trips").document(tripId)
                .collection("checklist").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
