package com.sequelglass.app.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sequelglass.app.core.designsystem.GlassPillButton
import com.sequelglass.app.core.designsystem.GlassSegmentedControl
import com.sequelglass.app.core.designsystem.SequelTheme
import com.sequelglass.app.core.designsystem.ThemeMode
import com.sequelglass.app.notifications.ReleaseCheckWorker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = SequelTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReleaseCheckWorker.enqueueImmediateTest(context)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Appearance & Alerts",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textSecondary
                )
                val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
                GlassSegmentedControl(
                    options = listOf("System", "Light", "Dark"),
                    selectedIndex = modes.indexOf(themeMode),
                    onSelect = { onThemeModeChange(modes[it]) }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Release Day Notifications",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textSecondary
                )
                Text(
                    text = "WorkManager checks saved movies, seasons, games, and books once daily and alerts you on release day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textTertiary
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    GlassPillButton(
                        text = "Test Release Alert",
                        leadingIcon = Icons.Rounded.NotificationsActive,
                        selected = true,
                        selectedColor = colors.accent,
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ReleaseCheckWorker.enqueueImmediateTest(context)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
