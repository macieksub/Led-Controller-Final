package pl.ledcontroller.state

import androidx.compose.ui.graphics.Color
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedOrder
import pl.ledcontroller.led.LedStrip
import pl.ledcontroller.led.LedTypes

data class LedControllerUiState (

    val generatedCode: String = "",

    val hardwareGuideStep: Int = 0,

    val softwareGuideStep: Int = 0,

    val ledStrip: LedStrip = LedStrip(
        id = 0,
        name = "Name",
        ledType = LedTypes.WS2812B,
        dataPin = 0,
        ledOrder = LedOrder.GRB,
        numberOfTotalLeds = 0,
        numberOfActiveLeds = 0,
        isOn = false,
    ),

    val ledStripsList: List<LedStrip> = emptyList(),


//    val ledStripId: Int = 0,
//    val ledStripName: String = "",
//    val ledStripLedType: LedTypes = LedTypes.WS2812B,
//    val ledStripDataPin: Int = 0,
//    val ledStripLedOrder: LedOrder = LedOrder.RGB,
    val ledStripNumberOfLedsText: String = "",

    val currentLedStripId: Int = 0,

    val button: Button = Button(
        id = 0,
        name = "Name",
        dataPin = 0,
        ledIdList = emptyList(),
//        isOn = false,
//        time = 0,
//        action = ButtonAction.TOGGLE,
//        animation = LedAnimation.STATIC,
//        color = HsvColor.from(Color.Black),
    ),

    val buttonsList: List<Button> = emptyList(),

    val colorsList: List<HsvColor> = listOf(
        HsvColor.from(Color.Red),
        HsvColor.from(Color.Green),
        HsvColor.from(Color.Blue),
        HsvColor.from(Color.Yellow),
        HsvColor.from(Color.Cyan),
        HsvColor.from(Color.Magenta),
        HsvColor.from(Color.White),
        HsvColor.from(Color(0xFF, 0xA5, 0x00)) // Orange
    ),

    val colorAll: HsvColor = HsvColor.from(Color.Black),

    val animationAll: LedAnimation = LedAnimation.STATIC,

    val isOnAll: Boolean = false,

    val previousColor: Boolean = true,

    val isEdit: Boolean = false,
)

// nie potrzebuje id ??? tak jak w esp id to numer listy

// wywalic pojedyncze klasy wszystko na liscie ?