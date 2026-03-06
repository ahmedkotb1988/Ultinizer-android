package com.ultinizer.app.presentation.screens.profile

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultinizer.app.presentation.components.*
import com.ultinizer.app.presentation.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.util.concurrent.Executor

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
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showPhotoPickerDialog by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Photo picker launchers
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.uploadAvatar(it) }
    }

    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            tempPhotoUri?.let { viewModel.uploadAvatar(it) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val imagesDir = File(context.cacheDir, "images")
            imagesDir.mkdirs()
            val tempFile = File(imagesDir, "camera_photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile,
            )
            tempPhotoUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission is required to take a photo", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                ProfileEvent.NavigateToLogin -> onNavigateToLogin()
                is ProfileEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    // Photo picker dialog
    if (showPhotoPickerDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoPickerDialog = false },
            title = { Text("Change Profile Photo") },
            text = { Text("Choose a source for your new profile photo.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoPickerDialog = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                ) {
                    Text("Choose from Gallery")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showPhotoPickerDialog = false }) {
                        Text("Cancel")
                    }
                    TextButton(
                        onClick = {
                            showPhotoPickerDialog = false
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                    ) {
                        Text("Take Photo")
                    }
                }
            },
        )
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

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete Account?") },
            text = {
                Text(
                    "This will permanently delete your account and all associated data. " +
                        "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        showPasswordDialog = true
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Red500),
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                deletePassword = ""
            },
            title = { Text("Confirm Password") },
            text = {
                Column {
                    Text("Enter your password to confirm account deletion.")
                    Spacer(Modifier.height(12.dp))
                    UltinizerPasswordField(
                        value = deletePassword,
                        onValueChange = { deletePassword = it },
                        label = "Password",
                        placeholder = "Enter your password",
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPasswordDialog = false
                        viewModel.deleteAccount(deletePassword)
                        deletePassword = ""
                    },
                    enabled = deletePassword.isNotBlank() && !state.isDeletingAccount,
                    colors = ButtonDefaults.textButtonColors(contentColor = Red500),
                ) {
                    if (state.isDeletingAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Delete Account")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPasswordDialog = false
                    deletePassword = ""
                }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                "Profile",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(Modifier.height(24.dp))

            // User info card
            UltinizerCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.clickable {
                            showPhotoPickerDialog = true
                        },
                    ) {
                        AvatarImage(
                            uri = state.user?.avatarUrl,
                            name = state.user?.displayName ?: "",
                            size = AvatarSize.XL,
                        )
                        if (state.isUploadingAvatar) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(28.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = Magenta500,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Magenta500),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = "Change profile photo",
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
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Edit Profile", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Navigate to edit profile", tint = Gray400)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Household
            state.household?.let { household ->
                UltinizerCard {
                    Text(
                        "Household",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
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
                        Icon(Icons.Outlined.Key, contentDescription = null, tint = Magenta500, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Invite code: ${household.inviteCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(8.dp))
                        val context = LocalContext.current
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "Join my household on Ultinizer! Use invite code: ${household.inviteCode}")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share invite code"))
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = "Share invite code",
                                tint = Magenta500,
                                modifier = Modifier.size(18.dp),
                            )
                        }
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
                Text(
                    "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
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
                                Icon(option.icon, contentDescription = "${option.label} theme", modifier = Modifier.size(20.dp))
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
                Text(
                    "Security",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(12.dp))

                // Biometric unlock
                if (state.isBiometricAvailable) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = Magenta500)
                        Spacer(Modifier.width(12.dp))
                        Text("Biometric Unlock", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(
                            checked = biometricEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    // Require biometric auth to enable
                                    val activity = context as? FragmentActivity
                                    if (activity != null) {
                                        val executor: Executor = androidx.core.content.ContextCompat.getMainExecutor(context)
                                        val biometricPrompt = BiometricPrompt(
                                            activity,
                                            executor,
                                            object : BiometricPrompt.AuthenticationCallback() {
                                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                                    viewModel.setBiometricEnabled(true)
                                                }

                                                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                                    // Don't toggle - user cancelled or error
                                                }

                                                override fun onAuthenticationFailed() {
                                                    // Don't toggle - authentication failed
                                                }
                                            },
                                        )
                                        biometricPrompt.authenticate(
                                            viewModel.biometricHelper.createPromptInfo(
                                                title = "Enable Biometric Unlock",
                                                subtitle = "Verify your identity to enable biometric unlock",
                                            )
                                        )
                                    }
                                } else {
                                    viewModel.setBiometricEnabled(false)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = Magenta500),
                        )
                    }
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
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Change Password", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Navigate to change password", tint = Gray400)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Notifications
            UltinizerCard(onClick = onNavigateToNotifications) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Notification Preferences", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Navigate to notification preferences", tint = Gray400)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Legal section
            UltinizerCard {
                Text(
                    "Legal",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(12.dp))

                // Privacy Policy
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://ultinizer.cloud/privacy"))
                            )
                        },
                ) {
                    Icon(Icons.Outlined.Policy, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Privacy Policy", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.OpenInNew, contentDescription = "Opens in browser", tint = Gray400, modifier = Modifier.size(18.dp))
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                // Terms of Service
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://ultinizer.cloud/terms"))
                            )
                        },
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Terms of Service", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.OpenInNew, contentDescription = "Opens in browser", tint = Gray400, modifier = Modifier.size(18.dp))
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                // Support
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://ultinizer.cloud/support"))
                            )
                        },
                ) {
                    Icon(Icons.Outlined.HelpOutline, contentDescription = null, tint = Magenta500)
                    Spacer(Modifier.width(12.dp))
                    Text("Support", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.OpenInNew, contentDescription = "Opens in browser", tint = Gray400, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Delete Account
            UltinizerButton(
                text = "Delete Account",
                onClick = { showDeleteConfirmDialog = true },
                variant = ButtonVariant.OUTLINE,
                loading = state.isDeletingAccount,
            )

            Spacer(Modifier.height(12.dp))

            // Logout
            UltinizerButton(
                text = "Sign Out",
                onClick = { showLogoutDialog = true },
                variant = ButtonVariant.DANGER,
            )

            Spacer(Modifier.height(40.dp))
        }
    }
}
