package ni.edu.uam.mindfulapp.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ni.edu.uam.mindfulapp.components.StatCard
import ni.edu.uam.mindfulapp.components.UserAvatar
import ni.edu.uam.mindfulapp.model.UserAccount
import ni.edu.uam.mindfulapp.model.UserProfile
import ni.edu.uam.mindfulapp.model.toProfile
import ni.edu.uam.mindfulapp.ui.theme.*
import java.io.File

@Composable
fun ProfileScreen(
    navController: NavController,
    currentUser: UserAccount?,
    onLogout: () -> Unit,
    onSaveProfile: (String, String, String, String, Uri?, (Boolean) -> Unit) -> Unit
) {
    val profile = (currentUser ?: UserAccount(
        name = "Alex Rivera",
        email = "alex@correo.com",
        passwordSalt = "",
        passwordHash = ""
    )).toProfile()

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "profileFade"
    )

    var editing by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var newPassword by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    var localError by remember { mutableStateOf<String?>(null) }
    var localSuccess by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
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

    if (showPasswordDialog) {
        PasswordUpdateDialog(
            currentPassword = currentPassword,
            newPassword = newPassword,
            onCurrentPasswordChange = { currentPassword = it },
            onNewPasswordChange = { newPassword = it },
            onDismiss = { showPasswordDialog = false },
            onConfirm = {
                showPasswordDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .alpha(alpha),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileTopBar()

        ProfileCard(
            profile = profile,
            editing = editing,
            name = name,
            email = email,
            previewBitmap = previewBitmap,
            localError = localError,
            localSuccess = localSuccess,
            onEditToggle = { 
                editing = !editing
                if (!editing) {
                    name = profile.name
                    email = profile.email
                    selectedImageUri = null
                    currentPassword = ""
                    newPassword = ""
                }
            },
            onNameChange = { name = it },
            onEmailChange = { email = it },
            onPickImage = { imagePicker.launch("image/*") },
            onChangePassword = { showPasswordDialog = true },
            onSave = {
                if (currentPassword.isBlank() && (newPassword.isNotBlank() || name != profile.name || email != profile.email || selectedImageUri != null)) {
                    localError = "Ingresa tu contraseña actual para guardar cambios"
                    showPasswordDialog = true
                    return@ProfileCard
                }
                onSaveProfile(currentPassword, name, email, newPassword, selectedImageUri) { success ->
                    if (success) {
                        editing = false
                        localSuccess = "Perfil actualizado"
                        localError = null
                        currentPassword = ""
                        newPassword = ""
                        selectedImageUri = null
                    } else {
                        localError = "Error al actualizar. Verifica tu contraseña."
                    }
                }
            }
        )

        StatsRow(profile = profile)

        MenuList(onLogout = onLogout)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileTopBar() {
    Text(
        text = "Perfil",
        color = TextPrimary,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold
    )
}

@Composable
private fun ProfileCard(
    profile: UserProfile,
    editing: Boolean,
    name: String,
    email: String,
    previewBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    localError: String?,
    localSuccess: String?,
    onEditToggle: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onChangePassword: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        if (editing && previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Purple500, CircleShape)
                            )
                        } else {
                            UserAvatar(avatarPath = profile.avatarPath, name = profile.name, sizeDp = 64)
                        }
                        
                        if (editing) {
                            IconButton(
                                onClick = onPickImage,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Purple500)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = if (editing) name else profile.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(text = if (editing) email else profile.email, color = TextSecondary, fontSize = 11.sp)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Purple500.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "✦ PRO MEMBER",
                                color = Purple500,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onEditToggle,
                    modifier = Modifier.background(DarkSurface, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = if (editing) Icons.Default.Close else Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = if (editing) RedAccent else Purple500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (editing) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        colors = mindfulnessTextFieldColors()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.MailOutline, null) },
                        colors = mindfulnessTextFieldColors()
                    )

                    Button(
                        onClick = onChangePassword,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurface, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.Lock, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cambiar Contraseña", fontSize = 11.sp)
                    }

                    if (localError != null) {
                        Text(localError, color = RedAccent, fontSize = 11.sp)
                    }
                    if (localSuccess != null) {
                        Text(localSuccess, color = GreenAccent, fontSize = 11.sp)
                    }

                    Button(
                        onClick = onSave,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple500)
                    ) {
                        Text("GUARDAR CAMBIOS", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordUpdateDialog(
    currentPassword: String,
    newPassword: String,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, Purple500.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Seguridad", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Para aplicar cambios, ingresa tu contraseña actual.", color = TextMuted, fontSize = 12.sp)

                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = onCurrentPasswordChange,
                    label = { Text("Contraseña actual") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = mindfulnessTextFieldColors()
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = onNewPasswordChange,
                    label = { Text("Nueva contraseña (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = mindfulnessTextFieldColors()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("CANCELAR", color = TextMuted)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple500)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
private fun mindfulnessTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DarkSurface,
    unfocusedContainerColor = DarkSurface,
    focusedBorderColor = Purple500,
    unfocusedBorderColor = DarkCard,
    focusedLabelColor = Purple500,
    unfocusedLabelColor = TextMuted,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = Purple500
)

@Composable
private fun StatsRow(profile: UserProfile) {
    var animatedVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animatedVisible = true }
    
    val sessions by animateIntAsState(targetValue = profile.sessionsCount, animationSpec = tween(800), label = "sessions")
    val streak by animateIntAsState(targetValue = profile.streakDays, animationSpec = tween(800), label = "streak")
    val hours by animateIntAsState(targetValue = (profile.totalHours * 10).toInt(), animationSpec = tween(800), label = "hours")

    AnimatedVisibility(visible = animatedVisible) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) { StatCard(value = sessions.toString(), label = "Sesiones") }
            Box(modifier = Modifier.weight(1f)) { StatCard(value = streak.toString(), label = "Racha") }
            Box(modifier = Modifier.weight(1f)) { StatCard(value = "${hours / 10f}h", label = "Total") }
        }
    }
}

@Composable
private fun MenuList(onLogout: () -> Unit) {
    val options = listOf(
        MenuOption("🎯", "Mis objetivos", Purple500.copy(alpha = 0.2f)) { },
        MenuOption("📈", "Estadísticas", GreenAccent.copy(alpha = 0.2f)) { },
        MenuOption("🔔", "Notificaciones", Color(0xFF5C9CFC).copy(alpha = 0.2f)) { },
        MenuOption("🚪", "Cerrar sesión", RedAccent.copy(alpha = 0.2f), onLogout)
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DarkCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column {
            options.forEachIndexed { index, option ->
                MenuRow(option = option)
                if (index != options.lastIndex) {
                    HorizontalDivider(color = DarkBg, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuRow(option: MenuOption) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = option.onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(option.backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(text = option.emoji, fontSize = 16.sp)
        }
        Text(
            text = option.label,
            color = if (option.label == "Cerrar sesión") RedAccent else TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Default.ChevronRight, null, tint = TextMuted, modifier = Modifier.size(16.dp))
    }
}

private data class MenuOption(
    val emoji: String,
    val label: String,
    val backgroundColor: Color,
    val onClick: () -> Unit
)

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MindfulTheme {
        ProfileScreen(
            navController = rememberNavController(),
            currentUser = null,
            onLogout = {},
            onSaveProfile = { _, _, _, _, _, _ -> }
        )
    }
}
