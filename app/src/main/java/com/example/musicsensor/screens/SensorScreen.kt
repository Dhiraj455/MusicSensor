package com.example.musicsensor.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import android.bluetooth.BluetoothAdapter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.musicsensor.data.ConnectionState
import com.example.musicsensor.util.PermissionUtils
import com.example.musicsensor.util.SystemBroadcastReceiver
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SensorScreen( onBluetoothStateChanged:()-> Unit,
                  viewModel: SensorViewModel = hiltViewModel()
) {
    SystemBroadcastReceiver(systemAction = BluetoothAdapter.ACTION_STATE_CHANGED){ bluetoothState ->
        val action = bluetoothState?.action ?: return@SystemBroadcastReceiver
        if(action == BluetoothAdapter.ACTION_STATE_CHANGED){
            onBluetoothStateChanged()
        }
    }
    val permissionState = rememberMultiplePermissionsState(permissions = PermissionUtils.permissions)
    val lifecycleOwner = LocalLifecycleOwner.current
    val bleConnectionState = viewModel.connectionState

    DisposableEffect(
        key1 = lifecycleOwner,
        effect = {
            val observer = LifecycleEventObserver{_,event ->
                if(event == Lifecycle.Event.ON_START){
                    permissionState.launchMultiplePermissionRequest()
                    if(permissionState.allPermissionsGranted && bleConnectionState == ConnectionState.Disconnected){
                        viewModel.reconnect()
                    }
                }
                if(event == Lifecycle.Event.ON_STOP){
                    if (bleConnectionState == ConnectionState.Connected){
                        viewModel.disconnect()
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }
    )

//    LaunchedEffect(key1 = permissionState.allPermissionsGranted){
//        if(permissionState.allPermissionsGranted){
//            if(bleConnectionState == ConnectionState.Uninitialized){
//                viewModel.initializeConnection()
//            }
//        }
//    }

    LaunchedEffect(Unit) {
        viewModel.initializeConnection()
    }
    val pressure = viewModel.pressure.value
    val acceleration = viewModel.acceleration.value
    val cop = viewModel.cop.value
    val angularRate = viewModel.angularRate.value

    val dataSize = listOf(
        pressure.size,
        acceleration.size,
        cop.size,
        angularRate.size
    ).maxOrNull() ?: 0

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text(
            text = "Sensor Data Table",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(vertical = 8.dp)
        ) {
            TableCell("Index", weight = 0.5f, bold = true)
            TableCell("Pressure", weight = 1f, bold = true)
            TableCell("Acceleration", weight = 1f, bold = true)
            TableCell("COP", weight = 1f, bold = true)
            TableCell("AngularRate", weight = 1f, bold = true)
        }

        LazyColumn {
            items((0 until dataSize).toList()) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    TableCell(index.toString(), weight = 0.5f)
                    TableCell(pressure.getOrNull(index)?.toString() ?: "-", weight = 1f)
                    TableCell(acceleration.getOrNull(index)?.toString() ?: "-", weight = 1f)
                    TableCell(cop.getOrNull(index)?.toString() ?: "-", weight = 1f)
                    TableCell(angularRate.getOrNull(index)?.toString() ?: "-", weight = 1f)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Device: ${viewModel.device}", style = MaterialTheme.typography.bodyLarge)
        Text("Timestamp: ${viewModel.timestamp}", style = MaterialTheme.typography.bodyLarge)
        Text("Total Force: ${viewModel.totalForce}", style = MaterialTheme.typography.bodyLarge)
        Text("Connection State: ${viewModel.connectionState.value}", style = MaterialTheme.typography.bodyLarge)
    }
//    val sensorDataList = viewModel.sensorDataFlow.collectAsState()
//    LazyColumn {
//        items(sensorDataList.value) { data ->
//            Card(
//                modifier = Modifier
//                    .padding(8.dp)
//                    .fillMaxWidth()
//            ) {
//                data.let {
//                    Text("Device: ${data.deviceAddress}")
//                    Text("Time: ${data.timestamp}")
//                    Text("Total Force: ${data.totalForce}")
//                    Text("Pressure: ${data.pressure.joinToString()}")
//                    Text("Acceleration: ${data.acceleration.joinToString()}")
//                    Text("Angular Rate: ${data.angularRate.joinToString()}")
//                    Text("CoP: ${data.cop.joinToString()}")
//                }
//            }
//        }
//    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    bold: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(weight)
            .padding(horizontal = 4.dp),
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
    )
}