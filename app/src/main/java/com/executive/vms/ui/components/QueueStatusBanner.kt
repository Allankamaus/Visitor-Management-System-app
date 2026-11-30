package com.executive.vms.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.theme.*

@Composable
fun QueueStatusBanner(
    modifier: Modifier = Modifier,
    awaitingActionCount: Int = 4
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Queue Status Label & Counter Chip
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QUEUE STATUS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryText,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(LocationChipBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$awaitingActionCount Awaiting Action",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocationChipText
                )
            }
        }

        // Live Syncing Indicator
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(GatewaysActiveText)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Live Syncing",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
        }
    }
}
