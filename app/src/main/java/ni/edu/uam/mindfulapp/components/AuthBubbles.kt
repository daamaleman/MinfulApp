package ni.edu.uam.mindfulapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700

@Composable
fun AuthBubbles(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Bubble(size = 200, x = 220, y = (-70), from = Purple500.copy(alpha = 0.18f), to = Color.Transparent)
        Bubble(size = 140, x = (-30), y = 90, from = Purple700.copy(alpha = 0.16f), to = Color.Transparent)
        Bubble(size = 110, x = 240, y = 290, from = Purple500.copy(alpha = 0.12f), to = Color.Transparent)
        Bubble(size = 80, x = 40, y = 360, from = Purple700.copy(alpha = 0.10f), to = Color.Transparent)
        Bubble(size = 60, x = 270, y = 520, from = Purple500.copy(alpha = 0.08f), to = Color.Transparent)
    }
}

@Composable
private fun Bubble(size: Int, x: Int, y: Int, from: Color, to: Color) {
    Box(
        modifier = Modifier
            .offset(x = x.dp, y = y.dp)
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(from, to)))
    )
}

