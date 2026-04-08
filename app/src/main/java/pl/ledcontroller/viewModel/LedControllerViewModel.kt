package pl.ledcontroller.viewModel

//import androidx.compose.runtime.*
import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.godaddy.android.colorpicker.HsvColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.ledcontroller.ble.BLEManager
import pl.ledcontroller.data.LedControllerDatabase
import pl.ledcontroller.data.mapper.toDomainModel
import pl.ledcontroller.data.mapper.toEntity
import pl.ledcontroller.data.repository.ButtonRepository
import pl.ledcontroller.data.repository.LedStripRepository
import pl.ledcontroller.espCode.CodeGenerator
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.hardware.ButtonType
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.state.LedControllerUiState
import pl.ledcontroller.led.LedTypes
import pl.ledcontroller.led.LedOrder
import pl.ledcontroller.led.LedStrip
import kotlin.compareTo

class LedControllerViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LedControllerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LedControllerViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class LedControllerViewModel(application: Application) : ViewModel() {
    private val _uiState = MutableStateFlow(LedControllerUiState())
    val uiState: StateFlow<LedControllerUiState> = _uiState.asStateFlow()

    private val database = LedControllerDatabase.getDatabase(application)
    private val ledStripRepository = LedStripRepository(database.ledStripDao())
    private val buttonRepository = ButtonRepository(database.buttonDao())

    init {
        loadDataFromDatabase()// dlaczego wywoluje sie przy powrocie do home screen
    }

    private fun loadDataFromDatabase() {
        viewModelScope.launch {
            // Pobierz wszystkie paski LED z bazy danych
            ledStripRepository.allLedStrips.collectLatest { entities ->
                val ledStrips = entities.map { it.toDomainModel() }
                _uiState.update { currentState ->
                    Log.e("ViewModel", "DB")
                    currentState.copy(
                        ledStripsList = ledStrips,
                        // Jeśli mamy jakiś pasek LED, ustaw go jako aktualny
//                        ledStrip = ledStrips.firstOrNull() ?: currentState.ledStrip
                    )

                }
            }
        }

        viewModelScope.launch {
            // Pobierz wszystkie przyciski z bazy danych
            buttonRepository.allButtons.collectLatest { entities ->
                val buttons = entities.map { it.toDomainModel() }
                _uiState.update { currentState ->
                    currentState.copy(
                        buttonsList = buttons,
                        // Jeśli mamy jakiś przycisk, ustaw go jako aktualny
//                        button = buttons.firstOrNull() ?: currentState.button
                    )
                }
            }
        }
    }

//    val devices by bleManager.scannedDevices.collectAsState()
//    val connectionState by bleManager.connectionState.collectAsState()
//    val isScanning by bleManager.isScanning.collectAsState()
//    val receivedMessage by bleManager.receivedMessage.collectAsState()

    fun deleteLedStrip(id: Int) {
        _uiState.update { currentState ->
            updateCurrentLedStrip(currentState.ledStripsList.filter { it.id == id }.first())
            val updatedList = currentState.ledStripsList.filter { it.id != id }
            currentState.copy(ledStripsList = updatedList)
        }
//        updateLedStripIdBeforeGenerateCode()//test
        dbDeleteCurrentLedStrip()
    }

    fun editLedStrip(id: Int) {
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == id) {
                    currentState.ledStrip.copy()
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
    }

