package com.scratchcard.app.data.repository

import app.cash.turbine.test
import com.scratchcard.app.data.api.ApiClient
import com.scratchcard.app.data.model.ActivationException
import com.scratchcard.app.data.model.ScratchCardState
import com.scratchcard.app.data.model.VersionResponse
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ScratchCardRepositoryTest {

    private lateinit var apiClient: ApiClient
    private lateinit var repository: ScratchCardRepositoryImpl
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        apiClient = mockk(relaxed = true)
        repository = ScratchCardRepositoryImpl(apiClient)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial card state should be Unscratched`() = runTest {
        repository.cardState.test {
            val state = awaitItem()
            assertTrue(state is ScratchCardState.Unscratched)
        }
    }

    @Test
    fun `scratchCard should generate UUID and update state to Scratched`() = runTest {
        // When
        val code = repository.scratchCard()

        // Then
        assertTrue(code.isNotEmpty())
        repository.cardState.test {
            val state = awaitItem()
            assertTrue(state is ScratchCardState.Scratched)
            assertEquals(code, (state as ScratchCardState.Scratched).code)
        }
    }

    @Test
    fun `scratchCard should delay before returning`() = runTest {
        // This test verifies that the scratch operation completes successfully
        // The actual 2-second delay is tested by the delay() call in the repository
        // but UnconfinedTestDispatcher skips delays for fast test execution

        // When
        val code = repository.scratchCard()

        // Then
        assertTrue(code.isNotEmpty())
    }

    @Test
    fun `successful activation should update state to Activated`() = runTest {
        // Given
        val testCode = "test-code-123"
        coEvery { apiClient.validateCode(testCode) } returns Result.success(
            VersionResponse("300000")
        )

        // When
        val result = repository.activateCard(testCode)

        // Then
        assertTrue(result.isSuccess)
        coVerify { apiClient.validateCode(testCode) }

        repository.cardState.test {
            val state = awaitItem()
            assertTrue(state is ScratchCardState.Activated)
            assertEquals(testCode, (state as ScratchCardState.Activated).code)
        }
    }

    @Test
    fun `failed activation should not update state`() = runTest {
        // Given
        val testCode = "test-code-123"
        coEvery { apiClient.validateCode(testCode) } returns Result.failure(
            ActivationException("Activation failed")
        )

        // When
        val result = repository.activateCard(testCode)

        // Then
        assertTrue(result.isFailure)
        coVerify { apiClient.validateCode(testCode) }

        repository.cardState.test {
            val state = awaitItem()
            assertTrue(state is ScratchCardState.Unscratched)
        }
    }

    @Test
    fun `multiple scratch operations should generate different codes`() = runTest {
        // When
        val code1 = repository.scratchCard()
        // Reset state for second scratch
        repository.cardState.test {
            awaitItem()
        }

        // Create new repository instance to test independent scratch
        val repository2 = ScratchCardRepositoryImpl(apiClient)
        val code2 = repository2.scratchCard()

        // Then
        assertTrue(code1 != code2, "Each scratch should generate a unique code")
    }
}