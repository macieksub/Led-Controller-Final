package pl.ledcontroller.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pl.ledcontroller.data.entity.ButtonEntity

@Dao
interface ButtonDao {
    @Query("SELECT * FROM buttons")
    fun getAllButtons(): Flow<List<ButtonEntity>>

    @Query("SELECT * FROM buttons WHERE id = :id")
    suspend fun getButtonById(id: Int): ButtonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertButton(button: ButtonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(buttons: List<ButtonEntity>)

    @Update
    suspend fun updateButton(button: ButtonEntity)

    @Delete
    suspend fun deleteButton(button: ButtonEntity)

    @Query("DELETE FROM buttons")
    suspend fun deleteAllButtons()
}