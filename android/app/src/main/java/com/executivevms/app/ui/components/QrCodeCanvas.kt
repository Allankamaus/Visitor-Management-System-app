package com.executivevms.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun QrCodeCanvas(
    payload: String,
    size: Dp = 192.dp,
    modifier: Modifier = Modifier
) {
    val matrix = remember(payload) {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 29, 29, hints)
    }

    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val moduleW = this.size.width / matrix.width
            val moduleH = this.size.height / matrix.height
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    if (matrix.get(x, y)) {
                        drawRoundRect(
                            color = Color.Black,
                            topLeft = Offset(x * moduleW, y * moduleH),
                            size = Size(moduleW * 0.94f, moduleH * 0.94f),
                            cornerRadius = CornerRadius(1.5f, 1.5f)
                        )
                    }
                }
            }
        }
    }
}
