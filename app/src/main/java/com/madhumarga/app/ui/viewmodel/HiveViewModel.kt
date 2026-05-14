package com.madhumarga.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.madhumarga.app.data.database.HiveDatabase
import com.madhumarga.app.data.entity.HiveEntity
import com.madhumarga.app.data.repository.HiveRepository
import kotlinx.coroutines.launch
import com.madhumarga.app.data.entity.InspectionLogEntity

class HiveViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HiveRepository
    val allHives: LiveData<List<HiveEntity>>

    init {
        val dao = HiveDatabase.getDatabase(application).hiveDao()
        repository = HiveRepository(dao)
        allHives = repository.allHives
    }

    fun insertHive(hive: HiveEntity) = viewModelScope.launch {
        repository.insertHive(hive)
    }

    fun insertInspection(log: InspectionLogEntity) = viewModelScope.launch {
        repository.insertInspection(log)
    }
    suspend fun getLastInspections(hiveId: Int): List<InspectionLogEntity> {
        return repository.getLastInspections(hiveId)
    }

    fun deleteHive(hive: HiveEntity) = viewModelScope.launch {
        repository.deleteHive(hive)
    }
}