package ni.edu.uam.mindfulapp.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ni.edu.uam.mindfulapp.components.StatCard
import ni.edu.uam.mindfulapp.components.SessionCard
import ni.edu.uam.mindfulapp.components.UserAvatar
import ni.edu.uam.mindfulapp.navigation.Screen
import ni.edu.uam.mindfulapp.model.sampleSessions
import ni.edu.uam.mindfulapp.model.UserProfile
import ni.edu.uam.mindfulapp.ui.theme.*

@Composable
fun HomeScreen(
    navController: NavController,
    currentUserName: String,
    currentAvatarPath: String?
) {
    val profile = UserProfile(name = currentUserName.ifBlank { "Alex Rivera" }, email = "")
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "homeFade"
    )
    val weeklyProgress by animateFloatAsState(
        targetValue = 0.68f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "weeklyProgress"
    )
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp)
            .alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomeTopBar(name = profile.name, avatarPath = currentAvatarPath)
        StreakCard()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Estadísticas del día",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { StatCard(value = "12", label = "Minutos") }
                Box(modifier = Modifier.weight(1f)) { StatCard(value = "4", label = "Sesiones") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { StatCard(value = "68%", label = "Objetivo") }
                Box(modifier = Modifier.weight(1f)) { StatCard(value = "8.2h", label = "Total") }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Sesiones de hoy",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sampleSessions.forEach { session ->
                    Box(modifier = Modifier.weight(1f)) {
                        SessionCard(
                            emoji = session.emoji,
                            name = session.title.substringBefore(" "),
                            duration = "${session.duration} min",
                            accentColor = session.accentColor,
                            onClick = { navController.navigate(Screen.Detail.createRoute(session.id)) }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Objetivo semanal",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "68%",
                    color = Purple500,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(DarkCard)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(weeklyProgress)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(999.dp))
                        .background(gradient)
                )
            }
        }

        Button(
            onClick = { navController.navigate(Screen.Detail.createRoute("calma")) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(14.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(gradient),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = TextPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "COMENZAR SESIÓN",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun HomeTopBar(name: String, avatarPath: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Buenos días 🌙",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )
            Text(
                text = name,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        UserAvatar(avatarPath = avatarPath, name = name, modifier = Modifier.size(44.dp), sizeDp = 44)
    }
}

@Composable
private fun StreakCard() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(600),
        label = "streakFade"
    )
    val gradient = Brush.linearGradient(
        listOf(Purple500.copy(alpha = 0.10f), Purple700.copy(alpha = 0.06f))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🔥", fontSize = 36.sp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "RACHA ACTUAL",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "12 días",
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.linearGradient(listOf(Purple500, Purple700)),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "¡Sigue así!",
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MindfulTheme {
        HomeScreen(
            navController = rememberNavController(),
            currentUserName = "Alex Rivera",
            currentAvatarPath = null
        )
    }
}
