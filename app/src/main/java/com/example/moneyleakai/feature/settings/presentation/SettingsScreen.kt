package com.example.moneyleakai.feature.settings.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.ui.components.InlineErrorBanner
import com.example.moneyleakai.ui.components.InlineSuccessBanner
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.ProfileAvatar
import com.example.moneyleakai.ui.components.toInrCurrency
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun SettingsScreen(
    onManageCategoriesClick: () -> Unit = {},
    onPrivacyControlsClick: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val spacing = MaterialTheme.spacing

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(viewModel::updateProfilePhoto) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* If declined, alerts simply won't show - the toggle itself stays on. */ }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item {
            ProfileSettingsCard(
                uiState = uiState,
                onNameChange = viewModel::updateName,
                onCityChange = viewModel::updateCity,
                onMonthlyIncomeChange = viewModel::updateMonthlyIncome,
                onSalaryCreditDayChange = viewModel::updateSalaryCreditDay,
                onEditClick = viewModel::editProfile,
                onCancelClick = viewModel::cancelProfileEdit,
                onSuccessShown = viewModel::clearProfileSuccessMessage,
                onSaveClick = viewModel::saveProfile,
                onSignOutClick = viewModel::signOut,
                onDeleteClick = viewModel::deleteProfile,
                onChangePhotoClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemovePhotoClick = viewModel::removeProfilePhoto
            )
        }

        item {
            MoneyLeakCard {
                Text("Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(spacing.sm))
                SettingsSwitch(
                    title = "Budget alerts",
                    subtitle = "Notify at 80% and 100% category usage",
                    checked = settings.budgetAlertsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setBudgetAlertsEnabled(enabled)
                        if (enabled && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
        }

        item {
            MoneyLeakCard {
                InlineErrorBanner(message = uiState.exportErrorMessage)
                InlineSuccessBanner(message = uiState.exportMessage)
                if (uiState.exportErrorMessage != null || uiState.exportMessage != null) {
                    Spacer(Modifier.height(spacing.sm))
                }
                SettingsAction(
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    title = if (uiState.isExporting) "Exporting..." else "Export monthly report",
                    onClick = viewModel::exportMonthlyReport
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.xs))
                SettingsAction(
                    icon = Icons.Outlined.Category,
                    title = "Manage categories",
                    onClick = onManageCategoriesClick
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.xs))
                SettingsAction(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy and data controls",
                    onClick = onPrivacyControlsClick
                )
            }
        }
    }
}

@Composable
private fun ProfileSettingsCard(
    uiState: SettingsUiState,
    onNameChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onMonthlyIncomeChange: (String) -> Unit,
    onSalaryCreditDayChange: (String) -> Unit,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSuccessShown: () -> Unit,
    onSaveClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onChangePhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit
) {
    var showDeleteProfileDialog by remember { mutableStateOf(false) }
    val spacing = MaterialTheme.spacing

    LaunchedEffect(uiState.profileSuccessMessage) {
        if (uiState.profileSuccessMessage != null) {
            kotlinx.coroutines.delay(2_500)
            onSuccessShown()
        }
    }

    MoneyLeakCard {
        Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(spacing.sm))

        InlineErrorBanner(message = uiState.profileErrorMessage)
        InlineSuccessBanner(message = uiState.profileSuccessMessage)
        if (uiState.profileErrorMessage != null || uiState.profileSuccessMessage != null) {
            Spacer(Modifier.height(spacing.sm))
        }

        when {
            !uiState.hasAccount && !uiState.isProfileEditing -> ProfileSetupPrompt(onSignUpClick = onEditClick)
            uiState.isProfileEditing -> ProfileEditForm(
                uiState = uiState,
                onNameChange = onNameChange,
                onCityChange = onCityChange,
                onMonthlyIncomeChange = onMonthlyIncomeChange,
                onSalaryCreditDayChange = onSalaryCreditDayChange,
                onCancelClick = onCancelClick,
                onSaveClick = onSaveClick
            )
            else -> ProfileSummary(
                uiState = uiState,
                onEditClick = onEditClick,
                onSignOutClick = onSignOutClick,
                onDeleteClick = { showDeleteProfileDialog = true },
                onChangePhotoClick = onChangePhotoClick,
                onRemovePhotoClick = onRemovePhotoClick
            )
        }
    }

    if (showDeleteProfileDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteProfileDialog = false },
            title = { Text("Delete profile?") },
            text = { Text("This permanently removes your saved account, city, income, salary day, and currency settings from this device. You'll need to sign up again to use the app.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteProfileDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteProfileDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileSetupPrompt(onSignUpClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
        Text(
            "Set up your profile to make dashboard balances accurate.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onSignUpClick, modifier = Modifier.fillMaxWidth()) {
            Text("Sign up")
        }
    }
}

