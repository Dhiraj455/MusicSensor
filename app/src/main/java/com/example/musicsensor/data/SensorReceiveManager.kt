package com.example.musicsensor.data

import com.example.musicsensor.util.Resource
import kotlinx.coroutines.flow.MutableSharedFlow

interface SensorReceiveManager {

    val data: MutableSharedFlow<Resource<SensorData>>

    fun reconnect()

    fun disconnect()

    fun startReceiving()

    fun closeConnection()
}