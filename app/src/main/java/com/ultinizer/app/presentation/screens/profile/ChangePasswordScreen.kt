package com.ultinizer.app.presentation.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ChangePasswordScreen(
    onNavigateBack: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                ChangePasswordEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Magenta500)
                }
                Text(
                    "Change Password",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            if (state.error != null) {
                ErrorBanner(message = state.error!!)
                Spacer(Modifier.height(16.dp))
            }

            if (state.success) {
                SuccessBanner(message = "Password changed successfully.")
                Spacer(Modifier.height(16.dp))
            }

            UltinizerPasswordField(
                value = state.currentPassword,
                onValueChange = viewModel::onCurrentPasswordChange,
                label = "Current Password",
                placeholder = "Enter current password",
            )

            UltinizerPasswordField(
                value = state.newPassword,
                onValueChange = viewModel::onNewPasswordChange,
                label = "New Password",
                placeholder = "At least 8 characters",
            )

            UltinizerPasswordField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Confirm New Password",
                placeholder = "Re-enter new password",
            )

            Spacer(Modifier.height(16.dp))

            UltinizerButton(
                text = "Change Password",
                onClick = viewModel::submit,
                loading = state.isLoading,
            )
        }
    }
}
