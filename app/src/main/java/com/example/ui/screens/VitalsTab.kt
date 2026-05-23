package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HealthVitalLog
import com.example.data.SideEffectLog
import com.example.viewmodel.MedicalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VitalsTab(
    viewModel: MedicalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vitals by viewModel.healthVitals.collectAsStateWithLifecycle()
    val sideEffects by viewModel.sideEffects.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("vitals") } // "vitals" or "effects"
    var showAddVitalDialog by remember { mutableStateOf(false) }
    var showAddEffectDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (activeSubTab == "vitals") showAddVitalDialog = true
                    else showAddEffectDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_vitals_or_effects_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Log New Activity"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Sliding custom Sub-Tab Segment Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(4.dp)
            ) {
                val isVitals = activeSubTab == "vitals"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isVitals) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .clickable { activeSubTab = "vitals" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isVitals) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Health Vitals",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isVitals) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (!isVitals) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .clickable { activeSubTab = "effects" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (!isVitals) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Side Effects",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (!isVitals) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                modifier = Modifier.weight(1f),
                label = "VitalsTabSubContent"
            ) { targetTab ->
                if (targetTab == "vitals") {
                    VitalsList(
                        vitals = vitals,
                        onDelete = { viewModel.deleteHealthVitalLog(it) }
                    )
                } else {
                    SideEffectsList(
                        effects = sideEffects,
                        onDelete = { viewModel.deleteSideEffectLog(it) }
                    )
                }
            }
        }
    }

    // Modal Add Dialogues
    if (showAddVitalDialog) {
        AddVitalDialog(
            onDismiss = { showAddVitalDialog = false },
            onConfirm = { sys, dia, pulse, w, t, notes ->
                viewModel.addHealthVital(sys, dia, pulse, w, t, notes)
                showAddVitalDialog = false
                Toast.makeText(context, "Vitals logged!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAddEffectDialog) {
        AddSideEffectDialog(
            onDismiss = { showAddEffectDialog = false },
            onConfirm = { symptom, severity, notes ->
                viewModel.addSideEffectLog(symptom, severity, notes)
                showAddEffectDialog = false
                Toast.makeText(context, "Symptom logged!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun VitalsList(
    vitals: List<HealthVitalLog>,
    onDelete: (Int) -> Unit
) {
    if (vitals.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No vitals registered yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap the '+' action button to log blood pressure, weight, heart rates or temperatures.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.background(Color.Transparent)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vitals) { log ->
                VitalCard(log = log, onDelete = { onDelete(log.id) })
            }
        }
    }
}

@Composable
fun SideEffectsList(
    effects: List<SideEffectLog>,
    onDelete: (Int) -> Unit
) {
    if (effects.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No symptoms logged",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Log dizziness, dry mouth, nausea or fatigue when taking newly assigned treatments to evaluate toleration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(effects) { log ->
                SideEffectCard(log = log, onDelete = { onDelete(log.id) })
            }
        }
    }
}

@Composable
fun VitalCard(
    log: HealthVitalLog,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()).format(Date(log.timestamp))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vital_card_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete vitals log entry",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Grid of Vitals metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (log.systolicBp != null && log.diastolicBp != null) {
                    VitalIndicator(
                        label = "BLOOD PRESS.",
                        value = "${log.systolicBp}/${log.diastolicBp}",
                        unit = "mmHg"
                    )
                }
                if (log.heartRate != null) {
                    VitalIndicator(
                        label = "HEART RATE",
                        value = "${log.heartRate}",
                        unit = "bpm"
                    )
                }
                if (log.temperatureCelsius != null) {
                    VitalIndicator(
                        label = "TEMP.",
                        value = "${log.temperatureCelsius}",
                        unit = "°C"
                    )
                }
                if (log.weightKg != null) {
                    VitalIndicator(
                        label = "WEIGHT",
                        value = "${log.weightKg}",
                        unit = "kg"
                    )
                }
            }

            if (log.notes.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Description: ${log.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun VitalIndicator(label: String, value: String, unit: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            fontSize = 9.sp
        )
    }
}

@Composable
fun SideEffectCard(
    log: SideEffectLog,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()).format(Date(log.timestamp))

    val severityColor = when (log.severity.lowercase()) {
        "severe" -> Color(0xFFC62828)
        "moderate" -> Color(0xFFE65100)
        else -> Color(0xFF2E7D32)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("side_effect_card_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = log.symptom,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Badge(
                        containerColor = severityColor.copy(alpha = 0.1f),
                        contentColor = severityColor
                    ) {
                        Text(
                            log.severity,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                if (log.notes.isNotEmpty()) {
                    Text(
                        text = "Experience: ${log.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete prescription record",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun AddVitalDialog(
    onDismiss: () -> Unit,
    onConfirm: (sys: Int?, dia: Int?, hr: Int?, weight: Float?, temp: Float?, notes: String) -> Unit
) {
    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Health Vitals") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "Blood Pressure",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = systolic,
                            onValueChange = { systolic = it },
                            label = { Text("Systolic (top)") },
                            placeholder = { Text("120") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("systolic_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = diastolic,
                            onValueChange = { diastolic = it },
                            label = { Text("Diastolic (bottom)") },
                            placeholder = { Text("80") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("diastolic_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = heartRate,
                        onValueChange = { heartRate = it },
                        label = { Text("Pulse / Heart Rate (bpm)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("heart_rate_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weight_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = temperature,
                            onValueChange = { temperature = it },
                            label = { Text("Temp. (°C)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("temp_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Activity notes / Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vital_notes_input"),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            val hasInput = systolic.isNotEmpty() || diastolic.isNotEmpty() || heartRate.isNotEmpty() || weightKg.isNotEmpty() || temperature.isNotEmpty()
            Button(
                onClick = {
                    onConfirm(
                        systolic.toIntOrNull(),
                        diastolic.toIntOrNull(),
                        heartRate.toIntOrNull(),
                        weightKg.toFloatOrNull(),
                        temperature.toFloatOrNull(),
                        notes
                    )
                },
                enabled = hasInput
            ) {
                Text("Save Vitals")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddSideEffectDialog(
    onDismiss: () -> Unit,
    onConfirm: (symptom: String, severity: String, notes: String) -> Unit
) {
    var symptom by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("Mild") }
    var notes by remember { mutableStateOf("") }

    val options = listOf("Mild", "Moderate", "Severe")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Treatment Side Effect") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = symptom,
                    onValueChange = { symptom = it },
                    label = { Text("Symptom (e.g. Dry Mouth, Nausea)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("symptom_input"),
                    singleLine = true
                )

                Text(
                    "Severity Status",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { sStatus ->
                        val selected = severity == sStatus
                        val sColor = when (sStatus) {
                            "Severe" -> Color(0xFFC62828)
                            "Moderate" -> Color(0xFFE65100)
                            else -> Color(0xFF2E7D32)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) sColor
                                    else sColor.copy(alpha = 0.15f)
                                )
                                .clickable { severity = sStatus }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                sStatus,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else sColor
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Duration of incident") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("symptom_notes_input"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (symptom.isNotEmpty()) {
                        onConfirm(symptom, severity, notes)
                    }
                },
                enabled = symptom.isNotEmpty()
            ) {
                Text("Log Incident")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
