package com.tripmanager.presentation.trip

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tripmanager.presentation.auth.components.AuthButton
import com.tripmanager.presentation.auth.components.AuthTextField
import com.tripmanager.presentation.theme.Primary
import com.tripmanager.presentation.theme.TextSecondary
import com.tripmanager.presentation.theme.Typography
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.material.icons.filled.DateRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    viewModel: TripViewModel,
    onNavigateBack: () -> Unit,
    onTripCreated: () -> Unit
) {
    val tripState by viewModel.tripState
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDateRangePickerState()

    LaunchedEffect(tripState) {
        if (tripState is TripActionState.Success) {
            onTripCreated()
            viewModel.resetState()
        }
    }

    if (showDatePicker) {
        DateRangePickerDialog(
            state = datePickerState,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                viewModel.startDate = datePickerState.selectedStartDateMillis
                viewModel.endDate = datePickerState.selectedEndDateMillis
                showDatePicker = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Edit Trip" else "Create New Trip", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (viewModel.isEditing) "Update your travel plans" else "Dream your next journey",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            AuthTextField(
                value = viewModel.name,
                onValueChange = { viewModel.name = it },
                label = "Trip Name (e.g. Summer in Bali)"
            )

            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = viewModel.destination,
                onValueChange = { viewModel.destination = it },
                label = "Destination"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date Selection Button
            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Primary)
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text("Travel Dates", style = Typography.labelSmall, color = TextSecondary)
                        val dateText = if (viewModel.startDate != null && viewModel.endDate != null) {
                            "${dateFormat.format(Date(viewModel.startDate!!))} - ${dateFormat.format(Date(viewModel.endDate!!))}"
                        } else {
                            "Select dates"
                        }
                        Text(dateText, style = Typography.bodyLarge, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AuthTextField(
                value = viewModel.description,
                onValueChange = { viewModel.description = it },
                label = "Short Description",
                modifier = Modifier.height(120.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (tripState is TripActionState.Error) {
                Text(
                    text = (tripState as TripActionState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            AuthButton(
                text = if (viewModel.isEditing) "Save Changes" else "Create Trip",
                onClick = { viewModel.saveTrip() },
                isLoading = tripState is TripActionState.Loading,
                enabled = viewModel.name.isNotBlank() && viewModel.destination.isNotBlank()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerDialog(
    state: DateRangePickerState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DateRangePicker(
            state = state,
            modifier = Modifier.weight(1f),
            title = { Text("Select trip dates", modifier = Modifier.padding(16.dp)) },
            headline = { Text("When are you going?", modifier = Modifier.padding(16.dp)) },
            showModeToggle = false
        )
    }
}
