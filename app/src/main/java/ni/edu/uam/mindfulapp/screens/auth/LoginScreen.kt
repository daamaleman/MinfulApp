package ni.edu.uam.mindfulapp.screens.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ni.edu.uam.mindfulapp.ui.theme.DarkBg
import ni.edu.uam.mindfulapp.ui.theme.DarkCard
import ni.edu.uam.mindfulapp.ui.theme.DarkSurface
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700
import ni.edu.uam.mindfulapp.ui.theme.TextMuted
import ni.edu.uam.mindfulapp.ui.theme.TextPrimary
import ni.edu.uam.mindfulapp.ui.theme.TextSecondary
import ni.edu.uam.mindfulapp.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "loginFade"
    )
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp)
            .alpha(alpha)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(180.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Purple500.copy(alpha = 0.18f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 72.dp)
                .size(120.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Purple700.copy(alpha = 0.14f), Color.Transparent)))
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "✦ ACCESO LOCAL",
                color = Purple500,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .shadow(18.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(gradient),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = TextPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Mindful",
                    color = TextPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "Meditación & bienestar",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.18f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Inicia sesión",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tu sesión se guardará en el almacenamiento interno del dispositivo.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.email,
                        onValueChange = onEmailChange,
                        singleLine = true,
                        isError = state.emailError != null,
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(imageVector = Icons.Default.MailOutline, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            disabledContainerColor = DarkSurface,
                            focusedIndicatorColor = Purple500,
                            unfocusedIndicatorColor = DarkCard,
                            focusedLabelColor = Purple500,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = Purple500,
                            focusedLeadingIconColor = Purple500,
                            unfocusedLeadingIconColor = TextMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            errorContainerColor = DarkSurface
                        )
                    )
                    if (state.emailError != null) {
                        Text(
                            text = state.emailError,
                            color = Color(0xFFFC5C5C),
                            fontSize = 10.sp
                        )
                    }

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.password,
                        onValueChange = onPasswordChange,
                        singleLine = true,
                        isError = state.passwordError != null,
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            disabledContainerColor = DarkSurface,
                            focusedIndicatorColor = Purple500,
                            unfocusedIndicatorColor = DarkCard,
                            focusedLabelColor = Purple500,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = Purple500,
                            focusedLeadingIconColor = Purple500,
                            unfocusedLeadingIconColor = TextMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            errorContainerColor = DarkSurface
                        )
                    )
                    if (state.passwordError != null) {
                        Text(
                            text = state.passwordError,
                            color = Color(0xFFFC5C5C),
                            fontSize = 10.sp
                        )
                    }

                    if (state.generalError != null) {
                        Text(
                            text = state.generalError,
                            color = Color(0xFFFC5C5C),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = onLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(14.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(gradient),
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = TextPrimary,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = TextPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = TextPrimary
                            )
                        } else {
                            Text(
                                text = "INICIAR SESIÓN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.6.sp
                            )
                        }
                    }
                }
            }

            TextButton(onClick = { /* local demo */ }) {
                Text(
                    text = "Diseño mínimo · validación local · sin backend",
                    color = TextMuted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


