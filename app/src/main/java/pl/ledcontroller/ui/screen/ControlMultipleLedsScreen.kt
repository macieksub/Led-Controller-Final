package pl.ledcontroller.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.godaddy.android.colorpicker.HsvColor
import com.godaddy.android.colorpicker.harmony.ColorHarmonyMode
import com.godaddy.android.colorpicker.harmony.HarmonyColorPicker
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedStrip

@SuppressLint("MissingPermission")
@Composable
fun ControlMultipleLedsScreen (
    setHsvColorAll: (HsvColor) -> Unit,
    addColorToList: (HsvColor) -> Unit,
    colorsList: List<HsvColor>,
    setAnimationAll: (LedAnimation) -> Unit,
    colorAll: HsvColor,
    animationAll: LedAnimation,
    modifier: Modifier = Modifier
) {

    //if disconnected return

    var colorPicker by remember { mutableStateOf(true) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
        ColorPickerForAll(
            setHsvColor = setHsvColorAll,
            addColorToList = addColorToList,
            colorsList = colorsList,
            setAnimation = setAnimationAll,
            selectedAnimation = animationAll,
            selectedColor = colorAll,
        )
    } else {
        AnimationPicker(
            setAnimation = setAnimationAll,
            color = colorAll.toColor(),
            selectedAnimation = animationAll,
            modifier = modifier
        )
    }

}

@Composable
fun ColorPickerForAll(
    setHsvColor: (HsvColor) -> Unit,
    addColorToList: (HsvColor) -> Unit,
    colorsList: List<HsvColor>,
    setAnimation: (LedAnimation) -> Unit,
    selectedAnimation: LedAnimation,
    selectedColor: HsvColor,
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
                if (selectedAnimation != LedAnimation.STATIC) {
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
            ColorBox(selectedColor)
        }
        Button(
            onClick = {
                addColorToList(selectedColor)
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
                ColorBox(it)
            }
        }
    }
}