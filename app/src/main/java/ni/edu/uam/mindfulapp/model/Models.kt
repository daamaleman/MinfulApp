package ni.edu.uam.mindfulapp.model

import androidx.compose.ui.graphics.Color
import ni.edu.uam.mindfulapp.ui.theme.GreenAccent
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.RedAccent

data class MeditationSession(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val duration: Int,
    val level: String,
    val accentColor: Color
)

val sampleSessions = listOf(
    MeditationSession("calma", "Calma Profunda", "Reduce el estrés", "🧘", 10, "Principiante", Purple500),
    MeditationSession("enfoque", "Enfoque Total", "Mejora concentración", "🌿", 15, "Intermedio", GreenAccent),
    MeditationSession("sueno", "Sueño Reparador", "Prepara para dormir", "💤", 20, "Todos", RedAccent)
)

data class UserProfile(
    val name: String = "Alex Rivera",
    val email: String = "alex@correo.com",
    val sessionsCount: Int = 47,
    val streakDays: Int = 12,
    val totalHours: Float = 8.2f,
    val isPro: Boolean = true
)

