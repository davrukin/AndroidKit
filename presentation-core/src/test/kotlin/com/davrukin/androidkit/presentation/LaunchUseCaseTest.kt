package com.davrukin.androidkit.presentation

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchUseCaseTest {

    @Test
    fun `launchUseCase emits the initial value then values collected from the flow`() = runTest {
        val source = MutableStateFlow("initial")

        moleculeFlow(RecompositionMode.Immediate) {
            source.launchUseCase(initial = "initial").value
        }.test {
            assertEquals("initial", awaitItem())
            source.value = "updated"
            assertEquals("updated", awaitItem())
        }
    }
}
