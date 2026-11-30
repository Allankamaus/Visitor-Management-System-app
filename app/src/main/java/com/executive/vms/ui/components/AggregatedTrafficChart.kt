package com.executive.vms.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.executive.vms.model.DailyTrafficData
import com.executive.vms.theme.LocationChipText
import com.executive.vms.theme.PrimaryButtonBg
import com.executive.vms.theme.PrimaryText
import com.executive.vms.theme.SecondaryText

@Composable
fun AggregatedTrafficChart(
    trafficData: List<DailyTrafficData>,
    modifier: Modifier = Modifier
) {
    val maxCount = trafficData.maxOfOrNull { it.count } ?: 40

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Bottom
    ) {
        trafficData.forEach { data ->
            val barHeightFraction = (data.count.toFloat() / maxCount.toFloat()).coerceIn(0.1f, 1f)
            val barColor = if (data.isHighlighted) PrimaryButtonBg else Color(0xFF64748B)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                // Number label on top of bar
                Text(
                    text = "${data.count}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Bar Shape
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight(barHeightFraction * 0.75f)
                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        .background(barColor)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Day Label below bar
                Text(
                    text = data.day,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocationChipText
                )
            }
        }
    }
}
