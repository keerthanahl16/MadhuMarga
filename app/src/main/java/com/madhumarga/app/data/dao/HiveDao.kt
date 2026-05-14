package com.madhumarga.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.madhumarga.app.data.entity.HiveEntity
import com.madhumarga.app.data.entity.InspectionLogEntity

@Dao
interface HiveDao {

    @Insert
    suspend fun insertHive(hive: HiveEntity)

    @Insert
    suspend fun insertInspection(log: InspectionLogEntity)

    @Query("SELECT * FROM hives")
    fun getAllHives(): LiveData<List<HiveEntity>>

    @Delete
    suspend fun deleteHive(hive: HiveEntity)

    @Query("""
        SELECT * FROM inspections
        WHERE hiveId = :hiveId
        ORDER BY id DESC
        LIMIT 3
    """)
    fun getLastInspections(hiveId: Int): List<InspectionLogEntity>
}