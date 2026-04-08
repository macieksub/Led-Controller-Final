package pl.ledcontroller.ui.screen

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ledcontroller.ble.BLEManager

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanningScreen(
    bleManager: BLEManager,
    onStartScan: () -> Unit,
    toHomeScreen: () -> Unit,
    modifier: Modifier
) {
    val devices by bleManager.scannedDevices.collectAsState()
    val connectionState by bleManager.connectionState.collectAsState()
    val isScanning by bleManager.isScanning.collectAsState()
//    val receivedMessage by bleManager.receivedMessage.collectAsState()
    var messageToSend by remember { mutableStateOf("") }
    val context = LocalContext.current

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("BLE Scanner") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Status skanowania
                if (isScanning) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                // Status połączenia
//                Card(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(bottom = 16.dp),
//                    colors = CardDefaults.cardColors(
//                        containerColor = when (connectionState) {
//                            is BLEManager.ConnectionState.Connected -> Color(0xFFE8F5E9)
//                            is BLEManager.ConnectionState.Connecting -> Color(0xFFFFF3E0)
//                            else -> Color(0xFFFFEBEE)
//                        }
//                    )
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .padding(16.dp)
//                    ) {
//                        Text(
//                            text = when (connectionState) {
//                                is BLEManager.ConnectionState.Connected ->
//                                    "Połączono z: ${(connectionState as BLEManager.ConnectionState.Connected).device.name
//                                        ?: (connectionState as BLEManager.ConnectionState.Connected).device.address}"
//                                is BLEManager.ConnectionState.Connecting -> "Łączenie..."
//                                else -> "Nie połączono"
//                            },
//                            style = MaterialTheme.typography.bodyLarge,
//                            fontWeight = FontWeight.Bold
//                        )
//                    }
//                }

                // Przyciski kontrolne
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = onStartScan,
                        enabled = !isScanning,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Text(if (isScanning) "Scanning..." else "Scan")
                    }

                    Button(
                        onClick = { bleManager.stopScan() },
                        enabled = isScanning,
                        modifier = Modifier.weight(1f).padding(start = 8.dp)
                    ) {
                        Text("Stop")
                    }
                }

                // Lista urządzeń
                Text(
                    "Found devices:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (devices.isEmpty() && !isScanning) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No devices found")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        items(devices) { device ->
                            DeviceItem(
                                device = device,
                                onConnect = {
                                    bleManager.connectToDevice(device)
                                    toHomeScreen()
                                }
                            )
                        }
                    }
                }
//
//                // Sekcja komunikacji - widoczna tylko gdy jest połączenie
//                if (connectionState is BLEManager.ConnectionState.Connected) {
//                    Card(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(top = 16.dp),
//                        colors = CardDefaults.cardColors(
//                            containerColor = MaterialTheme.colorScheme.surfaceVariant
//                        )
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .padding(16.dp)
//                        ) {
//                            Text(
//                                "Komunikacja UART",
//                                style = MaterialTheme.typography.titleMedium,
//                                fontWeight = FontWeight.Bold
//                            )
//
//                            Spacer(modifier = Modifier.height(8.dp))
//
//                            // Pole otrzymanej wiadomości
//                            Text(
//                                "Otrzymana wiadomość:",
//                                style = MaterialTheme.typography.bodyMedium
//                            )
//                            Card(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(vertical = 4.dp),
//                                colors = CardDefaults.cardColors(
//                                    containerColor = MaterialTheme.colorScheme.surface
//                                )
//                            ) {
//                                Text(
//                                     "Brak wiadomości" ,
//                                    style = MaterialTheme.typography.bodyLarge,
//                                    modifier = Modifier.padding(16.dp)
//                                )
//                            }
//
//                            Spacer(modifier = Modifier.height(16.dp))
//
//                            // Pole do wysyłania wiadomości
//                            OutlinedTextField(
//                                value = messageToSend,
//                                onValueChange = { messageToSend = it },
//                                label = { Text("Wiadomość do wysłania") },
//                                modifier = Modifier.fillMaxWidth()
//                            )
//
//                            Spacer(modifier = Modifier.height(8.dp))
//
//                            Button(
//                                onClick = {
//                                    if (messageToSend.isNotEmpty()) {
//                                        val success = bleManager.sendMessage(messageToSend)
//                                        if (success) {
//                                            messageToSend = ""
//                                            Toast.makeText(
//                                                context,
//                                                "Wiadomość wysłana",
//                                                Toast.LENGTH_SHORT
//                                            ).show()
//                                        } else {
//                                            Toast.makeText(
//                                                context,
//                                                "Błąd wysyłania wiadomości",
//                                                Toast.LENGTH_SHORT
//                                            ).show()
//                                        }
//                                    }
//                                },
//                                modifier = Modifier.fillMaxWidth(),
//                                enabled = messageToSend.isNotEmpty()
//                            ) {
//                                Text("Wyślij")
//                            }
//
//                            Spacer(modifier = Modifier.height(8.dp))
//
//                            Button(
//                                onClick = { bleManager.disconnect() },
//                                modifier = Modifier.fillMaxWidth(),
//                                colors = ButtonDefaults.buttonColors(
//                                    containerColor = MaterialTheme.colorScheme.error
//                                )
//                            ) {
//                                Text("Rozłącz")
//                            }
//                        }
//                    }
//                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun DeviceItem(
    device: BluetoothDevice,
    onConnect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = device.name ?: "Unknown device",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = device.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onConnect,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Connect")
            }
        }
    }
}