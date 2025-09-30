package com.scratchcard.app.ui.activation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun ActivationScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedContentScope: AnimatedContentScope,
    viewModel: ActivationViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    // Error Dialog
    if (state.showErrorDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(ActivationEvent.DismissError) },
            title = { Text("Activation Failed") },
            text = { Text(state.error ?: "Unknown error occurred") },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(ActivationEvent.DismissError) }) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Activate Card") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onEvent(ActivationEvent.NavigateBack) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "Activate your scratch card",
                style = MaterialTheme.typography.titleLarge
            )

            state.code?.let { code ->
                with(sharedTransitionScope) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Code",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = code,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            if (state.isActivating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "Activating...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                with(sharedTransitionScope) {
                    Button(
                        onClick = { viewModel.onEvent(ActivationEvent.ActivateCard) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sharedBounds(
                                animatedVisibilityScope = animatedContentScope,
                                sharedContentState = rememberSharedContentState(key = "activation-button"),
                                resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                            ),
                        enabled = state.code != null && !state.isActivating
                    ) {
                        Text("Activate Card")
                    }
                }
            }
        }
    }
}