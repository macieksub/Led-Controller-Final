package pl.ledcontroller.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import pl.ledcontroller.data.dao.ButtonDao
import pl.ledcontroller.data.dao.LedStripDao
import pl.ledcontroller.data.entity.ButtonActionConverter
import pl.ledcontroller.data.entity.ButtonEntity
import pl.ledcontroller.data.entity.HsvColorConverter
import pl.ledcontroller.data.entity.IntListConverter
import pl.ledcontroller.data.entity.LedAnimationConverter
import pl.ledcontroller.data.entity.LedOrderConverter
import pl.ledcontroller.data.entity.LedStripEntity
import pl.ledcontroller.data.entity.LedTypesConverter

@Database(
    entities = [LedStripEntity::class, ButtonEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(
    LedTypesConverter::class,
    LedOrderConverter::class,
    HsvColorConverter::class,
    LedAnimationConverter::class,
    ButtonActionConverter::class,
    IntListConverter::class
)
abstract class LedControllerDatabase : RoomDatabase() {

    abstract fun ledStripDao(): LedStripDao
    abstract fun buttonDao(): ButtonDao

    companion object {
        @Volatile
        private var Instance: LedControllerDatabase? = null

        fun getDatabase(context: Context): LedControllerDatabase {
            return Instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LedControllerDatabase::class.java,
                    "led_controller_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                Instance = instance
                instance
            }
        }
    }
}
//
///**
// * Database class with a singleton Instance object.
// */
//@Database(entities = [Item::class], version = 1, exportSchema = false)
//abstract class InventoryDatabase : RoomDatabase() {
//
//    abstract fun itemDao(): ItemDao
//
//    companion object {
//        @Volatile
//        private var Instance: InventoryDatabase? = null
//
//        fun getDatabase(context: Context): InventoryDatabase {
//            // if the Instance is not null, return it, otherwise create a new database instance.
//            return Instance ?: synchronized(this) {
//                Room.databaseBuilder(context, InventoryDatabase::class.java, "item_database")
//                    .build()
//                    .also { Instance = it }
//            }
//        }
//    }
//}