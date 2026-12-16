package com.toptv.tv.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun TvBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF102338), Color(0xFF0B1829), Color(0xFF081120)),
            ),
        )

        // Faixas diagonais suaves
        drawLine(
            color = Color.White.copy(alpha = 0.045f),
            start = Offset(-0.10f * w, 0.66f * h),
            end = Offset(0.46f * w, 0.10f * h),
            strokeWidth = 20f,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.035f),
            start = Offset(0.24f * w, 0.88f * h),
            end = Offset(0.74f * w, 0.14f * h),
            strokeWidth = 30f,
        )

        // Linhas de luz azuis
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.34f),
            start = Offset(0f, 0.64f * h),
            end = Offset(0.42f * w, 0.30f * h),
            strokeWidth = 3f,
        )
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.22f),
            start = Offset(0.55f * w, h),
            end = Offset(w, 0.72f * h),
            strokeWidth = 3f,
        )
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.45f),
            start = Offset(0.62f * w, 0.96f * h),
            end = Offset(0.98f * w, 0.80f * h),
            strokeWidth = 4f,
        )

        // Triângulo vazado no canto superior direito
        val triangle = Path().apply {
            moveTo(0.79f * w, 0.03f * h)
            lineTo(0.67f * w, 0.31f * h)
            lineTo(0.91f * w, 0.31f * h)
            close()
        }
        drawPath(
            path = triangle,
            color = Color.White.copy(alpha = 0.10f),
            style = Stroke(width = 8f),
        )

        // Pontos de luz
        drawCircle(Color(0xFF60A5FA).copy(alpha = 0.55f), radius = 3.5f, center = Offset(0.575f * w, 0.64f * h))
        drawCircle(Color(0xFF60A5FA).copy(alpha = 0.35f), radius = 2.5f, center = Offset(0.955f * w, 0.68f * h))
        drawCircle(Color(0xFF60A5FA).copy(alpha = 0.30f), radius = 2.5f, center = Offset(0.30f * w, 0.42f * h))
    }
}
