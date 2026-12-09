package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "troubleshooting_codes",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["systemCategory"]),
        Index(value = ["severity"])
    ]
)
data class TroubleshootingCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val actionCode: String,
    val systemCategory: String,
    val controllerName: String,
    val severity: String,
    val title: String,
    val titleId: String,
    val description: String,
    val symptoms: String,
    val probableCauses: String,
    val troubleshootingSteps: String,
    val isBookmarked: Boolean = false,
    val techNotes: String = "",
    val lastViewedAt: Long = 0L,
    @ColumnInfo(defaultValue = "''") val manualReference: String = "",
    @ColumnInfo(defaultValue = "''") val serialApplicability: String = "",
    @ColumnInfo(defaultValue = "''") val relatedInformation: String = ""
)
