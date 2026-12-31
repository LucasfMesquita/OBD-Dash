package com.obddash.ui

import com.obddash.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.obddash.ConnState
import com.obddash.UiState
import com.obddash.obd.LineKind
import com.obddash.obd.LinkInfo
import com.obddash.obd.LinkMonitor
import com.obddash.obd.LinkStep
import com.obddash.obd.ObdProtocol
import com.obddash.obd.TerminalLine
import kotlinx.coroutines.delay

/** State of the link to the adapter and the car, above a live view of the commands and replies. */
@Composable
fun AdapterScreen(
    s: UiState,
    monitor: LinkMonitor,
    onConnect: (String) -> Unit,
    onProtocol: (ObdProtocol) -> Unit,
) {
    var info by remember { mutableStateOf(monitor.snapshot()) }
    var paused by remember { mutableStateOf(false) }
    val isPaused by rememberUpdatedState(paused)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(monitor, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                if (monitor.revision != info.revision) {
                    val fresh = monitor.snapshot()
                    info = if (isPaused) fresh.copy(lines = info.lines, revision = info.revision) else fresh
                }
                delay(250)
            }
        }
    }

    // The adapter used last, or the only paired one that looks like an adapter.
    val target = s.lastAddress ?: s.pairedDevices.filter { it.likelyObd }.singleOrNull()?.address
    val connect: (() -> Unit)? =
        if (s.bluetoothOn && target != null && (s.conn == ConnState.Idle || s.conn == ConnState.Error)) {
            { paused = false; onConnect(target) }
        } else null

    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (maxWidth > maxHeight) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProtocolPicker(s, onProtocol)
                    Status(s, info)
                }
                Terminal(info, paused, { paused = !paused }, connect, Modifier.weight(1.2f).fillMaxHeight())
            }
        } else {
            val statusMax = maxHeight * 0.55f
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.heightIn(max = statusMax).verticalScroll(rememberScrollState())) { Status(s, info) }
                ProtocolPicker(s, onProtocol)
                Terminal(info, paused, { paused = !paused }, connect, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

/** Which protocol to use on the next connection. */
@Composable
private fun ProtocolPicker(s: UiState, onProtocol: (ObdProtocol) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val inUse = !s.demo && (s.conn == ConnState.Connected || s.conn == ConnState.Connecting)
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(14.dp))
                .clickable { open = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr("Protocol to use"), color = DashColors.Text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (inUse) Text(tr("A change applies the next time you connect"), color = DashColors.Muted, fontSize = 11.sp)
            }
            Text(tr(s.protocolChoice.label), color = DashColors.Accent, style = MaterialTheme.typography.labelLarge)
            Icon(Icons.Default.ArrowDropDown, contentDescription = tr("Choose protocol"), tint = DashColors.Accent)
        }
        DropdownMenu(open, onDismissRequest = { open = false }, containerColor = DashColors.SurfaceHigh) {
            ObdProtocol.entries.forEach { p ->
                DropdownMenuItem(
                    text = {
                        Text(
                            if (p == ObdProtocol.AUTO) tr(p.label) else "${p.number} · ${tr(p.label)}",
                            color = if (p == s.protocolChoice) DashColors.Accent else DashColors.Text,
                        )
                    },
                    onClick = {
                        open = false
                        onProtocol(p)
                    },
                )
            }
        }
    }
}

private data class StatusItem(val label: String, val value: String, val color: Color)

@Composable
private fun Status(s: UiState, info: LinkInfo) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        statusItems(s, info).chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { StatusTile(it, Modifier.weight(1f)) }
            }
        }
    }
}

