package ni.edu.uam.mindfulapp.screens.auth

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ni.edu.uam.mindfulapp.components.AuthBubbles
import ni.edu.uam.mindfulapp.components.MindfulLogo
import ni.edu.uam.mindfulapp.ui.theme.DarkBg
import ni.edu.uam.mindfulapp.ui.theme.DarkCard
import ni.edu.uam.mindfulapp.ui.theme.DarkSurface
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.Purple700
import ni.edu.uam.mindfulapp.ui.theme.TextMuted
import ni.edu.uam.mindfulapp.ui.theme.TextPrimary
import ni.edu.uam.mindfulapp.ui.theme.TextSecondary
import ni.edu.uam.mindfulapp.viewmodel.AuthUiState
import java.io.File

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (String, String, String, Uri?) -> Unit,
    onBackToLogin: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "registerFade"
    )
    val gradient = Brush.linearGradient(listOf(Purple500, Purple700))
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
        localError = null
    }

    val previewBitmap = remember(selectedImageUri) {
        selectedImageUri?.let { uri ->
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)?.asImageBitmap()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .alpha(alpha)
    ) {
        AuthBubbles()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToLogin) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Crear cuenta",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(48.dp))
            }

            MindfulLogo(modifier = Modifier.size(104.dp))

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
                        text = "Registra tu perfil",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "La información se guardará dentro de este teléfono.",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(gradient)
                                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap,
                                    contentDescription = "Imagen seleccionada",
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurface, contentColor = TextPrimary)
                    ) {
                        Text(text = if (selectedImageUri == null) "Agregar imagen de perfil" else "Cambiar imagen", fontSize = 11.sp)
                    }

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = name,
                        onValueChange = {
                            name = it
                            localError = null
                        },
                        singleLine = true,
                        label = { Text("Nombre") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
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

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = email,
                        onValueChange = {
                            email = it
                            localError = null
                        },
                        singleLine = true,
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

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                        },
                        singleLine = true,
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

                    if (localError != null) {
                        Text(text = localError.orEmpty(), color = Color(0xFFFC5C5C), fontSize = 10.sp)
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
                        onClick = {
                            when {
                                selectedImageUri == null -> localError = "Selecciona una imagen de perfil"
                                name.isBlank() -> localError = "Ingresa tu nombre"
                                email.isBlank() -> localError = "Ingresa tu correo"
                                password.length < 6 -> localError = "La contraseña debe tener al menos 6 caracteres"
                                else -> onRegister(name.trim(), email.trim(), password, selectedImageUri)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !state.isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = TextPrimary,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = TextPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .background(gradient),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = TextPrimary
                                )
                            } else {
                                Text(
                                    text = "CREAR CUENTA",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.6.sp
                                )
                            }
                        }
                    }
                }
            }

            TextButton(onClick = onBackToLogin) {
                Text(text = "Ya tengo una cuenta", color = Purple500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

