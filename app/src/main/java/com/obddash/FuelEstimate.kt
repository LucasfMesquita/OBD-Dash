package com.obddash

import com.obddash.obd.Pid
import com.obddash.trips.Trip
import java.util.Locale

/** What the engine burns: grams of air per gram of fuel, and grams per litre. */
data class FuelBlend(val afr: Double, val densityGPerL: Double) {
    /** This fuel with [share] (0–1, by volume) of [other] in it. */
    private fun mixedWith(other: FuelBlend, share: Double): FuelBlend {
        val part = share.coerceIn(0.0, 1.0)
        val grams = (1 - part) * densityGPerL
        val otherGrams = part * other.densityGPerL
        val density = grams + otherGrams
        return FuelBlend((grams * afr + otherGrams * other.afr) / density, density)
    }

    companion object {
        private const val PUMP_PETROL_ETHANOL = 30.0
        private val PURE_PETROL = FuelBlend(14.7, 745.0)
        /** Brazilian pump petrol, which contains 30% ethanol. */
        val PETROL_E30 = FuelBlend(12.9, 758.0)
        /** Hydrous ethanol: about 7% of its weight is water. */
        val ETHANOL = FuelBlend(8.4, 809.0)

        /** Pump petrol with [ethanolShare] (0–1, by volume) of pump ethanol. */
        fun flex(ethanolShare: Double): FuelBlend = PETROL_E30.mixedWith(ETHANOL, ethanolShare)

        /** From all the ethanol in the tank (0–100%), which includes what pump petrol already has. */
        fun fromEthanolContent(percent: Double): FuelBlend =
            if (percent <= PUMP_PETROL_ETHANOL) PURE_PETROL.mixedWith(PETROL_E30, percent / PUMP_PETROL_ETHANOL)
            else PETROL_E30.mixedWith(ETHANOL, (percent - PUMP_PETROL_ETHANOL) / (100 - PUMP_PETROL_ETHANOL))
    }
}

/**
 * Fuel flow, as reported by the car if it does, or worked out from the air the engine takes in.
 * A MAF sensor measures that air; without one it follows from manifold pressure, intake
 * temperature, RPM and engine size (speed-density).
 */
object FuelEstimate {
    /** PID 03, fuel system status. */
    const val STATUS_PID = 0x03

    private const val GAS_CONSTANT = 8.314462 // J/(mol·K)
    private const val AIR_G_PER_MOL = 28.97
    private const val STATUS_LOAD_OR_CUT = 0x04
    private const val CUT_MAX_KPA = 40f
    private const val CUT_MIN_RPM = 1000f
    /** Outside this, the reported mixture is a placeholder or a fuel cut, not what is burned. */
    private val LAMBDA_RANGE = 0.6f..1.5f

    /** Whether a car reporting [supported] gives enough to go on. */
    fun possible(supported: Set<Pid>, profile: Profile): Boolean =
        Pid.FUEL_RATE in supported || Pid.MAF in supported || (hasSpeedDensity(supported) && worksFromPressure(profile))

    fun hasSpeedDensity(supported: Set<Pid>): Boolean =
        Pid.MAP in supported && Pid.INTAKE_TEMP in supported && Pid.RPM in supported

    /** Diesels run with spare air, so their pressure says little about the fuel. */
    private fun worksFromPressure(profile: Profile) =
        profile.engineLitresValue != null && profile.fuel != FuelType.DIESEL

    /** Fuel flow now in L/h, or null if readings are missing. [status] is PID 03 as text ("02 00"). */
    fun litersPerHour(values: Map<Pid, Float>, status: String?, profile: Profile): Double? {
        values[Pid.FUEL_RATE]?.let { return it * profile.fuelCorrectionValue }
        val air = values[Pid.MAF]?.toDouble() ?: airFromPressure(values, status, profile) ?: return null
        val blend = blend(values, profile)
        return air * 3600 / (blend.afr * lambda(values, profile)) / blend.densityGPerL * profile.fuelCorrectionValue
    }

    /** The ethanol content a flex car reports, or null if it doesn't (or hasn't worked it out yet). */
    fun reportedEthanol(values: Map<Pid, Float>, profile: Profile): Float? =
        values[Pid.ETHANOL]?.takeIf { profile.fuel == FuelType.FLEX && it > 0f }

    private fun blend(values: Map<Pid, Float>, profile: Profile): FuelBlend =
        reportedEthanol(values, profile)?.let { FuelBlend.fromEthanolContent(it.toDouble()) } ?: profile.fuelBlend

