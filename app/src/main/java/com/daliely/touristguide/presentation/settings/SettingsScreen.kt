package com.daliely.touristguide.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.AppLanguage
import com.daliely.touristguide.domain.model.ThemeMode
import com.daliely.touristguide.presentation.components.CategoryChip
import com.daliely.touristguide.presentation.components.DalielyTopBar
import com.daliely.touristguide.presentation.components.SecondaryButton
import com.daliely.touristguide.presentation.components.SettingsGroupCard
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val cacheClearedMsg = stringResource(R.string.settings_cache_cleared)

    LaunchedEffect(state.cacheClearedMessage) {
        if (state.cacheClearedMessage) {
            snackbarHostState.showSnackbar(cacheClearedMsg)
            viewModel.consumeCacheClearedMessage()
        }
    }

    Scaffold(
        topBar = {
            DalielyTopBar(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.app_name),
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = DalielySpacing.Md,
                    vertical = DalielySpacing.Sm
                ),
            verticalArrangement = Arrangement.spacedBy(DalielySpacing.Md)
        ) {
            SettingsGroupCard(
                title = stringResource(R.string.settings_language),
                icon = Icons.Filled.Language
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(DalielySpacing.Sm)) {
                    CategoryChip(
                        label = stringResource(R.string.settings_language_ar),
                        icon = Icons.Filled.Language,
                        selected = state.language == AppLanguage.AR,
                        onClick = { viewModel.setLanguage(AppLanguage.AR) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryChip(
                        label = stringResource(R.string.settings_language_en),
                        icon = Icons.Filled.Language,
                        selected = state.language == AppLanguage.EN,
                        onClick = { viewModel.setLanguage(AppLanguage.EN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SettingsGroupCard(
                title = stringResource(R.string.settings_theme),
                icon = Icons.Filled.Palette
            ) {
                ThemeOption(
                    label = stringResource(R.string.settings_theme_system),
                    selected = state.themeMode == ThemeMode.SYSTEM,
                    onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) }
                )
                ThemeOption(
                    label = stringResource(R.string.settings_theme_light),
                    selected = state.themeMode == ThemeMode.LIGHT,
                    onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) }
                )
                ThemeOption(
                    label = stringResource(R.string.settings_theme_dark),
                    selected = state.themeMode == ThemeMode.DARK,
                    onClick = { viewModel.setThemeMode(ThemeMode.DARK) }
                )
            }

            SettingsGroupCard(
                title = stringResource(R.string.settings_privacy),
                icon = Icons.Filled.Shield
            ) {
                Text(
                    stringResource(R.string.settings_privacy_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalielyTheme.colors.textSecondary
                )
                Spacer(Modifier.height(DalielySpacing.Sm))
                Text(
                    stringResource(R.string.location_permission_rationale),
                    style = MaterialTheme.typography.bodySmall,
                    color = DalielyTheme.colors.textSecondary
                )
            }

            SettingsGroupCard(
                title = stringResource(R.string.settings_api_key_status),
                icon = Icons.Filled.Info
            ) {
                val configured = state.apiKeyConfigured
                val status = stringResource(
                    if (configured) R.string.settings_api_key_configured else R.string.settings_api_key_missing
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (configured) DalielyTheme.colors.secondaryContainer else DalielyTheme.colors.error.copy(alpha = 0.12f)
                ) {
                    Text(
                        status,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (configured) DalielyTheme.colors.onSecondaryContainer else DalielyTheme.colors.error,
                        modifier = Modifier.padding(horizontal = DalielySpacing.Sm, vertical = DalielySpacing.Xxs)
                    )
                }
                if (!configured) {
                    Spacer(Modifier.height(DalielySpacing.Sm))
                    Text(
                        stringResource(R.string.missing_api_key_message),
                        style = MaterialTheme.typography.bodySmall,
                        color = DalielyTheme.colors.textSecondary
                    )
                }
            }

            SettingsGroupCard(
                title = stringResource(R.string.settings_about),
                icon = Icons.Filled.Info
            ) {
                Text(
                    stringResource(R.string.settings_about_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalielyTheme.colors.textSecondary
                )
            }

            SettingsGroupCard(
                title = stringResource(R.string.settings_data_sources),
                icon = Icons.Filled.Info
            ) {
                Text(
                    stringResource(R.string.settings_data_sources_text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalielyTheme.colors.textSecondary
                )
                Spacer(Modifier.height(DalielySpacing.Sm))
                Text(
                    stringResource(R.string.settings_attribution_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = DalielyTheme.colors.textSecondary
                )
            }

            SecondaryButton(
                text = stringResource(R.string.settings_clear_cache),
                onClick = { viewModel.clearCache() },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Filled.DeleteSweep
            )
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = DalielySpacing.Xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(DalielySpacing.Xs))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = DalielyTheme.colors.textPrimary
        )
    }
}
