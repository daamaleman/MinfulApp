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

data class UserAccount(
    val name: String,
    val email: String,
    val passwordSalt: String,
    val passwordHash: String,
    val avatarPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val sessionsCount: Int = 47,
    val streakDays: Int = 12,
    val totalHours: Float = 8.2f,
    val isPro: Boolean = true
)

val sampleSessions = listOf(
    MeditationSession("calma", "Calma Profunda", "Reduce el estrés", "🧘", 10, "Principiante", Purple500),
    MeditationSession("enfoque", "Enfoque Total", "Mejora concentración", "🌿", 15, "Intermedio", GreenAccent),
    MeditationSession("sueno", "Sueño Reparador", "Prepara para dormir", "💤", 20, "Todos", RedAccent)
)

data class UserProfile(
    val name: String = "Alex Rivera",
    val email: String = "alex@correo.com",
    val avatarPath: String? = null,
    val sessionsCount: Int = 47,
    val streakDays: Int = 12,
    val totalHours: Float = 8.2f,
    val isPro: Boolean = true
)

fun UserAccount.toProfile(): UserProfile = UserProfile(
    name = name,
    email = email,
    avatarPath = avatarPath,
    sessionsCount = sessionsCount,
    streakDays = streakDays,
    totalHours = totalHours,
    isPro = isPro
)

