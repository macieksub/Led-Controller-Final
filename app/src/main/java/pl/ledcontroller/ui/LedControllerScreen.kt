package pl.ledcontroller.ui

import android.app.Application
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pl.ledcontroller.ble.BLEManager
import pl.ledcontroller.espCode.CodeGenerator
import pl.ledcontroller.guide.GuideData
import pl.ledcontroller.led.LedStrip
import pl.ledcontroller.ui.screen.AppSettingsScreen
import pl.ledcontroller.ui.screen.BoxForGeneratedCode
import pl.ledcontroller.ui.screen.CodeGeneratorScreen
import pl.ledcontroller.ui.screen.ColorScreen
import pl.ledcontroller.ui.screen.ConfigureControllerScreen
import pl.ledcontroller.ui.screen.ControlMultipleLedsScreen
import pl.ledcontroller.ui.screen.ControllerScreen
import pl.ledcontroller.ui.screen.EditParameterRemotelyScreen
import pl.ledcontroller.ui.screen.GuideScreen
import pl.ledcontroller.ui.screen.HomeScreen
import pl.ledcontroller.ui.screen.ScanningScreen
import pl.ledcontroller.viewModel.LedControllerViewModel
import pl.ledcontroller.viewModel.LedControllerViewModelFactory

//import androidx.compose.runtime.getValue

enum class LedControllerScreen(val title: String) {
    Home(title = "Led Controller"),
    CodeGenerator(title = "Code Generator"),
    Color(title = "Choose color & animation"),
    Configure(title = "Configure Controller"),
    Controller(title = "Controller"),
    Edit(title = "Edit Parameters Remotely"),
    Guide(title = "Testy"),
    Scanning(title = "Scanning devices"),
    HardwareGuide(title = "Hardware Guide"),
    SoftwareGuide(title = "Software Guide"),
    ControlMultipleLeds(title = "Control Multiple Leds"),
    AppSettings(title = "App Settings"),
}

