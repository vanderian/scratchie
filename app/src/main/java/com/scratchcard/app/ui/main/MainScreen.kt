package com.scratchcard.app.ui.main

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    viewModel: MainViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scratch Card") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {
            // Card State Display
            with(sharedTransitionScope) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                        .sharedBounds(
                            animatedVisibilityScope = animatedContentScope,
                            sharedContentState = rememberSharedContentState(key = "state-card"),
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Current State",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = state.cardState.getDisplayState(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Navigation Buttons
            with(sharedTransitionScope) {
                Button(
                    onClick = { viewModel.onEvent(MainEvent.NavigateToScratch) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .sharedBounds(
                            animatedVisibilityScope = animatedContentScope,
                            sharedContentState = rememberSharedContentState(key = "scratch-button"),
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                        ),
                    enabled = state.cardState.canScratch()
                ) {
                    Text("Go to Scratch Screen")
                }
            }

            with(sharedTransitionScope) {
                Button(
                    onClick = { viewModel.onEvent(MainEvent.NavigateToActivation) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .sharedBounds(
                            animatedVisibilityScope = animatedContentScope,
                            sharedContentState = rememberSharedContentState(key = "activation-button"),
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                        ),
                    enabled = state.cardState.canActivate()
                ) {
                    Text("Go to Activation Screen")
                }
            }

            // Reset Button
            OutlinedButton(
                onClick = { viewModel.onEvent(MainEvent.ResetCard) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset to Initial State")
            }
        }
    }
}