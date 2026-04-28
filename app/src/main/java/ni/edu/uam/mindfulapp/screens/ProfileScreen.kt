package ni.edu.uam.mindfulapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ni.edu.uam.mindfulapp.components.StatCard
import ni.edu.uam.mindfulapp.model.UserProfile
import ni.edu.uam.mindfulapp.ui.theme.DarkBg
import ni.edu.uam.mindfulapp.ui.theme.DarkCard
import ni.edu.uam.mindfulapp.ui.theme.GreenAccent
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700
import ni.edu.uam.mindfulapp.ui.theme.RedAccent
import ni.edu.uam.mindfulapp.ui.theme.TextMuted
import ni.edu.uam.mindfulapp.ui.theme.TextPrimary
import ni.edu.uam.mindfulapp.ui.theme.TextSecondary

@Composable
fun ProfileScreen(navController: NavController) {
    ProfileScreen(navController = navController, onLogout = { })
}

@Composable
fun ProfileScreen(navController: NavController, onLogout: () -> Unit) {
    val profile = remember { UserProfile() }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "profileFade"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopBar()
        ProfileCard(profile = profile)
        StatsRow(profile = profile)
        MenuList(
            onLogout = {
                onLogout()
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Perfil",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
        OutlinedButton(
            onClick = { },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple500),
            border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.35f)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "✏️ Editar",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun ProfileCard(profile: UserProfile) {
    CardBase {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Purple500, Purple700))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = profile.name.firstOrNull()?.toString() ?: "A", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = profile.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = profile.email, color = TextSecondary, fontSize = 10.sp)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Purple500.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.30f))
                ) {
                    Text(
                        text = "✦ PRO MEMBER",
                        color = Purple500,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsRow(profile: UserProfile) {
    var animatedVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animatedVisible = true }
    AnimatedVisibility(visible = animatedVisible) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val sessions by animateIntAsState(targetValue = profile.sessionsCount, animationSpec = tween(800), label = "sessionsCount")
            val streak by animateIntAsState(targetValue = profile.streakDays, animationSpec = tween(800), label = "streakCount")
            val hours by animateIntAsState(targetValue = (profile.totalHours * 10).toInt(), animationSpec = tween(800), label = "hoursCount")

            Box(modifier = Modifier.weight(1f)) { StatCard(value = sessions.toString(), label = "Sesiones") }
            Box(modifier = Modifier.weight(1f)) { StatCard(value = streak.toString(), label = "Racha") }
            Box(modifier = Modifier.weight(1f)) { StatCard(value = "${hours / 10f}h", label = "Total") }
        }
    }
}

@Composable
private fun MenuList(onLogout: () -> Unit) {
    val options = listOf(
        MenuOption("🎯", "Mis objetivos", Purple500.copy(alpha = 0.20f)) { },
        MenuOption("📈", "Estadísticas", GreenAccent.copy(alpha = 0.20f)) { },
        MenuOption("🔔", "Notificaciones", Color(0xFF5C9CFC).copy(alpha = 0.20f)) { },
        MenuOption("🚪", "Cerrar sesión", RedAccent.copy(alpha = 0.20f), onLogout)
    )

    CardBase(padding = 0.dp) {
        Column {
            options.forEachIndexed { index, option ->
                MenuRow(option = option)
                if (index != options.lastIndex) {
                    HorizontalDivider(color = DarkCard.copy(alpha = 0.75f))
                }
            }
        }
    }
}

@Composable
private fun MenuRow(option: MenuOption) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = option.onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(option.backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(text = option.emoji, fontSize = 13.sp)
        }
        Text(
            text = option.label,
            color = TextPrimary,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        IconChevron()
    }
}

@Composable
private fun IconChevron() {
    androidx.compose.material3.Icon(
        imageVector = Icons.Default.ChevronRight,
        contentDescription = null,
        tint = TextMuted
    )
}

@Composable
private fun CardBase(padding: androidx.compose.ui.unit.Dp = 16.dp, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(padding)) {
            content()
        }
    }
}

private data class MenuOption(
    val emoji: String,
    val label: String,
    val backgroundColor: Color,
    val onClick: () -> Unit
)



