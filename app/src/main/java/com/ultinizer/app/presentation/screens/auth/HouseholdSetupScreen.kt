package com.ultinizer.app.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HouseholdSetupScreen(
    onNavigateToDashboard: () -> Unit,
    viewModel: HouseholdSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                HouseholdSetupEvent.NavigateToDashboard -> onNavigateToDashboard()
            }
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.People,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = Magenta500,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Set Up Your Household",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Create a new household or join an existing one",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (state.error != null) {
                ErrorBanner(message = state.error!!)
                Spacer(modifier = Modifier.height(16.dp))
            }

            when (state.mode) {
                HouseholdMode.CHOOSE -> {
                    // Create option
                    UltinizerCard(onClick = { viewModel.setMode(HouseholdMode.CREATE) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Magenta50),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = null,
                                    tint = Magenta500,
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Create Household",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Start fresh and invite your partner",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Gray400,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Join option
                    UltinizerCard(onClick = { viewModel.setMode(HouseholdMode.JOIN) }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Magenta50),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Login,
                                    contentDescription = null,
                                    tint = Magenta500,
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Join Household",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Enter an invite code from your partner",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Gray400,
                            )
                        }
                    }
                }

                HouseholdMode.CREATE -> {
                    UltinizerTextField(
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        label = "Household Name",
                        placeholder = "e.g. \"The Smiths\" or \"Our Home\"",
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.create()
                            },
                        ),
                    )

                    UltinizerButton(
                        text = "Create",
                        onClick = viewModel::create,
                        loading = state.isLoading,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    UltinizerButton(
                        text = "Back",
                        onClick = { viewModel.setMode(HouseholdMode.CHOOSE) },
                        variant = ButtonVariant.GHOST,
                    )
                }

                HouseholdMode.JOIN -> {
                    UltinizerTextField(
                        value = state.inviteCode,
                        onValueChange = viewModel::onInviteCodeChange,
                        label = "Invite Code",
                        placeholder = "Enter the code from your partner",
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.join()
                            },
                        ),
                    )

                    UltinizerButton(
                        text = "Join",
                        onClick = viewModel::join,
                        loading = state.isLoading,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    UltinizerButton(
                        text = "Back",
                        onClick = { viewModel.setMode(HouseholdMode.CHOOSE) },
                        variant = ButtonVariant.GHOST,
                    )
                }
            }
        }
    }
}
