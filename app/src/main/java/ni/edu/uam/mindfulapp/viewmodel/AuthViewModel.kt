package ni.edu.uam.mindfulapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ni.edu.uam.mindfulapp.data.AuthRepository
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

    fun login(
        email: String,
        password: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        _uiState.update { it.copy(isBusy = true, generalError = null, successMessage = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.login(email, password)
            result
                .onSuccess { account ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            isLoggedIn = true,
                            currentUser = account,
                            isCheckingSession = false,
                            generalError = null,
                            successMessage = null
                        )
                    }
                    onResult(true)
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            generalError = throwable.message ?: "No se pudo iniciar sesión"
                        )
                    }
                    onResult(false)
                }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        avatarUri: Uri?,
        onResult: (Boolean) -> Unit = {}
    ) {
        _uiState.update { it.copy(isBusy = true, generalError = null, successMessage = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.register(name, email, password, avatarUri)
            result
                .onSuccess { account ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            isLoggedIn = true,
                            currentUser = account,
                            isCheckingSession = false,
                            generalError = null,
                            successMessage = null
                        )
                    }
                    onResult(true)
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            generalError = throwable.message ?: "No se pudo registrar la cuenta"
                        )
                    }
                    onResult(false)
                }
        }
    }

    fun updateProfile(
        currentPassword: String,
        newName: String,
        newEmail: String,
        newPassword: String,
        avatarUri: Uri?,
        onResult: (Boolean) -> Unit = {}
    ) {
        _uiState.update { it.copy(isBusy = true, generalError = null, successMessage = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.updateProfile(currentPassword, newName, newEmail, newPassword, avatarUri)
            result
                .onSuccess { account ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            currentUser = account,
                            isLoggedIn = true,
                            generalError = null,
                            successMessage = "Perfil actualizado"
                        )
                    }
                    onResult(true)
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            generalError = throwable.message ?: "No se pudo actualizar el perfil"
                        )
                    }
                    onResult(false)
                }
        }
    }

    fun logout() {
        _uiState.update {
            AuthUiState(
                isCheckingSession = false,
                isLoggedIn = false,
                currentUser = null
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearSession()
        }
    }

    private fun restoreSession() {
        viewModelScope.launch(Dispatchers.IO) {
            val session = repository.currentSession()
            _uiState.update {
                it.copy(
                    isCheckingSession = false,
                    isLoggedIn = session != null,
                    currentUser = session,
                    generalError = null
                )
            }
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


