
# 🎵 Music Sensor App

The **Music Sensor App** is an Android application that combines **music playback** with **real-time sensor data** from two **Moticon OpenGo** smart insoles. This project was developed as part of a research initiative exploring **sensor-driven interactions** and **motion-based responsiveness** in music applications.

---

## 🚀 Features

* 🎧 **Functional Music Player** – Play, pause, and manage your songs.
* 📡 **Dual BLE Connectivity** – Connects to **two sensor insoles (left and right)** simultaneously via **Bluetooth Low Energy (BLE)**.
* 📊 **Real-time Sensor Data** – Retrieves and displays live readings such as:

  * Pressure
  * Acceleration
  * Angular rate
  * Center of Pressure (CoP)
  * Total Force
* 🧠 **Protobuf Integration** – Uses `insole.proto` and `common.proto` to encode and decode BLE data structures from the insoles.
* ⚙️ **Dynamic Connection Handling** – Automatically scans, connects, and manages multiple BLE devices with status tracking.

---

## 🧩 Project Structure

```
app/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/example/musicsensor/
 │   │   │   ├── data/                
 │   │   │   ├── di/                 
 │   │   │   ├── musicData/          
 │   │   │   ├── screens/             
 │   │   │   ├── ui/                  
 │   │   │   ├── util/                
 │   │   │   ├── BLEApplication.kt    
 │   │   │   └── MainActivity.kt     
 │   │   │
 │   │   ├── proto/moticon_insole3/proto/
 │   │   │   └── insole/
 │   │   │        ├── insole.proto    
 │   │   │        └── common.proto   
 └── build.gradle

```

---

## 🔧 Setup

1. **Clone the repository**

   ```bash
   git clone https://github.com/Dhiraj455/MusicSensor.git
   cd MusicSensor
   ```

2. **Open in Android Studio**

   * Make sure you’re using **Android Studio Flamingo or newer**.
   * Let Gradle sync automatically.

3. **Build the Proto Files**

   * The project uses **Protocol Buffers (protobuf)**.
   * The `.proto` files are located under `app/src/main/proto/`.
   * The Gradle plugin automatically generates Kotlin classes from these files.

4. **Grant Permissions**

   * Ensure your app has the following permissions in `AndroidManifest.xml`:

     ```xml
     <uses-permission android:name="android.permission.BLUETOOTH" />
     <uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
     <uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
     <uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
     <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
     ```

5. **Run the App**

   * Connect your **two sensor insoles** (left & right).
   * Launch the app and start scanning to establish BLE connections.
   * Once connected, the sensor data will be displayed live on the Sensor screen.

---

## 🧠 Tech Stack

* **Language:** Kotlin
* **Framework:** Jetpack Compose
* **Architecture:** MVVM
* **Bluetooth:** Android BLE API
* **Serialization:** Protocol Buffers (`protobuf-javalite`)
* **Asynchronous:** Kotlin Coroutines + Flows

---

## 🧪 Future Improvements

* Map sensor data to **music responsiveness** (e.g., change tempo based on pressure).
* Add **data visualization charts** for live readings.
* Implement **cloud synchronization** for recording and analysis.
* Improve **BLE reconnection stability** for long sessions.

