package com.scratchcard.app.ui.activation

import app.cash.turbine.test
import com.scratchcard.app.data.model.ScratchCardState
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ActivationViewModelTest {

    private lateinit var repository: ScratchCardRepository
    private lateinit var navigationManager: NavigationManager
    private lateinit var viewModel: ActivationViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        navigationManager = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have null code`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
        every { repository.cardState } returns cardStateFlow

        // When
        viewModel = ActivationViewModel(repository, navigationManager)

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(null, state.code)
            assertFalse(state.isActivating)
        }
    }

    @Test
    fun `when card is scratched, code should be available`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Scratched("test-code"))
        every { repository.cardState } returns cardStateFlow

        // When
        viewModel = ActivationViewModel(repository, navigationManager)

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("test-code", state.code)
        }
    }

    @Test
    fun `successful activation should navigate back`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Scratched("test-code"))
        every { repository.cardState } returns cardStateFlow
        coEvery { repository.activateCard(any()) } returns Result.success(Unit)
        viewModel = ActivationViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(ActivationEvent.ActivateCard)

        // Then
        coVerify { repository.activateCard("test-code") }
        coVerify { navigationManager.navigate(NavigationCommand.NavigateUp) }
    }

    @Test
    fun `failed activation should show error dialog`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Scratched("test-code"))
        every { repository.cardState } returns cardStateFlow
        coEvery { repository.activateCard(any()) } returns Result.failure(Exception("Activation failed"))
        viewModel = ActivationViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(ActivationEvent.ActivateCard)

        // Then - wait for state to stabilize
        testScheduler.advanceUntilIdle()

        val finalState = viewModel.state.value
        assertFalse(finalState.isActivating)
        assertTrue(finalState.showErrorDialog)
        assertEquals("Activation failed", finalState.error)
    }

    @Test
    fun `DismissError should hide error dialog`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Scratched("test-code"))
        every { repository.cardState } returns cardStateFlow
        viewModel = ActivationViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(ActivationEvent.DismissError)

        // Then
        testScheduler.advanceUntilIdle()
        val state = viewModel.state.value
        assertFalse(state.showErrorDialog)
    }

    @Test
    fun `NavigateBack should navigate up`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Scratched("test-code"))
        every { repository.cardState } returns cardStateFlow
        viewModel = ActivationViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(ActivationEvent.NavigateBack)

        // Then
        coVerify { navigationManager.navigate(NavigationCommand.NavigateUp) }
    }
}