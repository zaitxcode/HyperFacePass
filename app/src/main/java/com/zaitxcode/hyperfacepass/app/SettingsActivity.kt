package com.zaitxcode.hyperfacepass.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaitxcode.hyperfacepass.substance.FluidSpan
import com.zaitxcode.hyperfacepass.substance.KeyTrial
import com.zaitxcode.hyperfacepass.substance.NotificationSetting
import com.zaitxcode.hyperfacepass.substance.Warrant
import com.zaitxcode.hyperfacepass.substance.Utils

class SettingsActivity : androidx.appcompat.app.AppCompatActivity() {

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            // Handle permission denied
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val warrantState = remember { mutableStateOf(loadWarrant()) }
        val keyTrialState = remember { mutableStateOf(loadKeyTrial()) }
        val fluidSpanState = remember { mutableStateOf(loadFluidSpan()) }
        val notificationState = remember { mutableStateOf(loadNotificationSetting()) }

        setContent {
            FacePassTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsScreen(
                        warrant = warrantState.value,
                        onWarrantChange = { warrantState.value = it; saveWarrant(it) },
                        keyTrial = keyTrialState.value,
                        onKeyTrialChange = { keyTrialState.value = it; saveKeyTrial(it) },
                        fluidSpan = fluidSpanState.value,
                        onFluidSpanChange = { fluidSpanState.value = it; saveFluidSpan(it) },
                        notification = notificationState.value,
                        onNotificationChange = { notificationState.value = it; saveNotificationSetting(it) }
                    )
                }
            }
        }
    }

    private fun loadWarrant(): Warrant {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        val value = prefs.getString("warrant", "OFF") ?: "OFF"
        return when (value) {
            "LOOSE" -> Warrant.LOOSE
            "STRICT" -> Warrant.STRICT
            else -> Warrant.OFF
        }
    }

    private fun saveWarrant(warrant: Warrant) {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        prefs.edit().putString("warrant", warrant.name).apply()
    }

    private fun loadKeyTrial(): KeyTrial {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        val value = prefs.getString("key_trial", "OFF") ?: "OFF"
        return when (value) {
            "LOOSE" -> KeyTrial.LOOSE
            "STRICT" -> KeyTrial.STRICT
            else -> KeyTrial.OFF
        }
    }

    private fun saveKeyTrial(keyTrial: KeyTrial) {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        prefs.edit().putString("key_trial", keyTrial.name).apply()
    }

    private fun loadFluidSpan(): FluidSpan {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        val value = prefs.getString("fluid_span", "LONG") ?: "LONG"
        return when (value) {
            "SHORT" -> FluidSpan.SHORT
            "MEDIUM" -> FluidSpan.MEDIUM
            else -> FluidSpan.LONG
        }
    }

    private fun saveFluidSpan(fluidSpan: FluidSpan) {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        prefs.edit().putString("fluid_span", fluidSpan.name).apply()
    }

    private fun loadNotificationSetting(): NotificationSetting {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        val value = prefs.getString("notification_setting", "default") ?: "default"
        return when (value) {
            "silent" -> NotificationSetting.SILENT
            "off" -> NotificationSetting.OFF
            else -> NotificationSetting.DEFAULT
        }
    }

    private fun saveNotificationSetting(setting: NotificationSetting) {
        val prefs = getSharedPreferences("facepass_prefs", MODE_PRIVATE)
        prefs.edit().putString("notification_setting", setting.name.lowercase()).apply()
    }
}

@Composable
fun SettingsScreen(
    warrant: Warrant,
    onWarrantChange: (Warrant) -> Unit,
    keyTrial: KeyTrial,
    onKeyTrialChange: (KeyTrial) -> Unit,
    fluidSpan: FluidSpan,
    onFluidSpanChange: (FluidSpan) -> Unit,
    notification: NotificationSetting,
    onNotificationChange: (NotificationSetting) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = context.getString(R.string.warrant_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        WarrantToggleRow(
            warrant = warrant,
            onWarrantChange = onWarrantChange
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = context.getString(R.string.fluid_span_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        FluidSpanToggleRow(
            fluidSpan = fluidSpan,
            onFluidSpanChange = onFluidSpanChange
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = context.getString(R.string.key_trial_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        KeyTrialToggleRow(
            keyTrial = keyTrial,
            onKeyTrialChange = onKeyTrialChange
        )
    }
}

@Composable
fun WarrantToggleRow(
    warrant: Warrant,
    onWarrantChange: (Warrant) -> Unit
) {
    val options = listOf(Warrant.OFF, Warrant.LOOSE, Warrant.STRICT)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        options.forEach { option ->
            TextButton(onClick = { onWarrantChange(option) }) {
                Text(
                    text = option.name,
                    colors = TextFieldColors(
                        textStyle = androidx.compose.ui.text.TextStyle()
                    )
                )
            }
        }
    }
}

@Composable
fun FluidSpanToggleRow(
    fluidSpan: FluidSpan,
    onFluidSpanChange: (FluidSpan) -> Unit
) {
    val options = listOf(FluidSpan.SHORT, FluidSpan.MEDIUM, FluidSpan.LONG)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        options.forEach { option ->
            TextButton(onClick = { onFluidSpanChange(option) }) {
                Text(
                    text = option.name,
                    colors = TextFieldColors(
                        textStyle = androidx.compose.ui.text.TextStyle()
                    )
                )
            }
        }
    }
}

@Composable
fun KeyTrialToggleRow(
    keyTrial: KeyTrial,
    onKeyTrialChange: (KeyTrial) -> Unit
) {
    val options = listOf(KeyTrial.OFF, KeyTrial.LOOSE, KeyTrial.STRICT)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        options.forEach { option ->
            TextButton(onClick = { onKeyTrialChange(option) }) {
                Text(
                    text = option.name,
                    colors = TextFieldColors(
                        textStyle = androidx.compose.ui.text.TextStyle()
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    FacePassTheme {
        SettingsScreen(
            warrant = Warrant.OFF,
            onWarrantChange = {},
            keyTrial = KeyTrial.OFF,
            onKeyTrialChange = {},
            fluidSpan = FluidSpan.LONG,
            onFluidSpanChange = {},
            notification = NotificationSetting.DEFAULT,
            onNotificationChange = {}
        )
    }
}

data class FluidPreviewState(
    val enabled: Boolean = false,
    val progress: Float = 0f
)