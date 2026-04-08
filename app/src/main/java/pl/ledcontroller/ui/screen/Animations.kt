package pl.ledcontroller.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.ledcontroller.led.LedAnimation
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimationSelectionScreen(
    selectedAnimation: LedAnimation,
    onAnimationSelected: (LedAnimation) -> Unit,
    color: Color
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        items(LedAnimation.values()) { animation ->
            AnimationPreview(
                animation = animation,
                isSelected = animation == selectedAnimation,
                onClick = { onAnimationSelected(animation) },
                color = color
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun AnimationPreview(
    color: Color,
    animation: LedAnimation,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Podgląd animacji
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(4.dp)
                    )
            ) {
                AnimationPreviewContent(animation, color)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Nazwa animacji
            Text(
                text = animation.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// AnimationPreviewContent.kt
@Composable
fun AnimationPreviewContent(animation: LedAnimation, color: Color) {
    var animationState by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { time ->
                animationState = (time / 1_000_000_000f) % 1f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (animation) {
            LedAnimation.RAINBOW -> RainbowPreview(
                animationState
            )
            LedAnimation.CYLON -> CylonPreview(
                animationState
            )
            LedAnimation.CONFETTI -> ConfettiPreview(
                animationState
            )
            LedAnimation.BPM -> BpmPreview(animationState)
            LedAnimation.JUGGLE -> JugglePreview(
                animationState
            )
            LedAnimation.SINELON -> SinelonPreview(
                animationState
            )
            LedAnimation.STATIC -> PreviousColorPreview(color) // Pusty blok dla trybu statycznego
        }
    }
}

@Composable
fun PreviousColorPreview(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color)
    )
}

// Poszczególne komponenty animacji
@Composable
fun RainbowPreview(progress: Float) {
    val colors = remember {
        List(6) { hue ->
            Color.hsv(hue * 60f, 1f, 1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val gradientColors = colors.map { it }
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = gradientColors,
                        startX = size.width * progress,
                        endX = size.width * (1f + progress)
                    )
                )
            }
    )
}

@Composable
fun CylonPreview(progress: Float) {
    val position = remember(progress) {
        abs(sin(progress * 2 * PI.toFloat()))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    color = Color.Red.copy(alpha = 0.3f),
                    size = Size(size.width * 0.2f, size.height),
                    topLeft = Offset(size.width * position * 0.8f, 0f)
                )
            }
    )
}
// Dodane nowe animacje
@Composable
fun ConfettiPreview(progress: Float) {
    val dots = remember { List(5) {
        Triple(
            Math.random().toFloat(),
            Math.random().toFloat(),
            Color.hsv((Math.random() * 360).toFloat(), 1f, 1f)
        )
    }}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                dots.forEach { (x, y, color) ->
                    val xPos = (x + progress) % 1f
                    drawCircle(
                        color = color,
                        radius = 4.dp.toPx(),
                        center = Offset(
                            x = size.width * xPos,
                            y = size.height * y
                        ),
                        alpha = 0.7f
                    )
                }
            }
    )
}

@Composable
fun BpmPreview(progress: Float) {
    val beatSize = remember(progress) {
        abs(sin(progress * 2 * PI.toFloat()))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val colors = listOf(
                    Color.Red,
                    Color.Blue,
                    Color.Green,
                    Color.Yellow
                )
                colors.forEachIndexed { index, color ->
                    val size = beatSize * (1f - index * 0.2f)
                    drawCircle(
                        color = color,
                        radius = size * this.size.minDimension / 2,
                        center = Offset(this.size.width / 2, this.size.height / 2),
                        alpha = 0.5f
                    )
                }
            }
    )
}

@Composable
fun JugglePreview(progress: Float) {
    val dots = remember { List(3) { index ->
        val phase = index * (2 * PI.toFloat() / 3)
        Triple(phase, Color.hsv(index * 120f, 1f, 1f), index * 0.33f)
    }}

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                dots.forEach { (phase, color, offset) ->
                    val x = size.width * (0.5f + 0.4f * sin(progress * 2 * PI.toFloat() + phase))
                    val y = size.height * (0.5f + 0.4f * cos(progress * 2 * PI.toFloat() + phase))
                    drawCircle(
                        color = color,
                        radius = 4.dp.toPx(),
                        center = Offset(x, y),
                        alpha = 0.7f
                    )
                }
            }
    )
}

@Composable
fun SinelonPreview(progress: Float) {
    val position = remember(progress) {
        (sin(progress * 2 * PI.toFloat()) + 1) / 2
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    color = Color.Blue,
                    radius = 6.dp.toPx(),
                    center = Offset(
                        x = size.width * position,
                        y = size.height / 2
                    ),
                    alpha = 0.7f
                )
            }
    )
}