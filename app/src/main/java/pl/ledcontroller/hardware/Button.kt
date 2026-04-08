package pl.ledcontroller.hardware

import androidx.compose.ui.graphics.Color
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.led.LedAnimation

data class Button(
    val id: Int,
    val name: String,
    val dataPin: Int,
    val ledIdList: List<Int>,
    val type: ButtonType = ButtonType.BUTTON,
    val time : Int = 0,
    val action: ButtonAction = ButtonAction.TOGGLE ,
    val animation: LedAnimation = LedAnimation.STATIC,
    val color: HsvColor = HsvColor.from(Color.Black)
) {
    override fun toString(): String {
        return "Button(id=$id, name='$name', dataPin=$dataPin, ledIdList=$ledIdList, type=$type, time=$time, action=$action, animation=$animation, color=$color)"
    }
}

enum class ButtonAction {
    TOGGLE,
    ANIMATION,
    COLOR,
}

enum class ButtonType {
    BUTTON,
    SWITCH,
    OPTOISOLATOR
}