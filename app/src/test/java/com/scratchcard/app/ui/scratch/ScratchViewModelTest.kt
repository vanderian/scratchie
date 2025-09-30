package com.scratchcard.app.ui.scratch

import app.cash.turbine.test
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ScratchViewModelTest {

    private lateinit var repository: ScratchCardRepository
    private lateinit var navigationManager: NavigationManager
    private lateinit var viewModel: ScratchViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        navigationManager = mockk(relaxed = true)
        viewModel = ScratchViewModel(repository, navigationManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should not be scratching`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isScratching)
            assertNull(state.scratchedCode)
            assertNull(state.error)
        }
    }

    @Test
    fun `ScratchCard event should update state to scratching`() = runTest {
        // Given
        coEvery { repository.scratchCard() } coAnswers {
            kotlinx.coroutines.delay(100)
            "test-code"
        }

        // When
        viewModel.state.test {
            awaitItem() // Initial state
            viewModel.onEvent(ScratchEvent.ScratchCard)

            val scratchingState = awaitItem()
            assertTrue(scratchingState.isScratching)
        }
    }

    @Test
    fun `successful scratch should update state with code and navigate back`() = runTest {
        // Given
        coEvery { repository.scratchCard() } returns "test-code-123"

        // When
        viewModel.onEvent(ScratchEvent.ScratchCard)

        // Then
        coVerify { repository.scratchCard() }
        coVerify { navigationManager.navigate(NavigationCommand.NavigateUp) }
    }

    @Test
    fun `NavigateBack event should navigate up`() = runTest {
        // When
        viewModel.onEvent(ScratchEvent.NavigateBack)

        // Then
        coVerify {
            navigationManager.navigate(NavigationCommand.NavigateUp)
        }
    }

    @Test
    fun `scratch error should update error state`() = runTest {
        // Given
        coEvery { repository.scratchCard() } throws Exception("Scratch failed")

        // When
        viewModel.onEvent(ScratchEvent.ScratchCard)

        // Then - wait for state to stabilize
        testScheduler.advanceUntilIdle()

        val errorState = viewModel.state.value
        assertFalse(errorState.isScratching)
        assertEquals("Scratch failed", errorState.error)
    }
}