package com.example.sonicflow.presentation.screen.components
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import okhttp3.internal.concurrent.formatDuration

@Composable
fun SonicFlowWaveform(
    amplitudes: List<Float>,
    progress: Float,
    isPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Dégradé horizontal qui définit l'identité visuelle (Violet -> Rose -> Bleu -> Cyan)
    val vividGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF420752),
            Color(0xFF453462),
            Color(0xFF968898),
            Color(0xFF895791)
        )
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        val barWidth = 2.dp.toPx()
        val gap = 2.dp.toPx()
        val count = (width / (barWidth + gap)).toInt()

        val data = if (amplitudes.isNotEmpty()) amplitudes.take(count) else List(count) { 0.3f }

        data.forEachIndexed { index, amp ->
            val x = index * (barWidth + gap)

            // Calcul de la vague de sinus déphasée (mouvement fluide de gauche à droite)
            val waveVariation = if (!isPaused) {
                kotlin.math.sin(phase + (index * 0.2f)) * 0.25f + 0.75f
            } else 1f

            // Hauteur symétrique basée sur l'amplitude réelle
            val barHeight = (amp * height * 0.7f * waveVariation).coerceAtLeast(6f)

            val isPlayed = (index.toFloat() / count) < progress

            // On dessine avec l'alpha : 1.0f si déjà lu (brillant), 0.2f si à venir (sombre)
            drawRoundRect(
                brush = vividGradient,
                topLeft = Offset(x, centerY - (barHeight / 2)),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2),
                alpha = if (isPlayed) 1f else 0.2f
            )
        }

        // --- LIGNE DE LECTURE (Optionnelle pour le style) ---
        val lineX = progress * width
        if (progress > 0f) {
            drawLine(
                color = Color.White.copy(alpha = 0.8f),
                start = Offset(lineX, 0f),
                end = Offset(lineX, height),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}