package com.tripmanager.presentation.trip.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tripmanager.domain.model.Activity
import com.tripmanager.domain.model.ActivityType
import com.tripmanager.presentation.theme.*

@Composable
fun ActivityItem(
    activity: Activity,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Vertical Timeline Line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Primary)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .weight(1f)
                        .background(Color.LightGray.copy(alpha = 0.5f))
                )
            }
        }

        // Activity Card
        Card(
            modifier = Modifier
                .padding(start = 16.dp, bottom = 24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Icon
                Surface(
                    color = getCategoryColor(activity.type).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getCategoryIcon(activity.type),
                            contentDescription = null,
                            tint = getCategoryColor(activity.type),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(
                        text = activity.title,
                        style = Typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activity.time ?: "Flexible Time",
                        style = Typography.bodySmall,
                        color = TextSecondary
                    )
                    if (activity.location.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = TextSecondary
                            )
                            Text(
                                text = activity.location,
                                style = Typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getCategoryIcon(type: ActivityType): ImageVector {
    return when (type) {
        ActivityType.TRANSPORT -> Icons.Default.DirectionsBus
        ActivityType.ACCOMMODATION -> Icons.Default.Home
        ActivityType.FOOD -> Icons.Default.Restaurant
        ActivityType.SIGHTSEEING -> Icons.Default.CameraAlt
        ActivityType.SIGHTSEEING -> Icons.Default.Museum
        else -> Icons.Default.Event
    }
}

fun getCategoryColor(type: ActivityType): Color {
    return when (type) {
        ActivityType.TRANSPORT -> Color(0xFF3B82F6) // Blue
        ActivityType.ACCOMMODATION -> Color(0xFF8B5CF6) // Purple
        ActivityType.FOOD -> Color(0xFFF59E0B) // Orange
        ActivityType.SIGHTSEEING -> Color(0xFF10B981) // Emerald
        else -> Primary
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, ActivityType, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var dayNumber by remember { mutableStateOf("1") }
    var selectedType by remember { mutableStateOf(ActivityType.SIGHTSEEING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Roadmap", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayNumber,
                        onValueChange = { if (it.all { char -> char.isDigit() }) dayNumber = it },
                        label = { Text("Day") },
                        modifier = Modifier.weight(0.3f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("What are you planning?") },
                        modifier = Modifier.weight(0.7f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (e.g. 10:00 AM)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Text("Category", style = Typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val types = listOf(ActivityType.TRANSPORT, ActivityType.FOOD, ActivityType.SIGHTSEEING, ActivityType.ACCOMMODATION)
                    types.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { 
                                Icon(
                                    getCategoryIcon(type), 
                                    contentDescription = null, 
                                    modifier = Modifier.size(16.dp)
                                ) 
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val day = dayNumber.toIntOrNull() ?: 1
                    onConfirm(title, location, time, selectedType, day) 
                },
                enabled = title.isNotEmpty()
            ) {
                Text("Add Plan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
