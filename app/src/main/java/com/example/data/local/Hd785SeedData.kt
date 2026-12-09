package com.example.data.local

object Hd785SeedData {
    val codes: List<TroubleshootingCodeEntity> by lazy {
        Hd785EngineCodes.list +
            Hd785DrivetrainCodes.list +
            Hd785ChassisMonitorCodes.list
    }
}
