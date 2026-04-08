package pl.ledcontroller.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.chargemap.compose.numberpicker.NumberPicker
import com.chargemap.compose.numberpicker.ListItemPicker
import com.godaddy.android.colorpicker.HsvColor
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedStrip
import pl.ledcontroller.led.LedTypes
import pl.ledcontroller.led.LedOrder

//chyba niepoprawnie bezposrednio pracowac na klasie z uistate

@Composable
fun ConfigureControllerScreen(
    ledStrip: LedStrip,
    numberOfLedsText: String,
    ledStripsList: List<LedStrip>,
    updateLedStripNumberOfTotalLeds: (String) -> Unit,
    updateLedStripName: (String) -> Unit,
    updateLedStripLedType: (LedTypes) -> Unit,
    updateLedStripDataPin: (Int) -> Unit,
    updateLedStripLedOrder: (LedOrder) -> Unit,
    addLedStripToList: () -> Unit,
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
    toCodeGeneratorScreen: () -> Unit,
    onDeleteLedStrip: (Int) -> Unit,
    onDeleteButton: (Int) -> Unit,
    updateCurrentLedStrip: (LedStrip) -> Unit,
    updateCurrentButton: (Button) -> Unit,
    updateIsEdit: (Boolean) -> Unit,
    isEdit: Boolean,
    editLedStrip: (Int) -> Unit,
    editButton: (Int) -> Unit,
    modifier: Modifier
) {
    // dodac wszystko do viewModel
    var openDialogAddLed by remember { mutableStateOf(false) }
    var openDialogAddButton by remember { mutableStateOf(false) }
    var scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
//        // Display current LED strips and buttons
//        Text("Led Strips:")
//        TestyLed(ledStripsList)
//
//        Text("Buttons:")
//        TestyButton(buttonList)

        // Action buttons
        Button(onClick = { openDialogAddLed = true }) {
            Text("Add Led Strip")
        }

        if (ledStripsList.isNotEmpty()) {
            Button(onClick = { openDialogAddButton = true }) {
                Text("Add Button")
            }

            Button(onClick = toCodeGeneratorScreen) {
                Text("Generate Code ")
            }

            // Static lists with fixed heights instead of LazyColumns
            Text("Led Strips:", modifier = Modifier.padding(top = 8.dp))
            FixedHeightLedStripList(
                ledStrips = ledStripsList,
                onEditLedStrip = {
                    openDialogAddLed = true
                    updateCurrentLedStrip(it)
                    updateIsEdit(true)
                },
                onDeleteLedStrip = onDeleteLedStrip,
//            modifier = Modifier.weight(1f) // Give it some space to expand
            )
        }
        if (buttonList.isNotEmpty()) {
            Text("Buttons:")
            FixedHeightButtonList(
                buttons = buttonList,
                onEditButton = {
                    openDialogAddButton = true
                    updateCurrentButton(it)
                    updateIsEdit(true)
                },
                onDeleteButton = onDeleteButton,
                deleteOption = true
//            modifier = Modifier.weight(1f) // Give it some space to expand
            )
        }
    }
    if (openDialogAddLed) {
        AddLedStrip(
            ledStrip = ledStrip,
            numberOfLedsText = numberOfLedsText,
            updateLedStripNumberOfTotalLeds = updateLedStripNumberOfTotalLeds,
            updateLedStripName = updateLedStripName,
//                updateLedStripId = updateLedStripId,
            updateLedStripLedType = updateLedStripLedType,
            updateLedStripDataPin = updateLedStripDataPin,
            updateLedStripLedOrder = updateLedStripLedOrder,
//                updateLedStripNumberOfTotalLeds = updateLedStripNumberOfTotalLeds,
            onDismissRequest = { openDialogAddLed = false },
            addLedStripToList = addLedStripToList,
            editLedStrip = editLedStrip,
            isEdit = isEdit,
            updateIsEdit = updateIsEdit
        )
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
            editButton = editButton,
            setButtonType = updateButtonType
        )
    }
}

