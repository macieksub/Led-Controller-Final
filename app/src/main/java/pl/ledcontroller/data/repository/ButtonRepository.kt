package pl.ledcontroller.data.repository

import kotlinx.coroutines.flow.Flow
import pl.ledcontroller.data.dao.ButtonDao
import pl.ledcontroller.data.entity.ButtonEntity

class ButtonRepository(private val buttonDao: ButtonDao) {

    val allButtons: Flow<List<ButtonEntity>> = buttonDao.getAllButtons()

    suspend fun insert(button: ButtonEntity): Long {
        return buttonDao.insertButton(button)
    }

    suspend fun update(button: ButtonEntity) {
        buttonDao.updateButton(button)
    }

    suspend fun delete(button: ButtonEntity) {
        buttonDao.deleteButton(button)
    }

    suspend fun getById(id: Int): ButtonEntity? {
        return buttonDao.getButtonById(id)
    }

    suspend fun insertAll(buttons: List<ButtonEntity>) {
        buttonDao.insertAll(buttons)
    }

    suspend fun deleteAll() {
        buttonDao.deleteAllButtons()
    }
}