@file:Suppress("DEPRECATION")

package com.example.musicsensor.data.ble

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.musicsensor.data.ConnectionState
import com.example.musicsensor.data.SensorData
import com.example.musicsensor.data.SensorReceiveManager
import com.example.musicsensor.util.Resource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import moticon_insole3.proto.Common
import moticon_insole3.proto.insole.Insole
import java.util.UUID
import javax.inject.Inject

class SensorBLEReceiveManager @Inject constructor(
    private val bluetoothAdapter: BluetoothAdapter,
    private val context: Context
) : SensorReceiveManager {
//    private val DEVICE_NAME = "Jinou_Sensor_HumiTemp"
//    private val TEMP_HUMIDITY_SERVICE_UIID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e"
//    private val TEMP_HUMIDITY_CHARACTERISTICS_UUID = "6e400002-b5a3-f393-e0a9-e50e24dcca9e"

    private var leftGatt: BluetoothGatt? = null
    private var rightGatt: BluetoothGatt? = null

    private val serviceUUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
    private val txUUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e") // Notify
    private val descriptorUUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    private val allowedDeviceAddresses = setOf("EF:1A:E0:87:54:D4", "D4:59:34:74:15:2B")

    override val data: MutableSharedFlow<Resource<SensorData>> = MutableSharedFlow()

    private val bleScanner by lazy {
        bluetoothAdapter.bluetoothLeScanner
    }

    private val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .build()
    private val discoveredGattCache = mutableMapOf<String, BluetoothGatt>()
    private val validGattList = mutableListOf<BluetoothGatt>()
//    private var gatt: BluetoothGatt? = null

    private var isScanning = false

    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    private val scanCallback = object : ScanCallback(){

        @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN])
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            if(result.device.address in allowedDeviceAddresses){
                coroutineScope.launch {
                    data.emit(Resource.Loading(message = "Connecting to device..."))
                }
//                if(isScanning){
//                    result.device.connectGatt(context,false, gattCallback)
//                    isScanning = false
//                    bleScanner.stopScan(this)
//                }
            val device = result.device ?: return
            if (!discoveredGattCache.containsKey(device.address) and isScanning) {
                Log.d("BLE_SCAN", "Discovered: ${device.address}")
                isScanning = false
                val gatt = device.connectGatt(context, false, gattCallback)
                discoveredGattCache[device.address] = gatt
            }

            // Stop scanning when we already have 2 valid gatt connections
            if (validGattList.size >= 2) {
                bleScanner.stopScan(this)
                Log.d("BLE_SCAN", "Scan stopped. Two valid devices connected.")
            }
            }
        }
    }

    private var currentConnectionAttempt = 1
    private var MAXIMUM_CONNECTION_ATTEMPTS = 50

    private val gattCallback = object : BluetoothGattCallback(){
        @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN])
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
//            if(status == BluetoothGatt.GATT_SUCCESS){
                Log.d("BLE_Connect", "Data from ${gatt.device.address} ${gatt.device.uuids}")
                if(newState == BluetoothProfile.STATE_CONNECTED){
                    coroutineScope.launch {
                        data.emit(Resource.Loading(message = "Discovering Services..."))
                    }
                    Log.d("BLE_CONN", "Connected: ${gatt.device.address}")
                    gatt.discoverServices()
                    when (gatt.device.address) {
                        "EF:1A:E0:87:54:D4" -> this@SensorBLEReceiveManager.leftGatt = gatt
                        "D4:59:34:74:15:2B" -> this@SensorBLEReceiveManager.rightGatt = gatt
                    }
//                    this@SensorBLEReceiveManager.gatt = gatt
                } else if(newState == BluetoothProfile.STATE_DISCONNECTED){
                    coroutineScope.launch {
                        data.emit(Resource.Success(data = SensorData(
                            deviceAddress = "00:00:00:00:00:00", // placeholder address
                            timestamp = System.currentTimeMillis(), // or 0L if needed
                            pressure = emptyList(),
                            acceleration = emptyList(),
                            angularRate = emptyList(),
                            totalForce = 0,
                            cop = emptyList(),
                            connectionState = ConnectionState.Disconnected
                        )))
                    }
                    Log.d("BLE_CONN", "Disconnected: ${gatt.device.address}")
                    gatt.close()
                    validGattList.remove(gatt)
                    discoveredGattCache.remove(gatt.device.address)
                }
