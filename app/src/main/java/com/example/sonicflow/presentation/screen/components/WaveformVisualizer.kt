package com.example.sonicflow.presentation.screen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun WaveformVisualizer(
    amplitudes: List<Float>,
    progress: Float, // Entre 0.0f et 1.0f (la position actuelle de la musique)
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFFBB86FC), // Violet (déjà lu)
    inactiveColor: Color = Color.Gray.copy(alpha = 0.5f) // Gris (à venir)
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(60.dp)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val count = amplitudes.size
        val barWidth = width / count

        Canvas(modifier = Modifier.fillMaxSize()) {
            amplitudes.forEachIndexed { index, amplitude ->
                // Déterminer si la barre est déjà lue
                val isPlayed = (index.toFloat() / count) < progress

                // Calculer la hauteur de la barre (centrée verticalement)
                val barHeight = amplitude * height
                val yOffset = (height - barHeight) / 2

                drawRoundRect(
                    color = if (isPlayed) activeColor else inactiveColor,
                    topLeft = Offset(x = index * barWidth, y = yOffset),
                    size = Size(width = barWidth * 0.8f, height = barHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}