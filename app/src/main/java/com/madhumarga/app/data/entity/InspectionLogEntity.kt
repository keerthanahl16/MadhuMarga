package com.madhumarga.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inspections")
data class InspectionLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hiveId: Int,
    val queenSeen: Boolean,
    val honeyFlowLevel: String,
    val mitesPresent: Boolean,
    val activityLevel: String,
    val notes: String,
    val inspectedAt: String
)