@Composable
fun LedControllerApp(
//    viewModel: LedControllerViewModel = viewModel(),
    navController: NavHostController = rememberNavController(),
    startScanWithChecks: () -> Unit,
    bleManager: BLEManager,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Get the name of the current screen
    val currentScreen = LedControllerScreen.valueOf(
        backStackEntry?.destination?.route ?: LedControllerScreen.Home.name
    )
    val context = LocalContext.current
    val factory = remember { LedControllerViewModelFactory(context.applicationContext as Application) }

    val viewModel: LedControllerViewModel = viewModel(factory = factory)

    Scaffold(
        topBar = {
            LedControllerAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },
                navigateToAppSettings = { navController.navigate(LedControllerScreen.AppSettings.name) }
            )
        }
    ) { innerPadding ->
        val uiState by viewModel.uiState.collectAsState()
        val connectionState by bleManager.connectionState.collectAsState()

        NavHost(
            navController = navController,
            startDestination = LedControllerScreen.Home.name,
            modifier = Modifier
                .fillMaxSize()
//                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
        ) {
            composable(route = LedControllerScreen.Home.name) {
                HomeScreen(
                    toScanningScreen = { navController.navigate(LedControllerScreen.Scanning.name) },
                    toControllerScreen = { navController.navigate(LedControllerScreen.Controller.name) },
                    toColorScreen = { navController.navigate(LedControllerScreen.Color.name) },
                    toControlMultipleLedsScreen = { navController.navigate(LedControllerScreen.ControlMultipleLeds.name) },
                    currentLedStripId = { viewModel.updateCurrentLedStripId(it) },
                    connectionState = connectionState,
                    ledStripsList = uiState.ledStripsList,
//                    toggleLed = { strip ->
//                        viewModel.toggleLedList(strip) {
//                            bleManager.sendLedConfig(uiState.ledStrip)
//                        }
//                    },
                    toggleLed = { id ->
                        Log.e("LedControllerScreen", "1isOn - ${uiState.ledStripsList[id].isOn}")
                        viewModel.toggleLedListId(id, bleManager)
                        Log.e("LedControllerScreen", "2isOn - ${uiState.ledStripsList[id].isOn}")
                    },
//                    toggleLed = {
////                        Log.e("LedControllerScreen", "1isOn - ${it.isOn}")
////                        viewModel.toggleLedList(it)
//                        Log.e("LedControllerScreen", "1isOn - ${uiState.ledStripsList[it].isOn} - ${uiState.ledStripsList[it].id}")
//                        viewModel.toggleLedListId(it)
////                        Log.e("LedControllerScreen", "2isOn - ${it.isOn}")
////                        Log.e("LedControllerScreen", "3isOn - ${uiState.ledStrip.isOn}")
//                        Log.e("LedControllerScreen", "2isOn - ${uiState.ledStripsList[it].isOn} - ${uiState.ledStripsList[it].id}")
//                        bleManager.sendLedConfig(uiState.ledStripsList[it])
//
////                        Log.e("LedControllerScreen", "4sOn - ${uiState.ledStrip.isOn}")
//                        Log.e("LedControllerScreen", "3isOn - ${uiState.ledStripsList[it].isOn} - ${uiState.ledStripsList[it].id}")
//                    },
//                    sendLedConfig = { bleManager.sendLedConfig(it) },
                    turnonledtest = { bleManager.sendTestConfigHSVColor() },
                    // all strips
//                    isOnAll: Boolean,
//                    colorAll: Color,
//                    toggleLedAllAndSend: () -> Unit,
//                toColorMultipleScreen: () -> Unit,
                    isOnAll = uiState.isOnAll,
                    colorAll = uiState.colorAll.toColor(),
                    toggleLedAllAndSend = { viewModel.toggleLedAllAndSend(bleManager) },
                    toColorMultipleScreen = { navController.navigate(LedControllerScreen.ControlMultipleLeds.name) },
                    toAppSettingsScreen = { navController.navigate(LedControllerScreen.AppSettings.name) },
                    connectToController = { viewModel.connectToController(bleManager)},
                    onStartScan = startScanWithChecks,
                    disconnect = { bleManager.disconnect() },
                    modifier = Modifier
                        .fillMaxSize()
//                        .padding(dimensionResource(R.dimen.padding_medium))
                )
            }
            composable(route = LedControllerScreen.CodeGenerator.name) {
//                CodeGeneratorScreen()
                BoxForGeneratedCode(
                    if (uiState.ledStripsList.isEmpty()) {
                        ""
                    } else {
                        CodeGenerator.generateBLEServerCode(
                            ledStrips = uiState.ledStripsList,
                            buttons = uiState.buttonsList,
                            serviceUUID = bleManager.SERVICE_UUID.toString(),
                            characteristicUUID = bleManager.CHARACTERISTIC_UUID_RX.toString(),
                        )
                    }
                )
            }
            composable(route = LedControllerScreen.AppSettings.name) {
                AppSettingsScreen(
                    onClearAllData = {
                        viewModel.clearAllData()
                        navController.popBackStack(LedControllerScreen.Home.name, inclusive = false)
                                     },
                )
            }
            composable(route = LedControllerScreen.Color.name) {
                ColorScreen(
                    ledStrip = uiState.ledStripsList[uiState.currentLedStripId],
                    setHsvColor = { viewModel.setHsvColorId(it, bleManager) },
                    setNumberOfActiveLeds = { viewModel.setNumberOfActiveLedsId(it, bleManager) },
                    addColorToList = { viewModel.addColorToList(it) },
                    colorsList = uiState.colorsList,
                    setAnimation = { viewModel.setAnimationId(it, bleManager) },
                )
            }
            composable(route = LedControllerScreen.Configure.name) {
                ConfigureControllerScreen(
                    toCodeGeneratorScreen = { navController.navigate(LedControllerScreen.CodeGenerator.name) },
                    ledStrip = uiState.ledStrip,
                    numberOfLedsText = uiState.ledStripNumberOfLedsText,
                    ledStripsList = uiState.ledStripsList,
                    updateLedStripNumberOfTotalLeds = { viewModel.updateLedStripNumberOfTotalLeds(it) },
                    updateLedStripName = { viewModel.updateLedStripName(it) },
                    updateLedStripLedType = { viewModel.updateLedStripLedType(it) },
                    updateLedStripDataPin = { viewModel.updateLedStripDataPin(it) },
                    updateLedStripLedOrder = { viewModel.updateLedStripLedOrder(it) },
                    addLedStripToList = { viewModel.addLedStripToList() },
                    button = uiState.button,
                    updateButtonName = { viewModel.updateButtonName(it) },
                    updateButtonDataPin = { viewModel.updateButtonDataPin(it) },
                    checkBoxSelectionChanged = { index, isChecked ->
                        viewModel.buttonCheckBoxSelectionChanged(
                            index,
                            isChecked
                        )
                    },
                    checkBoxSelectAll = { viewModel.buttonCheckBoxSelectAll(it) },
                    colorsList = uiState.colorsList,
                    updateButtonAction = { viewModel.updateButtonAction(it) },
                    updateButtonColor = { viewModel.updateButtonColor(it) },
                    updateButtonAnimationSpeed = { viewModel.updateButtonAnimationSpeed(it) },
                    addButtonToList = { viewModel.addButtonToList() },
                    buttonList = uiState.buttonsList,
                    updateButtonAnimation = { viewModel.updateButtonAnimation(it) },
                    updateButtonTime = { viewModel.updateButtonTime(it) },
                    onDeleteLedStrip = { viewModel.deleteLedStrip(it) },
                    onDeleteButton = { viewModel.deleteButton(it) },
                    updateCurrentLedStrip = { viewModel.updateCurrentLedStrip(it) },
                    updateIsEdit = { viewModel.updateIsEdit(it) },
                    isEdit = uiState.isEdit,
                    editLedStrip = { viewModel.editLedStrip(it) },
                    editButton = { viewModel.editButton(it) },
                    updateCurrentButton = { viewModel.updateCurrentButton(it) },
                    updateButtonType = { viewModel.updateButtonType(it) },
                    modifier = Modifier
                        .fillMaxSize(),
//                        .padding(dimensionResource(R.dimen.padding_medium))
                )
            }
            composable(route = LedControllerScreen.Controller.name) {
                ControllerScreen(
                    toCodeGeneratorScreen = { navController.navigate(LedControllerScreen.CodeGenerator.name) },
                    toConfigureControllerScreen = { navController.navigate(LedControllerScreen.Configure.name) },
                    toEditParameterRemotelyScreen = { navController.navigate(LedControllerScreen.Edit.name) },
                    toHardwareInfoScreen = { navController.navigate(LedControllerScreen.HardwareGuide.name) },
                    toSoftwareGuideScreen = { navController.navigate(LedControllerScreen.SoftwareGuide.name) },
                    modifier = Modifier
                        .fillMaxSize(),
//                        .padding(dimensionResource(R.dimen.padding_medium))
                )
            }
            composable(route = LedControllerScreen.Edit.name) {
                EditParameterRemotelyScreen(
                    ledStripsList = uiState.ledStripsList,
                    button = uiState.button,
                    updateButtonName = { viewModel.updateButtonName(it) },
                    updateButtonDataPin = { viewModel.updateButtonDataPin(it) },
                    checkBoxSelectionChanged = { index, isChecked ->
                        viewModel.buttonCheckBoxSelectionChanged(
                            index,
                            isChecked
                        )
                    },
                    checkBoxSelectAll = { viewModel.buttonCheckBoxSelectAll(it) },
                    colorsList = uiState.colorsList,
                    updateButtonAction = { viewModel.updateButtonAction(it) },
                    updateButtonColor = { viewModel.updateButtonColor(it) },
                    updateButtonAnimationSpeed = { viewModel.updateButtonAnimationSpeed(it) },
                    addButtonToList = { viewModel.addButtonToList() },
                    buttonList = uiState.buttonsList,
                    updateButtonAnimation = { viewModel.updateButtonAnimation(it) },
                    updateButtonTime = { viewModel.updateButtonTime(it) },
                    updateIsEdit = { viewModel.updateIsEdit(it) },
                    isEdit = uiState.isEdit,
                    editButtonAndSend = { viewModel.editButtonAndSend(it, bleManager) },
                    updateCurrentButton = { viewModel.updateCurrentButton(it) },
                    updateButtonType = { viewModel.updateButtonType(it) },
                )
            }
            composable(route = LedControllerScreen.ControlMultipleLeds.name) {
                ControlMultipleLedsScreen(
                    setHsvColorAll = { viewModel.setHsvColorAll(it, bleManager) },
                    addColorToList = { viewModel.addColorToList(it) },
                    colorsList = uiState.colorsList,
                    setAnimationAll = { viewModel.setAnimationAll(it, bleManager) },
                    colorAll = uiState.colorAll,
                    animationAll = uiState.animationAll
                )
            }
//            composable(route = LedControllerScreen.Guide.name) {
//                GuideScreen(
//                    modifier = Modifier
//                        .fillMaxSize()
////                        .padding(dimensionResource(R.dimen.padding_medium))
//                )
//            }
            composable(route = LedControllerScreen.Scanning.name) {
                ScanningScreen(
                    bleManager = bleManager,
                    onStartScan = startScanWithChecks,
                    toHomeScreen = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxSize()
//                        .padding(dimensionResource(R.dimen.padding_medium))
                )
            }
            composable(route = LedControllerScreen.HardwareGuide.name) {
                GuideScreen(
                    step = uiState.hardwareGuideStep,
                    steps = GuideData.hardwareSteps,
                    maxSteps = GuideData.hardwareStepsMax,
                    minusStep = { viewModel.minusGuideStep(true) },
                    addStep = { viewModel.addGuideStep(true) },
                    endGuide = {
                        viewModel.resetGuideStep(true)
                        navController.popBackStack()
                    }
                )
            }
            composable(route = LedControllerScreen.SoftwareGuide.name) {
                GuideScreen(
                    step = uiState.softwareGuideStep,
                    steps = GuideData.softwareSteps,
                    maxSteps = GuideData.softwareStepsMax,
                    minusStep = { viewModel.minusGuideStep(false) },
                    addStep = { viewModel.addGuideStep(false) },
                    endGuide = {
                        viewModel.resetGuideStep(false)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedControllerAppBar(
    currentScreen: LedControllerScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    navigateToAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
//        title = { Text(stringResource(currentScreen.title)) },
        title = { Text(currentScreen.title) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
//                        contentDescription = stringResource()
                        contentDescription = "Back button"
                    )
                }
            }
        },
        actions = {
            // Only show settings icon on Home screen
            if (currentScreen == LedControllerScreen.Home) {
                IconButton(onClick = navigateToAppSettings) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Settings"
                    )
                }
            }
        }
    )
}
//TopAppBar(
//title = { Text(stringResource(currentScreen.title)) },
//colors = TopAppBarDefaults.mediumTopAppBarColors(
//containerColor = MaterialTheme.colorScheme.primaryContainer
//),
//modifier = modifier,
//navigationIcon = {
//    if (canNavigateBack) {
//        IconButton(onClick = navigateUp) {
//            Icon(
//                imageVector = Icons.Filled.ArrowBack,
//                contentDescription = stringResource(R.string.back_button)