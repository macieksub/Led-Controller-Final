package pl.ledcontroller.ble

import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import com.godaddy.android.colorpicker.HsvColor
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.hardware.ButtonAction
import pl.ledcontroller.led.LedAnimation
import pl.ledcontroller.led.LedStrip
import java.util.UUID
import kotlin.collections.toByteArray

class BLEManager(private val context: Context, private val serviceUUID: String, private val rxUUID: String) {

    private val bluetoothManager: BluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private var bluetoothGatt: BluetoothGatt? = null

    private var rxCharacteristic: BluetoothGattCharacteristic? = null

//    val SERVICE_UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
//    val CHARACTERISTIC_UUID_RX = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")

    val SERVICE_UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
    val CHARACTERISTIC_UUID_RX = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning

    private val _scannedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val scannedDevices: StateFlow<List<BluetoothDevice>> = _scannedDevices

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothGatt.STATE_CONNECTED -> {
                    Log.d("BLEManager", "Connected to GATT server.")
                    _connectionState.value = ConnectionState.Connected(gatt.device)
                    gatt.discoverServices()
                }
                BluetoothGatt.STATE_DISCONNECTED -> {
                    Log.d("BLEManager", "Disconnected from GATT server.")
                    _connectionState.value = ConnectionState.Disconnected
                    bluetoothGatt?.close()
                    rxCharacteristic = null
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLEManager", "Services discovered")

                // Znajdź serwis UART
                val service = gatt.getService(SERVICE_UUID)
                if (service != null) {
                    // Znajdź charakterystykę RX (do zapisu)
                    rxCharacteristic = service.getCharacteristic(CHARACTERISTIC_UUID_RX)
                }
            }
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLEManager", "Message sent successfully")
            } else {
                Log.e("BLEManager", "Error sending message: $status")
            }
        }
    }

    fun sendMessage(message: String): Boolean {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return false
        }

        try {
            val messageBytes = message.toByteArray(Charsets.UTF_8)
            rxCharacteristic?.value = messageBytes
            return bluetoothGatt?.writeCharacteristic(rxCharacteristic) ?: false
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
            return false
        }
    }

    fun sendConfig(message: ByteArray) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return        }

        try {
            rxCharacteristic?.value = message
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendLedConfig(ledStrip: LedStrip) {
        // Control HSV - 6 bytes: [command, id, hue, saturation, value, activeLeds]
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            Log.d("BLEManager", "Original values - id: ${ledStrip.id}, " +
                    "hue: ${ledStrip.hsvColor.hue}, " +
                    "saturation: ${ledStrip.hsvColor.saturation}, " +
                    "value: ${ledStrip.hsvColor.value}, " +
                    "activeLeds: ${ledStrip.numberOfActiveLeds} " +
                    "isOn: ${ledStrip.isOn}")
            val data = if (ledStrip.isOn) {
                val hue = (ledStrip.hsvColor.hue * 255f / 360f).toInt() and 0xFF
                val saturation = (ledStrip.hsvColor.saturation * 255f).toInt() and 0xFF
                val value = (ledStrip.hsvColor.value * 255f).toInt() and 0xFF

                byteArrayOf(
                    1,
                    ledStrip.id.toByte(),
                    hue.toByte(),
                    saturation.toByte(),
                    value.toByte(),
                    ledStrip.numberOfActiveLeds.toByte()
                )
            } else {
                byteArrayOf(
                    2,
                    ledStrip.id.toByte(),
                )
            }

            rxCharacteristic?.value = data
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendAnimation(ledStrip: LedStrip) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            rxCharacteristic?.value = byteArrayOf(3, ledStrip.id.toByte(), ledStrip.animation.ordinal.toByte())
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    //funkcja do tworzenia byte array
    //powrot do poprzedniego stanu

    fun sendAllLedConfig(hsvColor: HsvColor) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            // Calculate byte values while handling the unsigned byte conversion
            val hue = (hsvColor.hue * 255f / 360f).toInt() and 0xFF
            val saturation = (hsvColor.saturation * 255f).toInt() and 0xFF
            val value = (hsvColor.value * 255f).toInt() and 0xFF

            val data = byteArrayOf(
                4,
                hue.toByte(),
                saturation.toByte(),
                value.toByte()
            )

            rxCharacteristic?.value = data
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendAllLedConfig(animation: LedAnimation) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            rxCharacteristic?.value = byteArrayOf(6, animation.ordinal.toByte())
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun switchOffAll() {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            rxCharacteristic?.value = byteArrayOf(5)
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendButtonConfig(button: Button) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            // Calculate byte values while handling the unsigned byte conversion
            val hue = (button.color.hue * 255f / 360f).toInt() and 0xFF
            val saturation = (button.color.saturation * 255f).toInt() and 0xFF
            val value = (button.color.value * 255f).toInt() and 0xFF
            val type = if (button.type.ordinal == 0) 0 else 1

            val data = byteArrayOf(
                7,
                button.id.toByte(),
                hue.toByte(),
                saturation.toByte(),
                value.toByte(),
                type.toByte(),
                button.time.toByte(),
                button.action.ordinal.toByte(),
                button.animation.ordinal.toByte()
            ) + button.ledIdList.map { it.toByte() }.toByteArray()
            rxCharacteristic?.value = data
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
            Log.e("SensdButton", "wyslano liste button1")
//            sendButtonLedList(button.ledIdList, button.id)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }
    fun sendButtonLedList(list: List<Int>, id: Int) {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return
        }

        try {
            Log.e("SensdButton", "wyslano liste button2")
            rxCharacteristic?.value = byteArrayOf(8, id.toByte()) + list.map { it.toByte() }.toByteArray()
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
            Log.e("SensdButton", "wyslano liste button3")
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendTestConfig() {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return        }

        try {
            rxCharacteristic?.value = byteArrayOf(1, 100, 100, 100)
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }

    fun sendTestConfigHSVColor() {
        if (rxCharacteristic == null) {
            Log.e("BLEManager", "RX characteristic not found")
            return        }

        try {
            rxCharacteristic?.value = byteArrayOf(1, 0, 255.toByte(), 255.toByte(), 255.toByte())
            bluetoothGatt?.writeCharacteristic(rxCharacteristic)
        } catch (e: Exception) {
            Log.e("BLEManager", "Error sending message", e)
        }
    }


    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            Log.d("BLEManager", "Device found: ${result.device.name ?: "Unknown"} - ${result.device.address}")
            val device = result.device
            if (!_scannedDevices.value.contains(device)) {
                _scannedDevices.value = _scannedDevices.value + device
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("BLEManager", "Scan failed with error: $errorCode")
            _isScanning.value = false
        }
    }

    fun startScan() {
        if (_isScanning.value) return

        try {
            _scannedDevices.value = emptyList()
            _isScanning.value = true

            val scanSettings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            val filters = listOf<ScanFilter>() // Możesz dodać filtry jeśli potrzebujesz

            bluetoothAdapter?.bluetoothLeScanner?.startScan(filters, scanSettings, scanCallback)
            Log.d("BLEManager", "Started scanning")
        } catch (e: Exception) {
            Log.e("BLEManager", "Error starting scan", e)
            _isScanning.value = false
        }
    }

    fun stopScan() {
        try {
            _isScanning.value = false
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
            Log.d("BLEManager", "Stopped scanning")
        } catch (e: Exception) {
            Log.e("BLEManager", "Error stopping scan", e)
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        Log.d("BLEManager", "Attempting to connect to ${device.address}")
        _connectionState.value = ConnectionState.Connecting
        bluetoothGatt?.close()
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }

    fun disconnect() {
        Log.d("BLEManager", "Disconnecting from device")
        bluetoothGatt?.disconnect()
    }

    fun attemptAutoConnect(timeoutMillis: Long = 11000): Boolean {
        // Don't start if we're already connecting
//        if (_connectionState.value is ConnectionState.Connecting) {
//            Log.d("BLEManager", "Already connecting to a device")
//            return false
//        }

        // Check if scanning is active
        if (!_isScanning.value) {
            Log.d("BLEManager", "Not scanning. Call startScan() before attemptAutoConnect")
            return false
        }

        // Start a new thread to avoid blocking UI thread
        Thread {
            Log.d("BLEManager", "Starting auto-connect attempt with timeout: $timeoutMillis ms")
            _connectionState.value = ConnectionState.Connecting
            val startTime = System.currentTimeMillis()
            var deviceFound = false

            try {
                // Check for up to timeoutMillis for the device
                while (_isScanning.value && System.currentTimeMillis() - startTime < timeoutMillis) {
                    // Look for a device that matches our criteria
                    val targetDevice = _scannedDevices.value.find {
                        // You can adjust this criteria based on what identifies your device
                        it.name == "ESP32 LED Controller" ||
                                (it.name != null && it.name?.contains("ESP32") == true)
                    }

                    if (targetDevice != null) {
                        Log.d("BLEManager", "Found target device: ${targetDevice.name ?: "Unknown"} - ${targetDevice.address}")

                        // Stop scanning as we found our device
                        stopScan()

                        // Connect to the device
                        _connectionState.value = ConnectionState.Connecting
                        connectToDevice(targetDevice)
                        deviceFound = true
                        break
                    }

                    // Sleep briefly before checking again
                    Thread.sleep(200)
                }

                // If no device was found after timeout, stop scanning
                if (!deviceFound && _isScanning.value) {
                    Log.d("BLEManager", "No target device found after timeout")
                    stopScan()
                    _connectionState.value = ConnectionState.Disconnected
                }

            } catch (e: Exception) {
                Log.e("BLEManager", "Error during auto-connect", e)
                if (_isScanning.value) {
                    stopScan()
                }
                _connectionState.value = ConnectionState.Disconnected
            }
        }.start()

        // Return true to indicate the attempt was started
        return true
    }

//    suspend fun connectToESP32LEDController(timeoutMillis: Long = 10000) {
//        _connectionState.value = ConnectionState.Connecting
//        withContext(Dispatchers.IO) {
//            try {
//                // Start scanning specifically for the service UUID
//                startScanByServiceUUID()
//
//                // Wait for a device advertising our service UUID
//                val targetDevice = withTimeoutOrNull(timeoutMillis) {
//                    while (true) {
//                        // Check if any scanned device matches our criteria
//                        val device = _scannedDevices.value.firstOrNull()
//                        if (device != null) return@withTimeoutOrNull device
//                        delay(100)
//                    }
//                    null
//                }
//
//                // Stop scanning once we're done searching
//                if (_isScanning.value) {
//                    stopScan()
//                }
//
//                if (targetDevice == null) {
//                    Log.e("BLEManager", "Timeout: No device with target service UUID found")
//                    _connectionState.value = ConnectionState.Disconnected
//                    return@withContext
//                }
//
//                // Connect to the device
//                connectAndWaitForService(targetDevice, timeoutMillis)
//            } catch (e: Exception) {
//                Log.e("BLEManager", "Error connecting to device", e)
//                _connectionState.value = ConnectionState.Disconnected
//                if (_isScanning.value) {
//                    stopScan()
//                }
//                disconnect()
//            }
//        }
//    }
//
//    fun startScanByServiceUUID() {
//        if (_isScanning.value) return
//
//        try {
//            _scannedDevices.value = emptyList()
//            _isScanning.value = true
//
//            val scanSettings = ScanSettings.Builder()
//                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
//                .build()
//
//            // Create a filter for our specific service UUID
//            val filters = listOf(
//                ScanFilter.Builder()
//                    .setServiceUuid(ParcelUuid(SERVICE_UUID))
//                    .build()
//            )
//
//            bluetoothAdapter?.bluetoothLeScanner?.startScan(filters, scanSettings, scanCallback)
//            Log.d("BLEManager", "Started scanning for devices with service UUID: $SERVICE_UUID")
//
//            // Set up a timer to stop scanning after timeout (10 seconds)
//            Handler(Looper.getMainLooper()).postDelayed({
//                if (_isScanning.value) {
//                    stopScan()
//                    Log.d("BLEManager", "Scan stopped due to timeout")
//                }
//            }, 10000)
//        } catch (e: Exception) {
//            Log.e("BLEManager", "Error starting scan", e)
//            _isScanning.value = false
//        }
//    }
//
//    private suspend fun connectAndWaitForService(device: BluetoothDevice, timeoutMillis: Long) {
//        val connectionCompletion = CompletableDeferred<Unit>()
//
//        val tempCallback = object : BluetoothGattCallback() {
//            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
//                when (newState) {
//                    BluetoothGatt.STATE_CONNECTED -> {
//                        Log.d("BLEManager", "Connected to GATT server.")
//                        _connectionState.value = ConnectionState.Connected(gatt.device)
//                        gatt.discoverServices()
//                    }
//                    BluetoothGatt.STATE_DISCONNECTED -> {
//                        Log.d("BLEManager", "Disconnected from GATT server.")
//                        _connectionState.value = ConnectionState.Disconnected
//                        if (!connectionCompletion.isCompleted) {
//                            connectionCompletion.complete(Unit)
//                        }
//                    }
//                }
//            }
//
//            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
//                if (status == BluetoothGatt.GATT_SUCCESS) {
//                    val service = gatt.getService(SERVICE_UUID)
//                    if (service != null) {
//                        rxCharacteristic = service.getCharacteristic(CHARACTERISTIC_UUID_RX)
//                        if (rxCharacteristic != null) {
//                            Log.d("BLEManager", "Found required service and characteristic")
//                            connectionCompletion.complete(Unit)
//                        } else {
//                            Log.e("BLEManager", "RX characteristic not found")
//                            disconnect()
//                            connectionCompletion.complete(Unit)
//                        }
//                    } else {
//                        Log.e("BLEManager", "Required service not found")
//                        disconnect()
//                        connectionCompletion.complete(Unit)
//                    }
//                } else {
//                    Log.e("BLEManager", "Service discovery failed with status: $status")
//                    disconnect()
//                    connectionCompletion.complete(Unit)
//                }
//            }
//        }
//
//        bluetoothGatt?.close()
//        bluetoothGatt = device.connectGatt(context, false, tempCallback)
//
//        try {
//            withTimeout(timeoutMillis) {
//                connectionCompletion.await()
//            }
//        } catch (e: TimeoutCancellationException) {
//            Log.e("BLEManager", "Connection timeout")
//            disconnect()
//            _connectionState.value = ConnectionState.Disconnected
//        }
//    }

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Connecting : ConnectionState()
        data class Connected(val device: BluetoothDevice) : ConnectionState()
    }
}

//// 1. Function to connect to a device with timeout
//fun connectToDeviceWithTimeout(
//    deviceAddress: String,
//    timeoutMillis: Long = 30000
//): Boolean {
//    val startTime = System.currentTimeMillis()
//
//    // Find the device with the specified address
//    val device = _scannedDevices.value.find { it.address == deviceAddress }
//
//    if (device != null) {
//        connectToDevice(device)
//
//        // Wait for connection state to change within timeout
//        while (System.currentTimeMillis() - startTime < timeoutMillis) {
//            if (_connectionState.value is ConnectionState.Connected) {
//                Log.d("BLEManager", "Successfully connected to device $deviceAddress")
//                return true
//            }
//            if (_connectionState.value is ConnectionState.Disconnected) {
//                break
//            }
//            Thread.sleep(100)
//        }
//    }
//
//    Log.e("BLEManager", "Failed to connect to device $deviceAddress within timeout")
//    return false
//}
//
//// 2. Modified startScan function with timeout
//fun startScan(timeoutMillis: Long = 10000) {
//    if (_isScanning.value) return
//
//    try {
//        _scannedDevices.value = emptyList()
//        _isScanning.value = true
//
//        val scanSettings = ScanSettings.Builder()
//            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
//            .build()
//
//        // Optionally add a filter for ESP32 LED Controller
//        val filters = listOf<ScanFilter>(
//            ScanFilter.Builder()
//                .setDeviceName("ESP32 LED Controller")
//                .build()
//        )
//
//        bluetoothAdapter?.bluetoothLeScanner?.startScan(filters, scanSettings, scanCallback)
//        Log.d("BLEManager", "Started scanning for ESP32 LED Controller with timeout of $timeoutMillis ms")
//
//        // Set up a timer to stop scanning after timeout
//        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
//            if (_isScanning.value) {
//                stopScan()
//                Log.d("BLEManager", "Scan stopped due to timeout")
//            }
//        }, timeoutMillis)
//    } catch (e: Exception) {
//        Log.e("BLEManager", "Error starting scan", e)
//        _isScanning.value = false
//    }
//}
//
//// 3. Connect to ESP32 LED Controller automatically
//fun connectToESP32LEDController(timeoutMillis: Long = 30000): Boolean {
//    val startTime = System.currentTimeMillis()
//
//    // Start scanning if not already scanning
//    if (!_isScanning.value) {
//        startScan(timeoutMillis)
//    }
//
//    // Wait for the device to appear in the scan results
//    while (System.currentTimeMillis() - startTime < timeoutMillis) {
//        // Look for the ESP32 LED Controller in scanned devices
//        val esp32Device = _scannedDevices.value.find {
//            it.name == "ESP32 LED Controller"
//        }
//
//        if (esp32Device != null) {
//            // Stop scanning once we found the device
//            if (_isScanning.value) {
//                stopScan()
//            }
//
//            // Connect to the device
//            connectToDevice(esp32Device)
//
//            // Wait for connection with timeout
//            val connectionStartTime = System.currentTimeMillis()
//            while (System.currentTimeMillis() - connectionStartTime < timeoutMillis) {
//                if (_connectionState.value is ConnectionState.Connected) {
//                    // Check if the connected device has the required service and characteristic
//                    val service = bluetoothGatt?.getService(SERVICE_UUID)
//                    if (service != null) {
//                        val characteristic = service.getCharacteristic(CHARACTERISTIC_UUID_RX)
//                        if (characteristic != null) {
//                            Log.d("BLEManager", "Successfully connected to ESP32 LED Controller")
//                            return true
//                        }
//                    }
//
//                    // If the device doesn't have the required characteristics, disconnect
//                    disconnect()
//                    break
//                }
//
//                if (_connectionState.value is ConnectionState.Disconnected) {
//                    break
//                }
//
//                Thread.sleep(100)
//            }
//        }
//
//        Thread.sleep(100)
//
//        // Check for timeout
//        if (System.currentTimeMillis() - startTime >= timeoutMillis) {
//            if (_isScanning.value) {
//                stopScan()
//            }
//            Log.e("BLEManager", "Timeout while searching for ESP32 LED Controller")
//            return false
//        }
//    }
//
//    // Stop scanning if still running
//    if (_isScanning.value) {
//        stopScan()
//    }
//
//    Log.e("BLEManager", "Failed to find and connect to ESP32 LED Controller")
//    return false
//}
