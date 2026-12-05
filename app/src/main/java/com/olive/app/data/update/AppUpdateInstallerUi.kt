// Compose UI screen for the in-app APK update installer activity.
package com.olive.app.data.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.olive.app.R

/**
 * Displays the update installer's current stage and corresponding actions.
 *
 * @param version Version supplied to [AppUpdateInstallerContent].
 * @param stage Stage supplied to [AppUpdateInstallerContent].
 * @param onPermission Callback invoked when permission changes or occurs.
 * @param onRetry Callback invoked when retry changes or occurs.
 * @param onCancel Callback invoked when cancel changes or occurs.
 */
@Composable
internal fun AppUpdateInstallerContent(
    version: String,
    stage: AppUpdateStage,
    onPermission: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.app_update_version, version), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(
                    when (stage) {
                        AppUpdateStage.Preparing -> R.string.app_update_preparing
                        AppUpdateStage.Permission -> R.string.app_update_permission
                        AppUpdateStage.Installing -> R.string.app_update_installing
                        AppUpdateStage.Failed -> R.string.app_update_failed
                    },
                ),
            )
            when (stage) {
                AppUpdateStage.Preparing -> LinearProgressIndicator(Modifier.fillMaxWidth())
                AppUpdateStage.Permission -> Button(onClick = onPermission) {
                    Text(stringResource(R.string.app_permissions_install))
                }
                AppUpdateStage.Failed -> Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                AppUpdateStage.Installing -> Unit
            }
            TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
        }
    }
}