//            }
//            else{
//                gatt.close()
//                validGattList.remove(gatt)
//                discoveredGattCache.remove(gatt.device.address)
                currentConnectionAttempt+=1
                coroutineScope.launch {
                    data.emit(
                        Resource.Loading(
                            message = "Attempting to connect $currentConnectionAttempt/$MAXIMUM_CONNECTION_ATTEMPTS"
                        )
                    )
                }
                if(currentConnectionAttempt<=MAXIMUM_CONNECTION_ATTEMPTS){
                    startReceiving()
                }else{
                    coroutineScope.launch {
                        data.emit(Resource.Error(errorMessage = "Could not connect to ble device"))
                    }
                }
//            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {

            with(gatt) {
                printGattTable()
                Log.d("BLE_Discovered", "Data from ${device.address}")

                coroutineScope.launch {
                    data.emit(Resource.Loading(message = "Adjusting MTU space..."))
                }

                // Request maximum possible MTU
                requestMtu(517)

                // Attempt to get service and characteristic
                val service = getService(serviceUUID)
                val notifyChar = service?.getCharacteristic(txUUID)

                if (notifyChar != null) {
                    Log.d("BLE_NOTIFY", "Notify Char Found: ${device.address}")
                    setCharacteristicNotification(notifyChar, true)

                    val descriptor = notifyChar.getDescriptor(descriptorUUID)
                    descriptor?.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    descriptor?.let { writeDescriptor(it) }

                    requestInsoleInfo(notifyChar, gatt)
                    startLiveService(notifyChar, gatt)
                    sendZeroing(notifyChar, gatt)

                    validGattList.add(gatt)

                    if (validGattList.size == 2) {
//                        bleScanner.stopScan(scanCallback)
                        closeConnection()
                        Log.d("Gatt List", validGattList.toString())
                        Log.d("BLE_NOTIFY", "Two valid devices ready. Scan stopped.")
                    }
                } else {
                    Log.d("BLE_NOTIFY", "Notify Char NOT Found: ${device.address}")
                    gatt.disconnect()
                }
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            val characteristic = findCharacteristics(serviceUUID.toString(), txUUID.toString())
            Log.d("BLE_DATA", "Data from ${gatt.device.address} ${characteristic?.service}")
            if(characteristic == null){
                coroutineScope.launch {
                    data.emit(Resource.Error(errorMessage = "Could not find publisher"))
                }
                return
            }
            enableNotification(characteristic)
            requestInsoleInfo(characteristic, gatt)
            startLiveService(characteristic, gatt)
            sendZeroing(characteristic, gatt)
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        fun requestInsoleInfo(txCharacteristic: BluetoothGattCharacteristic, gatt: BluetoothGatt) {
            val infoReq = Insole.InsoleInfoReq.newBuilder()
                .setType(Common.InsoleInfoType.ALL)
                .build()
            Log.d("Request Insole", infoReq.isInitialized.toString())
            val bytesToSend = infoReq.toByteArray()
            txCharacteristic.value = bytesToSend
            gatt.writeCharacteristic(txCharacteristic)
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        fun startLiveService(txCharacteristic: BluetoothGattCharacteristic, gatt: BluetoothGatt) {
            val serviceConfig = Common.ServiceConfig.newBuilder().setServiceType(Common.ServiceType.LIVE)
                .build()
            val startService = Insole.InsoleStartService.newBuilder().setServiceConfig(serviceConfig)
                .build()
            Log.d("Start Service", startService.isInitialized.toString())
            val bytes = startService.toByteArray()
            txCharacteristic.value = bytes
            gatt.writeCharacteristic(txCharacteristic)
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        fun sendZeroing(txCharacteristic: BluetoothGattCharacteristic, gatt: BluetoothGatt) {
            val zeroing = Common.Zeroing.newBuilder()
                .setMode(Common.ZeroingMode.AUTO)
                .setSource(Common.ZeroingSource.MANUAL)
                .build()
            Log.d("Zeroing", zeroing.isInitialized.toString())
            txCharacteristic.value = zeroing.toByteArray()
            gatt.writeCharacteristic(txCharacteristic)
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        fun stopLiveService(txCharacteristic: BluetoothGattCharacteristic, gatt: BluetoothGatt) {
            val stopService = Insole.InsoleStopService.newBuilder().build()
            txCharacteristic.value = stopService.toByteArray()
            gatt.writeCharacteristic(txCharacteristic)
        }


        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            with(characteristic){
                when(uuid){

                    UUID.fromString(txUUID.toString()) -> {
                        val pressureData = Common.DataMessage.parseFrom(characteristic.value)
                        Log.d("BLE_DATA", "Data from ${gatt.device.address} @ ${pressureData.totalForce}")
                        val sensorData = SensorData(
                            deviceAddress = gatt.device.address,
                            timestamp = pressureData.time,
                            pressure = pressureData.pressureList,
                            acceleration = pressureData.accelerationList,
                            angularRate = pressureData.angularList,
                            totalForce = pressureData.totalForce,
                            cop = pressureData.copList,
                            connectionState = ConnectionState.Connected
                        )
                        coroutineScope.launch {
                            data.emit(
                                Resource.Success(data = sensorData)
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun enableNotification(characteristic: BluetoothGattCharacteristic){
        val cccdUuid = UUID.fromString(CCCD_DESCRIPTOR_UUID)
        val payload = when {
            characteristic.isIndicatable() -> BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            characteristic.isNotifiable() -> BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            else -> return
        }

        characteristic.getDescriptor(cccdUuid)?.let { cccdDescriptor ->
            if(leftGatt?.setCharacteristicNotification(characteristic, true) == false){
                Log.d("BLEReceiveManager","set characteristics notification failed")
                return
            }
            if(rightGatt?.setCharacteristicNotification(characteristic, true) == false){
                Log.d("BLEReceiveManager","set characteristics notification failed")
                return
            }
            writeDescription(cccdDescriptor, payload)
        }
    }

    @SuppressLint("MissingPermission")
    private fun writeDescription(descriptor: BluetoothGattDescriptor, payload: ByteArray){
        leftGatt?.let { gatt ->
            descriptor.value = payload
            gatt.writeDescriptor(descriptor)
        } ?: error("Not connected to a BLE device!")
        rightGatt?.let { gatt ->
            descriptor.value = payload
            gatt.writeDescriptor(descriptor)
        } ?: error("Not connected to a BLE device!")
    }

    private fun findCharacteristics(serviceUUID: String, characteristicsUUID:String):BluetoothGattCharacteristic?{
        return leftGatt?.services?.find { service ->
            service.uuid.toString() == serviceUUID
        }?.characteristics?.find { characteristics ->
            characteristics.uuid.toString() == characteristicsUUID
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun startReceiving() {
        coroutineScope.launch {
            data.emit(Resource.Loading(message = "Scanning Ble devices..."))
        }
        isScanning = true
        bleScanner.startScan(null,scanSettings,scanCallback)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun reconnect() {
        leftGatt?.connect()
        rightGatt?.connect()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun disconnect() {
//        gatt?.disconnect()
        validGattList.forEach {
            it.disconnect()
            it.close()
        }
        validGattList.clear()
        discoveredGattCache.clear()
    }



    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN])
    override fun closeConnection() {
        bleScanner.stopScan(scanCallback)
        val characteristic = findCharacteristics(serviceUUID.toString(), txUUID.toString())
        if(characteristic != null){
            disconnectCharacteristic(characteristic)
        }
        leftGatt?.close()
        rightGatt?.close()
    }

    @SuppressLint("MissingPermission")
    private fun disconnectCharacteristic(characteristic: BluetoothGattCharacteristic){
        val cccdUuid = UUID.fromString(CCCD_DESCRIPTOR_UUID)
        characteristic.getDescriptor(cccdUuid)?.let { cccdDescriptor ->
            if(leftGatt?.setCharacteristicNotification(characteristic,false) == false){
                Log.d("TempHumidReceiveManager","set charateristics notification failed")
                return
            }
            if(rightGatt?.setCharacteristicNotification(characteristic,false) == false){
                Log.d("TempHumidReceiveManager","set charateristics notification failed")
                return
            }
            writeDescription(cccdDescriptor, BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE)
        }
    }

}