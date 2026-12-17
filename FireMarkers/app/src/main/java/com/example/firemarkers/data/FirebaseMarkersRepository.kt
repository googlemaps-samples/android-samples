// Copyright 2026 Google LLC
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
package com.example.firemarkers.data

import com.example.firemarkers.model.AnimationState
import com.example.firemarkers.model.MarkerData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import javax.inject.Inject
import javax.inject.Singleton

/** Abstraction over synchronized marker and animation state persistence. */
interface MarkersRepository {
    fun observeMarkers(onMarkersChanged: (List<MarkerData>) -> Unit, onError: (String) -> Unit)

    fun observeAnimationState(onStateChanged: (AnimationState) -> Unit, onError: (String) -> Unit)

    fun updateAnimationState(state: AnimationState)

    fun seedMarkers(controllerId: String, markers: List<MarkerData>)

    fun clearMarkers(controllerId: String)

    fun generateMarkerId(): String
}

/**
 * Firebase Realtime Database implementation of [MarkersRepository] backing synchronized marker
 * animations across connected clients.
 */
@Singleton
class FirebaseMarkersRepository @Inject constructor(private val firebaseConnection: FirebaseConnection) :
    MarkersRepository {

    override fun observeMarkers(onMarkersChanged: (List<MarkerData>) -> Unit, onError: (String) -> Unit) {
        firebaseConnection.database.getReference(MARKERS_PATH)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val markerList = snapshot.children.mapNotNull {
                        it.getValue(MarkerData::class.java)
                    }
                    onMarkersChanged(markerList)
                }

                override fun onCancelled(error: DatabaseError) {
                    onError(formatDatabaseError(error, MARKERS_PATH))
                }
            })
    }

    override fun observeAnimationState(onStateChanged: (AnimationState) -> Unit, onError: (String) -> Unit) {
        firebaseConnection.database.getReference(ANIMATION_PATH)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val animState = snapshot.getValue(AnimationState::class.java) ?: AnimationState()
                    onStateChanged(animState)
                }

                override fun onCancelled(error: DatabaseError) {
                    onError(formatDatabaseError(error, ANIMATION_PATH))
                }
            })
    }

    override fun updateAnimationState(state: AnimationState) {
        firebaseConnection.database.getReference(ANIMATION_PATH).setValue(state.toMap())
    }

    override fun seedMarkers(controllerId: String, markers: List<MarkerData>) {
        val animState = AnimationState(controllerId = controllerId)
        firebaseConnection.database.getReference(ANIMATION_PATH).setValue(animState.toMap())
        firebaseConnection.database.getReference(MARKERS_PATH).setValue(markers)
    }

    override fun clearMarkers(controllerId: String) {
        firebaseConnection.database.getReference(ANIMATION_PATH)
            .setValue(AnimationState(controllerId = controllerId))
        firebaseConnection.database.getReference(MARKERS_PATH).removeValue()
    }

    override fun generateMarkerId(): String = firebaseConnection.database.getReference(MARKERS_PATH).push().key ?: ""

    private fun formatDatabaseError(error: DatabaseError, context: String): String =
        if (error.code == DatabaseError.PERMISSION_DENIED) {
            "Permission Denied ($context): Check your Firebase Database Rules."
        } else {
            "Database error ($context): ${error.message}"
        }

    companion object {
        private const val MARKERS_PATH = "markers"
        private const val ANIMATION_PATH = "animation"
    }
}
