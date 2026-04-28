package ni.edu.uam.mindfulapp.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ni.edu.uam.mindfulapp.data.AuthRepository
import ni.edu.uam.mindfulapp.data.local.AuthSessionFileStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun submitLogin() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    generalError = null
                )
            }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, generalError = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.saveSession(
                    displayName = AuthSessionFileStorage.DEFAULT_DISPLAY_NAME,
                    email = current.email.trim()
                )
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isSubmitting = false,
                        displayName = AuthSessionFileStorage.DEFAULT_DISPLAY_NAME,
                        password = "",
                        emailError = null,
                        passwordError = null,
                        generalError = null
                    )
                }
            } catch (throwable: Throwable) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        generalError = "No se pudo guardar la sesión local"
                    )
                }
            }
        }
    }

    fun logout() {
        _uiState.update {
            AuthUiState(
                isCheckingSession = false,
                isLoggedIn = false,
                displayName = AuthSessionFileStorage.DEFAULT_DISPLAY_NAME
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearSession()
        }
    }

    private fun restoreSession() {
        viewModelScope.launch(Dispatchers.IO) {
            val session = repository.loadSession()
            _uiState.update {
                it.copy(
                    isCheckingSession = false,
                    isLoggedIn = session != null,
                    displayName = session?.displayName ?: AuthSessionFileStorage.DEFAULT_DISPLAY_NAME,
                    email = session?.email ?: it.email,
                    password = ""
                )
            }
        }
    }

    private fun validateEmail(email: String): String? {
        val cleaned = email.trim()
        return when {
            cleaned.isBlank() -> "Ingresa tu correo"
            !Patterns.EMAIL_ADDRESS.matcher(cleaned).matches() -> "Correo no válido"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Ingresa tu contraseña"
            password.length < 6 -> "Mínimo 6 caracteres"
            else -> null
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                        return AuthViewModel(application) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}


