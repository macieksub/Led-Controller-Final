package pl.ledcontroller

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.lifecycle.ViewModel
import pl.ledcontroller.ble.BLEManager
import pl.ledcontroller.preferencesManager.SharedPreferencesManager
import pl.ledcontroller.ui.LedControllerApp
import pl.ledcontroller.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContent {
//            LedControllerTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
//            }
//        }
//    }
    private lateinit var prefsManager: SharedPreferencesManager

    private lateinit var bleManager: BLEManager
    private lateinit var bluetoothManager: BluetoothManager
    private lateinit var bluetoothAdapter: BluetoothAdapter

    private val enableBluetoothRequest = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            checkLocationAndStartScan()
        } else {
            showToast("Bluetooth jest wymagany do skanowania urządzeń")
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            checkBluetoothAndStartScan()
        } else {
            showToast("Wymagane uprawnienia nie zostały przyznane")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefsManager = SharedPreferencesManager.getInstance(this)

        val serviceUUID = prefsManager.getOrGenerateServiceUUID()
        val rxUUID = prefsManager.getOrGenerateRxUUID()

        Log.d("MainActivity", "Service UUID: $serviceUUID")
        Log.d("MainActivity", "Rx UUID: $rxUUID")

        bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
        bleManager = BLEManager(this, serviceUUID, rxUUID)

        setContent {
//            BLEApp(
//                bleManager = bleManager,
//                onStartScan = { startScanWithChecks() }
//            )
            //theme
            AppTheme {
                LedControllerApp(
                    startScanWithChecks = { startScanWithChecks() },
                    bleManager = bleManager,
                )
            }
        }
    }

    private fun startScanWithChecks() {
        if (!hasRequiredPermissions()) {
            requestPermissions()
            return
        }
        checkBluetoothAndStartScan()
    }

    private fun checkBluetoothAndStartScan() {
        if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothRequest.launch(enableBtIntent)
            return
        }
        checkLocationAndStartScan()
    }

    private fun checkLocationAndStartScan() {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            showToast("Włącz lokalizację, aby skanować urządzenia BLE")
            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            return
        }
        bleManager.startScan()
    }

    private fun hasRequiredPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission(Manifest.permission.BLUETOOTH_SCAN) &&
                    hasPermission(Manifest.permission.BLUETOOTH_CONNECT)// &&
//                    hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            hasPermission(Manifest.permission.BLUETOOTH) &&
                    hasPermission(Manifest.permission.BLUETOOTH_ADMIN) &&
                    hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun hasPermission(permission: String): Boolean {
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
        requestPermissionLauncher.launch(permissions)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
