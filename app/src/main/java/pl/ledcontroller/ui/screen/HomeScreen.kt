package pl.ledcontroller.ui.screen

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ledcontroller.ble.BLEManager
import pl.ledcontroller.led.LedStrip

@Composable
fun HomeScreen(
    toScanningScreen: () -> Unit,
    toControllerScreen: () -> Unit,
    toColorScreen: () -> Unit,
    toControlMultipleLedsScreen: () -> Unit,
    currentLedStripId: (Int) -> Unit,
    connectionState: BLEManager.ConnectionState,
    ledStripsList: List<LedStrip>,
//    toggleLed: (LedStrip) -> Unit,
    toggleLed: (Int) -> Unit,
//    toggleLed: (LedStrip, (LedStrip) -> Unit) -> Unit,
//    sendLedConfig: () -> Unit,
    turnonledtest: () -> Unit,
    // all strips
    isOnAll: Boolean,
    colorAll: Color,
    toggleLedAllAndSend: () -> Unit,
    toColorMultipleScreen: () -> Unit,
    toAppSettingsScreen: () -> Unit,
    connectToController: () -> Boolean,
    onStartScan: () -> Unit,
    disconnect: () -> Unit,
    modifier: Modifier
) {
    var autoConnect by remember { mutableStateOf(true) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top, // Changed from Center to Top
        modifier = modifier
    ) {
//        Spacer(modifier = Modifier.height(16.dp))
        // Connection status at the top
        ConnectionStatus(connectionState = connectionState)

        // Main content section - centered vertically within the remaining space
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center,
//        modifier = Modifier.fillMaxSize()
//    ) {
            // conection status
//        ConnectionStatus(connectionState = connectionState)

        if (connectionState is BLEManager.ConnectionState.Connected) {
            Log.e("ViewModel", "HSV" + ledStripsList.toString())
            ledStripsList.chunked(2).forEach { pair ->
                // Create a row for each pair of LED strips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // First strip in the pair
                    pair.getOrNull(0)?.let { strip ->
                        LedStripItem(
                            strip = strip,
                            toggleLed = toggleLed,
                            toColorScreen = toColorScreen,
                            currentLedStripId = currentLedStripId,
//                            sendLedConfig = sendLedConfig,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Second strip in the pair if it exists
                    pair.getOrNull(1)?.let { strip ->
                        LedStripItem(
                            strip = strip,
                            toggleLed = toggleLed,
                            toColorScreen = toColorScreen,
                            currentLedStripId = currentLedStripId,
//                            sendLedConfig = sendLedConfig,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Log.e("ViewModel", "HSV" + ledStripsList.toString())


        if (ledStripsList.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LedStripItem(
                    isOnAll = isOnAll,
                    colorAll = colorAll,
                    toggleLedAllAndSend = toggleLedAllAndSend,
                    toColorScreen = toColorMultipleScreen,
                )
            }
        }
    }

            when (connectionState) {
                is BLEManager.ConnectionState.Disconnected -> {
                    if (autoConnect) {
                        Button(
                            onClick = {
                                onStartScan()
                                autoConnect = connectToController()
                            },
//                            modifier = Modifier.padding(8.dp)
//                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text("Connect")
                        }
                    } else {
                        Button(
                            onClick = toScanningScreen,
//                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text("Scan devices")
                        }
                    }

                }

                is BLEManager.ConnectionState.Connecting -> {
                    Button(
                        onClick = {},
//                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text("Connecting")
                    }
                }

                else -> {
                    Button(
                        onClick = {
                            autoConnect = true
                            disconnect()
                        },
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text("Disconnect")
                    }
                }
            }

//            Button(
//                onClick = toScanningScreen,
//                modifier = Modifier.padding(8.dp)
//            ) {
//                Text("Connect")
//            }

//        Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = toControllerScreen,
                modifier = Modifier.padding(8.dp)
            ) {
                Text("Controller")
            }

            Spacer(modifier = Modifier.height(16.dp))

//        Button(
//            onClick = turnonledtest,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("Turn on led")
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))

//        Button(
//            onClick = toAppSettingsScreen,
//            modifier = Modifier.padding(8.dp)
//        ) {
//            Text("App settings")
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun ConnectionStatus(connectionState: BLEManager.ConnectionState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = when (connectionState) {
                is BLEManager.ConnectionState.Connected -> Color(0xFF32936F)
                is BLEManager.ConnectionState.Connecting -> Color(0xFFFFBF00)
                else -> Color(0xFFEF626C)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            when (connectionState) {
                is BLEManager.ConnectionState.Connecting -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
//                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Connecting...",
//                            style = MaterialTheme.typography.bodyLarge,
//                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is BLEManager.ConnectionState.Connected -> {
                    Text(
                        text = "Connected to: ${connectionState.device.name ?: connectionState.device.address}",
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.Bold
                    )
                }
                else -> {
                    Text(
                        text = "Not connected",
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.Bold
                    )
                }
            }
//            Text(
//                text = when (connectionState) {
//                    is BLEManager.ConnectionState.Connected ->
//                        "Connected to: ${(connectionState as BLEManager.ConnectionState.Connected).device.name
//                            ?: (connectionState as BLEManager.ConnectionState.Connected).device.address}"
//                    is BLEManager.ConnectionState.Connecting -> "Connecting..."
//                    else -> "Not connected"
//                },
//                style = MaterialTheme.typography.bodyLarge,
//                fontWeight = FontWeight.Bold
//            )
        }
    }
}

@Composable
fun LedStripItem(
    strip: LedStrip,
//    toggleLed: (LedStrip) -> Unit
//    toggleLed: (LedStrip, (LedStrip) -> Unit) -> Unit,
//    toggleLed: (LedStrip) -> Unit,
    toggleLed: (Int) -> Unit,
    toColorScreen: () -> Unit,
    currentLedStripId: (Int) -> Unit,
//    sendLedConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = Modifier.padding(8.dp), ) {


        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clickable {
                        currentLedStripId(strip.id)
                        if (!strip.isOn) {
                            toggleLed(strip.id)
                        }
                        toColorScreen()
                    }
                    .wrapContentSize()
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(strip.hsvColor.toColor())
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {}
            Switch(
                checked = strip.isOn,
                onCheckedChange = {
                    toggleLed(strip.id)
                    Log.e("ViewModel", "chackedchange " + strip.id)
//                sendLedConfig()
                },
//            onCheckedChange = {
//                toggleLed(strip)
//            },
                thumbContent = if (strip.isOn) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.padding(8.dp)
            )
        }
        Text(
            strip.name,
            modifier = Modifier.padding(8.dp).wrapContentWidth().align(Alignment.CenterHorizontally),
            maxLines = 1,
        )
    }
}

@Composable
fun LedStripItem(
    isOnAll: Boolean,
    colorAll: Color,
    toggleLedAllAndSend: () -> Unit,
    toColorScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = Modifier.padding(8.dp), ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                "All led strips",
                modifier = Modifier.padding(8.dp),
                maxLines = 1,

            )
            Box(
                modifier = Modifier
                    .clickable {
                        toColorScreen()
                    }
                    .wrapContentSize()
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorAll)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {}
            Switch(
                checked = isOnAll,
                onCheckedChange = {
                    toggleLedAllAndSend()
//                sendLedConfig()
                },
//            onCheckedChange = {
//                toggleLed(strip)
//            },
                thumbContent = if (isOnAll) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}