private fun statusItems(s: UiState, info: LinkInfo): List<StatusItem> {
    val plain = DashColors.Muted
    fun color(step: LinkStep) = when (step) {
        LinkStep.IDLE -> plain
        LinkStep.BUSY -> DashColors.Amber
        LinkStep.OK -> DashColors.Green
        LinkStep.FAILED -> DashColors.Red
    }
    if (s.demo) {
        return listOf(
            StatusItem(tr("Adapter"), tr("Demo mode"), plain),
            StatusItem(tr("Car (ECU)"), tr("Simulated"), plain),
        )
    }
    val mode = info.socketMode?.let { tr(it.label).lowercase() }
    val adapter = when (info.adapter) {
        LinkStep.IDLE -> tr("Not connected")
        LinkStep.BUSY -> tr("Connecting…")
        LinkStep.OK -> if (info.closed) tr("Reached, now closed") else tr("Connected") + (mode?.let { " ($it)" } ?: "")
        LinkStep.FAILED -> tr("Failed")
    }
    val ecu = when (info.ecu) {
        LinkStep.IDLE -> tr("Not connected")
        LinkStep.BUSY -> tr("Searching…")
        LinkStep.OK -> tr("Answering")
        LinkStep.FAILED -> tr("No answer")
    }
    val live = info.maxRate > 0f
    val faults = info.errors + info.silent
    return listOf(
        StatusItem("Bluetooth", if (s.bluetoothOn) tr("On") else tr("Off"), if (s.bluetoothOn) DashColors.Green else DashColors.Red),
        StatusItem(tr("Adapter"), adapter, color(info.adapter)),
        StatusItem(tr("Car (ECU)"), ecu, color(info.ecu)),
        StatusItem(tr("OBD protocol"), info.protocol ?: "--", color(info.ecu)),
        StatusItem(
            tr("Read speed"),
            if (live) tr("%.1f/s · avg %.1f · max %.1f", info.rate, info.averageRate, info.maxRate) else "--",
            if (live && info.rate > 0f) DashColors.Green else plain,
        ),
        StatusItem(tr("Response time"), info.responseMs?.let { "$it ms" } ?: "--", plain),
        StatusItem(tr("Adapter version"), info.version ?: "--", plain),
        StatusItem(tr("Battery voltage"), (s.voltage ?: info.voltage)?.let { "%.1f V".format(it) } ?: "--", plain),
        StatusItem(tr("Commands sent"), "${info.commands}", plain),
        StatusItem(
            tr("Faults"), tr("%d errors · %d silent", info.errors, info.silent),
            when {
                info.commands == 0 -> plain
                faults == 0 -> DashColors.Green
                else -> DashColors.Amber
            },
        ),
    )
}

@Composable
private fun StatusTile(item: StatusItem, modifier: Modifier) {
    Column(modifier.glass(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(7.dp).background(item.color, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(item.label, color = DashColors.Muted, fontSize = 11.sp, maxLines = 1)
        }
        Text(
            item.value,
            color = DashColors.Text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Terminal(
    info: LinkInfo,
    paused: Boolean,
    onPause: () -> Unit,
    onConnect: (() -> Unit)?,
    modifier: Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val list = rememberLazyListState()
    val last = info.lines.lastOrNull()?.id
    LaunchedEffect(last) {
        if (!paused && info.lines.isNotEmpty()) list.scrollToItem(info.lines.lastIndex)
    }
    Column(modifier.glass(RoundedCornerShape(18.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "TERMINAL",
                color = DashColors.Muted,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.weight(1f),
            )
            if (onConnect != null) Action(tr("Connect"), onConnect)
            if (info.lines.isNotEmpty()) {
                Action(if (paused) tr("Resume") else tr("Pause"), onPause)
                Action(tr("Copy")) { clipboard.setText(AnnotatedString(info.lines.joinToString("\n", transform = ::plainText))) }
            }
        }
        if (info.lines.isEmpty()) {
            Text(
                tr("Commands and replies appear here once you connect to an adapter."),
                color = DashColors.Muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(top = 6.dp), state = list) {
                items(info.lines, key = { it.id }) { TerminalRow(it) }
            }
        }
    }
}

@Composable
private fun Action(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = DashColors.Accent,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@Composable
private fun TerminalRow(line: TerminalLine) {
    val color = when (line.kind) {
        LineKind.NORMAL -> DashColors.Text
        LineKind.NOTE -> DashColors.Accent2
        LineKind.PROBLEM -> DashColors.Red
    }
    val muted = DashColors.Muted
    val accent = DashColors.Accent
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = muted)) { append("%6.1f ".format(line.seconds)) }
            line.command?.let { withStyle(SpanStyle(color = accent)) { append("$it ") } }
            withStyle(SpanStyle(color = color)) { append(line.text) }
        },
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}

private fun plainText(line: TerminalLine): String =
    "%7.2f  ".format(line.seconds) + (line.command?.let { "$it -> " } ?: "") + line.text