@Composable
fun AddLedStrip(
    ledStrip: LedStrip,
    numberOfLedsText: String,
    updateLedStripNumberOfTotalLeds: (String) -> Unit,
    updateLedStripName: (String) -> Unit,
//    updateLedStripId: (Int) -> Unit,
    updateLedStripLedType: (LedTypes) -> Unit,
    updateLedStripDataPin: (Int) -> Unit,
    updateLedStripLedOrder: (LedOrder) -> Unit,
//    updateLedStripNumberOfTotalLeds: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    addLedStripToList: () -> Unit,
    updateIsEdit: (Boolean) -> Unit,
    isEdit: Boolean,
    editLedStrip: (Int) -> Unit,
) {

    var expandedDropDownMenu by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showWarningDialog by remember { mutableStateOf(false) }


    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Choose strip parameters",
                    modifier = Modifier.padding(16.dp),
                )
                OutlinedTextField(
                    value = ledStrip.name,
                    onValueChange = { updateLedStripName(it) },
                    label = { Text("Name") }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select strip type")
                    Spacer(modifier = Modifier.width(16.dp))
                    AssistChip(
                        onClick = { expandedDropDownMenu = true },
                        label = { Text(ledStrip.ledType.toString()) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = "Localized description",
                                Modifier.size(AssistChipDefaults.IconSize)
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = expandedDropDownMenu,
                        onDismissRequest = { expandedDropDownMenu = false },
                        offset = DpOffset(x = 64.dp, y = 0.dp)
//                        scrollState = scrollState
                    ) {
                        LedTypes.entries.forEach() { item ->
                            DropdownMenuItem(
                                text = { Text(text = item.toString()) },
                                onClick = {
                                    updateLedStripLedType(item)
                                    expandedDropDownMenu = false
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select port number")
                    Spacer(modifier = Modifier.width(16.dp))
                    NumberPicker(
                        value = ledStrip.dataPin,
                        range = 0..32,
                        onValueChange = {
                            updateLedStripDataPin(it)
                        }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select led order")
                    Spacer(modifier = Modifier.width(16.dp))
                    ListItemPicker(
                        label = { it.toString() },
                        value = ledStrip.ledOrder,
                        onValueChange = {
                            updateLedStripLedOrder(it)
                        },
                        list = LedOrder.entries
                    )
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Number of leds")
                    Spacer(modifier = Modifier.width(16.dp))
                    OutlinedTextField(
                        modifier = Modifier
                            .width(80.dp),
                        value = if (ledStrip.numberOfTotalLeds == 0) "" else ledStrip.numberOfTotalLeds.toString(),
                        onValueChange = {
                            updateLedStripNumberOfTotalLeds(it)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)

                    )
                    IconButton(
                        onClick = {
                            showDialog = true
                        },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info"
                        )
                    }
                }
                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = {
                            // Dismiss the dialog when the user clicks outside the dialog or on the back
                            // button. If you want to disable that functionality, simply use an empty
                            // onDismissRequest.
                            showDialog = false
                        },
                        title = { Text(text = "Info") },
                        text = { Text(text = "Enter the number of LED control chips (not the total LED count).\n" +
                                "Example: For a 60 LED strip, where 1 chip controls 3 LEDs, enter 20 (60÷3)") },
                        confirmButton = {
                            TextButton(onClick = { showDialog = false }) { Text("Okay") }
                        },
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        onClick = { onDismissRequest() },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text("Dismiss")
                    }
                    TextButton(
                        onClick =  {
                            if (ledStrip.numberOfTotalLeds <= 0) {
                                showWarningDialog = true
                            } else if (isEdit) {
                                editLedStrip(ledStrip.id)
                                updateIsEdit(false)
                                onDismissRequest()
                            } else {
                                addLedStripToList()
                                onDismissRequest()
                            }
                        } ,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text("Confirm")
                    }
                }
                if (showWarningDialog) {
                    AlertDialog(
                        onDismissRequest = { showWarningDialog = false },
                        title = { Text("Warning") },
                        text = { Text("Number of LEDs can't be 0 or less.") },
                        confirmButton = {
                            TextButton(onClick = { showWarningDialog = false }) {
                                Text("OK")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddButton(
    button: Button,
    colorsList: List<HsvColor>,
    updateButtonName: (String) -> Unit,
    updateButtonDataPin: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    ledStripsList: List<LedStrip>,
    checkBoxSelectionChanged: (Int, Boolean) -> Unit,
    checkBoxSelectAll: (Boolean) -> Unit,
    setButtonAction: (ButtonAction) -> Unit,
    setButtonColor: (HsvColor) -> Unit,
    setButtonAnimationSpeed: (Int) -> Unit,
    addButtonToList: () -> Unit,
    updateButtonTime: (Int) -> Unit,
    updateIsEdit: (Boolean) -> Unit,
    isEdit: Boolean,
    editButton: (Int) -> Unit,
    setButtonType: (ButtonType) -> Unit,
    updateButtonAnimation: (LedAnimation) -> Unit,
    editRemotly: Boolean = false
) {
    var openDialogCheckBox by remember { mutableStateOf(false) }

    var scrollState = rememberScrollState()

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Choose button parameters",
                    modifier = Modifier.padding(16.dp),
                )
                OutlinedTextField(
                    value = button.name,
                    onValueChange = { updateButtonName(it) },
                    label = { Text("Name") }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select type")
                    Spacer(modifier = Modifier.width(16.dp))
                    ListItemPicker(
                        label = { it.toString() },
                        value = button.type,
                        onValueChange = {
                            setButtonType(it)
                        },
                        list = ButtonType.entries
                    )
                }
                if (!editRemotly) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Select port number")
                        Spacer(modifier = Modifier.width(16.dp))
                        NumberPicker(
                            value = button.dataPin,
                            range = 0..32,
                            onValueChange = {
                                updateButtonDataPin(it)
                            }
                        )
                    }
                }
                Button(
                    onClick = { openDialogCheckBox = true }
                ) {
                    Text("Choose Led Strips")
                }
                if (openDialogCheckBox){
                    CheckBoxList(
                        items = ledStripsList,
                        selectedItems = button.ledIdList,
                        checkBoxSelectionChanged = checkBoxSelectionChanged,
                        checkBoxSelectAll = checkBoxSelectAll,
                        onDismissRequest = { openDialogCheckBox = false }
                    )
                }
//                onItemSelectionChanged = { ledStrip, isChecked ->
//                    if (isChecked) {
//                        if (!selectedItems.contains(ledStrip)) {
//                            selectedItems.add(ledStrip)
//                        }
//                    } else {
//                        selectedItems.remove(ledStrip)
//                    }
//                },
//                onSelectAll = { selectAll ->
//                    selectedItems.clear()
//                    if (selectAll) {
//                        selectedItems.addAll(sampleLedStrips)
//                    }
//                },
                //action
                // zapal kolor, toggle animacja
                // jezeli static to kolor jezeli animacja to czas
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select action")
                    Spacer(modifier = Modifier.width(16.dp))
                    ListItemPicker(
                        label = { it.toString() },
                        value = button.action,
                        onValueChange = {
                            setButtonAction(it)
                        },
                        list = ButtonAction.entries
                    )
                }
                if(button.action == ButtonAction.COLOR) {
                    //choose color
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        colorsList.forEach {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = it.toColor(),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = if (it == button.color)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            Color.Transparent,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        setButtonColor(it)
                                    }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Set time(0=infinite)")
                        Spacer(modifier = Modifier.width(16.dp))
                        NumberPicker(
                            value = button.time,
                            range = 0..100,
                            onValueChange = {
                                updateButtonTime(it)
                            }
                        )
                    }
                } else if (button.action == ButtonAction.ANIMATION) {
                    //set time
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Animation type")
                        Spacer(modifier = Modifier.width(16.dp))
                        ListItemPicker(
                            label = { it.toString() },
                            value = button.animation,
                            onValueChange = {
                                updateButtonAnimation(it)
                            },
//                            list = LedAnimation.entries
                            list = LedAnimation.entries.filterNot { it == LedAnimation.STATIC }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Set time(0=infinite)")
                        Spacer(modifier = Modifier.width(16.dp))
                        NumberPicker(
                            value = button.time,
                            range = 0..100,
                            onValueChange = {
                                updateButtonTime(it)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        onClick = { onDismissRequest() },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text("Dismiss")
                    }
                    TextButton(
                        onClick =  {
                            if (isEdit) {
                                editButton(button.id)
                                updateIsEdit(false)
                                onDismissRequest()
                            } else {
                                addButtonToList()
                                onDismissRequest()
                            }
                        } ,
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}

// wysakujacy ekran z lista tak samo wyskakujacy ekran z akcja i tak samo z kolorem

@Composable
fun CheckBoxList(
    title: String = "Select Items",
    items: List<LedStrip>,
    selectedItems: List<Int>,
    checkBoxSelectionChanged: (Int, Boolean) -> Unit,
    checkBoxSelectAll: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
) {
    // Calculate if all items are selected
    val allSelected = items.isNotEmpty() && items.size == selectedItems.size

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier.wrapContentHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Title
                Text(
                    text = title,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )

                // Scrollable list with checkboxes
                Box(
                    modifier = Modifier
                        .height(250.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    ) {
                        // Select All option
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = allSelected,
                                    onCheckedChange = { isChecked ->
                                        checkBoxSelectAll(isChecked)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Select All",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }

                        // Individual items
                        items(items) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = selectedItems.contains(item.id),
                                    onCheckedChange = { isChecked ->
                                        checkBoxSelectionChanged(item.id, isChecked)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(
                        onClick = { onDismissRequest() },
                        modifier = Modifier.padding(8.dp),
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

//@Composable
//fun LedStripList(
//    ledStrips: List<LedStrip>,
//    onEditLedStrip: (LedStrip) -> Unit = {},
//    onDeleteLedStrip: (LedStrip) -> Unit = {}
//) {
//    LazyColumn {
//        items(ledStrips) { ledStrip ->
//            LedStripListItem(
//                ledStrip = ledStrip,
//                onEditClick = { onEditLedStrip(ledStrip) },
//                onDeleteClick = { onDeleteLedStrip(ledStrip) }
//            )
////            Divider(modifier = Modifier.padding(horizontal = 16.dp))
//        }
//    }
//}
@Composable
fun FixedHeightLedStripList(
    ledStrips: List<LedStrip>,
    onEditLedStrip: (LedStrip) -> Unit,
    onDeleteLedStrip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 8.dp)
//            .verticalScroll(rememberScrollState())
    ) {
        ledStrips.forEach { ledStrip ->
            LedStripListItem(
                ledStrip = ledStrip,
                onEditClick = { onEditLedStrip(ledStrip) },
                onDeleteClick = { onDeleteLedStrip(ledStrip.id) }
            )
        }
    }
}

@Composable
fun LedStripListItem(
    ledStrip: LedStrip,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LED strip information
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = ledStrip.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Type: ${ledStrip.ledType}, Pin: ${ledStrip.dataPin}, LEDs: ${ledStrip.numberOfTotalLeds}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Order: ${ledStrip.ledOrder}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Action buttons
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit LED Strip"
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete LED Strip"
                    )
                }
            }
        }
    }
}

//@Composable
//fun ButtonList(
//    buttons: List<Button>,
//    onEditButton: (Button) -> Unit = {},
//    onDeleteButton: (Button) -> Unit = {}
//) {
//    LazyColumn {
//        items(buttons) { button ->
//            ButtonListItem(
//                button = button,
//                onEditClick = { onEditButton(button) },
//                onDeleteClick = { onDeleteButton(button) }
//            )
////            Divider(modifier = Modifier.padding(horizontal = 16.dp))
//        }
//    }
//}
@Composable
fun FixedHeightButtonList(
    buttons: List<Button>,
    onEditButton: (Button) -> Unit,
    onDeleteButton: (Int) -> Unit,
    deleteOption: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 8.dp)
//            .verticalScroll(rememberScrollState())
    ) {
        buttons.forEach { button ->
            ButtonListItem(
                button = button,
                onEditClick = { onEditButton(button) },
                onDeleteClick = { onDeleteButton(button.id) },
                deleteOption = deleteOption
            )
        }
    }
}

@Composable
fun ButtonListItem(
    button: Button,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    deleteOption: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Button information
            Column(
                modifier = Modifier.weight(1f)
            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
                    Text(
                        text = button.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // If action is COLOR, show the color preview
//                    if (button.action == ButtonAction.COLOR) {
//                        Surface(
//                            modifier = Modifier
//                                .padding(start = 8.dp)
//                                .size(16.dp),
//                            shape = CircleShape,
//                            color = button.color.toColor()
//                        ) {}
//                    }
//                }

                Text(
                    text = "Pin: ${button.dataPin}, Action: ${button.action}",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Show additional info based on action type
                when (button.action) {
                    ButtonAction.COLOR -> {
                        Row {
                            Text(
                                //                            text = "Color: R=${button.color.toColor().red.toInt()}, G=${button.color.toColor().green.toInt()}, B=${button.color.toColor().blue.toInt()}",
                                text = "Color:",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Surface(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(16.dp),
                                shape = CircleShape,
                                color = button.color.toColor()
                            ) {}
                            Text(
                                text = "Time: ${button.time}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
//                    ButtonAction.ANIMATION -> {
//                        Text(
//                            text = "Animation: ${button.animation}, Speed: ${button.animation.speed}",
//                            style = MaterialTheme.typography.bodySmall
//                        )
//                    }
                    else -> {}
                }

                // Show controlled LED strips if available
                if (button.ledIdList.isNotEmpty()) {
                    Text(
                        text = "Controls ${button.ledIdList.size} LED strips: ${button.ledIdList.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Action buttons
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Button"
                    )
                }
                if (deleteOption) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Button"
                        )
                    }
                }
            }
        }
    }
}