    /** How lean the mixture is: under 1 the engine burns extra fuel, as at full throttle. */
    private fun lambda(values: Map<Pid, Float>, profile: Profile): Double =
        values[Pid.COMMANDED_LAMBDA]?.takeIf { profile.fuel != FuelType.DIESEL && it in LAMBDA_RANGE }?.toDouble() ?: 1.0

    private fun airFromPressure(values: Map<Pid, Float>, status: String?, profile: Profile): Double? {
        if (!worksFromPressure(profile)) return null
        val litres = profile.engineLitresValue ?: return null
        val rpm = values[Pid.RPM] ?: return null
        val kPa = values[Pid.MAP] ?: return null
        val intakeC = values[Pid.INTAKE_TEMP] ?: return null
        if (fuelCut(status, rpm, kPa)) return 0.0
        return airGramsPerSecond(rpm, kPa, intakeC, litres)
    }

    /** Ideal gas law; a four-stroke fills its cylinders once every two turns. */
    fun airGramsPerSecond(rpm: Float, kPa: Float, intakeC: Float, engineLitres: Double): Double {
        val gramsPerLitre = kPa * AIR_G_PER_MOL / (GAS_CONSTANT * (intakeC + 273.15))
        return rpm / 120.0 * engineLitres * filling(kPa) * gramsPerLitre
    }

    /** Share of the cylinder that really fills: a starting point the fill-up correction adjusts. */
    private fun filling(kPa: Float): Double = 0.55 + 0.30 * kPa.coerceIn(0f, 100f) / 100

    /**
     * Rolling in gear with the pedal up, the injectors close. The car reports this with the same code
     * as full load, so low manifold pressure tells the two apart.
     */
    fun fuelCut(status: String?, rpm: Float, kPa: Float): Boolean {
        val code = status?.take(2)?.toIntOrNull(16) ?: return false
        return code and STATUS_LOAD_OR_CUT != 0 && kPa < CUT_MAX_KPA && rpm > CUT_MIN_RPM
    }
}

/** A tank filled to the top. It gives the new petrol/ethanol mix and corrects the fuel estimate. */
data class FillUp(val petrolLitres: Double, val ethanolLitres: Double, val kmSinceLast: Double?) {
    val litres: Double get() = petrolLitres + ethanolLitres

    data class Result(val profile: Profile, val message: String)

    /**
     * Compares pump litres per odometer km with the app's litres per recorded km, so trips made
     * without the app don't spoil the result. [recordingId] is a trip still running, which belongs
     * to the new tank.
     */
    fun apply(profile: Profile, trips: List<Trip>, nowMs: Long, recordingId: Long?): Result {
        if (litres <= 0) return Result(profile, tr("Enter the litres you put in."))
        val filled = profile.copy(
            ethanolPercent = if (profile.fuel == FuelType.FLEX) format(newEthanolShare(profile) * 100, 0) else profile.ethanolPercent,
            lastFillMs = recordingId?.minus(1) ?: nowMs,
        )
        val saved = tr("Saved.") + if (profile.fuel == FuelType.FLEX) tr(" The tank now has %s%% ethanol.", filled.ethanolPercent) else ""
        if (profile.lastFillMs == 0L) {
            return Result(filled, saved + tr(" The next full tank will correct the estimate."))
        }

        val since = trips.filter {
            !it.demo && it.id > profile.lastFillMs && it.id != recordingId && (it.fuelLiters ?: 0.0) > 0
        }
        val appKm = since.sumOf { it.distanceKm }
        val appLitres = since.sumOf { it.fuelLiters ?: 0.0 }
        if (kmSinceLast == null || kmSinceLast <= 0) {
            return Result(filled, saved + tr(" Without the distance, the correction stays the same."))
        }
        if (appKm < MIN_APP_KM) {
            return Result(filled, saved + tr(" Too little driving was recorded to correct the estimate."))
        }
        val ratio = (litres / kmSinceLast) / (appLitres / appKm)
        if (ratio !in PLAUSIBLE) {
            return Result(filled, saved + tr(" The litres and distance don't fit the recorded trips, so the correction stays the same."))
        }
        val correction = format(profile.fuelCorrectionValue * ratio, 2)
        return Result(filled.copy(fuelCorrection = correction), saved + tr(" Correction is now %s.", correction))
    }

    private fun newEthanolShare(profile: Profile): Double {
        val left = ((profile.tankLitresValue ?: 0f) - litres).coerceAtLeast(0.0)
        return (left * profile.ethanolShare + ethanolLitres) / (left + litres)
    }

    private fun format(value: Double, decimals: Int) = "%.${decimals}f".format(Locale.US, value)

    private companion object {
        const val MIN_APP_KM = 30.0
        val PLAUSIBLE = 0.5..2.0
    }
}
