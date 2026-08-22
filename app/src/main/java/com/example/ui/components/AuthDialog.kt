package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.util.AuthManager
import kotlinx.coroutines.delay

enum class AuthMode {
    LOGIN,
    REGISTER_FORM,
    VERIFY_CODE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthDialog(
    initialMessage: String? = null,
    onGoogleSignIn: () -> Unit,
    onEmailLoginSuccess: (name: String, email: String) -> Unit,
    onEmailRegisterSuccess: (name: String, email: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentMode by remember { mutableStateOf(AuthMode.LOGIN) }

    // Login fields
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }

    // Register fields
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }

    // Verification code fields
    var generatedCode by remember { mutableStateOf("") }
    var enteredCode by remember { mutableStateOf("") }
    var resendCountdown by remember { mutableIntStateOf(60) }
    var isCodeError by remember { mutableStateOf(false) }
    var showCodeSentBanner by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    // Resend countdown timer
    LaunchedEffect(currentMode, generatedCode) {
        if (currentMode == AuthMode.VERIFY_CODE) {
            resendCountdown = 60
            while (resendCountdown > 0) {
                delay(1000L)
                resendCountdown--
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Hero Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                ) {
                    // Close button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .padding(top = 16.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close, 
                            contentDescription = "Kapat",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Welcome Content
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = when(currentMode) {
                                AuthMode.LOGIN -> "Hoş Geldiniz"
                                AuthMode.REGISTER_FORM -> "Aramıza Katılın"
                                AuthMode.VERIFY_CODE -> "E-Posta Doğrulama"
                            },
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when(currentMode) {
                                AuthMode.LOGIN -> "Devam etmek için giriş yapın"
                                AuthMode.REGISTER_FORM -> "Birkaç adımda hesabınızı oluşturun"
                                AuthMode.VERIFY_CODE -> "Güvenliğiniz için hesabınızı doğrulayın"
                            },
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Form Content Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Info banner if redirected from favoriting
                    if (!initialMessage.isNullOrBlank() && currentMode != AuthMode.VERIFY_CODE) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = initialMessage,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // TABS FOR LOGIN/REGISTER
                    if (currentMode != AuthMode.VERIFY_CODE) {
                        TabRow(
                            selectedTabIndex = if (currentMode == AuthMode.LOGIN) 0 else 1,
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.primary,
                            indicator = { tabPositions ->
                                TabRowDefaults.Indicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[if (currentMode == AuthMode.LOGIN) 0 else 1]),
                                    height = 3.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            divider = {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Tab(
                                selected = currentMode == AuthMode.LOGIN,
                                onClick = { currentMode = AuthMode.LOGIN },
                                text = { Text("Giriş Yap", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                            )
                            Tab(
                                selected = currentMode == AuthMode.REGISTER_FORM,
                                onClick = { currentMode = AuthMode.REGISTER_FORM },
                                text = { Text("Kayıt Ol", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Dynamic Form Content (Login / Register / OTP Verification)
                    AnimatedContent(
                        targetState = currentMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "auth_form"
                    ) { mode ->
                        when (mode) {
                            AuthMode.LOGIN -> {
                                // EMAIL LOGIN FORM
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    OutlinedTextField(
                                        value = loginEmail,
                                        onValueChange = { loginEmail = it },
                                        label = { Text("E-Posta Adresi") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Email,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    )

                                    OutlinedTextField(
                                        value = loginPassword,
                                        onValueChange = { loginPassword = it },
                                        label = { Text("Şifre") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                                Icon(
                                                    imageVector = if (showLoginPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = "Şifreyi Göster",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                        )
                                    )

                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                        Text(
                                            text = "Şifremi Unuttum",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { 
                                                Toast.makeText(context, "Şifre sıfırlama bağlantısı yakında eklenecektir.", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = {
                                            if (loginEmail.isBlank() || !loginEmail.contains("@")) {
                                                Toast.makeText(context, "Lütfen geçerli bir e-posta girin.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            if (loginPassword.length < 4) {
                                                Toast.makeText(context, "Lütfen şifrenizi girin.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }

                                            val user = AuthManager.loginWithEmail(context, loginEmail, loginPassword)
                                            if (user != null) {
                                                Toast.makeText(context, "Hoş geldiniz, ${user.displayName}!", Toast.LENGTH_SHORT).show()
                                                onEmailLoginSuccess(user.displayName, user.email)
                                                onDismiss()
                                            } else {
                                                Toast.makeText(context, "Giriş başarısız. Lütfen bilgilerinizi kontrol edin.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                    ) {
                                        Text("Giriş Yap", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            AuthMode.REGISTER_FORM -> {
                                // EMAIL REGISTER FORM
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    OutlinedTextField(
                                        value = regName,
                                        onValueChange = { regName = it },
                                        label = { Text("Ad Soyad") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = regEmail,
                                        onValueChange = { regEmail = it },
                                        label = { Text("E-Posta Adresi") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Email,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = regPassword,
                                        onValueChange = { regPassword = it },
                                        label = { Text("Şifre (En az 6 karakter)") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                                Icon(
                                                    imageVector = if (showRegPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = "Şifreyi Göster",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Button(
                                        onClick = {
                                            if (regName.isBlank()) {
                                                Toast.makeText(context, "Lütfen adınızı girin.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            if (regEmail.isBlank() || !regEmail.contains("@")) {
                                                Toast.makeText(context, "Lütfen geçerli bir e-posta adresi girin.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            if (regPassword.length < 6) {
                                                Toast.makeText(context, "Şifreniz en az 6 karakter olmalıdır.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }

                                            // Generate 6-digit verification code
                                            val code = AuthManager.startEmailRegistration(regName, regEmail, regPassword)
                                            generatedCode = code
                                            enteredCode = ""
                                            isCodeError = false
                                            showCodeSentBanner = true
                                            currentMode = AuthMode.VERIFY_CODE
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                    ) {
                                        Text("Hesap Oluştur", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            AuthMode.VERIFY_CODE -> {
                                // 6-DIGIT EMAIL VERIFICATION CODE SCREEN
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${regEmail.trim()} adresine 6 haneli güvenlik kodu gönderildi.",
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Real-time notification banner showing code for demo/real flow
                                    if (showCodeSentBanner && generatedCode.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.MarkEmailRead,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Doğrulama Kodunuz",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = generatedCode,
                                                    fontSize = 28.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 8.sp,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(24.dp))
                                    }

                                    // Interactive 6-Digit PIN input boxes
                                    OutlinedTextField(
                                        value = enteredCode,
                                        onValueChange = { input ->
                                            val digitsOnly = input.filter { it.isDigit() }.take(6)
                                            enteredCode = digitsOnly
                                            isCodeError = false
                                        },
                                        label = { Text("6 Haneli Kodu Girin") },
                                        placeholder = { Text("000000") },
                                        singleLine = true,
                                        textStyle = LocalTextStyle.current.copy(
                                            textAlign = TextAlign.Center,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 8.sp
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                        isError = isCodeError,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (isCodeError) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Hatalı kod girdiniz. Lütfen tekrar deneyin.",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Verify & Approve Account Button
                                    Button(
                                        onClick = {
                                            if (enteredCode.length != 6) {
                                                isCodeError = true
                                                Toast.makeText(context, "Lütfen 6 haneli kodu eksiksiz girin.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }

                                            val verifiedUser = AuthManager.verifyAndCompleteRegistration(context, enteredCode)
                                            if (verifiedUser != null) {
                                                Toast.makeText(context, "Hesabınız başarıyla onaylandı ve açıldı! Hoş geldiniz.", Toast.LENGTH_LONG).show()
                                                onEmailRegisterSuccess(verifiedUser.displayName, verifiedUser.email)
                                                onDismiss()
                                            } else {
                                                isCodeError = true
                                                Toast.makeText(context, "Girdiğiniz kod uyuşmuyor.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                    ) {
                                        Text("Onayla ve Giriş Yap", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Resend Code & Back Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Geri Dön",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { currentMode = AuthMode.REGISTER_FORM }.padding(8.dp)
                                        )
                                        
                                        Text(
                                            text = if (resendCountdown > 0) "Yeniden Gönder ($resendCountdown)" else "Kodu Yeniden Gönder",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (resendCountdown > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable(enabled = resendCountdown == 0) {
                                                if (resendCountdown == 0) {
                                                    val newCode = AuthManager.startEmailRegistration(regName, regEmail, regPassword)
                                                    generatedCode = newCode
                                                    enteredCode = ""
                                                    isCodeError = false
                                                    showCodeSentBanner = true
                                                    Toast.makeText(context, "Yeni onay kodu gönderildi.", Toast.LENGTH_SHORT).show()
                                                }
                                            }.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // GOOGLE OAUTH CONTINUATION BELOW TABS OR REGISTRATION (Excluding VERIFY_CODE)
                    if (currentMode != AuthMode.VERIFY_CODE) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "  veya  ",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Google Login Button
                        Button(
                            onClick = {
                                onGoogleSignIn()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_google_logo),
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Google ile Devam Et",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
