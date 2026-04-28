package ni.edu.uam.mindfulapp.data

import android.content.Context
import ni.edu.uam.mindfulapp.data.local.AuthSessionFileStorage
import android.net.Uri
import ni.edu.uam.mindfulapp.model.UserAccount

class AuthRepository(context: Context) {
    private val storage = AuthSessionFileStorage(context)

    fun hasAccount(): Boolean = storage.hasAccount()

    fun currentSession(): UserAccount? = storage.readCurrentSession()

    fun currentAccount(): UserAccount? = storage.readAccount()

    fun register(
        name: String,
        email: String,
        password: String,
        avatarUri: Uri?
    ): Result<UserAccount> = storage.registerAccount(name, email, password, avatarUri)

    fun login(email: String, password: String): Result<UserAccount> = storage.login(email, password)

    fun updateProfile(
        currentPassword: String,
        newName: String,
        newEmail: String,
        newPassword: String,
        avatarUri: Uri?
    ): Result<UserAccount> = storage.updateAccount(currentPassword, newName, newEmail, newPassword, avatarUri)

    fun clearSession() = storage.clearSession()

    fun ensureCurrentAccount(): UserAccount? = storage.readAccount() ?: storage.readCurrentSession()
}

