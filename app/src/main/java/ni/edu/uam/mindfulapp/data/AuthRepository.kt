package ni.edu.uam.mindfulapp.data

import android.content.Context
import ni.edu.uam.mindfulapp.data.local.AuthSession
import ni.edu.uam.mindfulapp.data.local.AuthSessionFileStorage

class AuthRepository(context: Context) {
    private val storage = AuthSessionFileStorage(context)

    fun loadSession(): AuthSession? = storage.readSession()

    fun saveSession(displayName: String, email: String) {
        storage.saveSession(
            AuthSession(
                displayName = displayName,
                email = email,
                savedAt = System.currentTimeMillis()
            )
        )
    }

    fun clearSession() {
        storage.clearSession()
    }
}

