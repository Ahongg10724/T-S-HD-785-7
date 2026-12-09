// Immutable offline HD785-7 troubleshooting dataset for Web/PWA (full parity across all controllers)

export const SYSTEM_CATEGORIES = Object.freeze([
  { key: "ENGINE", label: "Engine" },
  { key: "TRANSMISSION", label: "Trans" },
  { key: "BRAKE_RETARDER", label: "Brake/Ret" },
  { key: "HYDRAULIC_HOIST", label: "Hoist/Str" },
  { key: "MONITOR_VHMS", label: "Monitor/VHMS" },
  { key: "ACTION_CODE", label: "Action E0x" }
]);

export const ACTION_GUIDE_ITEMS = Object.freeze([
  { code: "E04", severity: "CRITICAL", meaning: "Critical Machine / Safety Failure", action: "Stop truck safely and SHUT OFF ENGINE IMMEDIATELY. Do not restart until repaired." },
  { code: "E03", severity: "WARNING", meaning: "Serious Controller / Drivetrain / Fuel Fault", action: "Move truck safely to parking bay and inspect Service Mode Failure History." },
  { code: "E02", severity: "WARNING", meaning: "Overheat / Engine Overspeed Protection", action: "Reduce load; run engine at mid-idle (1200–1500 RPM) in Neutral to cool fluid." },
  { code: "E01", severity: "CAUTION", meaning: "Minor Sensor / Maintenance Caution", action: "Finish shift safely and inspect before next shift." }
]);

export const SERVICE_MODE_STEPS = Object.freeze([
  "Turn starting key switch to ON.",
  "Hold Display Mode switch while pressing '>' and '<' switches together on Machine Monitor.",
  "Open '02 Abnormality Record (Electrical & Mechanical)' to read stored 6-digit failure codes and hour-meter.",
  "Use '01 Real-Time Monitoring' for Boost, Common Rail Pressure, Coolant Temp, Battery 24V, and Shift Lever bits."
]);

export const PREFIX_DECODER_ITEMS = Object.freeze([
  { prefix: "CA*", controller: "Engine Controller (SAA12V140E-3 ECM)", category: "ENGINE" },
  { prefix: "DW* / DF* / DH* / DX* / 15S*", controller: "Transmission Controller (TM / ECMV)", category: "TRANSMISSION" },
  { prefix: "DK* / DB* / DGH* / DW7*", controller: "Retarder, Brake & ARSC Controller", category: "BRAKE_RETARDER" },
  { prefix: "DD* / DWN*", controller: "Hoist Body & Steering Hydraulic", category: "HYDRAULIC_HOIST" },
  { prefix: "DAF* / DB2* / D19*", controller: "Machine Monitor, CAN Bus, VHMS & PLM", category: "MONITOR_VHMS" }
]);

