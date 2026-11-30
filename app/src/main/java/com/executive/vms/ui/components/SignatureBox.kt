package com.executive.vms.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.theme.LocationChipBg
import com.executive.vms.theme.SecondaryText

@Composable
fun SignatureBox(
    modifier: Modifier = Modifier,
    signedCaption: String = "Signed on device at check-in portal",
    verifiedTokenText: String = "VERIFIED TOKEN"
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFEFF6FF))
                .padding(8.dp)
        ) {
            // Draw smooth decorative signature curve
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(size.width * 0.45f, size.height * 0.55f)
                    cubicTo(
                        size.width * 0.50f, size.height * 0.2f,
                        size.width * 0.55f, size.height * 0.8f,
                        size.width * 0.60f, size.height * 0.4f
                    )
                    cubicTo(
                        size.width * 0.65f, size.height * 0.3f,
                        size.width * 0.70f, size.height * 0.6f,
                        size.width * 0.75f, size.height * 0.45f
                    )
                    lineTo(size.width * 0.82f, size.height * 0.5f)
                }
                drawPath(
                    path = path,
                    color = Color(0xFF0F172A),
                    style = Stroke(width = 4f)
                )
            }

            // Verified token tag at bottom right
            Text(
                text = verifiedTokenText,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 0.5.sp,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = signedCaption,
            fontSize = 11.sp,
            color = SecondaryText
        )
    }
}