    fun updateIsEdit(isEdit: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(isEdit = isEdit)
        }
    }

    fun updateLedStripId(id: Int) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(id = id)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripName(name: String) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(name = name)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripLedType(ledType: LedTypes) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(ledType = ledType)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripDataPin(dataPin: Int) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(dataPin = dataPin)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripLedOrder(ledOrder: LedOrder) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(ledOrder = ledOrder)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripNumberOfTotalLeds(numberOfTotalLeds: Int) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(numberOfTotalLeds = numberOfTotalLeds, numberOfActiveLeds = numberOfTotalLeds)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateLedStripHsvColor(color: HsvColor) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(hsvColor = color)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateNumberOfActiveLeds(numberOfActiveLeds: Int) {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }

    fun updateCurrentLedStripId(currentLedStripId: Int) {
        _uiState.update { currentState ->
            currentState.copy(currentLedStripId = currentLedStripId)
        }
    }

    fun updateLedStripNumberOfTotalLeds(ledStripNumberOfLedsText: String) {
        if (ledStripNumberOfLedsText.isEmpty()) updateLedStripNumberOfTotalLeds(0)
        when (ledStripNumberOfLedsText.toIntOrNull()) {
            null -> return
            else -> updateLedStripNumberOfTotalLeds(ledStripNumberOfLedsText.toInt()) // new value
        }
    }

    fun addColorToList(color: HsvColor) {
        _uiState.update { currentState ->
            val updatedColorsList = listOf(color) + currentState.colorsList.take(7)
            currentState.copy(colorsList = updatedColorsList)
        }
    }

    fun updateLedStripId() {
        _uiState.update { currentState ->
            val maxId = if (currentState.ledStripsList.isEmpty()) 0 else currentState.ledStripsList.maxOf { it.id } + 1
            val updatedLedStrip = currentState.ledStrip.copy(id = maxId)
            currentState.copy(ledStrip = updatedLedStrip)

        }
    }

    fun addLedStripToList() {
        _uiState.update { currentState ->
            updateLedStripId()
            val newLedStrip = currentState.ledStrip.copy()
            currentState.copy(ledStripsList = currentState.ledStripsList + newLedStrip)
        }
        dbInsertCurrentLedStrip()
    }

    fun updateCurrentLedStrip(strip: LedStrip) {
        _uiState.update { currentState ->
            currentState.copy(ledStrip = strip.copy())
        }
    }

    fun setHsvColor(hsvColor: HsvColor, bleManager: BLEManager) {
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip == currentState.ledStrip) {
                    existingStrip.copy(hsvColor = hsvColor)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        updateLedStripHsvColor(hsvColor)
        bleManager.sendLedConfig(uiState.value.ledStrip)
    }

    fun setHsvColorId(hsvColor: HsvColor, bleManager: BLEManager) {
        _uiState.update { currentState ->
            Log.e("ViewModel", "HSV " + "${currentState.currentLedStripId}")
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == currentState.currentLedStripId) {
                    existingStrip.copy(hsvColor = hsvColor, animation = LedAnimation.STATIC, isOn = true)
                } else {
                    existingStrip
                }
            }
            Log.e("ViewModel", "HSV" + updatedList.toString())
            currentState.copy(ledStripsList = updatedList)
        }
        Log.e("ViewModel", "HSV" + uiState.value.ledStripsList.toString())
        bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
