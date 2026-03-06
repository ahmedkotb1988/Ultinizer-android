package com.ultinizer.app.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                ProfileEvent.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Red500),
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            "Profile",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(24.dp))

        // User info card
        UltinizerCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    AvatarImage(
                        uri = state.user?.avatarUrl,
                        name = state.user?.displayName ?: "",
                        size = AvatarSize.XL,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Magenta500),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.CameraAlt, null,
                            modifier = Modifier.size(14.dp),
                            tint = androidx.compose.ui.graphics.Color.White,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    state.user?.displayName ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                state.user?.roleLabel?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Magenta500)
                }
                Text(
                    state.user?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Edit profile
        UltinizerCard(onClick = onNavigateToEditProfile) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Person, null, tint = Magenta500)
                Spacer(Modifier.width(12.dp))
                Text("Edit Profile", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.ChevronRight, null, tint = Gray400)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Household
        state.household?.let { household ->
            UltinizerCard {
                Text("Household", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text(household.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Key, null, tint = Magenta500, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Invite code: ${household.inviteCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))
                household.members.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        AvatarImage(uri = member.avatarUrl, name = member.displayName, size = AvatarSize.SM)
                        Spacer(Modifier.width(8.dp))
                        Text(member.displayName, style = MaterialTheme.typography.bodyMedium)
                        member.roleLabel.takeIf { it.isNotBlank() }?.let {
                            Spacer(Modifier.width(4.dp))
                            Text("($it)", style = MaterialTheme.typography.bodySmall, color = Gray400)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Appearance
        UltinizerCard {
            Text("Appearance", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data class ThemeOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
                val options = listOf(
                    ThemeOption("system", "System", Icons.Outlined.PhoneAndroid),
                    ThemeOption("light", "Light", Icons.Outlined.LightMode),
                    ThemeOption("dark", "Dark", Icons.Outlined.DarkMode),
                )
                options.forEach { option ->
                    val isSelected = themeMode == option.key
                    OutlinedButton(
                        onClick = { viewModel.setThemeMode(option.key) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) Magenta500.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) Magenta500 else Gray500,
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) Magenta500 else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(option.icon, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(option.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Security
        UltinizerCard {
            Text("Security", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            // Biometric unlock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.Fingerprint, null, tint = Magenta500)
                Spacer(Modifier.width(12.dp))
                Text("Biometric Unlock", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(
                    checked = biometricEnabled,
                    onCheckedChange = { viewModel.setBiometricEnabled(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = Magenta500),
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))

            // Change password
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToChangePassword),
            ) {
                Icon(Icons.Outlined.Lock, null, tint = Magenta500)
                Spacer(Modifier.width(12.dp))
                Text("Change Password", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.ChevronRight, null, tint = Gray400)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Notifications
        UltinizerCard(onClick = onNavigateToNotifications) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Notifications, null, tint = Magenta500)
                Spacer(Modifier.width(12.dp))
                Text("Notification Preferences", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.ChevronRight, null, tint = Gray400)
            }
        }

        Spacer(Modifier.height(24.dp))

        // Logout
        UltinizerButton(
            text = "Sign Out",
            onClick = { showLogoutDialog = true },
            variant = ButtonVariant.DANGER,
        )

        Spacer(Modifier.height(40.dp))
    }
}
