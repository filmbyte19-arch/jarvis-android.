package com.filmbyte.jarvis

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        setContent {
            ParticleSphereScreen()
        }
    }
}

private data class Particle(
    val angle: Float,
    val latitude: Float,
    val depth: Float,
    val radius: Float
)

@Composable
private fun ParticleSphereScreen() {
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos { frameTime ->
                elapsedSeconds = frameTime / 1_000_000_000f
            }
        }
    }

    val particles = remember {
        val random = Random(42)
        List(850) {
            Particle(
                angle = random.nextFloat() * (2f * PI.toFloat()),
                latitude = (random.nextFloat() * 2f - 1f),
                depth = random.nextFloat() * 2f - 1f,
                radius = 0.65f + random.nextFloat() * 1.25f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val sphereRadius = minOf(size.width, size.height) * 0.235f
            val rotation = elapsedSeconds * 0.12f

            particles.forEachIndexed { index, particle ->
                val latitude = particle.latitude.coerceIn(-0.999f, 0.999f)
                val ringRadius = sqrt(1f - latitude * latitude)
                val angle = particle.angle + rotation +
                    0.025f * sin(elapsedSeconds * 0.8f + index * 0.07f)

                val xUnit = cos(angle) * ringRadius
                val yUnit = latitude
                val depth = (sin(angle) * ringRadius + particle.depth) / 2f
                val perspective = 0.82f + depth * 0.18f

                val x = centerX + xUnit * sphereRadius * perspective
                val y = centerY + yUnit * sphereRadius * perspective
                val alpha = (0.42f + (depth + 1f) * 0.24f).coerceIn(0.25f, 0.92f)

                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = particle.radius * perspective,
                    center = Offset(x, y)
                )
            }

            drawCircle(
                color = Color.White.copy(alpha = 0.035f),
                radius = sphereRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}
