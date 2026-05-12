package com.tripmanager.presentation.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripmanager.domain.model.Trip
import com.tripmanager.domain.model.TripStatus
import com.tripmanager.domain.repository.AuthRepository
import com.tripmanager.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _homeState = mutableStateOf<HomeState>(HomeState.Loading)
    val homeState: State<HomeState> = _homeState

    init {
        loadTrips()
    }

    private fun loadTrips() {
        viewModelScope.launch {
            authRepository.currentUser.collectLatest { user ->
                if (user != null) {
                    tripRepository.getTrips(user.id).collectLatest { trips ->
                        val now = java.util.Date()
                        _homeState.value = HomeState.Success(
                            upcoming = trips.filter { it.startDate.after(now) },
                            ongoing = trips.filter { 
                                (it.startDate.before(now) || it.startDate == now) && 
                                (it.endDate.after(now) || it.endDate == now) 
                            },
                            past = trips.filter { it.endDate.before(now) }
                        )
                    }
                } else {
                    _homeState.value = HomeState.Error("User not logged in")
                }
            }
        }
    }

    fun joinTrip(inviteCode: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            if (user == null) {
                onResult(false, "User not authenticated")
                return@launch
            }

            val result = tripRepository.joinTripByInviteCode(user.id, inviteCode)
            if (result.isSuccess) {
                onResult(true, "Successfully joined trip!")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to join trip")
            }
        }
    }
}

sealed class HomeState {
    object Loading : HomeState()
    data class Success(
        val upcoming: List<Trip>,
        val ongoing: List<Trip>,
        val past: List<Trip>
    ) : HomeState()
    data class Error(val message: String) : HomeState()
}
