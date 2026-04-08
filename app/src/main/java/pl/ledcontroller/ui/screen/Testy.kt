package pl.ledcontroller.ui.screen

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.led.LedStrip

@Composable
fun TestyLed(ledStripsList: List<LedStrip>) {
    ledStripsList.forEach { ledStrip ->
        Text(ledStrip.toString())
    }
}

@Composable
fun TestyButton(buttonList: List<Button>) {
    buttonList.forEach { button ->
        Text(button.toString())
    }
}