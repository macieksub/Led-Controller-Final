package pl.ledcontroller.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedOrder
import pl.ledcontroller.led.LedTypes

@Entity(tableName = "led_strips")
@TypeConverters(
    LedTypesConverter::class,
    LedOrderConverter::class,
)
data class LedStripEntity(
    @PrimaryKey()
    val id: Int,
    val name: String,
    val ledType: LedTypes,
    val dataPin: Int,
    val ledOrder: LedOrder,
    val numberOfTotalLeds: Int,
    val numberOfActiveLeds: Int,
    val hsvColor: HsvColor,
)