package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.ui.components.CmaBrandLogoImage
import com.example.ui.components.CmaTaglineRow
import com.example.ui.components.EyebrowLabel
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandMidTeal
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isCheckingAuto by remember { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isCreateAccount by remember { mutableStateOf(false) }
    var isResettingPassword by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAuto = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAuto = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandEmeraldTeal, BrandMidTeal.copy(alpha = 0.25f), BrandDarkTeal)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CmaBrandLogoImage(
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .fillMaxWidth(0.65f)
                    .height(145.dp)
                    .testTag("login_logo_image"),
                contentDescription = "CMA ZONE Official Logo"
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = BrandDarkTeal.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.4f))
            ) {
                CmaTaglineRow(
                    onDarkSurface = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Pure white readable card with metallic gold accent strip
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BrandPureWhite,
                border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.55f)),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(BrandMetallicGold)
                    )
                    Column(modifier = Modifier.padding(22.dp)) {
                        EyebrowLabel("CMA ZONE STUDENT PORTAL")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.sign_in_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrandTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.sign_in_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandTextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("MCQ Bank", "PYQ Papers", "Subjective", "Full Exam", "Answer Keys").forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandWarmOffWhite,
                                    border = BorderStroke(1.dp, BrandTealSoft)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = BrandEmeraldTeal,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandEmeraldTeal
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errorMessage = null },
                            modifier = Modifier.fillMaxWidth().testTag("auth_email_field"),
                            label = { Text("Email address") },
                            singleLine = true,
                            enabled = !isSigningIn && !isCheckingAuto,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMessage = null },
                            modifier = Modifier.fillMaxWidth().testTag("auth_password_field"),
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            enabled = !isSigningIn && !isCheckingAuto,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val cleanEmail = email.trim()
                                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                    errorMessage = "Enter a valid email address."
                                } else if (password.length < 6) {
                                    errorMessage = "Password must contain at least 6 characters."
                                } else {
                                    errorMessage = null
                                    isSigningIn = true
                                    scope.launch {
                                        try {
                                            val auth = Firebase.auth
                                            if (isCreateAccount) {
                                                auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                                            } else {
                                                auth.signInWithEmailAndPassword(cleanEmail, password).await()
                                            }
                                            isSigningIn = false
                                            onAuthSuccess()
                                        } catch (e: Exception) {
                                            isSigningIn = false
                                            errorMessage = when {
                                                e.message?.contains("already in use", true) == true -> "This email is already registered. Sign in instead."
                                                e.message?.contains("no user record", true) == true || e.message?.contains("password is invalid", true) == true -> "Email or password is incorrect."
                                                e.message?.contains("network", true) == true -> "Network error. Check your internet connection."
                                                else -> e.localizedMessage ?: "Authentication failed. Try again."
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isSigningIn && !isCheckingAuto,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmeraldTeal, contentColor = BrandPureWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("email_auth_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = BrandPureWhite, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(if (isCreateAccount) "Create account" else "Sign in with email", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(
                                enabled = !isSigningIn && !isCheckingAuto,
                                onClick = { isCreateAccount = !isCreateAccount; errorMessage = null }
                            ) {
                                Text(if (isCreateAccount) "Already registered? Sign in" else "Create new account")
                            }
                            if (!isCreateAccount) {
                                TextButton(
                                    enabled = !isSigningIn && !isCheckingAuto && !isResettingPassword,
                                    onClick = {
                                        val cleanEmail = email.trim()
                                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                            errorMessage = "Enter your email first to reset the password."
                                        } else {
                                            isResettingPassword = true
                                            errorMessage = null
                                            scope.launch {
                                                try {
                                                    Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                                                    errorMessage = "Password reset email sent. Check your inbox."
                                                } catch (e: Exception) {
                                                    errorMessage = e.localizedMessage ?: "Could not send reset email."
                                                } finally {
                                                    isResettingPassword = false
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(if (isResettingPassword) "Sending…" else "Forgot password?")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "OR CONTINUE WITH GOOGLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandTextSecondary,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                errorMessage = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSigningIn = false
                                        errorMessage = "Sign-in was cancelled. Select a Google account to continue."
                                    }
                                )
                            },
                            enabled = !isSigningIn && !isCheckingAuto,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandMetallicGold,
                                contentColor = BrandDarkTeal
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn || isCheckingAuto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = BrandDarkTeal,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isCheckingAuto) "Checking session…" else "Signing in…",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.sign_in_google),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = BrandTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Secured by Firebase Authentication & Cloud Firestore",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
