package com.executive.vms.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.theme.GatewaysActiveText
import com.executive.vms.theme.GatewaysDotColor
import com.executive.vms.theme.LocationChipBg
import com.executive.vms.theme.LocationChipText

@Composable
fun LocationBanner(
    modifier: Modifier = Modifier,
    locationName: String = "North District"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Location Tag Chip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(LocationChipBg)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Location",
                tint = LocationChipText,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Location: $locationName",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = LocationChipText
            )
        }

        // Gateways Active Indicator
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(GatewaysDotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Gateways Active",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GatewaysActiveText
            )
        }
    }
}
