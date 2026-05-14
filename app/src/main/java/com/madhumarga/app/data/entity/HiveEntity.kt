package com.madhumarga.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hives")
data class HiveEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hiveCode: String,
    val location: String,
    val createdAt: String
)