package com.example.data.local

import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory

internal object Hd785DrivetrainCodes {
    val list = listOf(
        TroubleshootingCodeEntity(
            code = "DW45KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Transmission Output Speed Sensor Disconnection",
            titleId = "Kabel Sensor Kecepatan Output Transmisi Putus",
            description = "Transmission controller detected an open circuit on the transmission output shaft speed sensor. Automatic shifting and speedometer are degraded.",
            symptoms = "• Speedometer reads 0 km/h while truck is moving\n• Harsh or fixed-gear shifting (limp mode)\n• Automatic retarder (ARSC) disabled",
            probableCauses = "• Broken wire at rear transmission output housing (rock/mud damage)\n• Unplugged or corroded 2-pin sensor connector\n• Failed magnetic pickup speed sensor",
            troubleshootingSteps = "1. Inspect output speed sensor mounted near transmission rear output yoke.\n2. Check connector pins for mud, oil, or broken wires near the strain relief.\n3. Measure sensor coil resistance (approx. 500–1000 Ω) and check continuity to TM controller.\n4. Verify sensor clearance/installation torque after replacement."
        ),
        TroubleshootingCodeEntity(
            code = "DW45KB",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Transmission Output Speed Sensor Short Circuit",
            titleId = "Korsleting Sensor Kecepatan Output Transmisi",
            description = "Signal circuit of the transmission output speed sensor is shorted to ground or 24V power.",
            symptoms = "• Erratic speedometer fluctuations or sudden 0 km/h reading\n• Transmission locks in current gear or shifts harshly\n• Action code E03",
            probableCauses = "• Crushed harness clamped against chassis frame rail\n• Water/moisture bridge inside connector\n• Internally shorted speed sensor",
            troubleshootingSteps = "1. Unplug output speed sensor and check if harness wires short to frame ground.\n2. Inspect harness routing along transmission case for pinch marks.\n3. Check sensor pins for internal short to sensor metal housing.\n4. Repair harness or install new sensor."
        ),
        TroubleshootingCodeEntity(
            code = "DLT3KA",
            actionCode = "E01",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Transmission Input Speed Sensor Disconnection",
            titleId = "Sensor Kecepatan Input Transmisi Terputus",
            description = "Open circuit detected on the transmission turbine/input shaft speed sensor. Shift timing smoothness and lockup clutch control are affected.",
            symptoms = "• Harsh upshifts and delayed torque converter lockup\n• Torque converter lockup may be inhibited\n• Caution code E01",
            probableCauses = "• Open wiring or loose plug on upper transmission housing\n• Vibration fatigue on sensor pigtail\n• Defective input speed sensor",
            troubleshootingSteps = "1. Locate input speed sensor on transmission input housing.\n2. Check connector integrity and clean terminals.\n3. Measure coil resistance and harness continuity to TM controller.\n4. Replace sensor if resistance is out of spec (OL)."
        ),
        TroubleshootingCodeEntity(
            code = "DF10KA",
            actionCode = "E01",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Transmission Oil Temperature Sensor Disconnection",
            titleId = "Sensor Suhu Oli Transmisi Putus (Open)",
            description = "Transmission oil temp sensor signal indicates open circuit (-40°C default). Cold-weather shift compensation is disabled.",
            symptoms = "• Transmission oil temperature gauge stays at cold bottom\n• Slightly firmer shifts when cold\n• Caution code E01",
            probableCauses = "• Broken wire near transmission filter/valve body\n• Unplugged connector after filter service\n• Failed oil temperature thermistor",
            troubleshootingSteps = "1. Check connector on transmission case / control valve cover.\n2. Measure sensor resistance (varies inversely with temperature; ~2–3 kΩ warm).\n3. Check continuity of signal and return wires to TM controller.\n4. Replace sensor if open circuit confirmed."
        ),
        TroubleshootingCodeEntity(
            code = "DF10KB",
            actionCode = "E02",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Transmission Oil Temperature Sensor Short / Overheat",
            titleId = "Sensor Suhu Oli Transmisi Korsleting / Overheat",
            description = "Transmission oil temperature sensor circuit is shorted to ground, or actual transmission oil temperature exceeded critical limit (>120°C).",
            symptoms = "• Transmission overheat warning E02 + buzzer\n• Gauge pegs to maximum red zone\n• Transmission forces torque converter lockup or limits gears",
            probableCauses = "• Shorted sensor wire to chassis ground\n• Actual transmission overheat from plugged oil cooler or low oil level\n• Torque converter stall / slipping clutch generating heat",
            troubleshootingSteps = "1. Check transmission oil sight glass / dipstick level at operating temp.\n2. Unplug temp sensor: if gauge drops/code flips to DF10KA, sensor or wire is shorted.\n3. If sensor is OK, verify transmission oil cooler flow and clean radiator/cooler fins.\n4. Check torque converter relief pressure and clutch pack slippage."
        ),
        TroubleshootingCodeEntity(
            code = "DW41KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Shift Lever Switch Disconnection / Pattern Error",
            titleId = "Sinyal Tuas Transmisi (Shift Lever) Terputus / Error",
            description = "Transmission controller received an invalid or open-circuit combination from the cab gear shift selector lever switches.",
            symptoms = "• Transmission refuses to engage gear or stays in Neutral\n• Selected gear indicator flashes on monitor\n• Action code E03",
            probableCauses = "• Worn microswitches or Hall sensors inside cab shift lever tower\n• Loose harness plug inside center console\n• Broken wire in cab floor harness",
            troubleshootingSteps = "1. Open Service Mode -> Digital Input Monitoring to view each shift lever contact bit (N, R, D, 5, 4, 3, 2, L).\n2. Cycle lever slowly and verify clean single-bit transitions.\n3. Inspect console harness connector for coffee/dust contamination.\n4. Replace shift lever switch assembly if contacts bounce or stay open."
        ),
        TroubleshootingCodeEntity(
            code = "DH22KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Lockup Clutch ECMV Fill Switch Open / Stuck",
            titleId = "Switch Pengisian ECMV Lockup Clutch Bermasalah",
            description = "ECMV (Electronic Control Modulation Valve) fill switch for the torque converter lockup clutch did not signal clutch fill completion or is stuck open.",
            symptoms = "• Torque converter will not lock up at haul speed\n• Higher fuel consumption and elevated converter oil temp\n• Action code E03",
            probableCauses = "• Open wire on lockup ECMV fill switch\n• Stuck spool inside ECMV valve due to oil contamination\n• Low main transmission oil pressure",
            troubleshootingSteps = "1. Check transmission main relief pressure and filter condition.\n2. Inspect lockup ECMV 2-pin fill switch connector and wiring.\n3. Monitor fill switch status in Service Mode during lockup engagement.\n4. Clean/inspect ECMV spool and fill switch or replace ECMV assembly."
        ),
        TroubleshootingCodeEntity(
            code = "DH23KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "High Clutch ECMV Solenoid Circuit Error",
            titleId = "Gangguan Solenoid ECMV High Clutch Transmisi",
            description = "Open circuit or short detected on the High Clutch ECMV proportional solenoid valve. Gears utilizing High clutch (e.g., 4th–7th) are disabled.",
            symptoms = "• Truck stuck in lower gears (cannot shift past 3rd)\n• Abrupt shift shock when error occurs\n• Action code E03",
            probableCauses = "• Corroded or loose connector at transmission top ECMV manifold\n• Broken solenoid wire in transmission harness\n• Burned solenoid coil inside High Clutch ECMV",
            troubleshootingSteps = "1. Measure High Clutch ECMV coil resistance at valve connector (typically 10–25 Ω).\n2. Verify no short to valve body ground (>1 MΩ).\n3. Swap connector or test continuity back to TM controller pins.\n4. Replace ECMV solenoid valve if coil is open/shorted."
        ),
        TroubleshootingCodeEntity(
            code = "DH24KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Low / Reverse Clutch ECMV Solenoid Error",
            titleId = "Gangguan Solenoid ECMV Low / Reverse Clutch",
            description = "Electrical open or short circuit detected on the Low/Reverse ECMV proportional solenoid valve.",
            symptoms = "• Loss of Reverse or low forward gears\n• Transmission drops to Neutral or limp gear\n• Action code E03",
            probableCauses = "• Damaged connector or oil-soaked harness on transmission valve cover\n• Internal solenoid coil failure\n• Shorted driver in TM controller",
            troubleshootingSteps = "1. Measure solenoid coil resistance (typically 10–25 Ω) and check short to ground.\n2. Inspect harness grommet where wires enter transmission top cover.\n3. Test wire continuity to TM controller.\n4. Replace faulty ECMV valve or repair harness."
        ),
        TroubleshootingCodeEntity(
            code = "DX16KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Lockup Clutch Solenoid Valve Disconnection",
            titleId = "Kabel Solenoid Lockup Clutch Putus (Open)",
            description = "TM controller detected zero current draw (open circuit) on the torque converter lockup ECMV solenoid valve.",
            symptoms = "• Engine RPM flares during cruise (converter stays in torque-drive)\n• Transmission oil warms up faster on long uphill hauls\n• Action code E03",
            probableCauses = "• Unplugged or broken connector on lockup ECMV\n• Open solenoid coil\n• Broken harness wire between cab and transmission",
            troubleshootingSteps = "1. Inspect lockup ECMV connector on transmission upper valve bank.\n2. Measure coil resistance across solenoid pins.\n3. Check continuity to TM controller.\n4. Repair wire or replace lockup ECMV solenoid."
        ),
        TroubleshootingCodeEntity(
            code = "DX16KB",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Lockup Clutch Solenoid Valve Short Circuit",
            titleId = "Korsleting Solenoid Lockup Clutch",
            description = "TM controller detected excessive current (short to ground or power) on the lockup clutch solenoid driver.",
            symptoms = "• Lockup disabled immediately; engine stays in converter drive\n• Action code E03 triggered\n• Possible blown TM solenoid power fuse",
            probableCauses = "• Pinched harness wire under cab or transmission guard\n• Internally shorted lockup solenoid coil\n• Moisture short inside valve body connector",
            troubleshootingSteps = "1. Unplug lockup solenoid and measure resistance between pins and chassis ground.\n2. Inspect harness for chaffing against steel brackets.\n3. Verify TM controller fuses.\n4. Replace shorted solenoid or repair wiring."
        ),
        TroubleshootingCodeEntity(
            code = "15SALH",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Lockup Clutch Slippage Detected",
            titleId = "Terdeteksi Slip pada Lockup Clutch Torque Converter",
            description = "TM controller detected an excessive speed difference between engine speed (Ne) and transmission input shaft speed while lockup clutch is commanded engaged.",
            symptoms = "• Engine RPM surges slightly while truck speed lags\n• Rapid transmission oil temperature rise\n• Code 15SALH + E03 warning",
            probableCauses = "• Low transmission main/lockup oil pressure\n• Worn lockup clutch friction discs or leaking piston seal rings\n• Sticking lockup ECMV valve or clogged transmission suction strainer",
            troubleshootingSteps = "1. Check transmission oil level and inspect magnetic drain plug / filter for friction debris.\n2. Measure lockup clutch oil pressure using test port gauge.\n3. Check input speed sensor and engine Ne sensor accuracy.\n4. Inspect lockup ECMV valve; if pressure is low and valve is clean, torque converter overhaul is required."
        ),
        TroubleshootingCodeEntity(
            code = "15SBMA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Transmission Clutch Pack Slippage",
            titleId = "Slip pada Kopling Transmisi (Clutch Slippage)",
            description = "Calculated transmission input-to-output gear ratio does not match the commanded gear, indicating internal clutch pack slippage.",
            symptoms = "• Engine revs up without matching wheel acceleration\n• Burnt transmission oil smell\n• Transmission shifts to Neutral or limp gear",
            probableCauses = "• Low oil level or clogged transmission oil filter\n• Leaking clutch piston O-rings or worn clutch plates\n• Malfunctioning ECMV modulating valve failing to hold clutch pressure",
            troubleshootingSteps = "1. STOP hauling heavy load immediately to avoid burning steel separator plates.\n2. Inspect transmission filter and magnetic screen for bronze/friction flakes.\n3. Check clutch oil pressures for each gear at test manifold.\n4. Test/swap suspect ECMV valve; if pressure drops internally, transmission rebuild is needed."
        ),
        TroubleshootingCodeEntity(
            code = "D110KA",
            actionCode = "E03",
            systemCategory = SystemCategory.TRANSMISSION.dbKey,
            controllerName = "Transmission Controller (TM)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "TM Controller Battery Direct Relay Error",
            titleId = "Gangguan Relay Power Baterai Kontroler Transmisi",
            description = "Transmission controller power supply or solenoid power relay circuit voltage is abnormal or failed to latch on key-ON.",
            symptoms = "• Transmission stuck in Neutral (no gears engage)\n• Multiple ECMV codes may appear together\n• Action code E03",
            probableCauses = "• Blown transmission controller fuse or failed battery relay\n• Corroded relay socket in cab electrical bay\n• Loose ground strap on TM controller housing",
            troubleshootingSteps = "1. Check TM controller fuses in cab relay box.\n2. Swap battery direct relay with an identical known-good relay.\n3. Measure 24V power at TM controller supply pins with key ON.\n4. Repair open fuse link or relay harness."
        )
    )
}
