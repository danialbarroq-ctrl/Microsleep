package com.example.microsleep.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicrosleepSettingsScreen(
    onBack: () -> Unit
) {
    var earThreshold by remember { mutableStateOf(0.22f) }
    var closedDurationSeconds by remember { mutableStateOf(1.2f) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var audioAlertEnabled by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings - Anti Microsleep", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE4E5E7))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Detection Sensitivity & Alerts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)

            // EAR Threshold
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F2F4))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("EAR Threshold", fontWeight = FontWeight.Bold)
                        Text(String.format(java.util.Locale.getDefault(), "%.2f", earThreshold), fontWeight = FontWeight.Bold, color = Color(0xFFC97A42))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = earThreshold,
                        onValueChange = { earThreshold = it },
                        valueRange = 0.15f..0.35f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF0A0A0A), activeTrackColor = Color(0xFFC97A42))
                    )
                    Text("Lower value requires eyes to be more tightly closed to trigger detection.", fontSize = 11.sp, color = Color.Gray)
                }
            }

            // Closed Duration Threshold
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F2F4))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Closed Duration Trigger", fontWeight = FontWeight.Bold)
                        Text(String.format(java.util.Locale.getDefault(), "%.1f s", closedDurationSeconds), fontWeight = FontWeight.Bold, color = Color(0xFFC97A42))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = closedDurationSeconds,
                        onValueChange = { closedDurationSeconds = it },
                        valueRange = 0.5f..3.0f,
                        steps = 5,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF0A0A0A), activeTrackColor = Color(0xFFC97A42))
                    )
                    Text("Duration of continuous eye closure before triggering warning.", fontSize = 11.sp, color = Color.Gray)
                }
            }

            // Switches
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F2F4))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibration Alert", fontWeight = FontWeight.Bold)
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = { vibrationEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0A0A0A))
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Audio Alert Tone", fontWeight = FontWeight.Bold)
                        Switch(
                            checked = audioAlertEnabled,
                            onCheckedChange = { audioAlertEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0A0A0A))
                        )
                    }
                }
            }
        }
    }
}