const RAW_CODES = [
  // ENGINE (SAA12V140E-3 ECM)
  {
    code: "CA111", actionCode: "E04", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM - SAA12V140E-3)",
    title: "ECM Critical Internal Failure",
    titleId: "Kerusakan Internal Kritis pada ECM Mesin",
    description: "The Engine Control Module (ECM) detected an internal microprocessor, RAM/ROM checksum, or watchdog timing fault. Fuel injection may be disabled immediately.",
    symptoms: ["Engine fails to crank/start or stalls immediately", "Action code E04 and red caution lamp active", "No communication with diagnostic tool"],
    probableCauses: ["Internal ECM hardware or memory failure", "Unstable 24V battery power or welding voltage spike", "Corroded or loose ECM main ground strap"],
    steps: ["Turn key OFF, wait 60s, verify 24V power supply and ground pins at ECM main connector.", "Inspect alternator output and battery terminals.", "Check if recent welding occurred without disconnecting ECM.", "Clear code in Service Mode and cycle ignition; if CA111 returns immediately, replace ECM."]
  },
  {
    code: "CA115", actionCode: "E03", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Ne & Bkup Speed Sensor Both Failed",
    titleId: "Kedua Sensor Putaran Mesin (Ne & Bkup) Bermasalah",
    description: "Both crankshaft (Ne) and camshaft (Bkup) speed sensor signals are missing or erratic simultaneously. ECM cannot determine TDC timing.",
    symptoms: ["Engine cranks but will not start, or shuts down while running", "Tachometer drops to 0 RPM while cranking", "Action code E03 triggered"],
    probableCauses: ["Damaged Ne/Bkup sensor wiring near flywheel housing", "Loose connectors or metal debris on magnetic pickups", "Failed shared 5V/return circuit"],
    steps: ["Inspect Ne (flywheel housing) and Bkup (cam/pump gear) connectors for oil intrusion.", "Measure sensor coil resistance (700–1200 Ω) and continuity to ECM.", "Inspect sensor tips for metallic filings and verify air gap.", "Check shared harness shield and ground for short to chassis."]
  },
  {
    code: "CA122", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Charge Air (Boost) Pressure Sensor High Error",
    titleId: "Tegangan Sensor Tekanan Boost Terlalu Tinggi",
    description: "Intake manifold boost pressure sensor signal exceeded upper threshold (>4.8V), indicating open ground or short to +5V/24V.",
    symptoms: ["Mild engine power derate under heavy load", "Black exhaust smoke during acceleration", "Caution lamp E01"],
    probableCauses: ["Open return/ground wire between boost sensor and ECM", "Signal wire shorted to 5V or 24V", "Defective boost pressure sensor"],
    steps: ["Read live Boost Pressure in Monitor Service Mode.", "Unplug boost sensor and check 5V reference and ground continuity.", "Inspect harness along intake manifold for rubbed insulation.", "Replace boost sensor if supply and ground verify OK."]
  },
  {
    code: "CA123", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Charge Air (Boost) Pressure Sensor Low Error",
    titleId: "Tegangan Sensor Tekanan Boost Terlalu Rendah",
    description: "Intake manifold boost pressure sensor signal dropped below ~0.2V. ECM substitutes a fixed default boost value and limits fuel.",
    symptoms: ["Sluggish uphill haul performance (derate)", "Delayed turbocharger spool response", "Code CA123 stored in failure history"],
    probableCauses: ["Signal wire shorted to chassis ground or return wire", "Open 5V supply or open signal wire", "Internally shorted boost sensor"],
    steps: ["Check connector pins for moisture, oil, or bent terminals.", "Measure 5V supply at sensor harness with key ON.", "Check continuity to ECM and ensure no short to ground.", "Replace boost sensor if harness passes load test."]
  },
  {
    code: "CA131", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Throttle / Accelerator Pedal Sensor Voltage High",
    titleId: "Tegangan Sensor Pedal Gas Terlalu Tinggi",
    description: "Accelerator pedal position sensor signal exceeded normal range (>4.7V). ECM locks engine to limp idle.",
    symptoms: ["Engine unresponsive to accelerator pedal", "Engine RPM locked at limp-home idle (~1000–1200 RPM)", "Action code E03 displayed"],
    probableCauses: ["Open sensor ground wire at cab floor pedal assembly", "Signal wire shorted to 5V supply", "Water-contaminated or worn pedal sensor"],
    steps: ["Check pedal connector under cab floor for mud/water corrosion.", "Monitor Throttle % in Service Mode while sweeping pedal 0%–100%.", "Verify 5V reference and ground resistance (<2 Ω to ECM return).", "Replace accelerator pedal sensor assembly if signal sticks high."]
  },
  {
    code: "CA132", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Throttle / Accelerator Pedal Sensor Voltage Low",
    titleId: "Tegangan Sensor Pedal Gas Terlalu Rendah",
    description: "Accelerator pedal sensor voltage fell below minimum threshold (<0.25V). ECM ignores throttle input.",
    symptoms: ["No throttle response when depressing pedal", "Engine stays at idle RPM", "E03 warning active"],
    probableCauses: ["Broken 5V supply or signal wire at cab bulkhead", "Signal shorted to chassis ground", "Defective pedal position sensor"],
    steps: ["Measure 5V supply at accelerator pedal connector.", "Check signal wire continuity through cab-to-chassis bulkhead.", "Test for short to ground with ECM unplugged.", "Replace pedal sensor if wiring tests good."]
  },
  {
    code: "CA144", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Coolant Temperature Sensor Voltage High",
    titleId: "Tegangan Sensor Suhu Air Radiator Tinggi (Open)",
    description: "Coolant temperature sensor signal indicates open circuit (-40°C default). Cooling fan defaults to max speed.",
    symptoms: ["Coolant temp gauge drops to minimum / flashes", "Cooling fan runs continuously at full speed", "Possible cold-start white smoke"],
    probableCauses: ["Unplugged or broken wire at thermostat housing sensor", "Corroded connector pins", "Failed NTC coolant sensor"],
    steps: ["Inspect 2-pin coolant sensor connector near upper radiator outlet.", "Jumper harness pins briefly to verify Monitor switches to CA145.", "Measure sensor resistance vs temperature spec.", "Repair open wire or replace sensor."]
  },
  {
    code: "CA145", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Coolant Temperature Sensor Voltage Low",
    titleId: "Tegangan Sensor Suhu Air Radiator Rendah (Short)",
    description: "Coolant temperature sensor circuit is shorted to ground, causing ECM to read abnormally high (>125°C) falsely.",
    symptoms: ["False coolant overheat warning even when cold", "Engine power derate triggered", "Cooling fan locked on high"],
    probableCauses: ["Pinched sensor wire touching engine block", "Moisture short inside connector", "Internally shorted coolant sensor"],
    steps: ["Unplug coolant temp sensor with key ON: if fault flips to CA144, sensor is shorted.", "If CA145 remains while unplugged, inspect harness for short to ground.", "Check sensor body for coolant leakage through terminals.", "Replace faulty sensor or repair rubbed harness."]
  },
  {
    code: "CA151", actionCode: "E02", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Coolant Overheat (High Temperature)",
    titleId: "Suhu Air Pendingin Mesin Overheat",
    description: "Actual engine coolant temperature exceeded ~105°C–107°C threshold. Progressive power derate and max fan speed engaged.",
    symptoms: ["Coolant temperature gauge in red zone", "Action code E02 + buzzer sounding", "Noticeable power loss on grade"],
    probableCauses: ["Clogged radiator fins or low coolant level", "Stuck-closed thermostats or slipping hydraulic cooling fan", "Loose belt or head gasket air lock"],
    steps: ["Park safely; DO NOT shut engine off immediately—run at mid-idle (~1200 RPM) to circulate coolant.", "Inspect radiator core blockage, surge tank level, and hose leaks.", "Verify cooling fan speed and fan solenoid pressure.", "Check thermostat opening temp once cooled."]
  },
  {
    code: "CA187", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Sensor Supply 2 Voltage Low (<4.5V)",
    titleId: "Tegangan Suplai Sensor 2 Terlalu Rendah",
    description: "Regulated 5V sensor reference #2 output from ECM dropped below 4.5V, affecting multiple shared engine sensors.",
    symptoms: ["Multiple sensor fault codes appear simultaneously", "Severe engine derate or erratic idle", "Action code E03"],
    probableCauses: ["One sensor on 5V-2 rail is internally shorted to ground", "Pinched 5V supply wire in engine harness", "ECM internal 5V regulator fault"],
    steps: ["Record all co-occurring CA codes sharing Sensor Supply 2.", "Measure voltage at 5V supply pin with key ON.", "Unplug sensors on rail #2 one by one while watching voltage return to 5.0V.", "Replace shorted sensor or repair pinched harness branch."]
  },
  {
    code: "CA234", actionCode: "E02", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Overspeed Detected",
    titleId: "Putaran Mesin Melebihi Batas Aman (Overspeed)",
    description: "Engine speed exceeded safe maximum threshold (>2500–2650 RPM), typically during steep downhill hauling.",
    symptoms: ["Audible alarm and red overspeed warning", "ECM cuts fuel injection until RPM drops", "Risk of valve-train or turbo damage"],
    probableCauses: ["Downshifting too early on steep haul ramp", "Retarder brake under-applied or retarder cooling failure", "Erroneous Ne speed sensor spike"],
    steps: ["Inspect engine for abnormal valve noise or blow-by if overspeed was severe.", "Review VHMS/Monitor max RPM log.", "Inspect retarder braking system and shift calibration.", "Check Ne sensor air gap and harness shielding."]
  },
  {
    code: "CA271", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Fuel Supply Pump IMV / PCV1 Solenoid Short",
    titleId: "Korsleting pada Solenoid Pompa Bahan Bakar (IMV/PCV)",
    description: "Fuel metering/pressure control valve solenoid circuit on HPCR supply pump is shorted to ground or high voltage.",
    symptoms: ["Engine stalls or cranks with no start", "Common rail pressure spikes or drops to zero", "Action code E03"],
    probableCauses: ["Chafed actuator wiring touching block", "Water/diesel ingress in PCV connector", "Failed metering solenoid coil"],
    steps: ["Inspect PCV/IMV connector at high-pressure fuel pump.", "Measure coil resistance (1.5–4.0 Ω) and ensure no continuity to housing.", "Check harness continuity and insulation to ECM.", "Replace metering valve actuator if coil is shorted."]
  },
  {
    code: "CA272", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Fuel Supply Pump IMV / PCV1 Solenoid Open",
    titleId: "Kabel Solenoid Pompa Bahan Bakar Putus (Open)",
    description: "ECM detected an open circuit on the fuel supply pump pressure control valve driver.",
    symptoms: ["Rough idle, hunting rail pressure, or no-start", "Low power and white/gray smoke", "Code CA272 active"],
    probableCauses: ["Loose connector lock tab on HPCR pump", "Broken wire due to engine vibration", "Burned-out solenoid winding"],
    steps: ["Check connector seating and terminal tension at supply pump.", "Measure resistance across solenoid pins (OL indicates open coil).", "Perform wiggle test on harness to ECM.", "Repair broken wire or replace PCV actuator."]
  },
  {
    code: "CA322", actionCode: "E03", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Injector #1 Solenoid Circuit Open or Short",
    titleId: "Gangguan Sirkuit Injector Silinder #1 (Open/Short)",
    description: "ECM detected abnormal current/resistance on Cylinder #1 injector driver (similar for CA323–CA335 across cylinders 2–12).",
    symptoms: ["Engine misfire, rough vibration", "Noticeable power loss", "Black or unburned fuel smoke"],
    probableCauses: ["Loose pass-through connector at rocker cover", "Broken/chafed wire inside valve cover sub-harness", "Failed injector solenoid coil"],
    steps: ["Run Cylinder Cutout Test in Monitor Service Mode.", "Measure resistance across injector pins (<1.5 Ω) and >1 MΩ to cylinder head ground.", "Inspect rocker-cover harness for brittle insulation.", "Replace sub-harness or injector as indicated."]
  },
  {
    code: "CA415", actionCode: "E04", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Oil Pressure Abnormally Low",
    titleId: "Tekanan Oli Mesin Terlalu Rendah (Bahaya Kritis)",
    description: "Engine lubrication oil pressure fell below critical safety threshold for current RPM. Immediate engine shutdown required.",
    symptoms: ["Action code E04 + continuous buzzer + red oil pressure lamp", "Automatic engine derate or emergency shutdown", "Possible metallic knocking"],
    probableCauses: ["Low engine oil level or oil dilution", "Clogged oil filters, stuck relief valve, or worn pump", "Faulty oil pressure sensor"],
    steps: ["STOP ENGINE IMMEDIATELY to protect crankshaft bearings.", "Check oil dipstick level and inspect oil for fuel/coolant dilution.", "Verify true pressure using mechanical gauge at main oil gallery test port.", "If mechanical pressure is normal (>1.5 kg/cm² idle, >3.5 kg/cm² rated), replace sensor/harness."]
  },
  {
    code: "CA428", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Water in Fuel Sensor Signal High",
    titleId: "Terdapat Air pada Separator Bahan Bakar (WIF)",
    description: "Water-in-fuel (WIF) probe at primary fuel water separator detected accumulated water or high-resistance sensor circuit.",
    symptoms: ["Water separator indicator lamp ON", "Risk of HPCR injector corrosion", "Caution code E01"],
    probableCauses: ["Water accumulated in separator bowl", "Contaminated bulk diesel supply", "Corroded WIF sensor connector"],
    steps: ["Drain water from primary fuel/water separator drain valve until clean diesel flows.", "Inspect drained fluid for sediment or rust.", "Clean WIF probe and check connector pins.", "Bleed fuel system if air entered and clear code."]
  },
  {
    code: "CA441", actionCode: "E01", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "ECM Battery Supply Voltage Low",
    titleId: "Tegangan Suplai Baterai ke ECM Terlalu Rendah",
    description: "Un-switched 24V battery power entering ECM dropped below operating minimum (<18V) while running or cranking.",
    symptoms: ["Hard starting or erratic ECM resets", "Dim cab display and sluggish cranking", "Charging warning lamp ON"],
    probableCauses: ["Weak or sulfated 12V batteries (24V bank)", "Alternator failure or loose drive belt", "Corroded battery master switch or inline fuse"],
    steps: ["Measure battery bank voltage key-OFF (~25.2V) and running (~27.5–28.5V).", "Load test both 12V batteries individually.", "Inspect battery disconnect switch, ground cables, and ECM fuses.", "Check alternator output and belt tension."]
  },
  {
    code: "CA449", actionCode: "E03", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Common Rail Fuel Pressure Abnormally High",
    titleId: "Tekanan Bahan Bakar Common Rail Terlalu Tinggi",
    description: "Fuel rail pressure exceeded safe operating limit (~180+ MPa), causing mechanical pressure limiter valve to lift.",
    symptoms: ["Loud diesel knock / harsh combustion", "Engine derates or shuts down", "Excessive fuel return flow to tank"],
    probableCauses: ["Sticking IMV/PCV fuel metering valve stuck full-open", "Restricted fuel return line", "Biased rail pressure sensor"],
    steps: ["Monitor Target vs Actual Rail Pressure in Service Mode.", "Check fuel return hose for kinks or blockage.", "Inspect IMV/PCV connector and solenoid operation.", "Check if common rail pressure limiter valve has opened and is leaking."]
  },
  {
    code: "CA553", actionCode: "E01", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Common Rail Pressure High Warning (Stage 1)",
    titleId: "Peringatan Tekanan Common Rail Tinggi (Tahap 1)",
    description: "Actual common rail fuel pressure exceeded commanded target pressure by moderate margin for several seconds.",
    symptoms: ["Slight fuel knock on deceleration", "Power slightly reduced", "Code CA553 logged"],
    probableCauses: ["Sluggish IMV metering valve from fuel contamination", "Partially plugged fuel return orifice", "Air trapped in HPCR pump after filter change"],
    steps: ["Inspect secondary fuel filters for debris or metallic particles.", "Bleed fuel system thoroughly and check return flow.", "Compare target vs actual rail pressure under idle and snap acceleration.", "Clean or replace IMV actuator if overshoots persist."]
  },
  {
    code: "CA559", actionCode: "E03", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Common Rail Fuel Pressure Too Low (Fuel Leak / Starvation)",
    titleId: "Tekanan Common Rail Terlalu Rendah (Suplai Kurang / Bocor)",
    description: "Actual rail pressure dropped well below target while IMV is commanded open, indicating starvation or internal leak.",
    symptoms: ["Severe loss of power under uphill haul load", "Engine stalls under full throttle or long cranking", "Action code E03"],
    probableCauses: ["Plugged primary/secondary fuel filters or suction air leak", "Weak transfer pump or worn supply pump", "Excessive injector return leakage or leaking rail relief valve"],
    steps: ["Replace fuel filters and check suction hoses for air bubbles.", "Measure lift/transfer pump supply pressure.", "Perform injector return-flow test and check rail relief valve for bypass leak.", "Inspect high-pressure lines safely using cardboard, never bare hands."]
  },
  {
    code: "CA689", actionCode: "E01", systemCategory: "ENGINE", severity: "WARNING",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Crankshaft (Ne) Speed Sensor Error",
    titleId: "Error Sensor Putaran Crankshaft (Ne)",
    description: "ECM lost signal or detected erratic pulses from primary crankshaft sensor (Ne). Runs on Bkup backup with derate.",
    symptoms: ["Extended cranking time before start", "Engine power derated", "Code CA689 active"],
    probableCauses: ["Loose or damaged Ne sensor on flywheel housing", "Chafed twisted-pair harness", "Metal shavings on magnetic pickup"],
    steps: ["Remove Ne sensor, clean metallic debris, inspect tone ring teeth.", "Check sensor resistance and O-ring seating.", "Inspect harness continuity back to ECM.", "Replace Ne sensor if signal dropout persists."]
  },
  {
    code: "CA731", actionCode: "E01", systemCategory: "ENGINE", severity: "CAUTION",
    controllerName: "Engine Controller (ECM)",
    title: "Engine Camshaft (Bkup) Phase Signal Error",
    titleId: "Error Sinyal Fase Sensor Camshaft (Bkup)",
    description: "Camshaft position (Bkup) signal is missing or out of phase relative to crankshaft (Ne) sensor.",
    symptoms: ["Long cranking time on startup", "Mild derate if combined with Ne issue", "Caution code CA731"],
    probableCauses: ["Faulty Bkup sensor or damaged connector", "Incorrect mounting shim / air gap", "Wiring open or short in Bkup circuit"],
    steps: ["Inspect Bkup sensor connector and lock clip.", "Verify sensor resistance and harness condition near timing cover.", "Check timing gear alignment if recently serviced.", "Replace Bkup sensor if faulty."]
  },
  {
    code: "CA2249", actionCode: "E03", systemCategory: "ENGINE", severity: "CRITICAL",
    controllerName: "Engine Controller (ECM)",
    title: "Common Rail Pressure Very Low (Crank / No-Start)",
    titleId: "Tekanan Rail Sangat Rendah (Gagal Start)",
    description: "During cranking or operation, fuel rail pressure failed to reach minimum injection threshold (<25–30 MPa).",
    symptoms: ["Engine cranks normally but will not fire", "Minimal exhaust smoke during cranking", "Action code E03"],
    probableCauses: ["Empty fuel tank or closed shutoff cock", "Heavy air lock after filter change", "Failed supply pump, stuck-open rail limiter, or stuck-open injector"],
    steps: ["Verify fuel level and shutoff valve; prime manual pump until firm.", "Monitor cranking RPM (>150 RPM) and Rail Pressure in Service Mode.", "Disconnect fuel return from rail relief valve to verify it is not dumping pressure.", "Perform injector back-leak test if pressure fails to build."]
  },

  // TRANSMISSION (TM / ECMV)
  {
    code: "DW45KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Output Speed Sensor Disconnection",
    titleId: "Kabel Sensor Kecepatan Output Transmisi Putus",
    description: "TM controller detected an open circuit on transmission output shaft speed sensor.",
    symptoms: ["Speedometer reads 0 km/h while moving", "Harsh or fixed-gear shifting", "ARSC disabled"],
    probableCauses: ["Broken wire near rear output yoke", "Corroded 2-pin connector", "Failed magnetic pickup sensor"],
    steps: ["Inspect output speed sensor near rear output yoke.", "Check connector pins for mud, oil, or broken wires.", "Measure coil resistance (500–1000 Ω) and continuity to TM.", "Verify clearance and torque after replacement."]
  },
  {
    code: "DW45KB", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Output Speed Sensor Short Circuit",
    titleId: "Korsleting Sensor Kecepatan Output Transmisi",
    description: "Signal circuit of transmission output speed sensor is shorted to ground or 24V power.",
    symptoms: ["Erratic speedometer fluctuations or sudden 0 km/h", "Transmission locks in current gear", "Action code E03"],
    probableCauses: ["Crushed harness clamped against chassis rail", "Moisture bridge inside connector", "Internally shorted speed sensor"],
    steps: ["Unplug output speed sensor and check harness short to ground.", "Inspect routing along transmission case for pinch marks.", "Check sensor pins for internal short to housing.", "Repair harness or replace sensor."]
  },
  {
    code: "DLT3KA", actionCode: "E01", systemCategory: "TRANSMISSION", severity: "CAUTION",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Input Speed Sensor Disconnection",
    titleId: "Sensor Kecepatan Input Transmisi Terputus",
    description: "Open circuit detected on transmission turbine/input shaft speed sensor.",
    symptoms: ["Harsh upshifts and delayed torque converter lockup", "Lockup may be inhibited", "Caution code E01"],
    probableCauses: ["Open wiring or loose plug on upper housing", "Vibration fatigue on pigtail", "Defective input speed sensor"],
    steps: ["Locate input speed sensor on transmission input housing.", "Clean terminals and check connector integrity.", "Measure coil resistance and continuity to TM controller.", "Replace sensor if OL."]
  },
  {
    code: "DF10KA", actionCode: "E01", systemCategory: "TRANSMISSION", severity: "CAUTION",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Oil Temperature Sensor Disconnection",
    titleId: "Sensor Suhu Oli Transmisi Putus (Open)",
    description: "Transmission oil temp sensor indicates open circuit (-40°C default). Cold-weather shift compensation disabled.",
    symptoms: ["Transmission oil temp gauge stays at bottom", "Slightly firmer cold shifts", "Caution code E01"],
    probableCauses: ["Broken wire near filter/valve body", "Unplugged connector after filter service", "Failed thermistor"],
    steps: ["Check connector on transmission control valve cover.", "Measure sensor resistance (~2–3 kΩ warm).", "Check signal/return continuity to TM.", "Replace sensor if open."]
  },
  {
    code: "DF10KB", actionCode: "E02", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Oil Temperature Sensor Short / Overheat",
    titleId: "Sensor Suhu Oli Transmisi Korsleting / Overheat",
    description: "Transmission oil temp circuit shorted to ground, OR actual transmission oil exceeded 120°C.",
    symptoms: ["Transmission overheat warning E02 + buzzer", "Gauge pegs to red zone", "Forces lockup or limits gears"],
    probableCauses: ["Shorted wire to chassis ground", "Plugged oil cooler or low oil level", "Torque converter stall / slipping clutch"],
    steps: ["Check transmission oil sight glass / dipstick at operating temp.", "Unplug sensor: if code flips to DF10KA, sensor/wire is shorted.", "Verify transmission oil cooler flow and clean fins.", "Check converter relief pressure and clutch slippage."]
  },
  {
    code: "DW41KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Shift Lever Switch Disconnection / Pattern Error",
    titleId: "Sinyal Tuas Transmisi (Shift Lever) Terputus / Error",
    description: "TM controller received invalid or open-circuit switch combination from cab gear shift selector lever.",
    symptoms: ["Transmission stays in Neutral", "Selected gear indicator flashes", "Action code E03"],
    probableCauses: ["Worn microswitches inside shift lever tower", "Loose center console plug", "Broken wire in cab floor harness"],
    steps: ["Open Service Mode -> Digital Input Monitoring to check shift lever bits (N, R, D, 5–L).", "Cycle lever slowly and check clean single-bit transitions.", "Inspect console connector for dust/moisture.", "Replace shift lever switch assembly if contacts bounce."]
  },
  {
    code: "DH22KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Lockup Clutch ECMV Fill Switch Open / Stuck",
    titleId: "Switch Pengisian ECMV Lockup Clutch Bermasalah",
    description: "ECMV fill switch for torque converter lockup clutch failed to signal fill completion.",
    symptoms: ["Torque converter will not lock up at haul speed", "Elevated converter oil temp", "Action code E03"],
    probableCauses: ["Open wire on lockup ECMV fill switch", "Stuck spool inside ECMV valve", "Low main transmission oil pressure"],
    steps: ["Check transmission main relief pressure and filter condition.", "Inspect lockup ECMV 2-pin fill switch wiring.", "Monitor fill switch status in Service Mode.", "Clean/inspect ECMV spool or replace ECMV assembly."]
  },
  {
    code: "DH23KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "High Clutch ECMV Solenoid Circuit Error",
    titleId: "Gangguan Solenoid ECMV High Clutch Transmisi",
    description: "Open or short detected on High Clutch proportional ECMV solenoid. Upper gears (4th–7th) disabled.",
    symptoms: ["Truck stuck in lower gears (cannot shift past 3rd)", "Abrupt shift shock", "Action code E03"],
    probableCauses: ["Corroded connector at top ECMV manifold", "Broken solenoid wire", "Burned solenoid coil"],
    steps: ["Measure High Clutch ECMV coil resistance (10–25 Ω).", "Verify >1 MΩ to valve body ground.", "Test continuity back to TM controller pins.", "Replace ECMV solenoid valve if faulty."]
  },
  {
    code: "DH24KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Low / Reverse Clutch ECMV Solenoid Error",
    titleId: "Gangguan Solenoid ECMV Low / Reverse Clutch",
    description: "Electrical open or short circuit detected on Low/Reverse ECMV proportional solenoid valve.",
    symptoms: ["Loss of Reverse or low forward gears", "Drops to Neutral or limp gear", "Action code E03"],
    probableCauses: ["Oil-soaked harness on transmission valve cover", "Internal solenoid coil failure", "Shorted driver in TM controller"],
    steps: ["Measure solenoid coil resistance (10–25 Ω) and check short to ground.", "Inspect harness grommet at transmission top cover.", "Test wire continuity to TM controller.", "Replace ECMV valve or repair harness."]
  },
  {
    code: "DX16KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Lockup Clutch Solenoid Valve Disconnection",
    titleId: "Kabel Solenoid Lockup Clutch Putus (Open)",
    description: "TM controller detected zero current draw (open circuit) on torque converter lockup ECMV solenoid.",
    symptoms: ["Engine RPM flares during cruise", "Transmission oil warms faster uphill", "Action code E03"],
    probableCauses: ["Unplugged or broken connector on lockup ECMV", "Open solenoid coil", "Broken harness wire between cab and transmission"],
    steps: ["Inspect lockup ECMV connector on upper valve bank.", "Measure coil resistance across solenoid pins.", "Check continuity to TM controller.", "Repair wire or replace lockup solenoid."]
  },
  {
    code: "DX16KB", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "Lockup Clutch Solenoid Valve Short Circuit",
    titleId: "Korsleting Solenoid Lockup Clutch",
    description: "TM controller detected excessive current (short to ground/power) on lockup clutch solenoid driver.",
    symptoms: ["Lockup disabled immediately", "Action code E03 triggered", "Possible blown TM solenoid power fuse"],
    probableCauses: ["Pinched harness under cab/transmission guard", "Internally shorted solenoid coil", "Moisture short inside connector"],
    steps: ["Unplug lockup solenoid and measure resistance to chassis ground.", "Inspect harness for chafing against brackets.", "Verify TM controller fuses.", "Replace shorted solenoid or repair wiring."]
  },
  {
    code: "15SALH", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "CRITICAL",
    controllerName: "Transmission Controller (TM)",
    title: "Lockup Clutch Slippage Detected",
    titleId: "Terdeteksi Slip pada Lockup Clutch Torque Converter",
    description: "Excessive speed mismatch between engine Ne and transmission input shaft while lockup clutch is engaged.",
    symptoms: ["Engine RPM surges while truck speed lags", "Rapid transmission oil temperature rise", "Code 15SALH + E03"],
    probableCauses: ["Low main/lockup oil pressure", "Worn lockup friction discs or leaking piston seal rings", "Sticking lockup ECMV or clogged suction strainer"],
    steps: ["Check transmission oil level and inspect magnetic plug/filter for friction debris.", "Measure lockup clutch oil pressure at test port.", "Verify Ne and input speed sensor accuracy.", "Inspect lockup ECMV valve; if pressure stays low, torque converter overhaul required."]
  },
  {
    code: "15SBMA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "CRITICAL",
    controllerName: "Transmission Controller (TM)",
    title: "Transmission Clutch Pack Slippage",
    titleId: "Slip pada Kopling Transmisi (Clutch Slippage)",
    description: "Calculated input-to-output gear ratio does not match commanded gear, indicating internal clutch slippage.",
    symptoms: ["Engine revs without matching acceleration", "Burnt transmission oil smell", "Drops to Neutral or limp gear"],
    probableCauses: ["Low oil level or clogged filter", "Leaking clutch piston O-rings or worn plates", "Malfunctioning ECMV modulating valve"],
    steps: ["STOP hauling heavy load immediately to prevent burning separator plates.", "Inspect filter and magnetic screen for bronze/friction flakes.", "Check clutch pressures at test manifold.", "Test/swap suspect ECMV valve; rebuild if internal leak confirmed."]
  },
  {
    code: "D110KA", actionCode: "E03", systemCategory: "TRANSMISSION", severity: "WARNING",
    controllerName: "Transmission Controller (TM)",
    title: "TM Controller Battery Direct Relay Error",
    titleId: "Gangguan Relay Power Baterai Kontroler Transmisi",
    description: "TM controller power supply or solenoid power relay circuit voltage abnormal on key-ON.",
    symptoms: ["Transmission stuck in Neutral", "Multiple ECMV codes appear together", "Action code E03"],
    probableCauses: ["Blown TM fuse or failed battery relay", "Corroded relay socket in cab bay", "Loose ground strap on TM housing"],
    steps: ["Check TM controller fuses in cab relay box.", "Swap battery direct relay with known-good relay.", "Measure 24V power at TM supply pins key ON.", "Repair open fuse link or relay harness."]
  },

  // BRAKE, RETARDER & ARSC
  {
    code: "DK10KA", actionCode: "E03", systemCategory: "BRAKE_RETARDER", severity: "WARNING",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Retarder Control Lever Sensor Disconnection",
    titleId: "Sensor Tuas Retarder Putus (Open)",
    description: "Retarder control lever potentiometer voltage out of range (open circuit). Manual retarder braking lost.",
    symptoms: ["Pulling manual retarder lever produces no braking", "Retarder pilot lamp blinks", "Action code E03"],
    probableCauses: ["Broken wire inside steering column pivot", "Unplugged connector behind column cover", "Worn potentiometer track"],
    steps: ["Inspect retarder lever 3-pin connector under steering shroud.", "Check voltage in Service Mode while sweeping lever 0%–100%.", "Verify 5V supply and ground continuity.", "Replace retarder lever sensor if output drops out."]
  },
  {
    code: "DK10KB", actionCode: "E03", systemCategory: "BRAKE_RETARDER", severity: "WARNING",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Retarder Control Lever Sensor Short Circuit",
    titleId: "Korsleting Sensor Tuas Retarder",
    description: "Retarder lever sensor signal shorted to 24V or chassis ground.",
    symptoms: ["Manual retarder inoperable or applies unexpectedly", "ARSC disabled", "Action code E03"],
    probableCauses: ["Pinched wire in steering tilt mechanism", "Internally shorted potentiometer", "Moisture ingress in column harness"],
    steps: ["Unplug retarder lever and inspect tilt-column harness.", "Test signal wire for short to ground or 24V.", "Replace lever sensor if short is internal."]
  },
  {
    code: "DK30KA", actionCode: "E01", systemCategory: "BRAKE_RETARDER", severity: "CAUTION",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Rear Brake Oil Temperature Sensor Disconnection",
    titleId: "Sensor Suhu Oli Brake Belakang Putus",
    description: "Wet multi-disc rear brake cooling oil temperature sensor circuit is open.",
    symptoms: ["Brake oil temp gauge reads minimum", "Caution code E01", "ARSC may limit retarder duty"],
    probableCauses: ["Rock/debris impact near rear axle housing", "Unplugged connector near cooling outlet pipe", "Failed sensor"],
    steps: ["Inspect rear brake cooling manifold sensor near rear axle.", "Check wire routing for rock strikes.", "Measure thermistor resistance (2–10 kΩ).", "Repair rear axle harness or replace sensor."]
  },
  {
    code: "DK30KZ", actionCode: "E02", systemCategory: "BRAKE_RETARDER", severity: "CRITICAL",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Rear Brake Cooling Oil Overheat",
    titleId: "Oli Pendingin Brake Belakang Overheat",
    description: "Wet rear brake cooling oil temperature exceeded safe limit (>120°C) during prolonged downhill retarding.",
    symptoms: ["Red brake oil temp gauge + E02 buzzer", "Risk of brake disc glazing and seal damage"],
    probableCauses: ["Downhill haul in too high a gear", "Clogged brake oil cooler or low hydraulic oil", "Dragging service/parking caliper"],
    steps: ["Shift to lower gear to increase engine RPM and cooling oil flow.", "Park safely, run at 1500 RPM in Neutral (chock wheels) to cool oil.", "Check brake oil cooler pressure drop and hydraulic tank level.", "Inspect for dragging rear brake."]
  },
  {
    code: "DH40KA", actionCode: "E04", systemCategory: "BRAKE_RETARDER", severity: "CRITICAL",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Brake Accumulator Oil Pressure Abnormally Low",
    titleId: "Tekanan Oli Akumulator Rem Terlalu Rendah (Kritis)",
    description: "Hydraulic brake accumulator charge pressure dropped below safe braking threshold.",
    symptoms: ["Action code E04 + continuous alarm + red brake lamp", "Heavy/unresponsive brake pedal"],
    probableCauses: ["Discharged or ruptured nitrogen bladder", "Failed brake charge pump or charge valve", "High-pressure brake line leak or faulty switch"],
    steps: ["STOP TRUCK IMMEDIATELY using emergency brake and chock wheels.", "Check hydraulic tank level and inspect chassis for oil spray.", "Test accumulator nitrogen pre-charge pressure.", "Measure charge valve cut-in / cut-out pressures and pressure switch."]
  },
  {
    code: "DW7BKA", actionCode: "E01", systemCategory: "BRAKE_RETARDER", severity: "CAUTION",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Left Rear Wheel Speed Sensor Disconnection",
    titleId: "Sensor Kecepatan Roda Belakang Kiri Putus",
    description: "ABS / ASR left rear wheel speed sensor circuit is open.",
    symptoms: ["ABS / ASR warning lamp ON", "Anti-lock & traction control disabled", "Caution code DW7BKA"],
    probableCauses: ["Mud/rock damage to axle-end sensor cable", "Loose connector in rear axle junction box", "Failed wheel speed sensor"],
    steps: ["Inspect left rear axle housing speed sensor and cable.", "Measure sensor resistance and air gap to tone wheel.", "Check continuity through rear frame harness.", "Replace sensor or repair axle pigtail."]
  },
  {
    code: "DW7CKA", actionCode: "E01", systemCategory: "BRAKE_RETARDER", severity: "CAUTION",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Right Rear Wheel Speed Sensor Disconnection",
    titleId: "Sensor Kecepatan Roda Belakang Kanan Putus",
    description: "ABS / ASR right rear wheel speed sensor circuit is open.",
    symptoms: ["ABS / ASR lamp ON", "Anti-lock & spin control disabled", "Caution code DW7CKA"],
    probableCauses: ["Damaged sensor cable at right rear final drive", "Corroded connector pins", "Failed speed pickup"],
    steps: ["Inspect right rear wheel speed sensor wiring and bracket.", "Test coil resistance and continuity to BK controller.", "Clean metal particles from tip and verify gap."]
  },
  {
    code: "DB2RKR", actionCode: "E01", systemCategory: "BRAKE_RETARDER", severity: "CAUTION",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "ARSC Set Switch / Cruise Control Signal Error",
    titleId: "Gangguan Sakelar Set ARSC (Auto Retard Speed Control)",
    description: "ARSC set/cancel switch input is inconsistent or shorted simultaneously.",
    symptoms: ["ARSC fails to engage or cancels unexpectedly", "Manual retarder operates normally", "Caution code E01"],
    probableCauses: ["Stuck ARSC +/- stalk switch or dust buildup", "Chafed dashboard switch harness", "Open power feed to ARSC enable switch"],
    steps: ["Check ARSC enable and +/- set inputs in Service Mode.", "Clean or replace sticky switch contacts.", "Verify continuity to BK controller."]
  },
  {
    code: "DGH2KZ", actionCode: "E02", systemCategory: "BRAKE_RETARDER", severity: "WARNING",
    controllerName: "Retarder / Brake Controller (BK)",
    title: "Hydraulic / Brake Cooling Oil Temperature High",
    titleId: "Suhu Oli Hidrolik / Pendingin Rem Terlalu Tinggi",
    description: "Hydraulic/brake oil sump temperature exceeded warning threshold (>105°C).",
    symptoms: ["Caution lamp E02 active", "Sluggish hydraulics if severe"],
    probableCauses: ["Excessive continuous retarding on steep grade", "Dirty oil cooler core", "Incorrect oil viscosity or low level"],
    steps: ["Reduce speed/grade load and cool oil at mid-idle.", "Clean oil cooler fins and check hydraulic oil level.", "Verify cooling fan operation and bypass valve."]
  },

  // HYDRAULIC, HOIST & STEERING
  {
    code: "DD15KA", actionCode: "E01", systemCategory: "HYDRAULIC_HOIST", severity: "CAUTION",
    controllerName: "Retarder / Body Controller",
    title: "Dump Body Position / Float Sensor Error",
    titleId: "Sensor Posisi Vessel / Dump Body Bermasalah",
    description: "Dump body down/float proximity or potentiometer sensor is open or inconsistent with hoist lever.",
    symptoms: ["Body-up buzzer false alarm", "Transmission locked to 2nd gear max"],
    probableCauses: ["Bent sensor bracket on rear chassis pivot", "Broken cable near dump body hinge", "Failed proximity switch"],
    steps: ["Inspect body position sensor near rear chassis dump pivot.", "Verify target plate alignment and 3–5 mm gap.", "Monitor Body Position input in Service Mode while raising/lowering.", "Adjust bracket or replace sensor."]
  },
  {
    code: "DD18KA", actionCode: "E03", systemCategory: "HYDRAULIC_HOIST", severity: "WARNING",
    controllerName: "Retarder / Body Controller",
    title: "Hoist Control Lever Sensor Disconnection",
    titleId: "Sensor Tuas Dump (Hoist Lever) Putus",
    description: "Electronic hoist control lever sensor signal is open or out of neutral calibration range.",
    symptoms: ["Dump body fails to raise or lower smoothly", "Hoist EPC valve locked in Hold", "Action code E03"],
    probableCauses: ["Unplugged hoist lever connector beside driver seat", "Broken harness wire or failed potentiometer", "Debris jamming lever travel"],
    steps: ["Check hoist lever connector under cab seat console.", "View Hoist Lever voltage in Service Mode (Hold/Raise/Lower/Float).", "Verify 5V supply and ground.", "Replace hoist lever assembly if stuck or noisy."]
  },
  {
    code: "DWN2KA", actionCode: "E04", systemCategory: "HYDRAULIC_HOIST", severity: "CRITICAL",
    controllerName: "Machine Monitor / BK Controller",
    title: "Steering Oil Pressure Low / Flow Switch Error",
    titleId: "Tekanan Oli Steering Rendah (Bahaya Steering Berat)",
    description: "Primary steering hydraulic pressure dropped below minimum while engine is running; emergency steering may activate.",
    symptoms: ["Red steering caution lamp + E04 alarm", "Heavy steering effort", "Emergency electric steering pump runs"],
    probableCauses: ["Low hydraulic oil level or blown steering hose", "Failed steering pump or priority valve", "Faulty steering pressure switch"],
    steps: ["STOP TRUCK IMMEDIATELY in safe area; DO NOT drive without steering pressure.", "Check hydraulic tank sight glass and inspect hoses for leaks.", "Verify pressure switch continuity and test steering pump pressure.", "Inspect emergency steering relay if electric pump fails to cycle."]
  },

  // MONITOR, VHMS & PLM
  {
    code: "DAF0KK", actionCode: "E03", systemCategory: "MONITOR_VHMS", severity: "WARNING",
    controllerName: "Machine Monitor (MON)",
    title: "Machine Monitor Power Supply Voltage Low",
    titleId: "Tegangan Power Supply Panel Monitor Rendah",
    description: "Input voltage to cab Machine Monitor dropped below operating threshold (<18V).",
    symptoms: ["Monitor backlight dims, resets, or gauges drop out", "Multiple false CAN codes appear", "Action code E03"],
    probableCauses: ["Corroded cab fuse block or loose monitor plug", "Failing alternator or weak 24V battery bank", "Loose cab ground bolt"],
    steps: ["Measure 24V battery voltage at cab fuse box and Monitor main plug.", "Check monitor fuse and ignition switch voltage drop.", "Tighten cab-to-frame ground strap."]
  },
  {
    code: "DAF0KT", actionCode: "E03", systemCategory: "MONITOR_VHMS", severity: "WARNING",
    controllerName: "Machine Monitor (MON)",
    title: "Machine Monitor Internal Memory Error",
    titleId: "Kerusakan Memori Internal Panel Monitor",
    description: "Machine Monitor EEPROM/Flash self-check failed, affecting stored hour meter or settings.",
    symptoms: ["Garbled characters or missing gauges on monitor", "Service settings fail to save", "Code DAF0KT stored"],
    probableCauses: ["Voltage surge during jump-start or welding", "Internal monitor PCB failure"],
    steps: ["Cycle battery disconnect switch OFF for 2 minutes, then restart.", "Check alternator voltage regulation (<29.5V max).", "If code persists after power reset, replace Machine Monitor panel."]
  },
  {
    code: "DAFRKR", actionCode: "E03", systemCategory: "MONITOR_VHMS", severity: "CRITICAL",
    controllerName: "Machine Monitor / CAN Bus",
    title: "CAN / S-NET Communication Error (Monitor - Engine/TM)",
    titleId: "Putus Komunikasi CAN Bus antara Monitor dan ECM/TM",
    description: "Machine Monitor lost CAN datalink communication with Engine ECM or Transmission Controller.",
    symptoms: ["Coolant temp, tachometer, and gear display show dashes (---)", "Multiple controllers log timeout codes", "Action code E03"],
    probableCauses: ["Broken or shorted CAN-H / CAN-L twisted pair wires", "Missing or failed 120 Ω terminating resistor", "Unpowered ECM or TM controller"],
    steps: ["Verify all controllers (ECM, TM, BK) have 24V ignition power.", "With battery disconnect OFF, measure ~60 Ω across CAN-H and CAN-L (120 Ω = open branch).", "Check CAN wires for short to ground or 24V.", "Inspect cab bulkhead connectors for water corrosion."]
  },
  {
    code: "DB20KT", actionCode: "E01", systemCategory: "MONITOR_VHMS", severity: "CAUTION",
    controllerName: "VHMS Controller",
    title: "VHMS Controller Internal / Memory Error",
    titleId: "Error Internal Kontroler VHMS",
    description: "Vehicle Health Monitoring System (VHMS) detected internal memory or RTC battery fault. Truck driving unaffected.",
    symptoms: ["Telemetry / VHMS download fails", "Caution code E01", "No effect on engine or transmission"],
    probableCauses: ["Depleted internal VHMS backup battery", "Corrupted log memory after power drop", "Faulty VHMS unit"],
    steps: ["Connect diagnostic laptop to VHMS port and attempt log download / memory initialization.", "Check VHMS power & ground fuses behind cab seat.", "Replace VHMS controller if initialization fails."]
  },
  {
    code: "D191KA", actionCode: "E01", systemCategory: "MONITOR_VHMS", severity: "CAUTION",
    controllerName: "Payload Meter (PLM)",
    title: "PLM Left Front Suspension Pressure Sensor Open",
    titleId: "Sensor Tekanan Suspensi Depan Kiri (PLM) Putus",
    description: "Payload Meter detected open circuit on left front hydro-pneumatic suspension pressure sensor.",
    symptoms: ["External payload lamps flash error or inaccurate reading", "Haul cycle tonnage disabled", "Caution code E01"],
    probableCauses: ["Damaged cable behind left front suspension cylinder", "Loose 3-pin connector", "Failed pressure transducer"],
    steps: ["Inspect left front suspension cylinder top pressure sensor.", "Check 5V supply and signal continuity to PLM.", "Compare all 4 corner pressures empty in Service Mode.", "Replace transducer if open."]
  },
  {
    code: "D192KA", actionCode: "E01", systemCategory: "MONITOR_VHMS", severity: "CAUTION",
    controllerName: "Payload Meter (PLM)",
    title: "PLM Right Front Suspension Pressure Sensor Open",
    titleId: "Sensor Tekanan Suspensi Depan Kanan (PLM) Putus",
    description: "Payload Meter detected open circuit on right front suspension cylinder pressure sensor.",
    symptoms: ["Payload weight inaccurate or PLM error active", "External payload scoreboard disabled"],
    probableCauses: ["Rock/mud damage to right front suspension harness", "Failed pressure sensor"],
    steps: ["Inspect right front suspension pressure transducer and plug.", "Verify 5V supply and ground.", "Replace sensor if wiring tests good."]
  },
  {
    code: "D193KA", actionCode: "E01", systemCategory: "MONITOR_VHMS", severity: "CAUTION",
    controllerName: "Payload Meter (PLM)",
    title: "PLM Left Rear Suspension Pressure Sensor Open",
    titleId: "Sensor Tekanan Suspensi Belakang Kiri (PLM) Putus",
    description: "Payload Meter detected open circuit on left rear suspension cylinder pressure sensor.",
    symptoms: ["PLM tonnage inaccurate or zeroed", "Code D193KA logged"],
    probableCauses: ["Rear suspension mud/rock impact on sensor wire", "Corroded connector or faulty transducer"],
    steps: ["Inspect left rear suspension cylinder sensor near rear axle frame.", "Test harness continuity to PLM.", "Replace damaged sensor and check suspension oil/nitrogen height."]
  },
  {
    code: "D194KA", actionCode: "E01", systemCategory: "MONITOR_VHMS", severity: "CAUTION",
    controllerName: "Payload Meter (PLM)",
    title: "PLM Right Rear Suspension Pressure Sensor Open",
    titleId: "Sensor Tekanan Suspensi Belakang Kanan (PLM) Putus",
    description: "Payload Meter detected open circuit on right rear suspension cylinder pressure sensor.",
    symptoms: ["PLM haul tonnage disabled or skewed", "Code D194KA logged"],
    probableCauses: ["Severed wire near right rear suspension mount", "Defective pressure sensor"],
    steps: ["Inspect right rear suspension pressure sensor and harness.", "Check 5V reference and continuity to PLM.", "Replace transducer if open."]
  },

  // OPERATOR ACTION CODES
  {
    code: "E01", actionCode: "E01", systemCategory: "ACTION_CODE", severity: "CAUTION",
    controllerName: "Machine Monitor Action Level 1",
    title: "Action Code E01 — Minor Fault / Maintenance Caution",
    titleId: "Kode Aksi E01 — Gangguan Ringan (Periksa Setelah Shift)",
    description: "Non-critical sensor fault, low fluid level, or maintenance item. Machine may continue operating normally.",
    symptoms: ["Action code E01 displayed on character panel", "Yellow caution lamp without urgent alarm"],
    probableCauses: ["Secondary sensor open/short (PLM, thermistor, WIF)", "Scheduled maintenance or minor switch fault"],
    steps: ["Finish current haul cycle safely.", "Enter Machine Monitor Service Mode -> Failure History to read exact 6-digit code.", "Inspect and repair before next shift."]
  },
  {
    code: "E02", actionCode: "E02", systemCategory: "ACTION_CODE", severity: "WARNING",
    controllerName: "Machine Monitor Action Level 2",
    title: "Action Code E02 — Overheat / System Protection",
    titleId: "Kode Aksi E02 — Overheat / Beban Berlebih (Kurangi Beban)",
    description: "Coolant, transmission oil, or rear brake oil overheating, or engine overspeed warning.",
    symptoms: ["Action code E02 + intermittent buzzer", "Temperature gauge enters red zone", "Automatic power derate"],
    probableCauses: ["Engine coolant overheat (CA151)", "Transmission oil overheat (DF10KB)", "Rear brake oil overheat (DK30KZ) or Engine overspeed (CA234)"],
    steps: ["Stop hauling heavy load; move to flat safe bay.", "DO NOT shut engine off abruptly—run at mid-idle (1200–1500 RPM) in Neutral to cool fluid.", "Check Failure History and clean radiator/oil coolers."]
  },
  {
    code: "E03", actionCode: "E03", systemCategory: "ACTION_CODE", severity: "WARNING",
    controllerName: "Machine Monitor Action Level 3",
    title: "Action Code E03 — Serious Fault (Move to Safe Area & Stop)",
    titleId: "Kode Aksi E03 — Gangguan Serius (Parkir Aman & Periksa)",
    description: "Major electrical, drivetrain, fuel injection, or CAN fault activating limp-home mode or severe derate.",
    symptoms: ["Action code E03 + warning lamp & buzzer", "Noticeable power loss or shifting restriction", "Machine movable at reduced capability"],
    probableCauses: ["Injector/rail pressure faults (CA322, CA559)", "Transmission ECMV/speed sensor faults (DW45KA, DH23KA, 15SALH)", "CAN timeout (DAFRKR) or Retarder lever fault (DK10KA)"],
    steps: ["Safely drive truck out of haul traffic to level parking bay.", "Apply parking brake, lower dump body, and shut down safely.", "Read active 6-digit failure code in Monitor Service Mode."]
  },
  {
    code: "E04", actionCode: "E04", systemCategory: "ACTION_CODE", severity: "CRITICAL",
    controllerName: "Machine Monitor Action Level 4",
    title: "Action Code E04 — CRITICAL STOP ENGINE IMMEDIATELY",
    titleId: "Kode Aksi E04 — DARURAT! MATIKAN MESIN SEGERA",
    description: "Highest priority alarm on HD785-7. Indicates imminent catastrophic failure or loss of vital safety systems.",
    symptoms: ["Action code E04 + continuous loud alarm + flashing central red lamp", "Immediate risk of engine seizure or loss of brakes/steering"],
    probableCauses: ["Engine oil pressure critically low (CA415)", "Brake accumulator pressure critically low (DH40KA)", "Steering pressure loss (DWN2KA) or ECM failure (CA111)"],
    steps: ["STOP TRUCK SAFELY AND SHUT OFF ENGINE IMMEDIATELY.", "Engage parking brake and chock wheels.", "Do NOT restart engine until root cause is verified and repaired."]
  }
];

export const HD785_CODES = Object.freeze(
  RAW_CODES.map((item) => Object.freeze({
    ...item,
    symptoms: Object.freeze([...item.symptoms]),
    probableCauses: Object.freeze([...item.probableCauses]),
    steps: Object.freeze([...item.steps])
  }))
);
