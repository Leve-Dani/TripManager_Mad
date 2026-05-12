package com.tripmanager.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tripmanager.domain.model.Trip
import com.tripmanager.domain.model.TripStatus
import com.tripmanager.presentation.theme.*

@Composable
fun TripCard(
    trip: Trip,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Placeholder for image or AsyncImage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f))
            ) {
                if (trip.coverPhotoUrl != null) {
                    AsyncImage(
                        model = trip.coverPhotoUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                // Status Badge
                StatusBadge(
                    status = trip.status,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = trip.name,
                    style = Typography.titleLarge,
                    color = TextPrimary
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Primary
                    )
                    Text(
                        text = trip.destination,
                        style = Typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                Text(
                    text = "Organizer: ${if (trip.organizerId.isNotEmpty()) "You" else "Unknown"}",
                    style = Typography.bodyLarge.copy(fontSize = 14.sp),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: TripStatus, modifier: Modifier = Modifier) {
    val (color, text) = when (status) {
        TripStatus.PLANNING -> Color(0xFF3B82F6) to "Planning"
        TripStatus.CONFIRMED -> Color(0xFF10B981) to "Confirmed"
        TripStatus.ONGOING -> Color(0xFFF59E0B) to "Ongoing"
        TripStatus.COMPLETED -> Color(0xFF64748B) to "Completed"
    }

    Surface(
        color = color,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