@Composable
private fun ProfileSummary(
    uiState: SettingsUiState,
    onEditClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onChangePhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit
) {
    val settings = uiState.settings
    val spacing = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box {
                ProfileAvatar(
                    profileName = settings.name.ifBlank { settings.email },
                    photoPath = settings.profilePhotoUri,
                    size = 64
                )
                IconButton(
                    onClick = onChangePhotoClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = "Change profile photo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.width(spacing.sm))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    settings.name.ifBlank { "MoneyLeak user" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    settings.email,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AssistChip(onClick = {}, enabled = false, label = { Text(settings.authProvider.ifBlank { "Basic" }) })
            }
        }
        if (settings.profilePhotoUri.isNotBlank()) {
            TextButton(onClick = onRemovePhotoClick, modifier = Modifier.align(Alignment.End)) {
                Text("Remove photo", color = MaterialTheme.colorScheme.error)
            }
        }
        HorizontalDivider()
        ProfileInfoRow("Sign-in method", settings.authProvider.ifBlank { "Basic" })
        ProfileInfoRow("City", settings.city.ifBlank { "Not set" })
        ProfileInfoRow(
            "Monthly income",
            if (settings.monthlyIncomePaise > 0) settings.monthlyIncomePaise.toInrCurrency() else "Not set"
        )
        ProfileInfoRow(
            "Salary credit day",
            if (settings.monthlyIncomePaise > 0) "Day ${settings.salaryCreditDay}" else "Not set"
        )
        ProfileInfoRow("Currency", settings.currencyCode)
        if (!uiState.hasSavedProfile) {
            Text(
                "Complete city and income details to personalize dashboard balances.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Button(onClick = onEditClick, modifier = Modifier.weight(1f)) {
                Text(if (uiState.hasSavedProfile) "Edit profile" else "Complete profile")
            }
            OutlinedButton(onClick = onSignOutClick, modifier = Modifier.weight(1f)) {
                Text("Sign out")
            }
        }
        OutlinedButton(onClick = onDeleteClick, modifier = Modifier.fillMaxWidth()) {
            Text("Delete profile", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ProfileEditForm(
    uiState: SettingsUiState,
    onNameChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onMonthlyIncomeChange: (String) -> Unit,
    onSalaryCreditDayChange: (String) -> Unit,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    Column {
        if (!uiState.hasSavedProfile) {
            Text(
                "Complete your profile to make dashboard balances accurate.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(spacing.sm))
        }
        OutlinedTextField(
            value = uiState.nameInput,
            onValueChange = onNameChange,
            label = { Text("Name") },
            placeholder = { Text("Example: Pritam Sharma") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(spacing.sm))
        OutlinedTextField(
            value = uiState.cityInput,
            onValueChange = onCityChange,
            label = { Text("City") },
            placeholder = { Text("Example: Bengaluru") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(spacing.sm))
        OutlinedTextField(
            value = uiState.monthlyIncomeInput,
            onValueChange = onMonthlyIncomeChange,
            label = { Text("Monthly income") },
            placeholder = { Text("Example: 82000") },
            prefix = { Text("INR") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(spacing.sm))
        OutlinedTextField(
            value = uiState.salaryCreditDayInput,
            onValueChange = onSalaryCreditDayChange,
            label = { Text("Salary credit day") },
            placeholder = { Text("1 to 31") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(spacing.sm))
        AssistChip(onClick = {}, enabled = false, label = { Text("Currency: INR") })
        Spacer(Modifier.height(spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            if (uiState.hasSavedProfile) {
                OutlinedButton(
                    onClick = onCancelClick,
                    enabled = !uiState.isProfileSaving,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancel") }
            }
            Button(
                onClick = onSaveClick,
                enabled = !uiState.isProfileSaving,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (uiState.isProfileSaving) "Saving" else "Save profile")
            }
        }
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsAction(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = MaterialTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
