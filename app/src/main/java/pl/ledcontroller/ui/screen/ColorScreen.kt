package pl.ledcontroller.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.godaddy.android.colorpicker.HsvColor
import com.godaddy.android.colorpicker.harmony.ColorHarmonyMode
//import androidx.compose.runtime.cu
import com.godaddy.android.colorpicker.harmony.HarmonyColorPicker
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedStrip

@SuppressLint("MissingPermission")
@Composable
fun ColorScreen(
    ledStrip: LedStrip,
    setHsvColor: (HsvColor) -> Unit,
    setNumberOfActiveLeds: (Int) -> Unit,
    addColorToList: (HsvColor) -> Unit,
    colorsList: List<HsvColor>,
    setAnimation: (LedAnimation) -> Unit,
    modifier: Modifier = Modifier
    ) {

    //if disconnected return

    var colorPicker by remember { mutableStateOf(true) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = { colorPicker = true },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(
                topStart = 8.dp,
                bottomStart = 8.dp,
                topEnd = 0.dp,
                bottomEnd = 0.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (colorPicker)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Color")
        }
        Button(
            onClick = { colorPicker = false },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(
                topStart = 0.dp,
                bottomStart = 0.dp,
                topEnd = 8.dp,
                bottomEnd = 8.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!colorPicker)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Animation")
        }
    }
    if (colorPicker) {
        ColorPicker(
            ledStrip = ledStrip,
            setHsvColor = setHsvColor,
            setNumberOfActiveLeds = setNumberOfActiveLeds,
            addColorToList = addColorToList,
            colorsList = colorsList,
            setAnimation = setAnimation
        )
    } else {
        AnimationPicker(
            setAnimation = setAnimation,
            color = ledStrip.hsvColor.toColor(),
            selectedAnimation = ledStrip.animation,
            modifier = modifier
        )
    }

}

@Composable
fun ColorBox(color: HsvColor, updateColor: (HsvColor) -> Unit = {}) {
    Box(
        modifier = Modifier
            .wrapContentSize()
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.toColor())
            .clickable { updateColor(color) }
    )
}

@Composable
fun ColorPicker(
    ledStrip: LedStrip,
    setHsvColor: (HsvColor) -> Unit,
    setNumberOfActiveLeds: (Int) -> Unit,
    addColorToList: (HsvColor) -> Unit,
    colorsList: List<HsvColor>,
    setAnimation: (LedAnimation) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 64.dp)
    ) {
        HarmonyColorPicker(
            harmonyMode = ColorHarmonyMode.NONE,
            modifier = Modifier.height(200.dp),
            onColorChanged = {
                setHsvColor(it)
                if (ledStrip.animation != LedAnimation.STATIC) {
                    setAnimation(LedAnimation.STATIC)
                }
            }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text("Selected Color: ")
            Spacer(modifier = Modifier.width(8.dp))
            ColorBox(ledStrip.hsvColor)
        }
        Text("Active Leds: ${ledStrip.numberOfActiveLeds.toString()}/${ledStrip.numberOfTotalLeds.toString()}")
        Slider(
            value = ledStrip.numberOfActiveLeds.toFloat(),
            onValueChange = {
                setNumberOfActiveLeds(it.toInt())
            },
            valueRange = 0f..ledStrip.numberOfTotalLeds.toFloat(),
            steps = ledStrip.numberOfTotalLeds - 1
        )
//        Text(
//            text = ledStrip.numberOfActiveLeds.toString(),
//            // Optional: Format the number to show only one decimal place
//            modifier = Modifier.padding(top = 8.dp)
//        )
        Button(
            onClick = {
                addColorToList(ledStrip.hsvColor)
            },
        ) {
            Text("Save Color")
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(colorsList) {
                ColorBox(it, setHsvColor)
            }
        }
    }
}

@Composable
fun AnimationPicker(setAnimation: (LedAnimation) -> Unit, color: Color, selectedAnimation: LedAnimation, modifier: Modifier) {

    Column(
        modifier = modifier.fillMaxWidth().padding(top = 44.dp) //Modifier.fillMaxWidth()
    ) {
        AnimationSelectionScreen(
            selectedAnimation = selectedAnimation,
            onAnimationSelected = { animation ->
//                selectedAnimation = animation
                setAnimation(animation)
            },
            color = color
        )
    }
}