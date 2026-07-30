package com.example.moneyleakai.feature.privacy.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.ui.components.InlineErrorBanner
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.theme.spacing

/** Once the wipe completes, [PrivacyControlsUiState.deleted] flips isLoggedIn to false and the
 * app-level session guard in MoneyLeakScreens.kt redirects to Login on its own - no navigation
 * callback is needed from this screen. */
@Composable
fun PrivacyControlsScreen(
    viewModel: PrivacyControlsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item {
            MoneyLeakCard {
                Text("What we collect", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(spacing.sm))
                Text(
                    "Your expenses, budgets, categories, and profile are stored only on this device. " +
                        "The only information sent elsewhere is your name and email to Google Firebase " +
                        "(only if you sign in with Google) and standard app-usage/crash diagnostics via " +
                        "Firebase Analytics and Crashlytics. Nothing is sold or shared with advertisers.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            MoneyLeakCard {
                Text("Your data controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(spacing.sm))
                InlineErrorBanner(message = uiState.errorMessage)
                Text(
                    "Permanently erase every expense, budget, category, and profile detail saved on this " +
                        "device, and sign out. This cannot be undone.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(spacing.sm))
                OutlinedButton(
                    onClick = viewModel::requestDeleteAllData,
                    enabled = !uiState.isDeleting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (uiState.isDeleting) "Deleting everything..." else "Delete all my data",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (uiState.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDeleteAllData,
            title = { Text("Delete everything?") },
            text = {
                Text(
                    "This permanently deletes all your expenses, budgets, categories, and profile " +
                        "details from this device and signs you out. This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDeleteAllData) {
                    Text("Delete everything", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDeleteAllData) { Text("Cancel") }
            }
        )
    }
}
