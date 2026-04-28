package ni.edu.uam.mindfulapp.viewmodel

import ni.edu.uam.mindfulapp.model.UserAccount

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isBusy: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: UserAccount? = null,
    val generalError: String? = null,
    val successMessage: String? = null
)

