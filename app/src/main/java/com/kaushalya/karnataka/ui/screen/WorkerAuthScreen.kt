package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaushalya.karnataka.data.db.entity.UserRole
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.AuthUiState
import com.kaushalya.karnataka.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerAuthScreen(
    onAuthSuccess: (workerId: String?) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val lang      = LocalAppLanguage.current
    val form      by viewModel.formState.collectAsStateWithLifecycle()
    val uiState   by viewModel.uiState.collectAsStateWithLifecycle()
    val focusMgr  = LocalFocusManager.current

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible  by remember { mutableStateOf(false) }

    // Navigate on success
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            val user = (uiState as AuthUiState.Success).user
            onAuthSuccess(user.workerId)
            viewModel.resetState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top bar ───────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
            }

            // ── Header ────────────────────────────────────────
            Spacer(Modifier.height(12.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(KarnatakaGold.copy(alpha = 0.2f))
                    .border(2.dp, KarnatakaGold.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    Icons.Filled.Construction,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = if (lang.isKannada) "ಕಾರ್ಮಿಕ ಪೋರ್ಟಲ್" else "Worker Portal",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (form.isSignUp)
                    (if (lang.isKannada) "ಹೊಸ ಖಾತೆ ತೆರೆಯಿರಿ" else "Create your account")
                else
                    (if (lang.isKannada) "ಲಾಗಿನ್ ಮಾಡಿ" else "Welcome back"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(32.dp))

            // ── Card ──────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode toggle chips
                    AuthModeToggle(
                        isSignUp = form.isSignUp,
                        isKannada = lang.isKannada,
                        onToggle = viewModel::toggleMode
                    )

                    // Animated fields
                    AnimatedVisibility(
                        visible = form.isSignUp,
                        enter = fadeIn() + expandVertically(),
                        exit  = fadeOut() + shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            AuthTextField(
                                value = form.name,
                                onValueChange = viewModel::onNameChange,
                                label = if (lang.isKannada) "ಪೂರ್ಣ ಹೆಸರು" else "Full Name",
                                leadingIcon = Icons.Filled.Person,
                                errorText = form.nameError,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusMgr.moveFocus(FocusDirection.Down) })
                            )
                            AuthTextField(
                                value = form.phone,
                                onValueChange = viewModel::onPhoneChange,
                                label = if (lang.isKannada) "ಮೊಬೈಲ್ ನಂಬರ್" else "Mobile Number",
                                leadingIcon = Icons.Filled.Phone,
                                errorText = form.phoneError,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusMgr.moveFocus(FocusDirection.Down) })
                            )
                        }
                    }

                    AuthTextField(
                        value = form.email,
                        onValueChange = viewModel::onEmailChange,
                        label = if (lang.isKannada) "ಇಮೇಲ್" else "Email Address",
                        leadingIcon = Icons.Filled.Email,
                        errorText = form.emailError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { focusMgr.moveFocus(FocusDirection.Down) })
                    )

                    PasswordField(
                        value = form.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = if (lang.isKannada) "ಪಾಸ್‌ವರ್ಡ್" else "Password",
                        visible = passwordVisible,
                        onVisibilityToggle = { passwordVisible = !passwordVisible },
                        errorText = form.passwordError,
                        imeAction = if (form.isSignUp) ImeAction.Next else ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onNext = { focusMgr.moveFocus(FocusDirection.Down) },
                            onDone = { focusMgr.clearFocus(); viewModel.submit(UserRole.WORKER) }
                        )
                    )

                    AnimatedVisibility(
                        visible = form.isSignUp,
                        enter = fadeIn() + expandVertically(),
                        exit  = fadeOut() + shrinkVertically()
                    ) {
                        PasswordField(
                            value = form.confirmPassword,
                            onValueChange = viewModel::onConfirmChange,
                            label = if (lang.isKannada) "ಪಾಸ್‌ವರ್ಡ್ ದೃಢೀಕರಿಸಿ" else "Confirm Password",
                            visible = confirmVisible,
                            onVisibilityToggle = { confirmVisible = !confirmVisible },
                            errorText = form.confirmError,
                            imeAction = ImeAction.Done,
                            keyboardActions = KeyboardActions(onDone = { focusMgr.clearFocus(); viewModel.submit(UserRole.WORKER) })
                        )
                    }

                    // Error banner
                    if (uiState is AuthUiState.Error) {
                        ErrorBanner((uiState as AuthUiState.Error).message)
                    }

                    Spacer(Modifier.height(4.dp))

                    // Submit button
                    Button(
                        onClick = { focusMgr.clearFocus(); viewModel.submit(UserRole.WORKER) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = uiState !is AuthUiState.Loading
                    ) {
                        if (uiState is AuthUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                if (form.isSignUp) Icons.Filled.PersonAdd else Icons.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (form.isSignUp)
                                    (if (lang.isKannada) "ನೋಂದಾಯಿಸಿ" else "Create Account")
                                else
                                    (if (lang.isKannada) "ಲಾಗಿನ್" else "Login"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