//        dbUpdateLedStrip(uiState.value.ledStripsList[uiState.value.currentLedStripId])
    }

    fun setNumberOfActiveLedsId(numberOfActiveLeds: Int, bleManager: BLEManager) {
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == currentState.currentLedStripId) {
                    existingStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
    }

    fun setAnimationId(animation: LedAnimation, bleManager: BLEManager) {
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == currentState.currentLedStripId) {
                    existingStrip.copy(animation = animation)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        if (animation == LedAnimation.STATIC) {
            bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
        } else {
            bleManager.sendAnimation(uiState.value.ledStripsList[uiState.value.currentLedStripId])
        }
    }

    fun setNumberOfActiveLeds(numberOfActiveLeds: Int) {
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip == currentState.ledStrip) {
                    existingStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        updateNumberOfActiveLeds(numberOfActiveLeds)
    }

    fun toggleLedList(strip: LedStrip) {
        updateCurrentLedStrip(strip)
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip == strip) {
                    existingStrip.copy(isOn = !existingStrip.isOn)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        toggleLed()
    }

    fun toggleLedListId(id: Int) {
        _uiState.update { currentState ->
            Log.e("ViewModel", "1isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == id) {
                    existingStrip.copy(isOn = !existingStrip.isOn)
                } else {
                    existingStrip
                }
            }
            Log.e("ViewModel", "2isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            Log.e("ViewModel", "3isOn - ${updatedList[id].isOn} - ${updatedList[id].id}")
            currentState.copy(ledStripsList = updatedList)
        }
    }

    fun toggleLedListId(id: Int, onComplete: (LedStrip) -> Unit) {
//        updateCurrentLedStrip(strip)
        _uiState.update { currentState ->
            Log.e("ViewModel", "1isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == id) {
                    existingStrip.copy(isOn = !existingStrip.isOn)
                } else {
                    existingStrip
                }
            }
            Log.e("ViewModel", "2isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            Log.e("ViewModel", "3isOn - ${updatedList[id].isOn} - ${updatedList[id].id}")
            currentState.copy(ledStripsList = updatedList)
        }
//        toggleLed()
        Log.e("ViewModel", "4isOn - ${uiState.value.ledStripsList[id].isOn} - ${uiState.value.ledStripsList[id].id}")
        onComplete(uiState.value.ledStripsList[id])
    }
    fun toggleLedListId(id: Int, bleManager: BLEManager) {
//        updateCurrentLedStrip(strip)
        _uiState.update { currentState ->
            Log.e("ViewModel", "1isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip.id == id) {
                    existingStrip.copy(isOn = !existingStrip.isOn)
                } else {
                    existingStrip
                }
            }
            Log.e("ViewModel", "2isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
            Log.e("ViewModel", "3isOn - ${updatedList[id].isOn} - ${updatedList[id].id}")
            currentState.copy(ledStripsList = updatedList)
        }
//        toggleLed()
        Log.e("ViewModel", "4isOn - ${uiState.value.ledStripsList[id].isOn} - ${uiState.value.ledStripsList[id].id}")
        bleManager.sendLedConfig(uiState.value.ledStripsList[id])
    }

    fun toggleLedList(strip: LedStrip, onComplete: (LedStrip) -> Unit) {
        updateCurrentLedStrip(strip)
        _uiState.update { currentState ->
            val updatedList = currentState.ledStripsList.map { existingStrip ->
                if (existingStrip == strip) {
                    existingStrip.copy(isOn = !existingStrip.isOn)
                } else {
                    existingStrip
                }
            }
            currentState.copy(ledStripsList = updatedList)
        }
        toggleLed()
//        onComplete(strip)
    }

    fun toggleLed() {
        _uiState.update { currentState ->
            val updatedLedStrip = currentState.ledStrip.copy(isOn = !currentState.ledStrip.isOn)
            Log.e("ViewModel", "TOGGLE")
            currentState.copy(ledStrip = updatedLedStrip)
        }
    }


//    fun updateLedStripId(ledStripId: Int) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripId = ledStripId)
//        }
//    }
//
//    fun updateLedStripName(ledStripName: String) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripName = ledStripName)
//        }
//    }
//
//    fun updateLedStripLedType(ledStripLedType: LedTypes) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripLedType = ledStripLedType)
//        }
//    }
//
//    fun updateLedStripDataPin(ledStripDataPin: Int) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripDataPin = ledStripDataPin)
//        }
//    }
//
//    fun updateLedStripLedOrder(ledStripLedOrder: LedOrder) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripLedOrder = ledStripLedOrder)
//        }
//    }
//
//    fun updateLedStripNumberOfLeds(ledStripNumberOfLeds: String) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStripNumberOfLeds = ledStripNumberOfLeds)
//        }
//    }

    fun updateLedStripIdBeforeGenerateCode() {
        _uiState.update { currentState ->
            val reindexedList = currentState.ledStripsList.mapIndexed { index, ledStrip -> ledStrip.copy(id = index) }
            currentState.copy(ledStripsList = reindexedList)
        }
    }
    fun updateButtonIdBeforeGenerateCode() {
        _uiState.update { currentState ->
            val reindexedList = currentState.buttonsList.mapIndexed { index, button -> button.copy(id = index) }
            currentState.copy(buttonsList = reindexedList)
        }
    }

