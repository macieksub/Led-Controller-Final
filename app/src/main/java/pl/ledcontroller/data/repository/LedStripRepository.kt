package pl.ledcontroller.data.repository

import kotlinx.coroutines.flow.Flow
import pl.ledcontroller.data.dao.LedStripDao
import pl.ledcontroller.data.entity.LedStripEntity
import pl.ledcontroller.led.LedStrip

class LedStripRepository(private val ledStripDao: LedStripDao) {

    val allLedStrips: Flow<List<LedStripEntity>> = ledStripDao.getAllLedStrips()

    suspend fun insert(ledStrip: LedStripEntity): Long {
        return ledStripDao.insertLedStrip(ledStrip)
    }

    suspend fun update(ledStrip: LedStripEntity) {
        ledStripDao.updateLedStrip(ledStrip)
    }

    suspend fun delete(ledStrip: LedStripEntity) {
        ledStripDao.deleteLedStrip(ledStrip)
    }

    suspend fun getById(id: Int): LedStripEntity? {
        return ledStripDao.getLedStripById(id)
    }

    suspend fun insertAll(ledStrips: List<LedStripEntity>) {
        ledStripDao.insertAll(ledStrips)
    }

    suspend fun deleteAll() {
        ledStripDao.deleteAllLedStrips()
    }
}