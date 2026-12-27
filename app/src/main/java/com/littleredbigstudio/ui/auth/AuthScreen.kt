package com.littleredbigstudio.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littleredbigstudio.ui.StudioUiState
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.components.GlassCard
import com.littleredbigstudio.ui.components.StudioLogoImage
import com.littleredbigstudio.ui.components.StudioNote
import com.littleredbigstudio.ui.components.StudioPrimaryButton
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary

private enum class AuthMode { SIGN_IN, SIGN_UP, RESET }

@Composable
fun AuthScreen(
    uiState: StudioUiState,
    viewModel: StudioViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf(AuthMode.SIGN_UP) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.3f)),
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    StudioLogoImage(compact = false)
                }
            }

            GlassCard {
                Text(
                    text = when (mode) {
                        AuthMode.SIGN_UP -> "Create your Studio account"
                        AuthMode.SIGN_IN -> "Welcome back"
                        AuthMode.RESET -> "Reset your password"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when (mode) {
                        AuthMode.RESET -> "We will send password-reset instructions to your account email."
                        else -> "Your account keeps Buddy, projects, and Official Station available across devices."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))

                if (!viewModel.isSupabaseConfigured) {
                    StudioNote(
                        "Cloud auth is optional and not configured in this build yet. Add SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY in AI Studio Secrets to enable cross-device sign-in. Local Studio features work without signing in.",
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (mode == AuthMode.SIGN_UP) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = CrimsonBorder,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonPrimary,
                            unfocusedBorderColor = CrimsonBorder,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                    )
                    if (mode != AuthMode.RESET) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password (8+ chars)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = CrimsonBorder,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                        )
                    }

                    if (!uiState.authFeedback.isNullOrBlank()) {
                        StudioNote(uiState.authFeedback.orEmpty())
                    }

                    StudioPrimaryButton(
                        text = when {
                            uiState.authBusy -> "Working…"
                            mode == AuthMode.SIGN_UP -> "Create Account"
                            mode == AuthMode.SIGN_IN -> "Sign In"
                            else -> "Send Reset Email"
                        },
                        enabled = !uiState.authBusy,
                        onClick = {
                            when (mode) {
                                AuthMode.SIGN_UP -> viewModel.signUp(email, password, name, onBack)
                                AuthMode.SIGN_IN -> viewModel.signIn(email, password, onBack)
                                AuthMode.RESET -> viewModel.sendPasswordReset(email)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("auth_submit_button"),
                    )
                }

                Spacer(Modifier.height(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (mode == AuthMode.SIGN_IN) {
                        TextButton(onClick = { mode = AuthMode.RESET; viewModel.clearAuthFeedback() }) {
                            Text("Forgot your password?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextButton(
                        onClick = {
                            mode = if (mode == AuthMode.SIGN_UP) AuthMode.SIGN_IN else AuthMode.SIGN_UP
                            viewModel.clearAuthFeedback()
                        },
                    ) {
                        Text(
                            if (mode == AuthMode.SIGN_UP) "Already have an account? Sign in"
                            else "Need an account? Create one",
                            color = CrimsonPrimary,
                        )
                    }
                }
            }

            TextButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
                Text("Back to the studio", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
