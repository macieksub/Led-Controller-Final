package pl.ledcontroller.data.entity

import androidx.compose.ui.graphics.Color
import androidx.room.TypeConverter
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedOrder
import pl.ledcontroller.led.LedTypes

class LedTypesConverter {
    @TypeConverter
    fun toLedTypes(value: String): LedTypes = enumValueOf(value)

    @TypeConverter
    fun fromLedTypes(ledType: LedTypes): String = ledType.name
}

class LedOrderConverter {
    @TypeConverter
    fun toLedOrder(value: String): LedOrder = enumValueOf(value)

    @TypeConverter
    fun fromLedOrder(ledOrder: LedOrder): String = ledOrder.name
}

class HsvColorConverter {
    @TypeConverter
    fun fromHsvColor(hsvColor: HsvColor): String {
        val color = hsvColor.toColor()
        return "${color.red},${color.green},${color.blue},${color.alpha}"
    }

    @TypeConverter
    fun toHsvColor(value: String): HsvColor {
        val parts = value.split(",")
        return if (parts.size == 4) {
            val red = parts[0].toFloat()
            val green = parts[1].toFloat()
            val blue = parts[2].toFloat()
            val alpha = parts[3].toFloat()
            HsvColor.from(Color(red, green, blue, alpha))
        } else {
            HsvColor.from(Color.Black)
        }
    }
}

class LedAnimationConverter {
    @TypeConverter
    fun toLedAnimation(value: String): LedAnimation = enumValueOf(value)

    @TypeConverter
    fun fromLedAnimation(animation: LedAnimation): String = animation.name
}

class ButtonActionConverter {
    @TypeConverter
    fun toButtonAction(value: String): ButtonAction = enumValueOf(value)

    @TypeConverter
    fun fromButtonAction(action: ButtonAction): String = action.name
}

class IntListConverter {
    @TypeConverter
    fun fromListToString(list: List<Int>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun fromStringToList(value: String): List<Int> {
        return if (value.isEmpty()) {
            emptyList()
        } else {
            value.split(",").map { it.toInt() }
        }
    }
}

class ButtonTypeConverter {
    @TypeConverter
    fun toButtonType(value: String): ButtonType = enumValueOf(value)

    @TypeConverter
    fun fromButtonType(type: ButtonType): String = type.name
}