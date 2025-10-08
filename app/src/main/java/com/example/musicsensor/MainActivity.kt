package com.example.musicsensor

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.musicsensor.data.ble.SensorBLEReceiveManager
import com.example.musicsensor.screens.DataScreen
import com.example.musicsensor.screens.DataScreenViewModel
import com.example.musicsensor.screens.MusicPlayerApp
import com.example.musicsensor.screens.MusicViewModel
import com.example.musicsensor.screens.SensorScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

//class SensorViewModelFactory(private val sensorReceiveManager: SensorReceiveManager) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(SensorViewModel::class.java)) {
//            return SensorViewModel(sensorReceiveManager) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var bluetoothAdapter: BluetoothAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter() ?: throw IllegalStateException("Bluetooth not supported")
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_LONG).show()
            finish()
            return
        }
//        val sensorReceiveManager = SensorBLEReceiveManager(bluetoothAdapter, context)
//        val sensorViewModel = SensorViewModel(sensorReceiveManager)
//        val factory = SensorViewModelFactory(manager)
//        val viewModel = ViewModelProvider(this, factory)[SensorViewModel::class.java]
        enableEdgeToEdge()
        setContent {
            MainApp(
                onBluetoothStateChanged = {
                    showBluetoothDialog()
                }
            )
        }
    }


    private var isBluetootDialogAlreadyShown = false
    private fun showBluetoothDialog(){
        if(!bluetoothAdapter.isEnabled){
            if(!isBluetootDialogAlreadyShown){
                val enableBluetoothIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startBluetoothIntentForResult.launch(enableBluetoothIntent)
                isBluetootDialogAlreadyShown = true
            }
        }
    }
    private val startBluetoothIntentForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
            isBluetootDialogAlreadyShown = false
            if(result.resultCode != RESULT_OK){
                showBluetoothDialog()
            }
        }
    private fun requestBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT), 1001)
                return
            }
        }
        showBluetoothDialog() // Safe to call now
    }

    override fun onStart() {
        super.onStart()
        requestBluetoothPermission()
    }
}

@Composable
fun MainApp(viewModel: MusicViewModel = viewModel(), onBluetoothStateChanged:()->Unit) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { MusicPlayerApp(viewModel) }
            composable("settings") { SensorScreen(onBluetoothStateChanged) }
            composable("data") { DataScreen(DataScreenViewModel()) }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val items = listOf("home" to "Home", "data" to "Data", "settings" to "Settings")
    var selected by remember { mutableStateOf("home") }

    NavigationBar {
        items.forEach { (route, label) ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = when (route) {
                            "home" -> Icons.Default.Home
                            "data" -> Icons.Default.Search
                            "settings" -> Icons.Default.Settings
                            else -> Icons.Default.Home
                        },
                        contentDescription = label
                    )
                },
                label = { Text(label) },
                selected = selected == route,
                onClick = {
                    selected = route
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }

}
