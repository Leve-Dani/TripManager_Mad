package com.tripmanager.presentation.trip

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripmanager.domain.model.Trip
import com.tripmanager.domain.model.TripStatus
import com.tripmanager.domain.repository.AuthRepository
import com.tripmanager.domain.repository.TripRepository
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val tripId: String? = savedStateHandle["tripId"]
    val isEditing = tripId != null

    var name by mutableStateOf("")
    var destination by mutableStateOf("")
    var description by mutableStateOf("")
    var startDate by mutableStateOf<Long?>(null)
    var endDate by mutableStateOf<Long?>(null)

    private val _tripState = mutableStateOf<TripActionState>(TripActionState.Idle)
    val tripState: State<TripActionState> = _tripState

    init {
        if (isEditing) {
            loadTripForEditing()
        }
    }

    private fun loadTripForEditing() {
        viewModelScope.launch {
            tripRepository.getTripById(tripId!!).collectLatest { trip ->
                trip?.let {
                    name = it.name

                    destination = it.destination
                    description = it.description
                    startDate = it.startDate.time
                    endDate = it.endDate.time
                }
            }
        }
    }

    fun saveTrip() {
        viewModelScope.launch {
            if (name.isBlank() || destination.isBlank() || startDate == null || endDate == null) {
                _tripState.value = TripActionState.Error("Please fill all required fields")
                return@launch
            }

            _tripState.value = TripActionState.Loading
            val user = authRepository.currentUser.first()
            if (user != null) {
                val trip = if (isEditing) {
                    // Update existing trip fetched from DB or keep current model if needed
                    // For simplicity, we create a fresh object with same ID and InviteCode
                    getExistingTripInfo()?.copy(
                        name = name,
                        destination = destination,
                        startDate = Date(startDate!!),
                        endDate = Date(endDate!!),
                        description = description
                    ) ?: createNewTripModel(user.id)
                } else {
                    createNewTripModel(user.id)
                }

                val result = if (isEditing) {
                    tripRepository.updateTrip(trip!!)
                } else {
                    tripRepository.createTrip(trip!!)
                }

                result.fold(
                    onSuccess = { _tripState.value = TripActionState.Success },
                    onFailure = { e -> _tripState.value = TripActionState.Error(e.message ?: "Failed to save trip") }
                )
            } else {
                _tripState.value = TripActionState.Error("User session expired")
            }
        }
    }

    private fun createNewTripModel(userId: String) = Trip(
        name = name,
        destination = destination,
        startDate = Date(startDate!!),
        endDate = Date(endDate!!),
        description = description,
        organizerId = userId,
        status = TripStatus.PLANNING,
        inviteCode = generateInviteCode()
    )

    private suspend fun getExistingTripInfo(): Trip? {
        return if (tripId != null) tripRepository.getTripById(tripId).first() else null
    }

    private fun generateInviteCode(): String {
        return UUID.randomUUID().toString().substring(0, 6).uppercase()
    }

    fun resetState() {
        _tripState.value = TripActionState.Idle
    }
}

sealed class TripActionState {
    object Idle : TripActionState()
    object Loading : TripActionState()
    object Success : TripActionState()
    data class Error(val message: String) : TripActionState()
}
