package com.olive.app.ui.shared

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.olive.app.R

internal enum class AppearanceMode {
    SYSTEM, LIGHT, DARK;

    fun isDark(systemDark: Boolean) = this == DARK || (this == SYSTEM && systemDark)

    companion object {
        fun fromStored(value: String?) = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

private const val APPEARANCE_KEY = "appearance"

@Composable
internal fun rememberAppearanceMode(): AppearanceMode {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE) }
    var mode by remember(preferences) { mutableStateOf(AppearanceMode.fromStored(preferences.getString(APPEARANCE_KEY, null))) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == APPEARANCE_KEY) mode = AppearanceMode.fromStored(prefs.getString(key, null))
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return mode
}

/** Device-local preference shared by the cover and private workspace. */
@Composable
internal fun AppearanceSettings() {
    val context = LocalContext.current
    val mode = rememberAppearanceMode()
    val dark = LocalOliveDark.current
    val colors = MaterialTheme.colorScheme
    val saveMode: (AppearanceMode) -> Unit = { option ->
        context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE).edit()
            .putString(APPEARANCE_KEY, option.name).apply()
    }
    val headerIcon = when (mode) {
        AppearanceMode.LIGHT -> Icons.Outlined.LightMode
        AppearanceMode.DARK -> Icons.Outlined.DarkMode
        AppearanceMode.SYSTEM -> Icons.Outlined.BrightnessAuto
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = OlivePrivateLayout.GroupShape,
        color = if (dark) colors.surfaceContainer else CardTintEnabled,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, if (dark) colors.outlineVariant.copy(alpha = 0.5f) else colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(headerIcon, contentDescription = null, modifier = Modifier.size(20.dp), tint = colors.primary)
                Text(
                    stringResource(R.string.appearance_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup().testTag("appearance_settings")) {
                val sideBySide = maxWidth >= 260.dp && LocalDensity.current.fontScale < 1.5f
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (sideBySide) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppearanceOptionButton(
                                option = AppearanceMode.LIGHT,
                                label = stringResource(R.string.appearance_light),
                                icon = Icons.Outlined.LightMode,
                                selected = mode == AppearanceMode.LIGHT,
                                modifier = Modifier.weight(1f),
                                onSelect = { saveMode(AppearanceMode.LIGHT) },
                            )
                            AppearanceOptionButton(
                                option = AppearanceMode.DARK,
                                label = stringResource(R.string.appearance_dark),
                                icon = Icons.Outlined.DarkMode,
                                selected = mode == AppearanceMode.DARK,
                                modifier = Modifier.weight(1f),
                                onSelect = { saveMode(AppearanceMode.DARK) },
                            )
                        }
                    } else {
                        AppearanceOptionButton(
                            option = AppearanceMode.LIGHT,
                            label = stringResource(R.string.appearance_light),
                            icon = Icons.Outlined.LightMode,
                            selected = mode == AppearanceMode.LIGHT,
                            modifier = Modifier.fillMaxWidth(),
                            onSelect = { saveMode(AppearanceMode.LIGHT) },
                        )
                        AppearanceOptionButton(
                            option = AppearanceMode.DARK,
                            label = stringResource(R.string.appearance_dark),
                            icon = Icons.Outlined.DarkMode,
                            selected = mode == AppearanceMode.DARK,
                            modifier = Modifier.fillMaxWidth(),
                            onSelect = { saveMode(AppearanceMode.DARK) },
                        )
                    }
                    AppearanceOptionButton(
                        option = AppearanceMode.SYSTEM,
                        label = stringResource(R.string.appearance_system),
                        icon = Icons.Outlined.BrightnessAuto,
                        selected = mode == AppearanceMode.SYSTEM,
                        modifier = Modifier.fillMaxWidth(),
                        onSelect = { saveMode(AppearanceMode.SYSTEM) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppearanceOptionButton(
    option: AppearanceMode,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onSelect: () -> Unit,
) {
    val dark = LocalOliveDark.current
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) colors.primary else if (dark) colors.surfaceContainerHigh else Paper,
        label = "appearance option container",
    )
    val content by animateColorAsState(
        if (selected) colors.onPrimary else colors.onSurface,
        label = "appearance option content",
    )
    Surface(
        modifier = modifier.heightIn(min = 48.dp)
            .clip(OlivePill)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .testTag("appearance_${option.name.lowercase()}"),
        shape = OlivePill,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outline),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
            if (selected) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
