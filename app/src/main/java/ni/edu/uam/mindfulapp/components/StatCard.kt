package ni.edu.uam.mindfulapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ni.edu.uam.mindfulapp.ui.theme.DarkCard
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700
import ni.edu.uam.mindfulapp.ui.theme.TextMuted

@Composable
fun StatCard(value: String, label: String) {
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = TextStyle(
                    brush = gradient,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
            )
            Text(
                text = label.uppercase(),
                color = TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.0.sp
            )
        }
    }
}


