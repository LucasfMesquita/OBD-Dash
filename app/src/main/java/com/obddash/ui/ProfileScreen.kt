package com.obddash.ui

import com.obddash.tr
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obddash.CAR_TILE_KEYS
import com.obddash.AppLanguage
import com.obddash.AppTheme
import com.obddash.CarTheme
import com.obddash.ConnState
import com.obddash.DEFAULT_CAR_TILES
import com.obddash.FUEL_AVG_KEY
import com.obddash.FUEL_INSTANT_KEY
import com.obddash.FUEL_TILE_KEYS
import com.obddash.FillUp
import com.obddash.FuelEstimate
import com.obddash.FuelType
import com.obddash.LITERS_PER_GALLON
import com.obddash.MAX_CAR_TILES
import com.obddash.Profile
import com.obddash.UiState
import com.obddash.VOLTAGE_KEY
import com.obddash.Vin
import com.obddash.obd.Pid

@Composable
fun ProfileScreen(
    s: UiState,
    onChange: (Profile) -> Unit,
    onImperial: (Boolean) -> Unit,
    onCarTheme: (CarTheme) -> Unit,
    onAppTheme: (AppTheme) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onCarTiles: (List<String>) -> Unit,
    onReadVin: () -> Unit,
    onFillUp: (FillUp) -> String,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val p = s.profile

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DashColors.Surface)
                        .border(1.dp, DashColors.Border, CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back"), tint = DashColors.Text, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(14.dp))
                Text(tr("Profile"), style = MaterialTheme.typography.titleLarge)
            }

            ProfileHeader(p)

            SectionLabel(tr("Driver"))
            Field(tr("Your name"), p.driverName, { onChange(p.copy(driverName = it)) }, capitalization = KeyboardCapitalization.Words)

            SectionLabel(tr("Car"))
            Field(
                tr("Nickname"), p.nickname, { onChange(p.copy(nickname = it)) },
                placeholder = tr("e.g. Daily, The Beast"), capitalization = KeyboardCapitalization.Words,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(tr("Make"), p.make, { onChange(p.copy(make = it)) }, Modifier.weight(1f), capitalization = KeyboardCapitalization.Words)
                Field(tr("Model"), p.model, { onChange(p.copy(model = it)) }, Modifier.weight(1f), capitalization = KeyboardCapitalization.Words)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(
                    tr("Year"), p.year, { v -> onChange(p.copy(year = v.filter { it.isDigit() }.take(4))) }, Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                )
                Field(
                    tr("Plate"), p.plate, { onChange(p.copy(plate = it.uppercase().take(12))) }, Modifier.weight(1f),
                    capitalization = KeyboardCapitalization.Characters,
                )
            }

            VinCard(s, onChange, onReadVin)

            SectionLabel(tr("Fuel"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FuelType.entries.forEach { f ->
                    Segment(tr(f.label), selected = p.fuel == f, modifier = Modifier.weight(1f)) { onChange(p.copy(fuel = f)) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (p.fuel == FuelType.FLEX) {
                    Field(
                        tr("Ethanol in tank (%)"), p.ethanolPercent,
                        { v -> onChange(p.copy(ethanolPercent = v.filter { it.isDigit() }.take(3))) }, Modifier.weight(1f),
                        keyboardType = KeyboardType.Number, placeholder = "0",
                    )
                }
                Field(
                    tr("Correction"), p.fuelCorrection, { onChange(p.copy(fuelCorrection = decimal(it))) }, Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal, placeholder = "1.00",
                )
            }
            Text(
                tr("Used for fuel-used and economy estimates on trips. Cars without an air flow sensor also need the " +
                    "engine size below.") +
                    if (p.fuel == FuelType.FLEX) tr(" Flex assumes Brazilian fuels: 0% is pump petrol, 100% is pump ethanol.") else "",
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )
            FuelEstimate.reportedEthanol(s.values, p)?.let {
                Text(
                    tr("Your car reports %.0f%% ethanol in total, so that is used instead.", it),
                    color = DashColors.Accent, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
                )
            }

            FillUpCard(s, onFillUp)

            SectionLabel(tr("Fuel price"))
            // A price keeps the unit it was typed in; a blank one follows the current units.
            val priceUnit = if (p.fuelPrice.isBlank()) (if (s.imperial) "gal" else "L") else p.fuelPriceUnit
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(
                    if (priceUnit == "gal") tr("Price per gallon (%s)", p.currencySymbol) else tr("Price per litre (%s)", p.currencySymbol),
                    p.fuelPrice,
                    { onChange(p.copy(fuelPrice = decimal(it, 9), fuelPriceUnit = priceUnit)) },
                    Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    placeholder = "0.00",
                )
                Field(
                    tr("Currency"), p.currency, { onChange(p.copy(currency = it.trim().take(4))) }, Modifier.width(120.dp),
                    placeholder = p.copy(currency = "").currencySymbol, capitalization = KeyboardCapitalization.Characters,
                )
            }
            Text(
                tr("Used to work out what each trip cost. Each trip keeps the price set when it was recorded; " +
                    "trips from before a price was set use the current one."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            SectionLabel(tr("Engine & tank"))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(
                    tr("Engine (L)"), p.engineLitres, { onChange(p.copy(engineLitres = decimal(it))) }, Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal, placeholder = "1.8",
                )
                Field(
                    tr("Tank (L)"), p.tankLitres, { onChange(p.copy(tankLitres = decimal(it))) }, Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal, placeholder = "50",
                )
            }
            Field(
                tr("Redline (rpm)"), p.redline, { v -> onChange(p.copy(redline = v.filter { it.isDigit() }.take(5))) },
                keyboardType = KeyboardType.Number, placeholder = tr("%.0f (default)", p.copy(redline = "").redlineRpm),
            )
            Text(
                tr("Engine size is used to estimate fuel on cars without an air flow sensor. Tank size adds litres " +
                    "remaining to the fuel tile and works out the mix after a fill-up. Redline sets where the " +
                    "tachometer's red zone starts."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            SectionLabel(tr("Language"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { l ->
                    // "System" is translated; the languages keep their own names.
                    Segment(tr(l.label), selected = s.language == l, modifier = Modifier.weight(1f)) { onLanguage(l) }
                }
            }
            Text(
                tr("System follows your phone's language."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            SectionLabel(tr("Units"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Segment(tr("Metric · km/h °C"), selected = !s.imperial, modifier = Modifier.weight(1f)) { onImperial(false) }
                Segment(tr("Imperial · mph °F"), selected = s.imperial, modifier = Modifier.weight(1f)) { onImperial(true) }
            }

            SectionLabel(tr("App theme"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTheme.entries.forEach { t ->
                    Segment(tr(t.label), selected = s.appTheme == t, modifier = Modifier.weight(1f)) { onAppTheme(t) }
                }
            }
            Text(
                tr("Colours for the phone app. System follows your phone's dark mode setting. " +
                    "The car screen has its own theme below."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            SectionLabel(tr("Android Auto theme"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CarTheme.entries.forEach { t ->
                    Segment(tr(t.label), selected = s.carTheme == t, modifier = Modifier.weight(1f)) { onCarTheme(t) }
                }
            }
            Text(
                tr("Auto switches the car dashboard to day or night colours when your headlights come on, " +
                    "following the car's own day/night setting. You can also change it from the car screen."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            SectionLabel(tr("Android Auto tiles")) {
                if (s.carTiles != DEFAULT_CAR_TILES) {
                    Text(
                        tr("Reset"),
                        color = DashColors.Accent,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onCarTiles(DEFAULT_CAR_TILES) }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            CarTilesPicker(s, onCarTiles)
            Text(
                tr(
                    "Pick up to %d tiles for the car screen, shown beside the RPM and speed gauges in this order. " +
                        "Tap a tile to add or remove it; use the arrow to move it up. Smaller car screens show only the first few. " +
                        "With no tiles, the gauges fill the screen.",
                    MAX_CAR_TILES,
                ),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp),
            )

            Spacer(Modifier.height(4.dp))
            GradientButton(tr("Done"), onClose, Modifier.fillMaxWidth())
            Text(
                tr("Changes are saved automatically."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

/** Chosen tiles first (numbered, in car order), then the rest. */
@Composable
private fun CarTilesPicker(s: UiState, onCarTiles: (List<String>) -> Unit) {
    val chosen = s.carTiles
    val p = s.profile
    val full = chosen.size >= MAX_CAR_TILES
    val rows = chosen + CAR_TILE_KEYS.filter { it !in chosen }
    Column(Modifier.fillMaxWidth().glass().padding(vertical = 4.dp)) {
        rows.forEachIndexed { i, key ->
            val position = chosen.indexOf(key)
            val selected = position >= 0
            val enabled = selected || !full
            val pid = Pid.entries.firstOrNull { it.name == key }
            val available = if (key in FUEL_TILE_KEYS) FuelEstimate.possible(s.supported, p) else pid == null || pid in s.supported
            val unsupported = s.conn == ConnState.Connected && !available
            if (i > 0) Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(1.dp).background(DashColors.Border))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled) {
                        onCarTiles(if (selected) chosen - key else chosen + key)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Position badge, or an empty ring when not chosen.
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .then(
                            if (selected) Modifier.background(DashBrushes.Accent)
                            else Modifier.border(1.5.dp, DashColors.Border, CircleShape)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Text(
                            "${position + 1}",
                            color = DashColors.Bg, fontFamily = DashFonts.Display, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        carTileLabel(key),
                        color = if (enabled) DashColors.Text else DashColors.Muted,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (unsupported) {
                        Text(
                            when {
                                key !in FUEL_TILE_KEYS -> tr("Not reported by this car")
                                FuelEstimate.hasSpeedDensity(s.supported) && p.engineLitresValue == null -> tr("Enter the engine size above to estimate this")
                                else -> tr("This car doesn't report enough to estimate this")
                            },
                            color = DashColors.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (selected && position > 0) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable {
                                val reordered = chosen.toMutableList()
                                reordered.add(position - 1, reordered.removeAt(position))
                                onCarTiles(reordered)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = tr("Move up"), tint = DashColors.Muted)
                    }
                }
            }
        }
    }
}

/** Pump litres after filling to the top, to update the mix and correct the fuel estimate. */
@Composable
private fun FillUpCard(s: UiState, onFillUp: (FillUp) -> String) {
    var petrol by rememberSaveable { mutableStateOf("") }
    var ethanol by rememberSaveable { mutableStateOf("") }
    var distance by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val flex = s.profile.fuel == FuelType.FLEX
    val volume = if (s.imperial) "gal" else "L"
    val litresPerUnit = if (s.imperial) LITERS_PER_GALLON else 1.0
    val kmPerUnit = if (s.imperial) KM_PER_MILE else 1.0

    Column(Modifier.fillMaxWidth().glass().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(tr("Full tank"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("Fill to the top each time. The app compares the pump with its own estimate and corrects it."),
            color = DashColors.Muted, style = MaterialTheme.typography.bodySmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Field(
                if (flex) tr("Petrol (%s)", volume) else tr("Fuel (%s)", volume), petrol, { petrol = decimal(it) }, Modifier.weight(1f),
                keyboardType = KeyboardType.Decimal,
            )
            if (flex) {
                Field(
                    tr("Ethanol (%s)", volume), ethanol, { ethanol = decimal(it) }, Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                )
            }
        }
        Field(
            if (s.imperial) tr("Miles since the last full tank") else tr("Km since the last full tank"),
            distance, { distance = decimal(it) }, keyboardType = KeyboardType.Decimal,
        )
        GhostButton(tr("Save full tank"), {
            val fillUp = FillUp(
                petrolLitres = (petrol.toDoubleOrNull() ?: 0.0) * litresPerUnit,
                ethanolLitres = if (flex) (ethanol.toDoubleOrNull() ?: 0.0) * litresPerUnit else 0.0,
                kmSinceLast = distance.toDoubleOrNull()?.times(kmPerUnit),
            )
            message = onFillUp(fillUp)
            if (fillUp.litres > 0) {
                petrol = ""
                ethanol = ""
                distance = ""
            }
        }, Modifier.fillMaxWidth())
        message?.let { Text(it, color = DashColors.Accent, style = MaterialTheme.typography.bodySmall) }
    }
}

private const val KM_PER_MILE = 1.609344

private fun carTileLabel(key: String): String = when (key) {
    VOLTAGE_KEY -> tr("Battery voltage")
    FUEL_AVG_KEY -> tr("Trip fuel average")
    FUEL_INSTANT_KEY -> tr("Instant fuel economy")
    else -> Pid.entries.firstOrNull { it.name == key }?.let { tr(it.label) } ?: key
}

@Composable
private fun ProfileHeader(p: Profile) {
    Row(Modifier.fillMaxWidth().glass().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(p, 64)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                p.driverName.ifBlank { tr("Driver") },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                p.carTitle.ifBlank { tr("Add your car below") },
                color = if (p.carTitle.isBlank()) DashColors.Muted else DashColors.Accent,
                fontWeight = FontWeight.SemiBold,
            )
            if (p.carTitle.isNotBlank()) {
                Text(p.carSubtitle, color = DashColors.Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun VinCard(s: UiState, onChange: (Profile) -> Unit, onReadVin: () -> Unit) {
    val p = s.profile
    val connected = s.conn == ConnState.Connected
    Column(Modifier.fillMaxWidth().glass().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("VIN"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            when {
                s.vinReading -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = DashColors.Accent)
                connected -> Text(
                    tr("Read from car"),
                    color = DashColors.Accent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onReadVin).padding(6.dp),
                )
            }
        }
        Field(
            tr("Vehicle identification number"), p.vin,
            { v -> onChange(p.copy(vin = v.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(17))) },
            capitalization = KeyboardCapitalization.Characters, monospace = true,
        )

        // What the car itself reported, if it differs from what's saved.
        val carVin = s.carVin
        if (carVin != null && carVin != p.vin) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Car reports"), color = DashColors.Muted, style = MaterialTheme.typography.labelSmall)
                    Text(carVin, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                }
                Text(
                    tr("Use"),
                    color = DashColors.Accent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onChange(p.copy(vin = carVin)) }.padding(8.dp),
                )
            }
        }

        val info = Vin.decode(p.vin)
        when {
            p.vin.isEmpty() -> Text(
                if (connected) tr("Tap “Read from car” or type it in.") else tr("Connect to the car to read it automatically, or type it in."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall,
            )
            info == null -> Text(
                if (p.vin.length < 17) tr("%d more characters", 17 - p.vin.length) else tr("That doesn't look like a valid VIN."),
                color = DashColors.Muted, style = MaterialTheme.typography.bodySmall,
            )
            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    info.manufacturer?.let { Pill(it, DashColors.Accent) }
                    info.modelYear?.let { Pill("$it", DashColors.Accent2) }
                    info.country?.let { Pill(tr(it), DashColors.Muted) }
                }
                val fill = p.copy(
                    make = p.make.ifBlank { info.manufacturer.orEmpty() },
                    year = p.year.ifBlank { info.modelYear?.toString().orEmpty() },
                )
                if (fill != p) {
                    Text(
                        tr("Fill make & year from VIN"),
                        color = DashColors.Accent,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onChange(fill) }.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun Avatar(p: Profile, sizeDp: Int) {
    Box(
        Modifier.size(sizeDp.dp).clip(CircleShape).background(DashBrushes.Accent),
        contentAlignment = Alignment.Center,
    ) {
        val initials = p.initials
        if (initials.isEmpty()) {
            Icon(Icons.Default.Person, contentDescription = null, tint = DashColors.Bg, modifier = Modifier.size((sizeDp * 0.55f).dp))
        } else {
            Text(
                initials,
                color = DashColors.Bg,
                fontFamily = DashFonts.Display,
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp * 0.38f).sp,
            )
        }
    }
}

@Composable
private fun Segment(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val bg by animateColorAsState(if (selected) DashColors.Accent.copy(alpha = 0.14f) else DashColors.Surface, label = "segBg")
    val border by animateColorAsState(if (selected) DashColors.Accent.copy(alpha = 0.5f) else DashColors.Border, label = "segBorder")
    Box(
        modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (selected) DashColors.Accent else DashColors.Text.copy(alpha = 0.8f),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    monospace: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = DashColors.Muted.copy(alpha = 0.6f)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, capitalization = capitalization),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = if (monospace) FontFamily.Monospace else DashFonts.Inter,
            color = DashColors.Text,
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = DashColors.Border,
            focusedBorderColor = DashColors.Accent,
            unfocusedContainerColor = DashColors.Surface,
            focusedContainerColor = DashColors.Surface,
            unfocusedLabelColor = DashColors.Muted,
            focusedLabelColor = DashColors.Accent,
            cursorColor = DashColors.Accent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Keeps digits and a single decimal point. */
private fun decimal(input: String, maxLength: Int = 6): String {
    val cleaned = input.replace(',', '.').filter { it.isDigit() || it == '.' }
    val dot = cleaned.indexOf('.')
    return (if (dot < 0) cleaned else cleaned.substring(0, dot + 1) + cleaned.substring(dot + 1).replace(".", "")).take(maxLength)
}
