package ni.edu.uam.mindfulapp.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ni.edu.uam.mindfulapp.model.sampleSessions
import ni.edu.uam.mindfulapp.navigation.Screen
import ni.edu.uam.mindfulapp.ui.theme.*
import kotlin.random.Random

@Composable
fun DetailScreen(navController: NavController, sessionId: String) {
    val session = remember(sessionId) {
        sampleSessions.firstOrNull { it.id == sessionId } ?: sampleSessions.first()
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "detailFade"
    )
    val visibleSteps = remember { mutableStateListOf(false, false, false) }
    LaunchedEffect(sessionId) {
        visibleSteps.indices.forEachIndexed { index, _ ->
            kotlinx.coroutines.delay(150L * index)
            visibleSteps[index] = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .alpha(alpha)
    ) {
        HeroSection(session = session, onBack = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(
                    label = "⏱ ${session.duration} MIN",
                    borderColor = Purple500,
                    backgroundColor = Purple500.copy(alpha = 0.18f),
                    contentColor = Purple500
                )
                InfoChip(
                    label = "✦ ${session.level}",
                    borderColor = GreenAccent,
                    backgroundColor = GreenAccent.copy(alpha = 0.18f),
                    contentColor = GreenAccent
                )
            }

            Waveform()

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    "Encuentra posición cómoda y cierra los ojos",
                    "Respira: inhala 4s, mantén 2s, exhala 6s",
                    "Enfócate en las sensaciones del presente"
                ).forEachIndexed { index, step ->
                    val stepAlpha by animateFloatAsState(
                        targetValue = if (visibleSteps[index]) 1f else 0f,
                        animationSpec = tween(500),
                        label = "stepAlpha$index"
                    )
                    StepItem(stepNumber = index + 1, text = step, alpha = stepAlpha)
                }
            }

            GradientPrimaryButton(
                text = "INICIAR MEDITACIÓN",
                onClick = { navController.navigate(Screen.Profile.route) }
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HeroSection(session: ni.edu.uam.mindfulapp.model.MeditationSession, onBack: () -> Unit) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF14142A), Color(0xFF1A1A35)))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(gradient)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-50).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Purple500.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = 24.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Purple700.copy(alpha = 0.16f), Color.Transparent)
                    )
                )
        )

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(38.dp)
                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = TextPrimary
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "🌿 MEDITACIÓN GUIADA",
                color = Purple500,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Text(
                text = session.title.replace(" ", "\n"),
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 28.sp
            )
            Text(
                text = "${session.subtitle} · Audio guiado",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun InfoChip(
    label: String,
    borderColor: Color,
    backgroundColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun Waveform() {
    val random = remember { Random(42) }
    val baseHeights = remember {
        List(18) { 12 + random.nextInt(29) }
    }
    val transition = rememberInfiniteTransition(label = "waveTransition")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            baseHeights.forEachIndexed { index, base ->
                val scale by transition.animateFloat(
                    initialValue = 0.78f,
                    targetValue = 1.22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(850, delayMillis = index * 35, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "waveBar$index"
                )
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height((base.dp * scale).coerceAtLeast(12.dp))
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.verticalGradient(listOf(Purple500, Purple700))
                        )
                )
            }
        }
    }
}

@Composable
private fun StepItem(stepNumber: Int, text: String, alpha: Float) {
    Row(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = (1f - alpha) * 18f
        },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(Purple500, Purple700))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber.toString(),
                color = TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = text,
            color = TextMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun GradientPrimaryButton(text: String, onClick: () -> Unit) {
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = TextPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    ni.edu.uam.mindfulapp.ui.theme.MindfulTheme {
        DetailScreen(
            navController = rememberNavController(),
            sessionId = "calma"
        )
    }
}
