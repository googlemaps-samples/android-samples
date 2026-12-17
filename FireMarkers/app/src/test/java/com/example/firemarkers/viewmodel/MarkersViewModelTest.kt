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

import app.cash.turbine.test
import com.example.firemarkers.CustomTestRunner
import com.example.firemarkers.data.FirebaseConnection
import com.example.firemarkers.data.ShapeData
import com.example.firemarkers.data.ShapeMorphInterpolator
import com.example.firemarkers.model.AnimationState
import com.example.firemarkers.model.MarkerData
import com.google.common.truth.Truth.assertThat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(CustomTestRunner::class)
@Config(manifest = Config.NONE)
@ExperimentalCoroutinesApi
class MarkersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: MarkersViewModel
    private val mockFirebaseConnection: FirebaseConnection = mock()
    private val mockFirebaseDatabase: FirebaseDatabase = mock()
    private val mockMarkersRef: DatabaseReference = mock()
    private val mockAnimationRef: DatabaseReference = mock()
    private val mockPushRef: DatabaseReference = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(mockFirebaseConnection.database).thenReturn(mockFirebaseDatabase)
        whenever(mockFirebaseDatabase.getReference("markers")).thenReturn(mockMarkersRef)
        whenever(mockFirebaseDatabase.getReference("animation")).thenReturn(mockAnimationRef)
        whenever(mockMarkersRef.addValueEventListener(any())).thenReturn(mock())
        whenever(mockAnimationRef.addValueEventListener(any())).thenReturn(mock())
        whenever(mockMarkersRef.push()).thenReturn(mockPushRef)
        whenever(mockPushRef.key).thenReturn("generated_key")

        viewModel = MarkersViewModel(mockFirebaseConnection)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `isController is true when controllerId matches viewModelId`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockAnimationRef).addValueEventListener(listenerCaptor.capture())

        viewModel.isController.test {
            assertThat(awaitItem()).isFalse()

            val mockSnapshot = mockAnimationStateSnapshot(
                AnimationState(controllerId = viewModel.viewModelId),
            )
            listenerCaptor.firstValue.onDataChange(mockSnapshot)

            assertThat(awaitItem()).isTrue()
        }
    }

    @Test
    fun `isController is false when controllerId does not match`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockAnimationRef).addValueEventListener(listenerCaptor.capture())

        val mockSnapshot = mockAnimationStateSnapshot(
            AnimationState(controllerId = "some-other-id"),
        )
        listenerCaptor.firstValue.onDataChange(mockSnapshot)
        testDispatcher.scheduler.advanceUntilIdle()

        assertThat(viewModel.isController.value).isFalse()
    }

    @Test
    fun `toggleAnimation does nothing if not controller`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockAnimationRef).addValueEventListener(listenerCaptor.capture())
        val mockSnapshot = mockAnimationStateSnapshot(
            AnimationState(controllerId = "not-this-vm"),
        )
        listenerCaptor.firstValue.onDataChange(mockSnapshot)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleAnimation()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(mockAnimationRef, never()).setValue(any())
    }

    @Test
    fun `takeControl updates controllerId in Firebase`() = runTest {
        viewModel.takeControl()
        testDispatcher.scheduler.advanceUntilIdle()

        val stateMapCaptor = argumentCaptor<Map<String, Any>>()
        verify(mockAnimationRef).setValue(stateMapCaptor.capture())

        assertThat(stateMapCaptor.firstValue["controllerId"]).isEqualTo(viewModel.viewModelId)
        assertThat(stateMapCaptor.firstValue["running"]).isEqualTo(false)
    }

    @Test
    fun `seedDatabase writes initial 56 markers and assigns controller`() = runTest {
        viewModel.seedDatabase()
        testDispatcher.scheduler.advanceUntilIdle()

        val animCaptor = argumentCaptor<Map<String, Any>>()
        verify(mockAnimationRef).setValue(animCaptor.capture())
        assertThat(animCaptor.firstValue["controllerId"]).isEqualTo(viewModel.viewModelId)

        val markersCaptor = argumentCaptor<List<MarkerData>>()
        verify(mockMarkersRef).setValue(markersCaptor.capture())
        assertThat(markersCaptor.firstValue).hasSize(ShapeData.jackOLanternShape.size)
    }

    @Test
    fun `clearMarkers removes markers and resets animation when controller`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockAnimationRef).addValueEventListener(listenerCaptor.capture())
        listenerCaptor.firstValue.onDataChange(
            mockAnimationStateSnapshot(AnimationState(controllerId = viewModel.viewModelId)),
        )
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearMarkers()

        verify(mockMarkersRef).removeValue()
        val animCaptor = argumentCaptor<Map<String, Any>>()
        verify(mockAnimationRef).setValue(animCaptor.capture())
        assertThat(animCaptor.firstValue["controllerId"]).isEqualTo(viewModel.viewModelId)
        assertThat(animCaptor.firstValue["running"]).isEqualTo(false)
        assertThat(animCaptor.firstValue).containsKey("timestamp")
    }

    @Test
    fun `markers flow interpolates shape as fraction advances`() = runTest {
        val markersListenerCaptor = argumentCaptor<ValueEventListener>()
        val animListenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockMarkersRef).addValueEventListener(markersListenerCaptor.capture())
        verify(mockAnimationRef).addValueEventListener(animListenerCaptor.capture())

        val seeded = ShapeMorphInterpolator.createInitialMarkers { "m1" }
        val markersSnapshot = mockMarkersSnapshot(seeded)

        viewModel.markers.test {
            assertThat(awaitItem()).isEmpty()

            markersListenerCaptor.firstValue.onDataChange(markersSnapshot)
            val pumpkinFrame = awaitItem()
            assertThat(pumpkinFrame).hasSize(ShapeData.jackOLanternShape.size)
            assertThat(pumpkinFrame.first().label).isEqualTo("Pumpkin")

            animListenerCaptor.firstValue.onDataChange(
                mockAnimationStateSnapshot(AnimationState(fraction = 1.0)),
            )
            val treeFrame = awaitItem()
            assertThat(treeFrame.first().label).isEqualTo("Tree")
        }
    }

    @Test
    fun `errorEvents emits message on database error`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockAnimationRef).addValueEventListener(listenerCaptor.capture())

        val error = mock<DatabaseError> {
            on { message }.thenReturn("Test Error")
        }

        var errorMessage: String? = null
        val job = launch(testDispatcher) {
            viewModel.errorEvents.first {
                errorMessage = it
                true
            }
        }

        listenerCaptor.firstValue.onCancelled(error)
        testDispatcher.scheduler.advanceUntilIdle()

        assertThat(errorMessage).isEqualTo("Database error (animation): Test Error")
        job.cancel()
    }

    @Test
    fun `errorEvents emits permission denied guidance when access rejected`() = runTest {
        val listenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockMarkersRef).addValueEventListener(listenerCaptor.capture())

        val error = mock<DatabaseError> {
            on { code }.thenReturn(DatabaseError.PERMISSION_DENIED)
            on { message }.thenReturn("Permission denied")
        }

        var errorMessage: String? = null
        val job = launch(testDispatcher) {
            viewModel.errorEvents.first {
                errorMessage = it
                true
            }
        }

        listenerCaptor.firstValue.onCancelled(error)
        testDispatcher.scheduler.advanceUntilIdle()

        assertThat(errorMessage).isEqualTo("Permission Denied (markers): Check your Firebase Database Rules.")
        job.cancel()
    }

    @Test
    fun `clearing viewModel removes both Firebase database listeners`() {
        val markersListenerCaptor = argumentCaptor<ValueEventListener>()
        val animListenerCaptor = argumentCaptor<ValueEventListener>()
        verify(mockMarkersRef).addValueEventListener(markersListenerCaptor.capture())
        verify(mockAnimationRef).addValueEventListener(animListenerCaptor.capture())

        val clearMethod = androidx.lifecycle.ViewModel::class.java.getDeclaredMethod("onCleared")
        clearMethod.isAccessible = true
        clearMethod.invoke(viewModel)

        verify(mockMarkersRef).removeEventListener(markersListenerCaptor.firstValue)
        verify(mockAnimationRef).removeEventListener(animListenerCaptor.firstValue)
    }
}

private fun mockAnimationStateSnapshot(state: AnimationState): DataSnapshot {
    val mockSnapshot = mock<DataSnapshot>()
    whenever(mockSnapshot.getValue(eq(AnimationState::class.java))).thenReturn(state)
    return mockSnapshot
}

private fun mockMarkersSnapshot(markers: List<MarkerData>): DataSnapshot {
    val childSnapshots = markers.map { marker ->
        mock<DataSnapshot>().also { child ->
            whenever(child.getValue(eq(MarkerData::class.java))).thenReturn(marker)
        }
    }
    return mock<DataSnapshot>().also { snapshot ->
        whenever(snapshot.children).thenReturn(childSnapshots)
    }
}
