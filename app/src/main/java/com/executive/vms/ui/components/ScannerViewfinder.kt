package com.executive.vms.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.theme.LocationChipText
import com.executive.vms.theme.SecondaryText
import com.executive.vms.theme.StatusTextBlue

@Composable
fun ScannerViewfinder(
    torchEnabled: Boolean,
    onToggleTorch: () -> Unit,
    isRearCamera: Boolean,
    onToggleCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Infinite animation for laser scan line moving up & down
    val infiniteTransition = rememberInfiniteTransition(label = "laser_scan")
    val laserYFraction by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Header Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Scan QR Code",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Torch Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (torchEnabled) Color(0xFFDBEAFE) else Color(0xFFEFF6FF))
                        .clickable { onToggleTorch() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Torch",
                            tint = if (torchEnabled) StatusTextBlue else SecondaryText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Torch",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (torchEnabled) StatusTextBlue else Color.Black
                        )
                    }
                }

                // Rear Camera Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEFF6FF))
                        .clickable { onToggleCamera() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera",
                            tint = SecondaryText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isRearCamera) "Rear" else "Front",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Camera Feed Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF15181C))
        ) {
            // Simulated Camera Background with boom gate silhouettes
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Dark background feed simulation
                drawRect(Color(0xFF111827))
                // Boom barrier arm line
                drawLine(
                    color = Color.DarkGray,
                    start = Offset(0f, size.height * 0.6f),
                    end = Offset(size.width, size.height * 0.6f),
                    strokeWidth = 10f
                )
            }

            // Target Alignment Box in Center
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.Center)
                    .border(2.dp, StatusTextBlue, RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                // Laser scan line moving up and down
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val laserY = size.height * laserYFraction
                    drawLine(
                        color = StatusTextBlue,
                        start = Offset(10f, laserY),
                        end = Offset(size.width - 10f, laserY),
                        strokeWidth = 6f
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ALIGN TARGET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Bottom Viewfinder Overlay Caption
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Point camera at visitor badge, smartphone pass, or delivery receipt",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Viewfinder Footer Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "((•)) Optical Feed: 60 FPS HD",
                fontSize = 11.sp,
                color = LocationChipText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Laser Active",
                fontSize = 11.sp,
                color = SecondaryText
            )
        }
    }
}
