package ni.edu.uam.mindfulapp.data.local

import android.content.Context
import android.net.Uri
import ni.edu.uam.mindfulapp.model.UserAccount
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

class AuthSessionFileStorage(context: Context) {
    private val appContext = context.applicationContext
    private val accountFile = File(appContext.filesDir, ACCOUNT_FILE_NAME)
    private val sessionFile = File(appContext.filesDir, SESSION_FILE_NAME)
    private val avatarFile = File(appContext.filesDir, AVATAR_FILE_NAME)

    fun hasAccount(): Boolean = accountFile.exists()

    fun readAccount(): UserAccount? {
        if (!accountFile.exists()) return null
        return runCatching {
            val json = JSONObject(accountFile.readText())
            UserAccount(
                name = json.optString(KEY_NAME, DEFAULT_NAME),
                email = json.optString(KEY_EMAIL, ""),
                passwordSalt = json.optString(KEY_PASSWORD_SALT, ""),
                passwordHash = json.optString(KEY_PASSWORD_HASH, ""),
                avatarPath = json.optString(KEY_AVATAR_PATH, null),
                createdAt = json.optLong(KEY_CREATED_AT, System.currentTimeMillis()),
                updatedAt = json.optLong(KEY_UPDATED_AT, System.currentTimeMillis()),
                sessionsCount = json.optInt(KEY_SESSIONS_COUNT, 47),
                streakDays = json.optInt(KEY_STREAK_DAYS, 12),
                totalHours = json.optDouble(KEY_TOTAL_HOURS, 8.2).toFloat(),
                isPro = json.optBoolean(KEY_IS_PRO, true)
            )
        }.getOrNull()?.takeIf { it.email.isNotBlank() }
    }

    fun saveAccount(account: UserAccount) {
        val json = JSONObject().apply {
            put(KEY_NAME, account.name)
            put(KEY_EMAIL, account.email)
            put(KEY_PASSWORD_SALT, account.passwordSalt)
            put(KEY_PASSWORD_HASH, account.passwordHash)
            put(KEY_AVATAR_PATH, account.avatarPath)
            put(KEY_CREATED_AT, account.createdAt)
            put(KEY_UPDATED_AT, account.updatedAt)
            put(KEY_SESSIONS_COUNT, account.sessionsCount)
            put(KEY_STREAK_DAYS, account.streakDays)
            put(KEY_TOTAL_HOURS, account.totalHours)
            put(KEY_IS_PRO, account.isPro)
        }
        accountFile.writeText(json.toString())
    }

    fun registerAccount(
        name: String,
        email: String,
        password: String,
        avatarUri: Uri?
    ): Result<UserAccount> = runCatching {
        require(!hasAccount()) { "Ya existe una cuenta registrada" }
        val salt = generateSalt()
        val avatarPath = avatarUri?.let { copyAvatarFromUri(it) }
        val account = UserAccount(
            name = name.trim(),
            email = email.trim().lowercase(),
            passwordSalt = salt,
            passwordHash = hashPassword(password, salt),
            avatarPath = avatarPath,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        saveAccount(account)
        writeSession(account.email)
        account
    }

    fun login(email: String, password: String): Result<UserAccount> = runCatching {
        val account = readAccount() ?: error("No hay un usuario registrado")
        require(account.email.equals(email.trim(), ignoreCase = true)) { "Correo no registrado" }
        require(account.passwordHash == hashPassword(password, account.passwordSalt)) { "Contraseña incorrecta" }
        writeSession(account.email)
        account
    }

    fun updateAccount(
        currentPassword: String,
        newName: String,
        newEmail: String,
        newPassword: String,
        avatarUri: Uri?
    ): Result<UserAccount> = runCatching {
        val current = readAccount() ?: error("No hay cuenta registrada")
        require(current.passwordHash == hashPassword(currentPassword, current.passwordSalt)) { "La contraseña anterior no coincide" }
        val nextSalt = if (newPassword.isNotBlank()) generateSalt() else current.passwordSalt
        val nextHash = if (newPassword.isNotBlank()) hashPassword(newPassword, nextSalt) else current.passwordHash
        val nextAvatar = avatarUri?.let { copyAvatarFromUri(it) } ?: current.avatarPath
        val updated = current.copy(
            name = newName.trim(),
            email = newEmail.trim().lowercase(),
            passwordSalt = nextSalt,
            passwordHash = nextHash,
            avatarPath = nextAvatar,
            updatedAt = System.currentTimeMillis()
        )
        saveAccount(updated)
        writeSession(updated.email)
        updated
    }

    fun readCurrentSession(): UserAccount? {
        if (!sessionFile.exists()) return null
        val sessionEmail = runCatching {
            JSONObject(sessionFile.readText()).optString(KEY_SESSION_EMAIL, "")
        }.getOrDefault("")
        if (sessionEmail.isBlank()) return null
        val account = readAccount() ?: return null
        return account.takeIf { it.email.equals(sessionEmail, ignoreCase = true) }
    }

    fun clearSession() {
        if (sessionFile.exists()) {
            sessionFile.delete()
        }
    }

    companion object {
        private const val ACCOUNT_FILE_NAME = "mindful_account.json"
        private const val SESSION_FILE_NAME = "mindful_session.json"
        private const val AVATAR_FILE_NAME = "mindful_avatar.jpg"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD_SALT = "passwordSalt"
        private const val KEY_PASSWORD_HASH = "passwordHash"
        private const val KEY_AVATAR_PATH = "avatarPath"
        private const val KEY_CREATED_AT = "createdAt"
        private const val KEY_UPDATED_AT = "updatedAt"
        private const val KEY_SESSIONS_COUNT = "sessionsCount"
        private const val KEY_STREAK_DAYS = "streakDays"
        private const val KEY_TOTAL_HOURS = "totalHours"
        private const val KEY_IS_PRO = "isPro"
        private const val KEY_SESSION_EMAIL = "sessionEmail"
        const val DEFAULT_NAME = "Alex Rivera"
    }

    private fun writeSession(email: String) {
        val json = JSONObject().apply {
            put(KEY_SESSION_EMAIL, email.trim().lowercase())
            put("savedAt", System.currentTimeMillis())
        }
        sessionFile.writeText(json.toString())
    }

    private fun copyAvatarFromUri(uri: Uri): String {
        appContext.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "No se pudo abrir la imagen" }
            avatarFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return avatarFile.absolutePath
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashed = digest.digest((salt + password).toByteArray())
        return Base64.getEncoder().encodeToString(hashed)
    }
}

