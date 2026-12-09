package com.example.data.local

import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory

internal object Hd785ChassisMonitorCodes {
    val list = listOf(
        // Brake, Retarder & ARSC
        TroubleshootingCodeEntity(
            code = "DK10KA",
            actionCode = "E03",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Retarder Control Lever Sensor Disconnection",
            titleId = "Sensor Tuas Retarder Putus (Open)",
            description = "Retarder control lever potentiometer voltage went out of range (open circuit). Manual retarder braking force is lost or defaulted.",
            symptoms = "• Pulling manual retarder lever produces no braking\n• Retarder pilot lamp blinks or stays off\n• Action code E03",
            probableCauses = "• Broken wire inside steering column / retarder lever pivot\n• Unplugged connector behind steering column cover\n• Worn potentiometer track inside retarder lever",
            troubleshootingSteps = "1. Inspect retarder lever 3-pin connector under steering column shroud.\n2. Check potentiometer voltage in Service Mode while moving lever 0% to 100%.\n3. Verify 5V supply and ground continuity.\n4. Replace retarder lever sensor assembly if output drops out."
        ),
        TroubleshootingCodeEntity(
            code = "DK10KB",
            actionCode = "E03",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Retarder Control Lever Sensor Short Circuit",
            titleId = "Korsleting Sensor Tuas Retarder",
            description = "Retarder lever sensor signal is shorted to 24V or chassis ground.",
            symptoms = "• Manual retarder inoperable or applies unexpectedly\n• ARSC disabled\n• Action code E03",
            probableCauses = "• Pinched lever wire in steering tilt mechanism\n• Internally shorted retarder potentiometer\n• Moisture ingress in column harness",
            troubleshootingSteps = "1. Unplug retarder lever and inspect tilt-column harness for pinched insulation.\n2. Test signal wire for short to ground or 24V.\n3. Replace lever sensor if short is internal."
        ),
        TroubleshootingCodeEntity(
            code = "DK30KA",
            actionCode = "E01",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Rear Brake Oil Temperature Sensor Disconnection",
            titleId = "Sensor Suhu Oli Brake Belakang Putus",
            description = "Wet multi-disc rear brake cooling oil temperature sensor circuit is open. Brake overheat protection monitoring is degraded.",
            symptoms = "• Brake oil temperature gauge reads minimum\n• Caution code E01 displayed\n• ARSC may limit retarder duty",
            probableCauses = "• Rock/debris impact breaking sensor wire near rear axle housing\n• Unplugged connector near brake cooling outlet pipe\n• Failed temperature sensor",
            troubleshootingSteps = "1. Inspect rear brake cooling manifold sensor near rear axle.\n2. Check wire routing for rock strikes or chafing.\n3. Measure thermistor resistance (~2–10 kΩ depending on oil temp).\n4. Repair rear axle harness or replace sensor."
        ),
        TroubleshootingCodeEntity(
            code = "DK30KZ",
            actionCode = "E02",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Rear Brake Cooling Oil Overheat",
            titleId = "Oli Pendingin Brake Belakang Overheat",
            description = "Wet rear brake cooling oil temperature exceeded safe limit (>120°C) during prolonged downhill retarding.",
            symptoms = "• Red brake oil temp gauge + E02 warning buzzer\n• Risk of brake disc glazing and seal damage\n• Operator must slow down / shift lower gear",
            probableCauses = "• Hauling downhill in too high a gear (insufficient engine RPM for cooling pump flow)\n• Clogged brake oil cooler or low hydraulic/brake tank oil level\n• Dragging service/parking brake caliper",
            troubleshootingSteps = "1. Shift to a lower gear to increase engine RPM and brake cooling oil flow.\n2. Park safely, run engine at 1500 RPM in Neutral with parking brake OFF (chock wheels) to cool oil.\n3. Check brake cooling oil cooler pressure drop and hydraulic tank level.\n4. Inspect rear brake drag or stuck slack adjuster/relay valve."
        ),
        TroubleshootingCodeEntity(
            code = "DH40KA",
            actionCode = "E04",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Brake Accumulator Oil Pressure Abnormally Low",
            titleId = "Tekanan Oli Akumulator Rem Terlalu Rendah (Kritis)",
            description = "Hydraulic brake accumulator charge pressure dropped below safe braking threshold. Service brake stopping power may be lost.",
            symptoms = "• Action code E04 + continuous warning alarm\n• Red brake pressure caution lamp ON\n• Heavy or unresponsive brake pedal; auto-emergency brake may apply",
            probableCauses = "• Discharged or ruptured nitrogen bladder in brake accumulator\n• Failed brake charge pump or stuck accumulator charge valve\n• High-pressure brake line leak or faulty pressure switch",
            troubleshootingSteps = "1. STOP TRUCK IMMEDIATELY using emergency/secondary brake and chock wheels.\n2. Check hydraulic tank oil level and inspect chassis for hydraulic oil spray.\n3. Test accumulator nitrogen pre-charge pressure (using nitrogen charging kit).\n4. Measure accumulator charge valve cut-in / cut-out pressures and verify pressure switch."
        ),
        TroubleshootingCodeEntity(
            code = "DW7BKA",
            actionCode = "E01",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Left Rear Wheel Speed Sensor Disconnection",
            titleId = "Sensor Kecepatan Roda Belakang Kiri Putus",
            description = "ABS / ASR (Anti-Lock Brake / Traction Control) left rear wheel speed sensor circuit is open.",
            symptoms = "• ABS / ASR warning lamp illuminated\n• ABS/ASR anti-slip function disabled (normal braking still works)\n• Caution code DW7BKA",
            probableCauses = "• Mud/rock damage to axle-end sensor cable\n• Loose connector inside rear axle junction box\n• Failed wheel speed sensor",
            troubleshootingSteps = "1. Inspect left rear axle housing speed sensor and cable.\n2. Measure sensor resistance and air gap to tone wheel.\n3. Check continuity through rear frame harness.\n4. Replace sensor or repair damaged axle pigtail."
        ),
        TroubleshootingCodeEntity(
            code = "DW7CKA",
            actionCode = "E01",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Right Rear Wheel Speed Sensor Disconnection",
            titleId = "Sensor Kecepatan Roda Belakang Kanan Putus",
            description = "ABS / ASR right rear wheel speed sensor circuit is open.",
            symptoms = "• ABS / ASR lamp ON\n• Anti-lock & spin control disabled\n• Caution code DW7CKA",
            probableCauses = "• Damaged sensor cable at right rear final drive\n• Corroded connector pins\n• Failed speed pickup",
            troubleshootingSteps = "1. Inspect right rear wheel speed sensor wiring and bracket.\n2. Test coil resistance and continuity to BK controller.\n3. Clean metal particles from sensor tip and verify gap."
        ),
        TroubleshootingCodeEntity(
            code = "DB2RKR",
            actionCode = "E01",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "ARSC Set Switch / Cruise Control Signal Error",
            titleId = "Gangguan Sakelar Set ARSC (Auto Retard Speed Control)",
            description = "ARSC (Automatic Retard Speed Control) set/cancel switch input is inconsistent or shorted simultaneously.",
            symptoms = "• ARSC fails to engage or cancels unexpectedly on downhill haul\n• Manual retarder lever still operates normally\n• Caution code E01",
            probableCauses = "• Stuck ARSC +/- stalk switch or dust buildup\n• Chafed harness inside dashboard switch panel\n• Open power feed to ARSC enable switch",
            troubleshootingSteps = "1. Check ARSC enable switch and +/- set lever inputs in Service Mode.\n2. Clean or replace sticky switch contacts.\n3. Verify wiring continuity to BK controller."
        ),
        TroubleshootingCodeEntity(
            code = "DGH2KZ",
            actionCode = "E02",
            systemCategory = SystemCategory.BRAKE_RETARDER.dbKey,
            controllerName = "Retarder / Brake Controller (BK)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Hydraulic / Brake Cooling Oil Temperature High",
            titleId = "Suhu Oli Hidrolik / Pendingin Rem Terlalu Tinggi",
            description = "Hydraulic/brake oil sump temperature exceeded warning threshold (>105°C).",
            symptoms = "• Caution lamp E02 active\n• Hydraulic system sluggish or foaming if severe",
            probableCauses = "• Excessive continuous retarding on steep grade\n• Dirty hydraulic oil cooler core\n• Incorrect oil viscosity or low oil level",
            troubleshootingSteps = "1. Reduce speed/grade load and cool oil at mid-idle.\n2. Clean oil cooler fins and check hydraulic oil level.\n3. Verify cooling fan operation and bypass valve."
        ),

        // Hydraulic, Hoist & Steering
        TroubleshootingCodeEntity(
            code = "DD15KA",
            actionCode = "E01",
            systemCategory = SystemCategory.HYDRAULIC_HOIST.dbKey,
            controllerName = "Retarder / Body Controller",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Dump Body Position / Float Sensor Error",
            titleId = "Sensor Posisi Vessel / Dump Body Bermasalah",
            description = "The dump body down/float proximity or potentiometer sensor signal is open or inconsistent with hoist lever position.",
            symptoms = "• Body-up warning buzzer stays on even with dump body down, OR fails to warn when raised\n• Transmission may restrict shift to 2nd gear max (body-up safety interlock)",
            probableCauses = "• Bent sensor bracket or excessive gap on rear chassis pivot\n• Broken sensor cable near dump body hinge\n• Failed proximity switch / position sensor",
            troubleshootingSteps = "1. Inspect body position sensor near left/right rear chassis dump pivot.\n2. Verify target plate alignment and gap (typically 3–5 mm for proximity switch).\n3. Monitor Body Position input in Service Mode while raising/lowering body slightly.\n4. Adjust bracket or replace sensor."
        ),
        TroubleshootingCodeEntity(
            code = "DD18KA",
            actionCode = "E03",
            systemCategory = SystemCategory.HYDRAULIC_HOIST.dbKey,
            controllerName = "Retarder / Body Controller",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Hoist Control Lever Sensor Disconnection",
            titleId = "Sensor Tuas Dump (Hoist Lever) Putus",
            description = "Electronic hoist control lever sensor signal is open or out of neutral calibration range.",
            symptoms = "• Dump body fails to raise or lower smoothly\n• Hoist EPC valve locked in Hold\n• Action code E03",
            probableCauses = "• Unplugged hoist lever connector beside driver seat\n• Broken harness wire or failed lever potentiometer\n• Debris jamming lever travel",
            troubleshootingSteps = "1. Check hoist lever connector under cab seat console.\n2. View Hoist Lever voltage in Service Mode (Hold/Raise/Lower/Float).\n3. Verify 5V supply and ground.\n4. Replace hoist lever assembly if voltage is stuck or noisy."
        ),
        TroubleshootingCodeEntity(
            code = "DWN2KA",
            actionCode = "E04",
            systemCategory = SystemCategory.HYDRAULIC_HOIST.dbKey,
            controllerName = "Machine Monitor / BK Controller",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Steering Oil Pressure Low / Flow Switch Error",
            titleId = "Tekanan Oli Steering Rendah (Bahaya Steering Berat)",
            description = "Primary steering hydraulic pressure dropped below minimum threshold while engine is running; emergency steering motor may activate.",
            symptoms = "• Red steering caution lamp + E04 alarm\n• Heavy steering effort\n• Emergency electric steering pump runs continuously",
            probableCauses = "• Low hydraulic oil tank level or blown steering hose\n• Failed steering pump or stuck priority/relief valve\n• Faulty steering pressure switch or open switch wire",
            troubleshootingSteps = "1. STOP TRUCK IMMEDIATELY in safe area; DO NOT drive without steering pressure.\n2. Check hydraulic tank sight glass and inspect steering cylinders/hoses for leaks.\n3. Verify steering pressure switch continuity and test actual steering pump pressure.\n4. Inspect emergency steering relay if electric pump does not cycle properly."
        ),

        // Machine Monitor, VHMS & Payload Meter (PLM)
        TroubleshootingCodeEntity(
            code = "DAF0KK",
            actionCode = "E03",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Machine Monitor (MON)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Machine Monitor Power Supply Voltage Low",
            titleId = "Tegangan Power Supply Panel Monitor Rendah",
            description = "Input voltage to the cab Machine Monitor dropped below operating threshold (<18V).",
            symptoms = "• Monitor backlight dims, resets, or gauges drop out\n• Multiple false CAN communication codes appear\n• Action code E03",
            probableCauses = "• Corroded cab fuse block or loose monitor power connector\n• Failing alternator or weak 24V battery bank\n• Loose cab ground bolt",
            troubleshootingSteps = "1. Measure 24V battery voltage at cab fuse box and Monitor main plug.\n2. Check monitor fuse and ignition key switch ACC/ON contact drop.\n3. Tighten cab-to-frame ground strap."
        ),
        TroubleshootingCodeEntity(
            code = "DAF0KT",
            actionCode = "E03",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Machine Monitor (MON)",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Machine Monitor Internal Memory Error",
            titleId = "Kerusakan Memori Internal Panel Monitor",
            description = "Machine Monitor EEPROM/Flash self-check failed, affecting stored hour meter, settings, or language configuration.",
            symptoms = "• Garbled characters or missing gauges on monitor\n• Service settings fail to save\n• Code DAF0KT stored",
            probableCauses = "• Voltage surge during jump-start or welding\n• Internal monitor PCB failure",
            troubleshootingSteps = "1. Cycle battery disconnect switch OFF for 2 minutes, then restart.\n2. Check alternator voltage regulation (<29.5V max).\n3. If code persists after power reset, replace Machine Monitor panel."
        ),
        TroubleshootingCodeEntity(
            code = "DAFRKR",
            actionCode = "E03",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Machine Monitor / CAN Bus",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "CAN / S-NET Communication Error (Monitor - Engine/TM)",
            titleId = "Putus Komunikasi CAN Bus antara Monitor dan ECM/TM",
            description = "Machine Monitor lost CAN datalink communication with the Engine ECM or Transmission Controller.",
            symptoms = "• Coolant temp, tachometer, and gear display show dashes (---) or zero\n• Multiple controllers log timeout codes simultaneously\n• Action code E03",
            probableCauses = "• Broken or shorted CAN-H / CAN-L twisted pair wires\n• Missing or failed 120 Ω terminating resistor\n• Unpowered ECM or TM controller (check fuses first!)",
            troubleshootingSteps = "1. Verify all controllers (ECM, TM, BK) have 24V ignition power.\n2. With battery disconnect OFF, measure CAN-H to CAN-L resistance at diagnostic port (should read ~60 Ω; 120 Ω means one bus branch is open).\n3. Check CAN wires for short to ground or 24V.\n4. Inspect cab bulkhead connectors for water corrosion."
        ),
        TroubleshootingCodeEntity(
            code = "DB20KT",
            actionCode = "E01",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "VHMS Controller",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "VHMS Controller Internal / Memory Error",
            titleId = "Error Internal Kontroler VHMS",
            description = "Vehicle Health Monitoring System (VHMS) controller detected an internal memory or RTC battery fault. Truck operation is unaffected.",
            symptoms = "• Telemetry / VHMS download fails\n• Caution code E01 on monitor\n• No effect on engine or transmission driving",
            probableCauses = "• Depleted internal VHMS backup battery\n• Corrupted VHMS log memory after power interruption\n• Faulty VHMS controller unit",
            troubleshootingSteps = "1. Connect diagnostic laptop to VHMS port and attempt log download / memory initialization.\n2. Check VHMS power & ground fuses behind cab seat.\n3. Replace VHMS controller if re-initialization fails."
        ),
        TroubleshootingCodeEntity(
            code = "D191KA",
            actionCode = "E01",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Payload Meter (PLM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "PLM Left Front Suspension Pressure Sensor Open",
            titleId = "Sensor Tekanan Suspensi Depan Kiri (PLM) Putus",
            description = "Payload Meter (PLM) detected open circuit on the left front hydro-pneumatic suspension pressure sensor.",
            symptoms = "• External payload display lamps flash error or payload reads inaccurate\n• Haul cycle weight calculation disabled\n• Caution code E01",
            probableCauses = "• Damaged sensor cable behind left front suspension cylinder\n• Loose 3-pin connector\n• Failed pressure transducer",
            troubleshootingSteps = "1. Inspect left front suspension cylinder top pressure sensor.\n2. Check 5V supply and signal wire continuity to PLM controller.\n3. Check PLM live pressure readings in Service Mode (compare all 4 corners empty).\n4. Replace transducer if open circuit."
        ),
        TroubleshootingCodeEntity(
            code = "D192KA",
            actionCode = "E01",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Payload Meter (PLM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "PLM Right Front Suspension Pressure Sensor Open",
            titleId = "Sensor Tekanan Suspensi Depan Kanan (PLM) Putus",
            description = "Payload Meter detected open circuit on right front suspension cylinder pressure sensor.",
            symptoms = "• Payload weight inaccurate or PLM error active\n• External payload scoreboard lamps disabled",
            probableCauses = "• Rock/mud damage to right front suspension sensor harness\n• Failed pressure sensor",
            troubleshootingSteps = "1. Inspect right front suspension cylinder pressure transducer and plug.\n2. Verify 5V supply and ground.\n3. Replace sensor if wiring tests good."
        ),
        TroubleshootingCodeEntity(
            code = "D193KA",
            actionCode = "E01",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Payload Meter (PLM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "PLM Left Rear Suspension Pressure Sensor Open",
            titleId = "Sensor Tekanan Suspensi Belakang Kiri (PLM) Putus",
            description = "Payload Meter detected open circuit on left rear suspension cylinder pressure sensor.",
            symptoms = "• PLM tonnage reading inaccurate or zeroed\n• Code D193KA logged",
            probableCauses = "• Rear suspension mud/rock impact on sensor wire\n• Corroded connector or faulty transducer",
            troubleshootingSteps = "1. Inspect left rear suspension cylinder pressure sensor near rear axle frame.\n2. Test harness continuity to PLM.\n3. Replace damaged sensor and bleed/check suspension nitrogen & oil height."
        ),
        TroubleshootingCodeEntity(
            code = "D194KA",
            actionCode = "E01",
            systemCategory = SystemCategory.MONITOR_VHMS.dbKey,
            controllerName = "Payload Meter (PLM)",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "PLM Right Rear Suspension Pressure Sensor Open",
            titleId = "Sensor Tekanan Suspensi Belakang Kanan (PLM) Putus",
            description = "Payload Meter detected open circuit on right rear suspension cylinder pressure sensor.",
            symptoms = "• PLM haul tonnage disabled or skewed\n• Code D194KA logged",
            probableCauses = "• Severed wire near right rear suspension mount\n• Defective pressure sensor",
            troubleshootingSteps = "1. Inspect right rear suspension pressure sensor and harness.\n2. Check 5V reference and continuity to PLM.\n3. Replace transducer if open."
        ),

        // Operator Action Codes (E01 - E04)
        TroubleshootingCodeEntity(
            code = "E01",
            actionCode = "E01",
            systemCategory = SystemCategory.ACTION_CODE.dbKey,
            controllerName = "Machine Monitor Action Level 1",
            severity = SeverityLevel.CAUTION.dbKey,
            title = "Action Code E01 — Minor Fault / Maintenance Caution",
            titleId = "Kode Aksi E01 — Gangguan Ringan (Periksa Setelah Shift)",
            description = "Indicates a non-critical sensor fault, low fluid level, or maintenance item (such as WIF, PLM sensor, or minor thermistor fault). Machine may continue operating normally.",
            symptoms = "• Action code E01 displayed on character panel\n• Caution lamp glows yellow without urgent alarm buzzer",
            probableCauses = "• Secondary sensor open/short (e.g., PLM, coolant/oil temp thermistor, WIF)\n• Scheduled maintenance or minor switch fault",
            troubleshootingSteps = "1. Finish current haul cycle safely without panic.\n2. Enter Machine Monitor Service Mode -> Failure Code History to read the exact 6-digit CA/DW/DK code.\n3. Inspect and repair before next shift."
        ),
        TroubleshootingCodeEntity(
            code = "E02",
            actionCode = "E02",
            systemCategory = SystemCategory.ACTION_CODE.dbKey,
            controllerName = "Machine Monitor Action Level 2",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Action Code E02 — Overheat / System Protection",
            titleId = "Kode Aksi E02 — Overheat / Beban Berlebih (Kurangi Beban)",
            description = "Indicates coolant, transmission oil, or rear brake cooling oil overheating, or engine overspeed warning. Operator action is required immediately to cool the system.",
            symptoms = "• Action code E02 + intermittent buzzer\n• Temperature gauge enters red zone\n• Automatic power derate may engage",
            probableCauses = "• Engine coolant overheat (CA151)\n• Transmission oil overheat (DF10KB)\n• Rear brake oil overheat (DK30KZ) or Engine overspeed (CA234)",
            troubleshootingSteps = "1. Reduce speed and stop hauling heavy load; move truck to flat safe bay.\n2. DO NOT shut engine off abruptly—run at mid-idle (~1200–1500 RPM) in Neutral until temperature gauge drops back to green.\n3. Check Failure Code History for exact thermal sensor/system code and clean radiator/oil coolers."
        ),
        TroubleshootingCodeEntity(
            code = "E03",
            actionCode = "E03",
            systemCategory = SystemCategory.ACTION_CODE.dbKey,
            controllerName = "Machine Monitor Action Level 3",
            severity = SeverityLevel.WARNING.dbKey,
            title = "Action Code E03 — Serious Fault (Move to Safe Area & Stop)",
            titleId = "Kode Aksi E03 — Gangguan Serius (Parkir Aman & Periksa)",
            description = "Indicates a major electrical, drivetrain, fuel injection, or CAN communication fault that activates limp-home mode or severe derate.",
            symptoms = "• Action code E03 + warning lamp & buzzer\n• Noticeable power loss or transmission shifting restriction\n• Machine remains movable at reduced capability",
            probableCauses = "• Injector/rail pressure faults (CA322, CA559)\n• Transmission ECMV/speed sensor faults (DW45KA, DH23KA, 15SALH)\n• CAN bus timeout (DAFRKR) or Retarder lever fault (DK10KA)",
            troubleshootingSteps = "1. Safely drive the truck out of active haul traffic to a level parking bay.\n2. Apply parking brake, lower dump body, and shut down engine after brief cool-down.\n3. Read the active 6-digit failure code in Monitor Service Mode and troubleshoot before returning to service."
        ),
        TroubleshootingCodeEntity(
            code = "E04",
            actionCode = "E04",
            systemCategory = SystemCategory.ACTION_CODE.dbKey,
            controllerName = "Machine Monitor Action Level 4",
            severity = SeverityLevel.CRITICAL.dbKey,
            title = "Action Code E04 — CRITICAL STOP ENGINE IMMEDIATELY",
            titleId = "Kode Aksi E04 — DARURAT! MATIKAN MESIN SEGERA",
            description = "Highest priority alarm on Komatsu HD785-7. Indicates imminent catastrophic mechanical failure or loss of vital safety systems (engine oil pressure, brake accumulator pressure, steering pressure, or ECM failure).",
            symptoms = "• Action code E04 + continuous loud alarm + flashing central red warning lamp\n• Immediate risk of engine seizure or loss of brakes/steering",
            probableCauses = "• Engine oil pressure critically low (CA415)\n• Brake accumulator pressure critically low (DH40KA)\n• Steering oil pressure loss (DWN2KA) or ECM failure (CA111)",
            troubleshootingSteps = "1. STOP TRUCK SAFELY AND SHUT OFF ENGINE IMMEDIATELY.\n2. Engage parking brake and chock wheels.\n3. Do NOT restart engine until root cause (oil pressure, brake accumulator, steering pressure) is verified and repaired."
        )
    )
}