//    fun generateCode() {
//        updateLedStripIdBeforeGenerateCode()
//        _uiState.update { currentState ->
//            val generatedCode = CodeGenerator.generateBLEServerCode(
//
//            )
//            currentState.copy(generatedCode = generatedCode)
//        }
//    }

//    fun saveToFile(context: Context): Boolean {
//        if (generatedCode.isEmpty()) {
//            generateCode()
//        }
//        return ESP32CodeGenerator.saveCodeToFile(context, generatedCode, deviceName) != null
//    }
//
//    fun shareCodeAsText(context: Context) {
//        if (generatedCode.isEmpty()) {
//            generateCode()
//        }
//        ESP32CodeGenerator.shareCodeAsText(context, generatedCode, deviceName)
//    }
//
//    fun shareCodeAsFile(context: Context) {
//        if (generatedCode.isEmpty()) {
//            generateCode()
//        }
//        ESP32CodeGenerator.shareCodeAsFile(context, generatedCode, deviceName)
//    }
    // ALL
    fun setHsvColorAll(hsvColor: HsvColor, bleManager: BLEManager) {
        setIsOn()
        _uiState.update { currentState ->
            currentState.copy(colorAll = hsvColor)
        }
        bleManager.sendAllLedConfig(hsvColor)
    }

    fun setAnimationAll(animation: LedAnimation, bleManager: BLEManager) {
        setIsOn()
        _uiState.update { currentState ->
            currentState.copy(animationAll = animation)
        }
        bleManager.sendAllLedConfig(animation)
    }

    fun setIsOn() {
        if (!uiState.value.isOnAll)
        _uiState.update { currentState ->
            currentState.copy(isOnAll = !currentState.isOnAll)
        }
    }

    fun toggleLedAllAndSend(bleManager: BLEManager) {
        _uiState.update { currentState ->
            currentState.copy(isOnAll = !currentState.isOnAll)
        }
        if (!uiState.value.isOnAll) {
            bleManager.switchOffAll()
        } else if (uiState.value.previousColor) {
            bleManager.sendAllLedConfig(uiState.value.colorAll)
        } else {
            bleManager.sendAllLedConfig(uiState.value.animationAll)
        }
    }

    // BUTTON
    fun deleteButton(id: Int) {
        _uiState.update { currentState ->
            val updatedList = currentState.buttonsList.filter { it.id != id }
            currentState.copy(buttonsList = updatedList)
        }
//        updateLedStripIdBeforeGenerateCode()//test
        dbDeleteCurrentButton()
    }

    fun editButton(id: Int) {
        _uiState.update { currentState ->
            val updatedList = currentState.buttonsList.map { existingbutton ->
                if (existingbutton.id == id) {
                    currentState.button.copy()
                } else {
                    existingbutton
                }
            }
            currentState.copy(buttonsList = updatedList)
        }
        dbUpdateCurrentButton()
    }

    fun editButtonAndSend(id: Int, bleManager: BLEManager) {
        editButton(id)
        bleManager.sendButtonConfig(uiState.value.buttonsList[id])
//        bleManager.sendButtonLedList(uiState.value.buttonsList[id].ledIdList, uiState.value.buttonsList[id].id)
    }

    fun updateButtonId() {
        _uiState.update { currentState ->
            val maxId = if (currentState.buttonsList.isEmpty()) 0 else currentState.buttonsList.maxOf { it.id } + 1
            val updatedButton = currentState.button.copy(id = maxId)
            currentState.copy(button = updatedButton)
        }
    }

    fun addButtonToList() {
        updateButtonId()
        _uiState.update { currentState ->
            val newButton = currentState.button.copy()
            currentState.copy(buttonsList = currentState.buttonsList + newButton)
        }
        dbInsertCurrentButton()
    }

    fun updateCurrentButton(button: Button) {
        _uiState.update { currentState ->
            currentState.copy(button = button.copy())
        }
    }

    fun updateButtonName(name: String) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(name = name)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonDataPin(dataPin: Int) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(dataPin = dataPin)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonAction(action: ButtonAction) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(action = action)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonColor(color: HsvColor) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(color = color)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonAnimationSpeed(animationSpeed: Int) {
        _uiState.update { currentState ->
//            currentState.button.animation.setSpeed(animationSpeed)
            val updatedButton = currentState.button.copy(animation = currentState.button.animation)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonAnimation(animation: LedAnimation) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(animation = animation)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonType(type: ButtonType) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(type = type)
            currentState.copy(button = updatedButton)
        }
    }

    fun updateButtonTime(time: Int) {
        _uiState.update { currentState ->
            val updatedButton = currentState.button.copy(time = time)
            currentState.copy(button = updatedButton)
        }
    }

    fun buttonCheckBoxSelectionChanged(id: Int, isChecked: Boolean) {
        _uiState.update { currentState ->
            val updatedList = currentState.button.ledIdList.toMutableList()
            if (isChecked) {
                if (!currentState.button.ledIdList.contains(id)) {
                    updatedList.add(id)
                }
            } else {
                updatedList.remove(id)
            }
            val updatedButton = currentState.button.copy(ledIdList = updatedList)
            currentState.copy(button = updatedButton)
        }
    }

    fun buttonCheckBoxSelectAll(selectAll: Boolean) {
        _uiState.update { currentState ->
            var updatedList = emptyList<Int>()
            if (selectAll) {
                updatedList = currentState.ledStripsList.map { it.id }
            }
            val updatedButton = currentState.button.copy(ledIdList = updatedList)
            currentState.copy(button = updatedButton)
        }
    }

    //Data Base
    fun dbInsertCurrentLedStrip() {
        viewModelScope.launch {
            val currentLedStrip = uiState.value.ledStrip
            ledStripRepository.insert(currentLedStrip.toEntity())
        }
    }
    fun dbUpdateLedStrip(ledStrip: LedStrip) {
        viewModelScope.launch {
            ledStripRepository.update(ledStrip.toEntity())
        }
    }

    fun dbDeleteCurrentLedStrip() {
        viewModelScope.launch {
            val currentLedStrip = uiState.value.ledStrip
            ledStripRepository.delete(currentLedStrip.toEntity())
        }
    }

    fun dbInsertCurrentButton() {
        viewModelScope.launch {
            val currentButton = uiState.value.button
            buttonRepository.insert(currentButton.toEntity())
        }
    }

    fun dbUpdateCurrentButton() {
        viewModelScope.launch {
            val currentButton = uiState.value.button
            buttonRepository.update(currentButton.toEntity())
        }
    }

    fun dbDeleteCurrentButton() {
        viewModelScope.launch {
            val currentButton = uiState.value.button
            buttonRepository.delete(currentButton.toEntity())
        }
    }

    fun resetUiState() {
        _uiState.value = LedControllerUiState()
    }

    fun clearAllData() {
        viewModelScope.launch {
            ledStripRepository.deleteAll()
            buttonRepository.deleteAll()
            resetUiState()
        }
    }

    fun connectToController(bleManager: BLEManager): Boolean {
        bleManager.attemptAutoConnect()
        return false
    }

    fun resetGuideStep(hardware: Boolean) {
        _uiState.update { currentState ->
            if (hardware) {
                currentState.copy(hardwareGuideStep = 0)
            } else {
                currentState.copy(softwareGuideStep = 0)
            }
        }
    }

    fun addGuideStep(hardware: Boolean) {
        _uiState.update { currentState ->
            if (hardware) {
                currentState.copy(hardwareGuideStep = uiState.value.hardwareGuideStep + 1)
            } else {
                currentState.copy(softwareGuideStep = uiState.value.softwareGuideStep + 1)
            }
        }
    }

    fun minusGuideStep(hardware: Boolean) {
        if (hardware && uiState.value.hardwareGuideStep > 0) {
            _uiState.update { currentState ->
                currentState.copy(hardwareGuideStep = uiState.value.hardwareGuideStep - 1)
            }
        } else if (!hardware && uiState.value.softwareGuideStep > 0) {
            _uiState.update { currentState ->
                currentState.copy(softwareGuideStep = uiState.value.softwareGuideStep - 1)
            }
        }
    }
}