package pl.ledcontroller.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.ledcontroller.data.entity.LedStripEntity

@Dao
interface LedStripDao {
    @Query("SELECT * FROM led_strips")
    fun getAllLedStrips(): Flow<List<LedStripEntity>>

    //
    @Query("SELECT * FROM led_strips WHERE id = :id")
    suspend fun getLedStripById(id: Int): LedStripEntity?
//
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedStrip(ledStrip: LedStripEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ledStrips: List<LedStripEntity>)

    @Update
    suspend fun updateLedStrip(ledStrip: LedStripEntity)

    @Delete
    suspend fun deleteLedStrip(ledStrip: LedStripEntity)

    @Query("DELETE FROM led_strips")
    suspend fun deleteAllLedStrips()
}