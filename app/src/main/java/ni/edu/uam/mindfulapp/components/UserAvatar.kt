package ni.edu.uam.mindfulapp.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import ni.edu.uam.mindfulapp.R
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700
import java.io.File

@Composable
fun UserAvatar(
    avatarPath: String?,
    name: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 56
) {
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))
    val bitmap = remember(avatarPath) {
        avatarPath?.let {
            val file = File(it)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(gradient)
            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap,
                contentDescription = "Avatar de ${name}",
                modifier = Modifier.size((sizeDp - 6).dp).clip(CircleShape)
            )
        } else {
            Text(
                text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (sizeDp / 2.2f).sp
            )
        }
    }
}


