<p align="center">
  <img src="screenshots/banner.png" alt="OBD Dash: live engine data from any ELM327 adapter, on your phone and your car's screen. Shows the Android Auto dashboard in its day theme, the phone dashboard in the dark theme, and a trip page with its route on a map in the light theme.">
</p>

# OBD Dash

**[Português](README.md)** · English

> [!NOTE]
> This is a **fork** of [OBD Dash by Bilal Hussain](https://github.com/bilalhq/OBD-Dash), who made the original app. This fork adds more ways to connect, the Adapter tab, a fuel estimate for cars without a MAF sensor, flex fuel and Brazilian Portuguese. It isn't maintained by the original author.

[![CI](https://github.com/bilalhq/OBD-Dash/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/bilalhq/OBD-Dash/actions/workflows/ci.yml?query=branch%3Amain)

An Android dashboard for Bluetooth ELM327 OBD-II adapters, built with Kotlin and Jetpack Compose.

<details>
<summary><b>Screenshots</b> (phone and Android Auto)</summary>

### Phone
<p>
  <img src="screenshots/mockups/phone_dashboard_demo.png" width="260" alt="Live dashboard with RPM and speed gauges and sensor tiles">
  <img src="screenshots/mockups/phone_home.png" width="260" alt="Start screen with connect card and paired adapters">
  <img src="screenshots/mockups/phone_profile_theme_setting.png" width="260" alt="Profile settings with units and Android Auto theme">
  <img src="screenshots/mockups/phone_profile_car_tiles.png" width="260" alt="Android Auto tiles picker with six numbered tiles, including trip fuel average">
</p>

### Trips
<p>
  <img src="screenshots/mockups/phone_trip_history.png" width="260" alt="Trips tab with monthly history: distance per day chart, totals for distance, fuel, cost, economy and average driving score">
  <img src="screenshots/mockups/phone_trip_map_score.png" width="260" alt="Trip page with the route on a dark map coloured by speed, and a driving score of 76 with hard braking and acceleration counts">
  <img src="screenshots/mockups/phone_trip_graphs.png" width="260" alt="Trip speed and RPM graphs with a marker at 10:47 and hard braking and acceleration events marked as dots">
</p>

### Light theme
Pick **Profile → App theme → Light** (or System to follow the phone).
<p>
  <img src="screenshots/mockups/phone_dashboard_demo_light.png" width="260" alt="Live dashboard in the light theme with RPM and speed gauges and sensor tiles">
  <img src="screenshots/mockups/phone_home_light.png" width="260" alt="Start screen in the light theme with connect card and paired adapters">
  <img src="screenshots/mockups/phone_profile_theme_setting_light.png" width="260" alt="Profile settings in the light theme with the App theme set to Light">
  <img src="screenshots/mockups/phone_profile_car_tiles_light.png" width="260" alt="Android Auto tiles picker in the light theme with six numbered tiles">
</p>
<p>
  <img src="screenshots/mockups/phone_trip_history_light.png" width="260" alt="Trips overview in the light theme for November 2026: distance per day chart and totals for fuel, cost, economy and average score">
  <img src="screenshots/mockups/phone_trip_map_score_light.png" width="260" alt="Trip page in the light theme with the route on a standard map coloured by speed, and a driving score of 76">
  <img src="screenshots/mockups/phone_trip_graphs_light.png" width="260" alt="Trip speed, RPM and throttle graphs in the light theme with a marker at 12:31">
</p>

### Android Auto
The tiles shown here were picked under **Profile → Android Auto tiles**, with the trip fuel average in place of intake air.

**Night**

![Android Auto dashboard, night theme](screenshots/mockups/android_auto_night.png)

**Day**

![Android Auto dashboard, day theme](screenshots/mockups/android_auto_day.png)

*Screenshots are from the emulator in Demo mode; the trip screenshots use sample trips. The Android Auto images show the dashboard drawn by the car renderer, without Android Auto's own frame and buttons.*

</details>

## Features
- Connects to **paired** Bluetooth Classic (SPP) ELM327 adapters, including cheap clones: it tries an insecure socket, a secure one and RFCOMM channel 1, and remembers which one worked
- Finds the car's protocol automatically and remembers it. If the automatic search fails, it restarts the adapter and tries each protocol in turn, including the slow K-line ones (ISO 9141-2 and KWP2000) used by many older cars
- **Adapter** tab: shows the state of the Bluetooth link, the adapter and the car, the protocol, read speed and response time, with a live terminal of the commands and replies and a protocol selector (see [If it doesn't connect](#if-it-doesnt-connect))
- Large animated arc gauges for **RPM** (red zone from 6500) and **Speed**
- Tiles for battery voltage, throttle, engine load, coolant, intake air, manifold pressure, MAF, timing advance and fuel level, each with a range bar and warning colours, plus **instant fuel economy** and a live **trip fuel average** (km/L or mpg, see [Fuel estimate](#fuel-estimate); the average appears after the first 0.5 km)
- Asks the car which PIDs it supports and hides the tiles it doesn't support
- Switches between km/h and °C or mph and °F (the choice is saved)
- Reconnects automatically to the last adapter you used
- **Trouble codes** tab: shows whether the check-engine light is on, lists stored (mode 03) and pending (mode 07) codes with descriptions, and can clear codes (mode 04) after asking you to confirm
- **Emissions readiness** on the Trouble codes tab: shows which of the car's emissions self-tests (catalyst, evap, O2 sensors, EGR and so on, or the diesel set) have finished since codes were last cleared, so you can tell whether the car is ready for an inspection. Also shown on the car screen's Codes list
- **Trips** tab: a trip is recorded automatically each time you connect, and ends when you disconnect or the car stops answering for more than 30 seconds (ignition off); if the car answers again, a new trip starts. Each has distance, duration, average and max speed, max RPM, and estimated fuel used and economy (see [Fuel estimate](#fuel-estimate)). Tap a trip for its detail page: extra stats (idle time, average RPM, max coolant, fuel level), a time-by-speed breakdown, and full-trip graphs of speed, RPM, throttle, load, fuel rate, temperatures, fuel level and battery that you can drag across to read every value at one moment. Each trip keeps a once-a-second CSV log (including GPS position) you can export through the share sheet. The current trip is saved every 30 s so a crash doesn't lose it
- **Trip map:** with location allowed, each trip's route is recorded from the phone's GPS and drawn on an OpenStreetMap map on the trip's page, coloured by speed, with the graph cursor shown on the map. Optional: without location access, trips record as before
- **Driving score:** each trip gets a 0–100 score. Hard braking and hard acceleration cost the most and are marked on the speed graph; time above 75% of the redline and idling beyond 20% of the trip cost a little. Older trips are scored from their logs
- **Trip history:** totals for this week, month, year or all time (trips, distance, driving time, fuel, cost, economy, average score, longest trip), with a distance chart, and arrows to step back through earlier weeks, months and years. Demo trips aren't counted
- **Fuel cost:** set a fuel price (per litre or gallon) and currency (Brazilian reais by default) under **Profile → Fuel price**, and each trip and the history show what the fuel cost. Each trip keeps the price set when it was recorded
- Demo mode with a simulated drive (plus sample trouble codes), so you can try it without a car
- Layouts for portrait and landscape, dark and light themes (or follow the phone's setting, under **Profile → App theme**), and the screen stays on while the app is open

## Install
Download `OBD-Dash.apk` from the [latest release](https://github.com/bilalhq/OBD-Dash/releases/latest) and install it with **[KingInstaller](https://github.com/fcaronte/KingInstaller)**. Android 8.0 or later.

> [!IMPORTANT]
> Install the APK with **KingInstaller**, not by opening it from your file manager or browser. Otherwise **Android Auto won't show OBD Dash** on the car screen. The phone app works either way.

## Build & run
1. Install **Android Studio** (any recent version).
2. Choose **File → Open** and select this folder. Let Gradle sync; it downloads Gradle 8.11.1, AGP 8.7.3 and the SDK 35 platform the first time.
3. Turn on USB debugging on your phone, plug it in and press **Run ▶**.
   Or use **Build → Build App Bundle(s)/APK(s) → Build APK(s)** to get an APK you can sideload.
   Installing from Android Studio is fine for the phone app, but for Android Auto install the built APK with **KingInstaller** (see [Install](#install)).

Minimum Android version: 8.0 (API 26).

### Tests and checks
```
./gradlew testDebugUnitTest lintRelease
```
Unit tests cover the connection and protocol search (against a simulated adapter), the OBD reply, trouble-code, readiness and VIN parsers, the driving score and trip storage. GitHub Actions runs the tests, lint and a release build on every push and pull request.

### Release build
Release builds are minified with R8, can't be debugged, and are signed with the key named in `keystore.properties` in the project root. That file and the keystore stay out of git:
```
storeFile=C:/path/to/obd-dash-release.jks
storePassword=…
keyAlias=obddash
keyPassword=…
```
Then run `./gradlew assembleRelease`; the APK is `app/build/outputs/apk/release/app-release.apk`. Without `keystore.properties` the release APK is built unsigned. Every release must be signed with the same key, or Android refuses to install it over the previous version.

## Using it
1. Plug the adapter into the car's OBD-II port and turn the ignition on.
2. Pair the adapter in Android **Settings → Bluetooth**. The PIN is usually `1234` or `0000`.
3. Open OBD Dash, allow the Nearby devices permission, and tap your adapter. Allowing location too (optional) records each trip's route for the trip map.

The first connection to a car can take a couple of minutes, because every protocol may have to be tried. Later ones start with what worked last time.

### If it doesn't connect
Open the **Adapter** tab and look at which part failed:
- **Adapter: Failed** means the phone couldn't open the Bluetooth link. Check that the adapter is plugged in and paired, and that no other OBD app is connected to it; most adapters accept one connection at a time.
- **Car (ECU): No answer** means the adapter works but the car didn't reply. Turn the ignition on, or start the engine, and connect again.

If you know your car's protocol, pick it under **Protocol to use**. Only that one is then tried, on the next connection; **Automatic** goes back to trying them all.

To report a problem, tap **Copy** in the terminal, or copy `Android/data/com.obddash/files/connection-log.txt` from the phone over USB. The file stays on the phone and has the date, phone model, Bluetooth errors and adapter replies of each connection attempt. It doesn't include the VIN or live sensor data.

## Android Auto
The car screen shows the RPM and speed gauges plus six sensor tiles with running graphs. Its buttons are Codes (read-only), Connect, Demo, units and theme.

**Tiles:** under **Profile → Android Auto tiles** on the phone, choose up to six tiles (battery voltage, coolant, throttle, load, intake air, manifold pressure, MAF, timing advance, fuel level, instant fuel economy, trip fuel average) and their order. Tiles the car doesn't report are skipped. With fewer tiles, each one gets bigger, and with none the gauges fill the screen. **Reset** goes back to the default six.

**Day/night theme:** in **Auto** (the default), the car screen switches between light and dark colours when your headlights come on, following the car's own day/night signal. You can also force **Day** or **Night**, either with the theme button on the car screen or under **Profile → Android Auto theme** on the phone.

It's registered as a *navigation* app because that's the only kind of Android Auto app allowed to draw its own screen. Two consequences:
- Opening it on the car screen replaces Google Maps, since only one navigation app can be active at a time.
- It can't be published on the Play Store; it's for sideloading only.

To enable it:
1. Make sure OBD Dash was installed with **KingInstaller** (see [Install](#install)). If it wasn't, uninstall it and install the APK again with KingInstaller.
2. On the phone, open **Android Auto settings**, scroll down and tap **Version** 10 times to unlock developer settings.
3. Open the **⋮ menu → Developer settings** and turn on **Unknown sources**.
4. Connect to the car. OBD Dash appears in the app launcher.

Before the first drive, open the phone app once and connect to your adapter. After that, the car screen connects to it automatically.

The phone app and the car share a single connection (`ObdController`, owned by `ObdApp`).

## Fuel estimate
If the car reports its fuel rate (PID 5E), the app uses it. Most cars don't, so the app works it out from the air the engine takes in:
- **With a MAF sensor**, the air flow is measured.
- **Without one**, it's calculated from manifold pressure, intake air temperature, RPM and the engine size, which you need to enter under **Profile → Engine & tank**. If the car reports that it cut the fuel while slowing down in gear, that counts as zero.

The fuel then follows from the fuel type. **Flex** is for Brazilian petrol (30% ethanol), ethanol or a mix; the share of ethanol in the tank comes from the car (PID 52) or, if it isn't reported, from **Profile → Fuel**. If the car reports the mixture it aims for (PID 44), that is taken into account too.

To correct the estimate, fill the tank to the top and enter the litres under **Profile → Full tank**. From the second full tank on, with the distance since the last one, the app compares the pump with its own figures and adjusts the correction. For flex cars it also works out the new mix (enter the tank size).

## Project layout
```
app/src/main/java/com/obddash/
  MainActivity.kt        entry point (keeps the screen on)
  ObdApp.kt              Application; owns the shared ObdController
  Tr.kt, Portuguese.kt   app texts in the phone's language
  FuelEstimate.kt        fuel flow from the engine's air, and correction from full tanks
  ObdController.kt       connection lifecycle, polling loop, demo simulator, codes, trips
  car/                   Android Auto: service, gauge screen (Canvas renderer), codes list
  obd/Elm327.kt          ELM327 command I/O, init sequence and protocol search
  obd/BtSockets.kt       ways to open the Bluetooth socket, with a timeout
  obd/ObdProtocol.kt     protocols that can be chosen on the Adapter tab
  obd/LinkMonitor.kt     link state and terminal lines for the Adapter tab
  obd/ConnectionTrace.kt text of a connection attempt for connection-log.txt
  obd/ObdParser.kt       response parsing (PIDs, supported-PID bitmasks, ATRV)
  obd/PollPlan.kt        which sensor to read next
  obd/CarSilence.kt      notices when the car stops answering, to end the trip
  obd/Pid.kt             PID definitions and decoders (add new PIDs here)
  obd/Dtc.kt             trouble-code parsing (CAN and non-CAN) and descriptions
  trips/Trips.kt         Trip model, JSON store, recorder, CSV logger and log reader
  trips/DrivingScore.kt  driving score and hard braking / acceleration detection
  trips/LocationTracker.kt  GPS for trip routes
  ui/App.kt              permissions, navigation, top bar, connect screen
  ui/AdapterScreen.kt    adapter tab: link status, protocol selector and terminal
  ui/CodesScreen.kt      trouble codes tab
  ui/TripsScreen.kt      trip history tab
  ui/TripDetail.kt       trip detail page with stats, score and graphs
  ui/TripMap.kt          trip route on an OpenStreetMap map (osmdroid)
  ui/TripHistory.kt      weekly / monthly / yearly trip totals
  ui/Common.kt           shared cards and unit formatting
  ui/Dashboard.kt        dashboard layout and stat tiles
  ui/Gauge.kt            arc gauge drawn on a Canvas

app/src/test/java/com/obddash/
  ProfileTest.kt         car profile (redline, fuel price, saving) and VIN decoding
  TrTest.kt              every text has a translation
  FuelEstimateTest.kt    fuel flow, fuel mixes and full-tank correction
  obd/                   connection and protocol search, link monitor, OBD reply, trouble-code and readiness parsers
  trips/                 driving score and trip storage

.github/workflows/ci.yml   tests, lint and release build on GitHub Actions
```

To add a new reading, add an entry to `Pid` with its mode-01 code, range and decode formula. It appears as a tile automatically.

### Languages
The app follows the phone's language: Portuguese if the phone is set to Portuguese, English otherwise. To fix one of them, use **Profile → Language**. The English text stays in the code inside `tr("…")`, and `Portuguese.kt` holds the translations. A unit test fails if a text has no translation.

## Limitations
- Fuel figures are estimates (see [Fuel estimate](#fuel-estimate)). Diesel figures will be wrong unless the car reports its fuel rate, and stay blank without that or a MAF sensor. At full throttle the estimate runs low on cars that don't report their mixture, because the engine burns extra fuel.
- If the Bluetooth connection drops in the middle of a drive, the trip is split into two.
- Code descriptions cover common generic codes. Manufacturer-specific codes only show their category.
- Adapters that only support BLE (some Vgate iCar Pro BLE or OBDLink CX models) need a separate BLE transport. Classic and "dual mode" adapters work.
- Polling speed depends on the adapter. Cheap clones manage about 5–10 readings per second, and cars that use the older K-line protocols (ISO 9141-2, KWP) answer more slowly still, about 4 per second. RPM and speed therefore take two of every three requests, and the other readings take turns.
