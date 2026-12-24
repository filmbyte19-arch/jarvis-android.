package com.filmbyte.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )

        setContent {
            JarvisScreen()
        }
    }
}

@Composable
fun JarvisScreen() {
    val particles = remember {
        List(850) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                Random.nextFloat()
            )
        }
    }

    var rotation by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            rotation += 0.008f
            delay(16)
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = min(size.width, size.height) * 0.32f

        particles.forEach { (a, b, c) ->
            val theta = a * PI.toFloat() * 2f + rotation
            val phi = b * PI.toFloat()

            val x = sin(phi) * cos(theta)
            val y = cos(phi)
            val z = sin(phi) * sin(theta)

            val perspective = 1f + z * 0.25f

            val px = centerX + x * radius * perspective
            val py = centerY + y * radius * perspective

            val alpha = (0.25f + (z + 1f) * 0.35f)
                .coerceIn(0.15f, 0.95f)

            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = (1f + c * 1.5f) / perspective,
                center = androidx.compose.ui.geometry.Offset(px, py)
            )
        }

        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
