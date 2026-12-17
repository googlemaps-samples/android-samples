// Copyright 2025 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
package com.example.firemarkers.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firemarkers.data.FirebaseConnection
import com.example.firemarkers.data.FirebaseMarkersRepository
import com.example.firemarkers.data.MarkersRepository
import com.example.firemarkers.data.ShapeMorphInterpolator
import com.example.firemarkers.model.AnimationState
import com.example.firemarkers.model.MarkerData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.Closeable
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * ViewModel for FireMarkers coordinating synchronized marker state and controller/agent animation
 * orchestration without holding any direct map or Android View references.
 */
@HiltViewModel
class MarkersViewModel @Inject constructor(private val repository: MarkersRepository) : ViewModel() {

    constructor(firebaseConnection: FirebaseConnection) : this(FirebaseMarkersRepository(firebaseConnection))

    internal val viewModelId = UUID.randomUUID().toString().substring(0, 4)
    private val _markers = MutableStateFlow<List<MarkerData>>(emptyList())
    private val _animationStateDB = MutableStateFlow(AnimationState())
    private var animationJob: Job? = null
    private var markersSubscription: Closeable? = null
    private var animationSubscription: Closeable? = null

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()

    val markers: StateFlow<List<MarkerData>> = combine(
        _markers,
        _animationStateDB,
    ) { markers, animState ->
        ShapeMorphInterpolator.interpolate(markers, animState.fraction)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val animationRunning: StateFlow<Boolean> = _animationStateDB.map { it.running }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    val hasMarkers: StateFlow<Boolean> = _markers.map { it.isNotEmpty() }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    val isController: StateFlow<Boolean> = _animationStateDB.map { it.controllerId == viewModelId }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    init {
        Log.d(TAG, "[$viewModelId] ViewModel initialized.")
        listenForMarkerUpdates()
        listenForAnimationState()
    }

    private fun listenForMarkerUpdates() {
        markersSubscription?.close()
        markersSubscription = repository.observeMarkers(
            onMarkersChanged = { _markers.value = it },
            onError = ::emitError,
        )
    }

    private fun listenForAnimationState() {
        animationSubscription?.close()
        animationSubscription = repository.observeAnimationState(
            onStateChanged = { animState ->
                _animationStateDB.value = animState
                val shouldDrive = animState.controllerId == viewModelId && animState.running
                val isDriving = animationJob?.isActive == true
                if (shouldDrive && !isDriving) {
                    startAnimationDriver()
                } else if (!shouldDrive && isDriving) {
                    animationJob?.cancel()
                    animationJob = null
                }
            },
            onError = ::emitError,
        )
    }

    override fun onCleared() {
        markersSubscription?.close()
        markersSubscription = null
        animationSubscription?.close()
        animationSubscription = null
        super.onCleared()
    }

    private fun emitError(message: String) {
        Log.e(TAG, "[$viewModelId] $message")
        viewModelScope.launch {
            _errorEvents.emit(message)
        }
    }

    /** Toggles animation playback when this instance is the active controller. */
    fun toggleAnimation() {
        if (_animationStateDB.value.controllerId != viewModelId) {
            Log.w(TAG, "[$viewModelId] Agent tried to toggle animation. Ignoring.")
            return
        }
        val currentState = _animationStateDB.value
        repository.updateAnimationState(currentState.copy(running = !currentState.running))
    }

    /** Claims controller ownership and pauses any running animation. */
    fun takeControl() {
        Log.d(TAG, "[$viewModelId] takeControl: Attempting to become controller.")
        val currentState = _animationStateDB.value
        repository.updateAnimationState(
            currentState.copy(
                controllerId = viewModelId,
                running = false,
            ),
        )
    }

    private fun startAnimationDriver() {
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            var loopState = _animationStateDB.value
            while (isActive) {
                var nextFraction = loopState.fraction + loopState.direction * ANIMATION_STEP_SIZE
                var nextDirection = loopState.direction

                if (nextFraction >= 1.0 || nextFraction <= 0.0) {
                    nextFraction = nextFraction.coerceIn(0.0, 1.0)
                    nextDirection *= -1
                }

                loopState = loopState.copy(
                    fraction = nextFraction,
                    direction = nextDirection,
                )
                repository.updateAnimationState(loopState)

                if (nextFraction >= 1.0 || nextFraction <= 0.0) {
                    delay(PAUSE_DURATION)
                } else {
                    delay(ANIMATION_DELAY)
                }
            }
        }
    }

    /** Seeds the database with the initial Jack-o'-lantern marker coordinates. */
    fun seedDatabase() {
        if (_animationStateDB.value.controllerId != viewModelId && _animationStateDB.value.controllerId.isNotEmpty()) {
            Log.w(TAG, "[$viewModelId] Agent cannot seed. Take control first.")
            return
        }
        viewModelScope.launch {
            val markersToSeed = ShapeMorphInterpolator.createInitialMarkers(repository::generateMarkerId)
            repository.seedMarkers(viewModelId, markersToSeed)
        }
    }

    /** Clears all markers and resets animation state when authorized as controller. */
    fun clearMarkers() {
        if (_animationStateDB.value.controllerId != viewModelId && _animationStateDB.value.controllerId.isNotEmpty()) {
            Log.w(TAG, "[$viewModelId] Agent cannot clear. Take control first.")
            return
        }
        repository.clearMarkers(viewModelId)
    }

    companion object {
        private const val TAG = "MarkersViewModel"
        private val ANIMATION_DELAY = 100.milliseconds
        private val PAUSE_DURATION = 1000.milliseconds
        private const val ANIMATION_STEP_SIZE = 0.05
    }
}
