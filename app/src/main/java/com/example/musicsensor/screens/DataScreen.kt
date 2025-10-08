package com.example.musicsensor.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.musicsensor.screens.DataScreenViewModel

@Composable
fun DataScreen(viewModel: DataScreenViewModel) {
    val headers1 = listOf(
        "ID", "Name", "Age", "City", "Country", "Email", "Phone", "Status", "Score",
        "Grade", "Department", "Salary", "Joining Date", "Experience", "Remarks"
    )

    // Generate Sample Data (50 Rows, 15 Columns)
    val sampleData = remember {
        List(50) { row ->
            List(headers1.size) { col -> "Row ${row + 1}, Col ${col + 1}" }
        }
    }

//    val sensorData = viewModel.sensorData.observeAsState(emptyList())
//    Log.d("Sensor Data", sensorData.value.toString())

    val headers = listOf(
        "ID", "Position", "Raw Data"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Data Table",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            // Enable Horizontal Scrolling
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
            ) {
                // Table Header
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary)
                        .wrapContentHeight()
                ) {
                    headers.forEach { header ->
                        TableCell(header, isHeader = true)
                    }
                }

                // Table Data (Rows)
                LazyColumn {
                    items(sampleData) { row ->
                        Row(
                            modifier = Modifier
                                .wrapContentHeight()
                        ) {
                            row.forEach { cell ->
                                TableCell(cell, isHeader = false)
                            }
                        }
                    }
                }
            }
        }
    }
//    LaunchedEffect(Unit) {
//        viewModel.startListening()
//    }
//
//    // Stop listening when the composable is disposed
//    DisposableEffect(Unit) {
//        onDispose {
//            viewModel.stopListening()
//        }
//    }
}

// Adjusted Table Cell
@Composable
fun TableCell(text: String, isHeader: Boolean) {
    Text(
        text = text,
        modifier = Modifier
            .width(120.dp)  // Adjust column width
            .padding(8.dp),
        style = if (isHeader) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
        color = if (isHeader) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    )
}