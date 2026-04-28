package ni.edu.uam.mindfulapp.data.local

import android.content.Context
import org.json.JSONObject
import java.io.File

data class AuthSession(
    val displayName: String,
    val email: String,
    val savedAt: Long
)

class AuthSessionFileStorage(context: Context) {
    private val appContext = context.applicationContext
    private val sessionFile = File(appContext.filesDir, FILE_NAME)

    fun readSession(): AuthSession? {
        if (!sessionFile.exists()) return null
        return runCatching {
            val json = JSONObject(sessionFile.readText())
            AuthSession(
                displayName = json.optString(KEY_DISPLAY_NAME, DEFAULT_DISPLAY_NAME),
                email = json.optString(KEY_EMAIL, ""),
                savedAt = json.optLong(KEY_SAVED_AT, 0L)
            )
        }.getOrNull()?.takeIf { it.email.isNotBlank() }
    }

    fun saveSession(session: AuthSession) {
        val json = JSONObject().apply {
            put(KEY_DISPLAY_NAME, session.displayName)
            put(KEY_EMAIL, session.email)
            put(KEY_SAVED_AT, session.savedAt)
        }
        sessionFile.writeText(json.toString())
    }

    fun clearSession() {
        if (sessionFile.exists()) {
            sessionFile.delete()
        }
    }

    companion object {
        private const val FILE_NAME = "mindful_auth_session.json"
        private const val KEY_DISPLAY_NAME = "displayName"
        private const val KEY_EMAIL = "email"
        private const val KEY_SAVED_AT = "savedAt"
        const val DEFAULT_DISPLAY_NAME = "Alex Rivera"
    }
}

