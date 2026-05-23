package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CheckCircle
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
import com.example.data.BloodSugarLog
import com.example.viewmodel.MedicalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodSugarTab(
    viewModel: MedicalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sugarLogs by viewModel.bloodSugarLogs.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    // Biweekly statistics calculator (14 days window)
    val biweeklyLogs = remember(sugarLogs) {
        val fourteenDaysAgo = System.currentTimeMillis() - (14L * 24 * 60 * 60 * 1000)
        sugarLogs.filter { it.timestamp >= fourteenDaysAgo }
    }

    val stats = remember(biweeklyLogs) {
        if (biweeklyLogs.isEmpty()) null
        else {
            val readings = biweeklyLogs.map { it.reading }
            val avg = readings.average()
            val max = readings.max()
            val min = readings.min()
            Triple(avg, max, min)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_blood_sugar_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Log Blood Sugar Reading"
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Biweekly Glycemic Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Biweekly Glycemic Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    "Last 14 Days",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }

                        if (stats == null) {
                            Text(
                                text = "Insufficent logged data to calculate averages. Log your first reading below to establish reports.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatField(
                                    label = "AVERAGE",
                                    value = String.format(Locale.getDefault(), "%.1f", stats.first),
                                    unit = "mg/dL",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatField(
                                    label = "HIGHEST",
                                    value = stats.second.toInt().toString(),
                                    unit = "mg/dL",
                                    color = if (stats.second > 180f) Color(0xFFC85A17) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                StatField(
                                    label = "LOWEST",
                                    value = stats.third.toInt().toString(),
                                    unit = "mg/dL",
                                    color = if (stats.third < 70f) Color(0xFFC85A17) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Export to Excel / CSV CTA Card
            if (sugarLogs.isNotEmpty()) {
                item {
                    Button(
                        onClick = { viewModel.shareBloodSugarExcelReport(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("export_excel_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1E7145), // Classic Excel green branding color
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Export Excel Report for Doctor",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Report",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Glycemic Log List Section
            item {
                Text(
                    "Glycemic Logs History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (sugarLogs.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "No glycemic readings logged yet",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Ensure periodic tracking of fasting or post-meal glucose to review health charts with your physician.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(sugarLogs) { log ->
                    BloodSugarCard(
                        log = log,
                        onDelete = { viewModel.deleteBloodSugarLog(log.id) }
                    )
                }
            }
        }
    }

    // Dialogue to Add glucose log
    if (showAddDialog) {
        AddBloodSugarDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { reading, mealCtx, notes ->
                viewModel.addBloodSugarLog(reading, mealCtx, notes)
                showAddDialog = false
                Toast.makeText(context, "Blood sugar reading saved!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun StatField(
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = color
        )
        Text(
            unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun BloodSugarCard(
    log: BloodSugarLog,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatted = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(log.timestamp))

    // Medical clinical thresholds
    val classification = when {
        log.reading < 70 -> "Low"
        log.reading > 140 && (log.mealContext == "Fasting" || log.mealContext == "Before Meal") -> "High"
        log.reading > 180 && (log.mealContext == "After Meal") -> "High"
        else -> "Normal"
    }

    val badgeColor = when (classification) {
        "High" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        "Low" -> Color(0xFFE8F0FE) to Color(0xFF1967D2)
        else -> Color(0xFFE6F4EA) to Color(0xFF137333)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sugar_log_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.6.dp)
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
                        "${log.reading.toInt()} mg/dL",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Context badge
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            log.mealContext,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Classification clinical seal
                    Badge(
                        containerColor = badgeColor.first,
                        contentColor = badgeColor.second
                    ) {
                        Text(
                            classification,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    dateFormatted,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                if (log.notes.isNotEmpty()) {
                    Text(
                        "Notes: ${log.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun AddBloodSugarDialog(
    onDismiss: () -> Unit,
    onConfirm: (reading: Float, mealContext: String, notes: String) -> Unit
) {
    var readingInput by remember { mutableStateOf("") }
    var mealContext by remember { mutableStateOf("Fasting") }
    var notes by remember { mutableStateOf("") }

    val options = listOf("Fasting", "Before Meal", "After Meal", "Bedtime")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Blood Sugar reading") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val isNum = readingInput.toFloatOrNull() != null
                OutlinedTextField(
                    value = readingInput,
                    onValueChange = { readingInput = it },
                    label = { Text("Reading (mg/dL)") },
                    isError = readingInput.isNotEmpty() && !isNum,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sugar_reading_input"),
                    singleLine = true
                )

                Text(
                    "Meal Association",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { context ->
                        val selected = mealContext == context
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                )
                                .clickable { mealContext = context }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                context.replace(" Meal", ""),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Description / Notes (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sugar_notes_input"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            val valid = readingInput.toFloatOrNull() != null
            Button(
                onClick = {
                    val read = readingInput.toFloatOrNull()
                    if (read != null) {
                        onConfirm(read, mealContext, notes)
                    }
                },
                enabled = valid
            ) {
                Text("Save Reading")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
