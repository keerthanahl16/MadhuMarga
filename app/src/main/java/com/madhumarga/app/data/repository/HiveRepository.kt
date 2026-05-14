package com.madhumarga.app.data.repository

import androidx.lifecycle.LiveData
import com.madhumarga.app.data.dao.HiveDao
import com.madhumarga.app.data.entity.HiveEntity
import com.madhumarga.app.data.entity.InspectionLogEntity
class HiveRepository(private val hiveDao: HiveDao) {

    val allHives: LiveData<List<HiveEntity>> = hiveDao.getAllHives()

    suspend fun insertHive(hive: HiveEntity) {
        hiveDao.insertHive(hive)
    }

    suspend fun insertInspection(log: InspectionLogEntity) {
        hiveDao.insertInspection(log)
    }

    suspend fun deleteHive(hive: HiveEntity) {
        hiveDao.deleteHive(hive)
    }

    suspend fun getLastInspections(hiveId: Int): List<InspectionLogEntity> {
        return hiveDao.getLastInspections(hiveId)
    }

}