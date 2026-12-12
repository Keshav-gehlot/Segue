package com.segue.app.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realbuds.app.proto.AncMode
import com.realbuds.app.proto.BatteryInfo
import com.realbuds.app.proto.BudsClientHolder
import com.realbuds.app.proto.BudsState
import com.realbuds.app.proto.Cmd
import com.realbuds.app.proto.ConnState
import com.realbuds.app.proto.EqPreset
import com.realbuds.app.proto.Feature
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * Earbuds tab: control of realme Buds through their own Bluetooth protocol, using the RealBuds
 * protocol module (:buds, GPL-3.0, see buds/README.md). Segue's own handoff never depends on it;
 * it is here so a phone can check and set the earbud features that change handoff measurements.
 */

private enum class SoundQuality { STANDARD, LHDC, SPATIAL }

/** Earbud features that change what a handoff measurement sees, with the setting a test run wants. */
private val TEST_FEATURES = listOf(
    Triple(Feature.AUTO_PLAY_PAUSE, false, "Pauses playback when an earbud comes out, which looks like a failed handoff. Keep it off during test runs."),
    Triple(Feature.GAME_MODE, null, "Lowers audio latency, which shifts the measured gap. Use the same setting for every run and note it."),
    Triple(Feature.MULTI_DEVICE, true, "Segue needs the earbuds connected to two devices at once."),
)

