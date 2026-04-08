package pl.ledcontroller.led

import androidx.compose.ui.graphics.Color
import com.godaddy.android.colorpicker.HsvColor

data class LedStrip(
    val id: Int,
    val name: String,
    val ledType: LedTypes,
    val dataPin: Int,
    val ledOrder: LedOrder,
    val numberOfTotalLeds: Int,
    val numberOfActiveLeds: Int = numberOfTotalLeds,
    val isOn: Boolean = false,
    val hsvColor: HsvColor = HsvColor.from(Color.Black),
    val animation: LedAnimation = LedAnimation.STATIC
) {
    override fun toString(): String {
        return "LedStrip(id=$id, name='$name', ledType=$ledType, dataPin=$dataPin, numberOfTotalLeds=$numberOfTotalLeds, isOn=$isOn, hsvColor=$hsvColor, animation=$animation)"
    }
}