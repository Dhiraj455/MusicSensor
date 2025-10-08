package com.example.musicsensor.screens

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicsensor.data.ConnectionState
import com.example.musicsensor.data.SensorReceiveManager
import com.example.musicsensor.data.SensorData
import com.example.musicsensor.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SensorViewModel @Inject constructor(
    private val sensorReceiveManager: SensorReceiveManager
) : ViewModel() {
    var initializingMessage = mutableStateOf<String?>(null)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    var device = mutableStateOf<String?>(null)
        private set

    var totalForce = mutableStateOf<Int?>(null)
        private set

    var timestamp = mutableStateOf<Long?>(null)
        private set

    var pressure = mutableStateOf<List<Int>>(emptyList())
        private set

    var acceleration = mutableStateOf<List<Float>>(emptyList())
        private set

    var cop = mutableStateOf<List<Float>>(emptyList())
        private set

    var angularRate = mutableStateOf<List<Float>>(emptyList())
        private set

    var connectionState = mutableStateOf<ConnectionState>(ConnectionState.CurrentlyInitializing)
        private set

    private fun subscribeToChanges() {
        viewModelScope.launch {
            sensorReceiveManager.data.collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val data = result.data
                        connectionState.value = data.connectionState
                        pressure.value = data.pressure
                        acceleration.value = data.acceleration
                        cop.value = data.cop
                        angularRate.value = data.angularRate
                        device.value = data.deviceAddress
                        timestamp.value = data.timestamp
                        totalForce.value = data.totalForce
                    }

                    is Resource.Loading -> {
                        initializingMessage.value = result.message
                    }

                    is Resource.Error -> {
                        errorMessage.value = result.errorMessage
                    }
                }
            }
        }
    }

    fun disconnect(){
        sensorReceiveManager.disconnect()
    }

    fun reconnect(){
        sensorReceiveManager.reconnect()
    }

    fun initializeConnection(){
        errorMessage.value = null
        subscribeToChanges()
        sensorReceiveManager.startReceiving()
    }

    override fun onCleared() {
        super.onCleared()
        sensorReceiveManager.closeConnection()
    }
//    private val _sensorDataFlow = MutableStateFlow<List<SensorData>>(emptyList())
//    val sensorDataFlow: StateFlow<List<SensorData>> = _sensorDataFlow
//
//    fun updateSensorData(data: SensorData) {
//        _sensorDataFlow.value = _sensorDataFlow.value + data
//    }
}

