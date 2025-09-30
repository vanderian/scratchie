package com.scratchcard.app.ui.main

import app.cash.turbine.test
import com.scratchcard.app.data.model.ScratchCardState
import com.scratchcard.app.data.repository.ScratchCardRepository
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.navigation.NavRoute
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

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private lateinit var repository: ScratchCardRepository
    private lateinit var navigationManager: NavigationManager
    private lateinit var viewModel: MainViewModel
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
    fun `initial state should be Unscratched`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
        every { repository.cardState } returns cardStateFlow

        // When
        viewModel = MainViewModel(repository, navigationManager)

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(ScratchCardState.Unscratched, state.cardState)
        }
    }

    @Test
    fun `when card is scratched, state should update`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
        every { repository.cardState } returns cardStateFlow
        viewModel = MainViewModel(repository, navigationManager)

        // When
        cardStateFlow.value = ScratchCardState.Scratched("test-code")

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assert(state.cardState is ScratchCardState.Scratched)
            assertEquals("test-code", (state.cardState as ScratchCardState.Scratched).code)
        }
    }

    @Test
    fun `NavigateToScratch event should navigate to scratch screen`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
        every { repository.cardState } returns cardStateFlow
        viewModel = MainViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(MainEvent.NavigateToScratch)

        // Then
        coVerify {
            navigationManager.navigate(NavigationCommand.NavigateToRoute(NavRoute.Scratch.route))
        }
    }

    @Test
    fun `NavigateToActivation event should navigate to activation screen`() = runTest {
        // Given
        val cardStateFlow = MutableStateFlow<ScratchCardState>(ScratchCardState.Unscratched)
        every { repository.cardState } returns cardStateFlow
        viewModel = MainViewModel(repository, navigationManager)

        // When
        viewModel.onEvent(MainEvent.NavigateToActivation)

        // Then
        coVerify {
            navigationManager.navigate(NavigationCommand.NavigateToRoute(NavRoute.Activation.route))
        }
    }
}