@SuppressLint("MissingPermission")
@Composable
internal fun EarbudsTab() {
    val client = BudsClientHolder.instance
    val conn by client.state.collectAsState()
    val buds by client.buds.collectAsState()
    val name by client.deviceName.collectAsState()
    val error by client.errors.current.collectAsState()
    val scope = rememberCoroutineScope()

    error?.let { Banner(it.message, it.detail ?: "", "Dismiss") { client.errors.dismiss() } }

    if (conn != ConnState.CONNECTED) {
        ConnectCard(conn) { d -> scope.launch { client.connect(d) } }
        return
    }

    var finding by remember { mutableStateOf(false) }
    StatusCard(name ?: "Earbuds", buds) { client.disconnect(); finding = false }

    SectionTitle("Before a test run")
    TestSettings(buds) { f, on ->
        scope.launch {
            client.setFeature(f, on)
            delay(400)
            client.featureList(Feature.ids)
        }
    }

    if (Feature.HD_AUDIO.id in buds.supportedFeatures &&
        Feature.SPATIAL_AUDIO.id in buds.supportedFeatures
    ) {
        SectionTitle("Sound quality")
        val lhdcOn = buds.features[Feature.HD_AUDIO.id] == true
        val spatialOn = buds.features[Feature.SPATIAL_AUDIO.id] == true
        val selected = when {
            lhdcOn -> SoundQuality.LHDC
            spatialOn -> SoundQuality.SPATIAL
            else -> SoundQuality.STANDARD
        }
        var soundMessage by remember { mutableStateOf<String?>(null) }
        Choices(
            listOf(
                SoundQuality.STANDARD to "Standard",
                SoundQuality.LHDC to "LHDC",
                SoundQuality.SPATIAL to "Spatial audio",
            ),
            selected
        ) { mode ->
            scope.launch {
                val applied = when (mode) {
                    SoundQuality.STANDARD -> {
                        val hdOff = client.setFeature(Feature.HD_AUDIO, false)
                        val spatialOff = client.setFeature(Feature.SPATIAL_AUDIO, false)
                        hdOff && spatialOff
                    }
                    SoundQuality.LHDC -> {
                        val spatialOff = client.setFeature(Feature.SPATIAL_AUDIO, false)
                        if (spatialOff) client.setFeature(Feature.HD_AUDIO, true) else false
                    }
                    SoundQuality.SPATIAL -> {
                        val hdOff = client.setFeature(Feature.HD_AUDIO, false)
                        if (hdOff) client.setFeature(Feature.SPATIAL_AUDIO, true) else false
                    }
                }
                delay(400)
                client.featureList(Feature.ids)
                soundMessage = if (applied) {
                    "Setting sent. The selection below follows the earbuds' reported state."
                } else {
                    "The earbuds did not confirm that change. Their reported feature state is unchanged."
                }
            }
        }
        Text(
            soundMessage ?: "Choose one mode. Buds Air 8 cannot keep LHDC and Spatial audio enabled together; keep the same setting for every measurement.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    SectionTitle("Noise control")
    Choices(AncMode.entries.map { it to it.label }, buds.anc) { m -> scope.launch { client.setAnc(m) } }

    SectionTitle("Equaliser")
    val activeEq = buds.activeEqId?.let { EqPreset.byId(it) }
    Choices(EqPreset.entries.map { it to it.label }, activeEq) { p ->
        scope.launch {
            client.setEqPreset(p)
            delay(300)
            client.query(Cmd.EQ_STATUS)
        }
    }

    OutlinedButton(
        onClick = { finding = !finding; scope.launch { client.setFindMode(finding) } },
        modifier = Modifier.fillMaxWidth()
    ) { Text(if (finding) "Stop the beep" else "Find my earbuds (they beep)") }

    Text(
        "Earbud control uses RealBuds by its author (github.com/rafsanbasunia/realbuds-oss), GPL-3.0. " +
            "Not affiliated with realme.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@SuppressLint("MissingPermission")
@Composable
private fun ConnectCard(conn: ConnState, onConnect: (BluetoothDevice) -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val adapter = remember { ctx.getSystemService(BluetoothManager::class.java)?.adapter }
    val candidates = remember(conn) { adapter?.let { BudsClientHolder.instance.candidates(it) }.orEmpty() }
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Glyph(SegueIcons.Earbuds, 48.dp, cs.primaryContainer, cs.onPrimaryContainer)
                Column(Modifier.weight(1f)) {
                    Text("Earbud controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (conn == ConnState.CONNECTING) "Connecting…" else "For realme Buds Air 8. Other realme models may partly work.",
                        style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                    )
                }
            }
            if (candidates.isEmpty()) Text(
                "No paired realme earbuds found. Pair them in Bluetooth settings first.",
                style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant
            )
            for (d in candidates) Button(
                onClick = { onConnect(d) }, enabled = conn == ConnState.DISCONNECTED,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Connect to ${d.name ?: d.address}") }
            Text(
                "The earbuds accept one control connection at a time: close realme Link first, and connect " +
                    "from one of your devices only. Music and handoffs work without it.",
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatusCard(name: String, buds: BudsState, onDisconnect: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Glyph(SegueIcons.Earbuds, 48.dp, cs.primary, cs.onPrimary)
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    buds.firmware?.let {
                        Text("Firmware $it", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
                TextButton(onClick = onDisconnect) { Text("Disconnect") }
            }
            HorizontalDivider(color = cs.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for ((slot, label) in listOf(BatteryInfo.Slot.LEFT to "Left", BatteryInfo.Slot.RIGHT to "Right", BatteryInfo.Slot.CASE to "Case")) {
                    val b = buds.battery(slot)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        Text(
                            if (b == null) "–" else "${b.level}%" + if (b.charging) " ⚡" else "",
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold
                        )
                        if (slot != BatteryInfo.Slot.CASE) buds.wearOf(slot)?.let {
                            Text(it.label, style = MaterialTheme.typography.bodySmall,
                                color = if (it.inEar) cs.primary else cs.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TestSettings(buds: BudsState, onSet: (Feature, Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shown = TEST_FEATURES.filter { it.first.id in buds.supportedFeatures }
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (shown.isEmpty()) Text("Reading the earbuds' features…", style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant)
            for ((f, want, why) in shown) {
                val on = buds.features[f.id]
                val ok = want == null || on == want
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(f.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (on != null && want != null) {
                                if (ok) Pill("Ready", Color(0xFF2E9D5B).copy(alpha = 0.18f), Color(0xFF1E7A44))
                                else Pill(if (want) "Turn on" else "Turn off", cs.errorContainer, cs.onErrorContainer)
                            }
                        }
                        Text(why, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Switch(checked = on == true, enabled = on != null, onCheckedChange = { onSet(f, it) })
                }
            }
        }
    }
}

/** A wrapping row of single-choice chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(options: List<Pair<T, String>>, selected: T?, onPick: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((value, label) in options) {
            val on = value == selected
            Surface(
                onClick = { if (!on) onPick(value) },
                shape = RoundedCornerShape(50),
                color = if (on) cs.secondaryContainer else cs.surface,
                contentColor = if (on) cs.onSecondaryContainer else cs.onSurface,
                modifier = Modifier.border(if (on) 2.dp else 1.dp, if (on) cs.primary else cs.outlineVariant, RoundedCornerShape(50))
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (on) {
                        Icon(SegueIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp).padding(end = 0.dp))
                        Text(" ", style = MaterialTheme.typography.labelLarge)
                    }
                    Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
        }
    }
}
