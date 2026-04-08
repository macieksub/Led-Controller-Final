package pl.ledcontroller.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedAnimation

@Entity(tableName = "buttons")
@TypeConverters(
    ButtonActionConverter::class,
    HsvColorConverter::class,
    LedAnimationConverter::class,
    ButtonTypeConverter::class,
//    IntListConverter::class
)
data class ButtonEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val dataPin: Int,
    val ledIdList: List<Int>,
    val type: ButtonType = ButtonType.BUTTON,
    val time: Int = 0,
    val action: ButtonAction = ButtonAction.TOGGLE,
    val animation: LedAnimation = LedAnimation.STATIC,
    val color: HsvColor
)