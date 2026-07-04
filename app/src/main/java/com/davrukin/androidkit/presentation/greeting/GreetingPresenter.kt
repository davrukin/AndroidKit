package com.davrukin.androidkit.presentation.greeting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.davrukin.androidkit.analytics.domain.Logger
import com.davrukin.androidkit.domain.usecase.RefreshGreetingUseCase
import com.davrukin.androidkit.presentation.EventHandler
import com.davrukin.androidkit.presentation.Presenter
import javax.inject.Inject

private const val LOG_TAG = "GreetingPresenter"

/**
 * Composable Presenter for the greeting screen - a plain injected class, not a `ViewModel`, per
 * `:presentation-core`'s contract.
 */
class GreetingPresenter @Inject constructor(
    private val refreshGreeting: RefreshGreetingUseCase,
    private val logger: Logger,
) : Presenter<GreetingUiModel, Unit> {

    @Composable
    override fun present(params: Unit): GreetingUiModel {
        // rememberSaveable so the fetched greeting survives rotation (CLAUDE.md:
        // rotation-survivable UI state uses rememberSaveable). fetchedCount tracks which
        // refreshCount was last satisfied, so recreation restores the greeting without
        // refetching, while a Refresh event (refreshCount != fetchedCount) still does.
        var greeting by rememberSaveable { mutableStateOf("") }
        var refreshCount by rememberSaveable { mutableIntStateOf(0) }
        var fetchedCount by rememberSaveable { mutableIntStateOf(-1) }
        var isLoading by remember { mutableStateOf(fetchedCount != refreshCount) }

        LaunchedEffect(refreshCount) {
            if (fetchedCount != refreshCount) {
                isLoading = true
                greeting = refreshGreeting()
                logger.d(LOG_TAG, "Fetched greeting: $greeting")
                fetchedCount = refreshCount
            }
            isLoading = false
        }

        val eventHandler = remember {
            EventHandler<GreetingUiModel.Event> { event ->
                when (event) {
                    is GreetingUiModel.Event.Refresh -> refreshCount += 1
                }
            }
        }

        return GreetingUiModel(
            greeting = greeting,
            isLoading = isLoading,
            eventHandler = eventHandler,
        )
    }
}
