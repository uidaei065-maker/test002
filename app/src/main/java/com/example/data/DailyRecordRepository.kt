package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DailyRecordRepository(private val dao: DailyRecordDao) {

    fun observeRecord(dateKey: String): Flow<DailyRecordEntity> {
        return dao.observeByDate(dateKey).map { existing ->
            existing ?: DailyRecordEntity(dateKey = dateKey)
        }
    }

    suspend fun toggleMorning(dateKey: String) {
        val current = dao.getByDate(dateKey) ?: DailyRecordEntity(dateKey = dateKey)
        dao.upsert(current.copy(morningTaken = !current.morningTaken))
    }

    suspend fun toggleLunch(dateKey: String) {
        val current = dao.getByDate(dateKey) ?: DailyRecordEntity(dateKey = dateKey)
        dao.upsert(current.copy(lunchTaken = !current.lunchTaken))
    }

    suspend fun toggleDinner(dateKey: String) {
        val current = dao.getByDate(dateKey) ?: DailyRecordEntity(dateKey = dateKey)
        dao.upsert(current.copy(dinnerTaken = !current.dinnerTaken))
    }

    suspend fun incrementWater(dateKey: String) {
        val current = dao.getByDate(dateKey) ?: DailyRecordEntity(dateKey = dateKey)
        dao.upsert(current.copy(waterCups = current.waterCups + 1))
    }

    suspend fun decrementWater(dateKey: String) {
        val current = dao.getByDate(dateKey) ?: DailyRecordEntity(dateKey = dateKey)
        val nextCups = (current.waterCups - 1).coerceAtLeast(0)
        dao.upsert(current.copy(waterCups = nextCups))
    }
}
