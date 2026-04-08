package pl.ledcontroller.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ControllerScreen(
    toHardwareInfoScreen: () -> Unit,
    toSoftwareGuideScreen: () -> Unit,
    toCodeGeneratorScreen: () -> Unit,
    toConfigureControllerScreen: () -> Unit,
    toEditParameterRemotelyScreen: () -> Unit,
    modifier: Modifier
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
//        Button(
//            onClick = toHardwareInfoScreen,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("How to program your ESP32")
//        }
//        Button(
//            onClick = toSoftwareGuideScreen,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("How to connect your led strips")
//        }
//        Button(
//            onClick = toSoftwareGuideScreen,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("How to add music sth")
//        }
//        Button(
//            onClick = toSoftwareGuideScreen,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("How to add buttons and opto")
//        }
        Button(
            onClick = toSoftwareGuideScreen,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Software Guide")
        }
        Button(
            onClick = toHardwareInfoScreen,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Hardware Guide")
        }
        Button(
            onClick = toConfigureControllerScreen,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Configure controller")
        }
        Button(
            onClick = toCodeGeneratorScreen,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Generate ESP32 Code")
        }
        Button(
            onClick = toEditParameterRemotelyScreen,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Edit parameters remotely")
        }
    }
}