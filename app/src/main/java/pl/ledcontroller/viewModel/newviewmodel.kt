//package pl.ledcontroller
//
//import android.app.Application
//import android.util.Log
//import androidx.compose.ui.graphics.Color
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.viewModelScope
//import com.godaddy.android.colorpicker.HsvColor
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.collectLatest
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//import pl.ledcontroller.data.LedControllerDatabase
//import pl.ledcontroller.data.mapper.toDomainModel
//import pl.ledcontroller.data.mapper.toEntity
//import pl.ledcontroller.data.repository.ButtonRepository
//import pl.ledcontroller.data.repository.LedStripRepository
//import pl.ledcontroller.hardware.Button
//import pl.ledcontroller.hardware.ButtonAction
//import pl.ledcontroller.led.LedAnimation
//import pl.ledcontroller.led.LedOrder
//import pl.ledcontroller.led.LedStrip
//import pl.ledcontroller.led.LedTypes
//import pl.ledcontroller.state.LedControllerUiState
//
//class LedControllerViewModel(application: Application) : AndroidViewModel(application) {
//    private val _uiState = MutableStateFlow(LedControllerUiState())
//    val uiState: StateFlow<LedControllerUiState> = _uiState.asStateFlow()
//
//    private val database = LedControllerDatabase.getDatabase(application)
//    private val ledStripRepository = LedStripRepository(database.ledStripDao())
//    private val buttonRepository = ButtonRepository(database.buttonDao())
//
//    init {
//        loadDataFromDatabase()
//    }
//
//    private fun loadDataFromDatabase() {
//        viewModelScope.launch {
//            // Pobierz wszystkie paski LED z bazy danych
//            ledStripRepository.allLedStrips.collectLatest { entities ->
//                val ledStrips = entities.map { it.toDomainModel() }
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        ledStripsList = ledStrips,
//                        // Jeśli mamy jakiś pasek LED, ustaw go jako aktualny
//                        ledStrip = ledStrips.firstOrNull() ?: currentState.ledStrip
//                    )
//                }
//            }
//        }
//
//        viewModelScope.launch {
//            // Pobierz wszystkie przyciski z bazy danych
//            buttonRepository.allButtons.collectLatest { entities ->
//                val buttons = entities.map { it.toDomainModel() }
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        buttonsList = buttons,
//                        // Jeśli mamy jakiś przycisk, ustaw go jako aktualny
//                        button = buttons.firstOrNull() ?: currentState.button
//                    )
//                }
//            }
//        }
//    }
//
//    private fun saveLedStripToDatabase() {
//        viewModelScope.launch {
//            val currentLedStrip = uiState.value.ledStrip
//            if (currentLedStrip.id == 0) {
//                // Nowy pasek LED - wstaw
//                val newId = ledStripRepository.insert(currentLedStrip.toEntity())
//                updateLedStripId(newId.toInt())
//            } else {
//                // Istniejący pasek LED - aktualizuj
//                ledStripRepository.update(currentLedStrip.toEntity())
//            }
//        }
//    }
//
//    private fun saveButtonToDatabase() {
//        viewModelScope.launch {
//            val currentButton = uiState.value.button
//            if (currentButton.id == 0) {
//                // Nowy przycisk - wstaw
//                val newId = buttonRepository.insert(currentButton.toEntity())
//                _uiState.update { it.copy(button = it.button.copy(id = newId.toInt())) }
//            } else {
//                // Istniejący przycisk - aktualizuj
//                buttonRepository.update(currentButton.toEntity())
//            }
//        }
//    }
//
//    fun updateLedStripId(id: Int) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(id = id)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//    }
//
//    fun updateLedStripName(name: String) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(name = name)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateLedStripLedType(ledType: LedTypes) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(ledType = ledType)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateLedStripDataPin(dataPin: Int) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(dataPin = dataPin)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateLedStripLedOrder(ledOrder: LedOrder) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(ledOrder = ledOrder)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateLedStripNumberOfTotalLeds(numberOfTotalLeds: Int) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(
//                numberOfTotalLeds = numberOfTotalLeds,
//                numberOfActiveLeds = numberOfTotalLeds
//            )
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateLedStripHsvColor(color: HsvColor) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(hsvColor = color)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateNumberOfActiveLeds(numberOfActiveLeds: Int) {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun updateCurrentLedStripId(currentLedStripId: Int) {
//        _uiState.update { currentState ->
//            currentState.copy(currentLedStripId = currentLedStripId)
//        }
//        // Pobierz pasek LED o danym ID z bazy i ustaw go jako aktualny
//        viewModelScope.launch {
//            val ledStrip = ledStripRepository.getById(currentLedStripId)?.toDomainModel()
//            ledStrip?.let { updateCurrentLedStrip(it) }
//        }
//    }
//
//    fun updateLedStripNumberOfTotalLeds(ledStripNumberOfLedsText: String) {
//        if (ledStripNumberOfLedsText.isEmpty()) updateLedStripNumberOfTotalLeds(0)
//        when (ledStripNumberOfLedsText.toIntOrNull()) {
//            null -> return
//            else -> updateLedStripNumberOfTotalLeds(ledStripNumberOfLedsText.toInt())
//        }
//    }
//
//    fun addColorToList(color: HsvColor) {
//        _uiState.update { currentState ->
//            val updatedColorsList = listOf(color) + currentState.colorsList.take(7)
//            currentState.copy(colorsList = updatedColorsList)
//        }
//    }
//
//    fun addLedStripToList() {
//        viewModelScope.launch {
//            val newStrip = _uiState.value.ledStrip.copy(id = 0)
//            val newId = ledStripRepository.insert(newStrip.toEntity())
//            val updatedStrip = newStrip.copy(id = newId.toInt())
//
//            _uiState.update { currentState ->
//                currentState.copy(
//                    ledStrip = updatedStrip,
//                    ledStripsList = currentState.ledStripsList + updatedStrip
//                )
//            }
//        }
//    }
//
//    fun updateCurrentLedStrip(strip: LedStrip) {
//        _uiState.update { currentState ->
//            currentState.copy(ledStrip = strip.copy())
//        }
//    }
//
//    fun setHsvColor(hsvColor: HsvColor, bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip == currentState.ledStrip) {
//                    existingStrip.copy(hsvColor = hsvColor)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        updateLedStripHsvColor(hsvColor)
//        bleManager.sendLedConfig(uiState.value.ledStrip)
//
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun setHsvColorId(hsvColor: HsvColor, bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip.id == currentState.currentLedStripId) {
//                    existingStrip.copy(hsvColor = hsvColor)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            val strip = uiState.value.ledStripsList[uiState.value.currentLedStripId]
//            ledStripRepository.update(strip.toEntity())
//        }
//    }
//
//    fun setNumberOfActiveLedsId(numberOfActiveLeds: Int, bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip.id == currentState.currentLedStripId) {
//                    existingStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            val strip = uiState.value.ledStripsList[uiState.value.currentLedStripId]
//            ledStripRepository.update(strip.toEntity())
//        }
//    }
//
//    fun setAnimationId(animation: LedAnimation, bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip.id == currentState.currentLedStripId) {
//                    existingStrip.copy(animation = animation)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        bleManager.sendLedConfig(uiState.value.ledStripsList[uiState.value.currentLedStripId])
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            val strip = uiState.value.ledStripsList[uiState.value.currentLedStripId]
//            ledStripRepository.update(strip.toEntity())
//        }
//    }
//
//    fun setNumberOfActiveLeds(numberOfActiveLeds: Int) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip == currentState.ledStrip) {
//                    existingStrip.copy(numberOfActiveLeds = numberOfActiveLeds)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        updateNumberOfActiveLeds(numberOfActiveLeds)
//
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun toggleLedList(strip: LedStrip) {
//        updateCurrentLedStrip(strip)
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip == strip) {
//                    existingStrip.copy(isOn = !existingStrip.isOn)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        toggleLed()
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            ledStripRepository.update(uiState.value.ledStrip.toEntity())
//        }
//    }
//
//    fun toggleLedListId(id: Int, onComplete: (LedStrip) -> Unit) {
//        _uiState.update { currentState ->
//            Log.e("ViewModel", "1isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip.id == id) {
//                    existingStrip.copy(isOn = !existingStrip.isOn)
//                } else {
//                    existingStrip
//                }
//            }
//            Log.e("ViewModel", "2isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
//            Log.e("ViewModel", "3isOn - ${updatedList[id].isOn} - ${updatedList[id].id}")
//            currentState.copy(ledStripsList = updatedList)
//        }
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            val strip = _uiState.value.ledStripsList.find { it.id == id }
//            strip?.let {
//                ledStripRepository.update(it.toEntity())
//                Log.e("ViewModel", "4isOn - ${_uiState.value.ledStripsList[id].isOn} - ${_uiState.value.ledStripsList[id].id}")
//                onComplete(_uiState.value.ledStripsList[id])
//            }
//        }
//    }
//
//    fun toggleLedListId(id: Int, bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            Log.e("ViewModel", "1isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip.id == id) {
//                    existingStrip.copy(isOn = !existingStrip.isOn)
//                } else {
//                    existingStrip
//                }
//            }
//            Log.e("ViewModel", "2isOn - ${currentState.ledStripsList[id].isOn} - ${currentState.ledStripsList[id].id}")
//            Log.e("ViewModel", "3isOn - ${updatedList[id].isOn} - ${updatedList[id].id}")
//            currentState.copy(ledStripsList = updatedList)
//        }
//
//        // Zapisz zmiany w bazie danych i wyślij przez BLE
//        viewModelScope.launch {
//            val strip = _uiState.value.ledStripsList.find { it.id == id }
//            strip?.let {
//                ledStripRepository.update(it.toEntity())
//                Log.e("ViewModel", "4isOn - ${_uiState.value.ledStripsList[id].isOn} - ${_uiState.value.ledStripsList[id].id}")
//                bleManager.sendLedConfig(_uiState.value.ledStripsList[id])
//            }
//        }
//    }
//
//    fun toggleLedList(strip: LedStrip, onComplete: (LedStrip) -> Unit) {
//        updateCurrentLedStrip(strip)
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { existingStrip ->
//                if (existingStrip == strip) {
//                    existingStrip.copy(isOn = !existingStrip.isOn)
//                } else {
//                    existingStrip
//                }
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//        toggleLed()
//
//        // Zapisz zmiany w bazie danych
//        viewModelScope.launch {
//            ledStripRepository.update(uiState.value.ledStrip.toEntity())
//            onComplete(uiState.value.ledStrip)
//        }
//    }
//
//    fun toggleLed() {
//        _uiState.update { currentState ->
//            val updatedLedStrip = currentState.ledStrip.copy(isOn = !currentState.ledStrip.isOn)
//            currentState.copy(ledStrip = updatedLedStrip)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveLedStripToDatabase()
//    }
//
//    fun generateCode() {
//        _uiState.update { currentState ->
//            val generatedCode = CodeGenerator.generateBLEServerCode()
//            currentState.copy(generatedCode = generatedCode)
//        }
//    }
//
//    // ALL
//    fun setHsvColorAll(hsvColor: HsvColor, bleManager: BLEManager) {
//        setIsOn()
//        _uiState.update { currentState ->
//            currentState.copy(colorAll = hsvColor, previousWasColor = true)
//        }
//        bleManager.sendAllLedConfig(hsvColor)
//
//        // Zaktualizuj wszystkie LED strips z nowym kolorem i zapisz w bazie danych
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { strip ->
//                strip.copy(hsvColor = hsvColor, isOn = true)
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//
//        // Zapisz zmiany wszystkich pasków LED w bazie danych
//        viewModelScope.launch {
//            uiState.value.ledStripsList.forEach { strip ->
//                ledStripRepository.update(strip.toEntity())
//            }
//        }
//    }
//
//    fun setAnimationAll(animation: LedAnimation, bleManager: BLEManager) {
//        setIsOn()
//        _uiState.update { currentState ->
//            currentState.copy(animationAll = animation, previousWasColor = false)
//        }
//        bleManager.sendAllLedConfig(animation)
//
//        // Zaktualizuj wszystkie LED strips z nową animacją i zapisz w bazie danych
//        _uiState.update { currentState ->
//            val updatedList = currentState.ledStripsList.map { strip ->
//                strip.copy(animation = animation, isOn = true)
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//
//        // Zapisz zmiany wszystkich pasków LED w bazie danych
//        viewModelScope.launch {
//            uiState.value.ledStripsList.forEach { strip ->
//                ledStripRepository.update(strip.toEntity())
//            }
//        }
//    }
//
//    fun setIsOn() {
//        if (!uiState.value.isOnAll)
//            _uiState.update { currentState ->
//                currentState.copy(isOnAll = !currentState.isOnAll)
//            }
//    }
//
//    fun toggleLedAllAndSend(bleManager: BLEManager) {
//        _uiState.update { currentState ->
//            currentState.copy(isOnAll = !currentState.isOnAll)
//        }
//
//        // Zaktualizuj stany wszystkich LED strips
//        _uiState.update { currentState ->
//            val newIsOn = currentState.isOnAll
//            val updatedList = currentState.ledStripsList.map { strip ->
//                strip.copy(isOn = newIsOn)
//            }
//            currentState.copy(ledStripsList = updatedList)
//        }
//
//        // Zapisz zmiany wszystkich pasków LED w bazie danych
//        viewModelScope.launch {
//            uiState.value.ledStripsList.forEach { strip ->
//                ledStripRepository.update(strip.toEntity())
//            }
//        }
//
//        if (!uiState.value.isOnAll) {
//            bleManager.switchOffAll()
//        } else if (uiState.value.previousWasColor) {
//            bleManager.sendAllLedConfig(uiState.value.colorAll)
//        } else {
//            bleManager.sendAllLedConfig(uiState.value.animationAll)
//        }
//    }
//
//    // BUTTON
//    fun addButtonToList() {
//        viewModelScope.launch {
//            val newButton = _uiState.value.button.copy(id = 0)
//            val newId = buttonRepository.insert(newButton.toEntity())
//            val updatedButton = newButton.copy(id = newId.toInt())
//
//            _uiState.update { currentState ->
//                currentState.copy(
//                    button = updatedButton,
//                    buttonsList = currentState.buttonsList + updatedButton
//                )
//            }
//        }
//    }
//
//    fun updateButtonName(name: String) {
//        _uiState.update { currentState ->
//            val updatedButton = currentState.button.copy(name = name)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun updateButtonDataPin(dataPin: Int) {
//        _uiState.update { currentState ->
//            val updatedButton = currentState.button.copy(dataPin = dataPin)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun updateButtonAction(action: ButtonAction) {
//        _uiState.update { currentState ->
//            val updatedButton = currentState.button.copy(action = action)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun updateButtonColor(color: HsvColor) {
//        _uiState.update { currentState ->
//            val updatedButton = currentState.button.copy(color = color)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun updateButtonAnimationSpeed(animationSpeed: Int) {
//        _uiState.update { currentState ->
//            currentState.button.animation.setSpeed(animationSpeed)
//            val updatedButton = currentState.button.copy(animation = currentState.button.animation)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun updateButtonAnimation(animation: LedAnimation) {
//        _uiState.update { currentState ->
//            val updatedButton = currentState.button.copy(animation = animation)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun buttonCheckBoxSelectionChanged(id: Int, isChecked: Boolean) {
//        _uiState.update { currentState ->
//            val updatedList = currentState.button.ledIdList.toMutableList()
//            if (isChecked) {
//                if (!currentState.button.ledIdList.contains(id)) {
//                    updatedList.add(id)
//                }
//            } else {
//                updatedList.remove(id)
//            }
//            val updatedButton = currentState.button.copy(ledIdList = updatedList)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    fun buttonCheckBoxSelectAll(selectAll: Boolean) {
//        _uiState.update { currentState ->
//            var updatedList = emptyList<Int>()
//            if (selectAll) {
//                updatedList = currentState.ledStripsList.map { it.id }
//            }
//            val updatedButton = currentState.button.copy(ledIdList = updatedList)
//            currentState.copy(button = updatedButton)
//        }
//
//        // Zapisz zmiany w bazie danych
//        saveButtonToDatabase()
//    }
//
//    // Funkcje do czyszczenia bazy danych
//    fun clearDatabase() {
//        viewModelScope.launch {
//            try {
//                // Usuń wszystkie paski LED z bazy danych
//                ledStripRepository.deleteAll()
//
//                // Usuń wszystkie przyciski z bazy danych
//                buttonRepository.deleteAll()
//
//                // Wyczyść również stan UI
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        ledStripsList = emptyList(),
//                        buttonsList = emptyList(),
//                        // Przywróć wartości domyślne dla aktualnego paska LED i przycisku
//                        ledStrip = LedStrip(
//                            id = 0,
//                            name = "Name",
//                            ledType = LedTypes.WS2812B,
//                            dataPin = 0,
//                            ledOrder = LedOrder.GRB,
//                            numberOfTotalLeds = 0,
//                            numberOfActiveLeds = 0,
//                            isOn = false
//                        ),
//                        button = Button(
//                            id = 0,
//                            name = "Name",
//                            dataPin = 0,
//                            ledIdList = emptyList(),
//                            isOn = false,
//                            time = 0,
//                            action = ButtonAction.TOGGLE,
//                            animation = LedAnimation.STATIC,
//                            color = HsvColor.from(Color.Black)
//                        )
//                    )
//                }
//
//                Log.d("ViewModel", "Baza danych została wyczyszczona")
//            } catch (e: Exception) {
//                Log.e("ViewModel", "Błąd podczas czyszczenia bazy danych", e)
//            }
//        }
//    }
//
//    fun clearLedStrips() {
//        viewModelScope.launch {
//            try {
//                ledStripRepository.deleteAll()
//                _uiState.update { currentState ->
//                    currentState.copy(ledStripsList = emptyList())
//                }
//                Log.d("ViewModel", "Wszystkie paski LED zostały usunięte z bazy danych")
//            } catch (e: Exception) {
//                Log.e("ViewModel", "Błąd podczas usuwania pasków LED", e)
//            }
//        }
//    }
//
//    fun clearButtons() {
//        viewModelScope.launch {
//            try {
//                buttonRepository.deleteAll()
//                _uiState.update { currentState ->
//                    currentState.copy(buttonsList = emptyList())
//                }
//                Log.d("ViewModel", "Wszystkie przyciski zostały usunięte z bazy danych")
//            } catch (e: Exception) {
//                Log.e("ViewModel", "Błąd podczas usuwania przycisków", e)
//            }
//        }
//    }
//
//    fun deleteLedStrip(ledStrip: LedStrip) {
//        viewModelScope.launch {
//            try {
//                ledStripRepository.delete(ledStrip.toEntity())
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        ledStripsList = currentState.ledStripsList.filter { it.id != ledStrip.id }
//                    )
//                }
//                Log.d("ViewModel", "Pasek LED o ID ${ledStrip.id} został usunięty")
//            } catch (e: Exception) {
//                Log.e("ViewModel", "Błąd podczas usuwania paska LED", e)
//            }
//        }
//    }
//
//    fun deleteButton(button: Button) {
//        viewModelScope.launch {
//            try {
//                buttonRepository.delete(button.toEntity())
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        buttonsList = currentState.buttonsList.filter { it.id != button.id }
//                    )
//                }
//                Log.d("ViewModel", "Przycisk o ID ${button.id} został usunięty")
//            } catch (e: Exception) {
//                Log.e("ViewModel", "Błąd podczas usuwania przycisku", e)
//            }
//        }
//    }
//}