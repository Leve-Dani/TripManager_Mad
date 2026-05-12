package com.tripmanager.presentation.trip

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripmanager.domain.model.*
import com.tripmanager.domain.repository.AuthRepository
import com.tripmanager.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val tripId: String = checkNotNull(savedStateHandle["tripId"])

    private val _state = mutableStateOf<TripDetailState>(TripDetailState.Loading)
    val state: State<TripDetailState> = _state

    init {
        loadTripDetails()
    }

    private fun loadTripDetails() {
        viewModelScope.launch {
            tripRepository.getTripById(tripId).collectLatest { trip ->
                if (trip != null) {
                    combine(
                        tripRepository.getItinerary(tripId),
                        tripRepository.getChecklist(tripId)
                    ) { itinerary, checklist ->
                        TripDetailState.Success(
                            trip = trip,
                            itinerary = itinerary,
                            checklist = checklist
                        )
                    }.collectLatest { successState ->
                        _state.value = successState
                    }
                } else {
                    _state.value = TripDetailState.Error("Trip not found")
                }
            }
        }
    }

    fun addActivity(title: String, location: String, time: String, type: ActivityType, dayNumber: Int) {
        viewModelScope.launch {
            val currentState = _state.value
            if (currentState is TripDetailState.Success) {
                // Find existing day or create new one
                val targetDay = currentState.itinerary.find { it.dayNumber == dayNumber } 
                    ?: ItineraryDay(id = "day_$dayNumber", dayNumber = dayNumber)
                
                val newActivity = Activity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    location = location,
                    time = time,
                    type = type
                )

                val updatedActivities = targetDay.activities.toMutableList().apply { add(newActivity) }
                val updatedDay = targetDay.copy(activities = updatedActivities)

                tripRepository.addItineraryDay(tripId, updatedDay)
            }
        }
    }

    fun deleteTrip(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = tripRepository.deleteTrip(tripId)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }

    fun toggleChecklistItem(item: ChecklistItem) {
        viewModelScope.launch {
            tripRepository.updateChecklistItem(tripId, item.copy(checked = !item.checked))
        }
    }

    fun addChecklistItem(title: String, category: String) {
        viewModelScope.launch {
            val newItem = ChecklistItem(
                id = UUID.randomUUID().toString(),
                title = title,
                category = category
            )
            tripRepository.addChecklistItem(tripId, newItem)
        }
    }

    fun deleteChecklistItem(itemId: String) {
        viewModelScope.launch {
            tripRepository.deleteChecklistItem(tripId, itemId)
        }
    }

    fun claimChecklistItem(item: ChecklistItem) {
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            if (user != null) {
                val updatedItem = item.copy(
                    assignedTo = user.id,
                    assignedToName = user.displayName ?: user.email
                )
                tripRepository.updateChecklistItem(tripId, updatedItem)
            }
        }
    }
}

sealed class TripDetailState {
    object Loading : TripDetailState()
    data class Success(
        val trip: Trip,
        val itinerary: List<ItineraryDay>,
        val checklist: List<ChecklistItem>
    ) : TripDetailState()
    data class Error(val message: String) : TripDetailState()
}
