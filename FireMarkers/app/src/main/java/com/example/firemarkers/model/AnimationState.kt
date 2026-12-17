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
package com.example.firemarkers.model

import com.google.firebase.database.ServerValue

/**
 * Synchronized state of the marker morph animation stored under `/animation` in Firebase.
 *
 * Named `running` rather than `isRunning` so Firebase's Kotlin bean deserialization maps the field
 * consistently across clients.
 *
 * @property running Whether the synchronized morph animation is actively advancing.
 * @property fraction Current interpolation progress in `0.0..1.0` from Pumpkin to Tree.
 * @property direction Current playback step direction (`1.0` forward, `-1.0` reverse).
 * @property controllerId Short identifier of the active controller client, or empty if unclaimed.
 * @property timestamp Server-assigned millisecond timestamp of the last animation state update.
 */
data class AnimationState(
    val running: Boolean = false,
    val fraction: Double = 0.0,
    val direction: Double = 1.0,
    val controllerId: String = "",
    val timestamp: Long = 0,
) {
    /** Converts this state to a Firebase payload with a server-generated timestamp. *
     * @property running Whether the synchronized morph animation is actively advancing.
     * @property fraction Current interpolation progress in `0.0..1.0` from Pumpkin to Tree.
     * @property direction Current playback step direction (`1.0` forward, `-1.0` reverse).
     * @property controllerId Short identifier of the active controller client, or empty if unclaimed.
     * @property timestamp Server-assigned millisecond timestamp of the last animation state update.
     */
    fun toMap(): Map<String, Any> = mapOf(
        "running" to running,
        "fraction" to fraction,
        "direction" to direction,
        "controllerId" to controllerId,
        "timestamp" to ServerValue.TIMESTAMP,
    )
}
