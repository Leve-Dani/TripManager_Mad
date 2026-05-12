package com.tripmanager.presentation.trip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Add
import com.tripmanager.domain.model.ItineraryDay
import com.tripmanager.domain.model.Activity
import com.tripmanager.domain.model.ActivityType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tripmanager.domain.model.Trip
import com.tripmanager.presentation.theme.Primary
import com.tripmanager.presentation.theme.Surface
import com.tripmanager.presentation.theme.TextPrimary
import com.tripmanager.presentation.theme.TextSecondary
import com.tripmanager.presentation.trip.components.ActivityItem
import com.tripmanager.presentation.trip.components.AddActivityDialog
import com.tripmanager.presentation.trip.components.AddChecklistItemDialog
import com.tripmanager.presentation.trip.components.ChecklistItemView
import com.tripmanager.domain.model.ChecklistItem
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    viewModel: TripDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditTrip: (String) -> Unit
) {
    val state by viewModel.state
    var showAddDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showAddChecklistDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var selectedTab by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
    var showMenu by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    if (showAddDialog) {
        AddActivityDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, location, time, type, day ->
                viewModel.addActivity(title, location, time, type, day)
                showAddDialog = false
            }
        )
    }

    if (showAddChecklistDialog) {
        AddChecklistItemDialog(
            onDismiss = { showAddChecklistDialog = false },
            onConfirm = { title, category ->
                viewModel.addChecklistItem(title, category)
                showAddChecklistDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trip Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Trip") },
                            onClick = {
                                if (state is TripDetailState.Success) {
                                    onEditTrip((state as TripDetailState.Success).trip.id)
                                }
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Trip", color = Color.Red) },
                            onClick = {
                                viewModel.deleteTrip(onNavigateBack)
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (state is TripDetailState.Success) {
                FloatingActionButton(
                    onClick = { 
                        if (selectedTab == 0) showAddDialog = true 
                        else showAddChecklistDialog = true 
                    },
                    containerColor = Primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (val s = state) {
                is TripDetailState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is TripDetailState.Error -> Text(s.message, modifier = Modifier.align(Alignment.Center))
                is TripDetailState.Success -> {
                    TripDetailContent(
                        trip = s.trip,
                        itinerary = s.itinerary,
                        checklist = s.checklist,
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun TripDetailContent(
    trip: Trip,
    itinerary: List<ItineraryDay>,
    checklist: List<ChecklistItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    viewModel: TripDetailViewModel
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val tabs = listOf("Roadmap", "Packing List")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            // Header Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Primary.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Surface(
                        color = Primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Upcoming Trip",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = trip.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Group, 
                            contentDescription = null, 
                            modifier = Modifier.size(16.dp),
                            tint = Primary
                        )
                        Text(
                            text = "${trip.members.size} Collaborators",
                            style = MaterialTheme.typography.bodySmall,
                            color = Primary,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(24.dp)) {
                InfoRow(icon = Icons.Default.LocationOn, label = "Destination", value = trip.destination)
                Spacer(modifier = Modifier.height(16.dp))
                InfoRow(
                    icon = Icons.Default.DateRange,
                    label = "Dates",
                    value = "${dateFormat.format(trip.startDate)} - ${dateFormat.format(trip.endDate)}"
                )
                Spacer(modifier = Modifier.height(16.dp))
                InfoRow(
                    icon = Icons.Default.Info, 
                    label = "Invite Code", 
                    value = trip.inviteCode,
                    isCopyable = true
                )
            }
        }

        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Primary,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { onTabSelected(index) },
                        text = { Text(title, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (selectedTab == 0) {
            // Roadmap Content
            if (itinerary.isEmpty()) {
                item {
                    EmptyBox("No activities planned yet.\nTap below to start Day 1!")
                }
            } else {
                itinerary.forEach { day ->
                    item {
                        Text(
                            text = "Day ${day.dayNumber}",
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    }
                    items(day.activities) { activity ->
                        ActivityItem(
                            activity = activity,
                            isLast = day.activities.lastOrNull() == activity
                        )
                    }
                }
            }
        } else {
            // Checklist Content
            if (checklist.isEmpty()) {
                item {
                    EmptyBox("Nothing on the list yet.\nAdd essentials for the team!")
                }
            } else {
                val categories = checklist.map { it.category }.distinct()
                categories.forEach { category ->
                    item {
                        Text(
                            text = category,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            fontSize = 14.sp
                        )
                    }
                    val categoryItems = checklist.filter { it.category == category }
                    items(categoryItems) { item ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ChecklistItemView(
                                item = item,
                                onToggle = { viewModel.toggleChecklistItem(item) },
                                onClaim = { viewModel.claimChecklistItem(item) },
                                onDelete = { viewModel.deleteChecklistItem(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.LightGray.copy(alpha = 0.1f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = TextSecondary
        )
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String, isCopyable: Boolean = false) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(24.dp))
        Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
            Text(text = label, fontSize = 12.sp, color = TextSecondary)
            Text(text = value, fontSize = 16.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        }
        if (isCopyable) {
            IconButton(onClick = { 
                clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(value))
            }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Primary, modifier = Modifier.size(20.dp))
            }
        }
    }
}
