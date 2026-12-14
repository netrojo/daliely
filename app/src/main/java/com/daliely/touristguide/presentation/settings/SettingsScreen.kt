package com.daliely.touristguide.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daliely.touristguide.R
import com.daliely.touristguide.domain.model.AppLanguage
import com.daliely.touristguide.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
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
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard(title = stringResource(R.string.settings_language)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.language == AppLanguage.AR,
                        onClick = { viewModel.setLanguage(AppLanguage.AR) },
                        label = { Text(stringResource(R.string.settings_language_ar)) }
                    )
                    FilterChip(
                        selected = state.language == AppLanguage.EN,
                        onClick = { viewModel.setLanguage(AppLanguage.EN) },
                        label = { Text(stringResource(R.string.settings_language_en)) }
                    )
                }
            }

            SettingsCard(title = stringResource(R.string.settings_theme)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThemeOption(stringResource(R.string.settings_theme_system), state.themeMode == ThemeMode.SYSTEM) { viewModel.setThemeMode(ThemeMode.SYSTEM) }
                    ThemeOption(stringResource(R.string.settings_theme_light), state.themeMode == ThemeMode.LIGHT) { viewModel.setThemeMode(ThemeMode.LIGHT) }
                    ThemeOption(stringResource(R.string.settings_theme_dark), state.themeMode == ThemeMode.DARK) { viewModel.setThemeMode(ThemeMode.DARK) }
                }
            }

            SettingsCard(title = stringResource(R.string.settings_api_key_status)) {
                val text = if (state.apiKeyConfigured) stringResource(R.string.settings_api_key_configured) else stringResource(R.string.settings_api_key_missing)
                val color = if (state.apiKeyConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                Text(text, color = color, style = MaterialTheme.typography.bodyLarge)
                if (!state.apiKeyConfigured) {
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.missing_api_key_message), style = MaterialTheme.typography.bodySmall)
                }
            }

            SettingsCard(title = stringResource(R.string.settings_about)) {
                Text(stringResource(R.string.settings_about_text), style = MaterialTheme.typography.bodyMedium)
            }
            SettingsCard(title = stringResource(R.string.settings_data_sources)) {
                Text(stringResource(R.string.settings_data_sources_text), style = MaterialTheme.typography.bodyMedium)
            }
            SettingsCard(title = stringResource(R.string.settings_attribution)) {
                Text(stringResource(R.string.settings_attribution_text), style = MaterialTheme.typography.bodyMedium)
            }

            OutlinedButton(onClick = { viewModel.clearCache() }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.settings_clear_cache))
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(start = 4.dp))
    }
}
