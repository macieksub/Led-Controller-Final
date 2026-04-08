package pl.ledcontroller.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedOrder
import pl.ledcontroller.led.LedStrip
import pl.ledcontroller.led.LedTypes

@Composable
fun EditParameterRemotelyScreen(
    ledStripsList: List<LedStrip>,
    colorsList: List<HsvColor>,
    button: Button,
    updateButtonName: (String) -> Unit,
    updateButtonDataPin: (Int) -> Unit,
    checkBoxSelectionChanged: (Int, Boolean) -> Unit,
    checkBoxSelectAll: (Boolean) -> Unit,
    updateButtonAction: (ButtonAction) -> Unit,
    updateButtonColor: (HsvColor) -> Unit,
    updateButtonAnimationSpeed: (Int) -> Unit,
    addButtonToList: () -> Unit,
    buttonList: List<Button>,
    updateButtonAnimation: (LedAnimation) -> Unit,
    updateButtonType: (ButtonType) -> Unit,
    updateButtonTime: (Int) -> Unit,
    isEdit: Boolean,
    editButtonAndSend: (Int) -> Unit,
    updateCurrentButton: (Button) -> Unit,
    updateIsEdit: (Boolean) -> Unit,
    ) {
    var scrollState = rememberScrollState()
    var openDialogAddButton by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
//        Text("Here you can edit some parameters remotely")
        if (buttonList.isNotEmpty()) {
            Text("Buttons:")
            FixedHeightButtonList(
                buttons = buttonList,
                onEditButton = {
                    openDialogAddButton = true
                    updateCurrentButton(it)
                    updateIsEdit(true)
                },
                onDeleteButton = {},
                deleteOption = false
            )
        } else {
            Text("Nothing to edit")
        }
    }
    if (openDialogAddButton) {
        AddButton(
            button = button,
            updateButtonName = updateButtonName,
            updateButtonDataPin = updateButtonDataPin,
            onDismissRequest = { openDialogAddButton = false },
            ledStripsList = ledStripsList,
            checkBoxSelectionChanged = checkBoxSelectionChanged,
            checkBoxSelectAll = checkBoxSelectAll,
            setButtonAction = updateButtonAction,
            setButtonColor = updateButtonColor,
            setButtonAnimationSpeed = updateButtonAnimationSpeed,
            colorsList = colorsList,
            addButtonToList = addButtonToList,
            updateButtonAnimation = updateButtonAnimation,
            updateButtonTime = updateButtonTime,
            updateIsEdit = updateIsEdit,
            isEdit = isEdit,
            editButton = editButtonAndSend,
            setButtonType = updateButtonType,
            editRemotly = true
        )
    }
}