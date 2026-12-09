package com.example.data.model

enum class SystemCategory(
    val dbKey: String,
    val shortLabel: String,
    val fullLabel: String,
    val prefixHint: String
) {
    ENGINE(
        dbKey = "ENGINE",
        shortLabel = "Engine",
        fullLabel = "Engine (SAA12V140E-3 ECM)",
        prefixHint = "CA"
    ),
    TRANSMISSION(
        dbKey = "TRANSMISSION",
        shortLabel = "Trans",
        fullLabel = "Transmission (TM / ECMV)",
        prefixHint = "DW / DH / DX / 15S"
    ),
    BRAKE_RETARDER(
        dbKey = "BRAKE_RETARDER",
        shortLabel = "Brake/Ret",
        fullLabel = "Brake, Retarder & ARSC",
        prefixHint = "DK / DB / DGH"
    ),
    HYDRAULIC_HOIST(
        dbKey = "HYDRAULIC_HOIST",
        shortLabel = "Hoist/Str",
        fullLabel = "Hydraulic, Hoist & Steering",
        prefixHint = "DD / DWN"
    ),
    MONITOR_VHMS(
        dbKey = "MONITOR_VHMS",
        shortLabel = "Monitor/VHMS",
        fullLabel = "Machine Monitor, VHMS & PLM",
        prefixHint = "DAF / DB2 / D19"
    ),
    ACTION_CODE(
        dbKey = "ACTION_CODE",
        shortLabel = "Action E0x",
        fullLabel = "Operator Action Codes",
        prefixHint = "E01 – E04"
    );

    companion object {
        fun fromDbKey(key: String): SystemCategory =
            entries.firstOrNull { it.dbKey == key } ?: ENGINE
    }
}

enum class SeverityLevel(
    val dbKey: String,
    val label: String,
    val labelId: String,
    val sortRank: Int
) {
    CRITICAL("CRITICAL", "CRITICAL", "DARURAT", 0),
    WARNING("WARNING", "WARNING", "PERINGATAN", 1),
    CAUTION("CAUTION", "CAUTION", "WASPADA", 2),
    INFO("INFO", "INFO", "INFO", 3);

    companion object {
        fun fromDbKey(key: String): SeverityLevel =
            entries.firstOrNull { it.dbKey == key } ?: CAUTION
    }
}
