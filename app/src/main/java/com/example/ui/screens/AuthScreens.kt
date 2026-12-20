package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.FirebaseConfigInfo
import com.example.core.ValidationResult
import com.example.core.Validators
import com.example.ui.components.FirebaseStatusCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SudarshanTopBar
import com.example.ui.theme.SudarshanTheme

@Composable
fun sudarshanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SudarshanTheme.extended.goldPrimary,
    unfocusedBorderColor = SudarshanTheme.extended.borderSubtle,
    focusedLabelColor = SudarshanTheme.extended.goldBright,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = SudarshanTheme.extended.goldPrimary,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
)

@Composable
fun LoginScreen(
    firebaseConfig: FirebaseConfigInfo,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onLogin: (String, String) -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateForgotPassword: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SudarshanTopBar(
            title = "Sign In",
            subtitle = "Access your isolated paper trading workspace",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FirebaseStatusCard(
                isConfigured = firebaseConfig.isConfigured,
                title = firebaseConfig.statusTitle,
                detail = firebaseConfig.statusDetail
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; localError = null },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("login_email_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; localError = null },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password visibility"
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("login_password_input")
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onNavigateForgotPassword,
                    modifier = Modifier.testTag("login_forgot_button")
                ) {
                    Text("Forgot Password?", color = SudarshanTheme.extended.goldBright)
                }
            }

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                ErrorBanner(displayError)
            }

            GoldPrimaryButton(
                text = "Sign In Securely",
                isLoading = isBusy,
                onClick = {
                    val emailCheck = Validators.validateEmail(email)
                    when {
                        emailCheck is ValidationResult.Invalid -> localError = emailCheck.message
                        password.isBlank() -> localError = "Enter your account password."
                        else -> onLogin(email, password)
                    }
                },
                testTag = "login_submit_button"
            )

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to Trade With Sudarshan?", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                TextButton(
                    onClick = onNavigateRegister,
                    modifier = Modifier.testTag("login_register_link")
                ) {
                    Text("Create Account", color = SudarshanTheme.extended.goldBright)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    firebaseConfig: FirebaseConfigInfo,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onNavigateLogin: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SudarshanTopBar(
            title = "Create Account",
            subtitle = "Starts with $100,000.00 virtual paper credit",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FirebaseStatusCard(
                isConfigured = firebaseConfig.isConfigured,
                title = firebaseConfig.statusTitle,
                detail = "Passwords are salted & PBKDF2-SHA256 hashed on-device. No fake cloud sync."
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; localError = null },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_name_input")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; localError = null },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_email_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; localError = null },
                label = { Text("Phone Number (e.g., +91 9876543210)") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_phone_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; localError = null },
                label = { Text("Password (8+ chars, letter & number)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password visibility"
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_password_input")
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; localError = null },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_confirm_input")
            )

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                ErrorBanner(displayError)
            }

            Spacer(Modifier.height(4.dp))
            GoldPrimaryButton(
                text = "Create Paper Trading Account",
                isLoading = isBusy,
                onClick = {
                    val n = Validators.validateName(fullName)
                    val e = Validators.validateEmail(email)
                    val p = Validators.validatePhone(phone)
                    val pw = Validators.validatePassword(password)
                    when {
                        n is ValidationResult.Invalid -> localError = n.message
                        e is ValidationResult.Invalid -> localError = e.message
                        p is ValidationResult.Invalid -> localError = p.message
                        pw is ValidationResult.Invalid -> localError = pw.message
                        password != confirmPassword -> localError = "Passwords do not match."
                        else -> onRegister(fullName, email, phone, password)
                    }
                },
                testTag = "register_submit_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already registered?", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                TextButton(
                    onClick = onNavigateLogin,
                    modifier = Modifier.testTag("register_login_link")
                ) {
                    Text("Sign In", color = SudarshanTheme.extended.goldBright)
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    firebaseConfig: FirebaseConfigInfo,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onResetPassword: (String, String, String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SudarshanTopBar(
            title = "Password Recovery",
            subtitle = "Reset your local device account credentials",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FirebaseStatusCard(
                isConfigured = firebaseConfig.isConfigured,
                title = "Local Recovery Mode",
                detail = "Because Firebase Email/Password Auth is not configured, email reset links cannot be sent. Verify your registered email and phone number to reset your local password."
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; localError = null },
                label = { Text("Registered Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forgot_email_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; localError = null },
                label = { Text("Registered Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forgot_phone_input")
            )

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it; localError = null },
                label = { Text("New Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forgot_new_password_input")
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; localError = null },
                label = { Text("Confirm New Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = sudarshanFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("forgot_confirm_password_input")
            )

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                ErrorBanner(displayError)
            }

            GoldPrimaryButton(
                text = "Verify & Reset Password",
                isLoading = isBusy,
                onClick = {
                    val e = Validators.validateEmail(email)
                    val p = Validators.validatePhone(phone)
                    val pw = Validators.validatePassword(newPassword)
                    when {
                        e is ValidationResult.Invalid -> localError = e.message
                        p is ValidationResult.Invalid -> localError = p.message
                        pw is ValidationResult.Invalid -> localError = pw.message
                        newPassword != confirmPassword -> localError = "New passwords do not match."
                        else -> onResetPassword(email, phone, newPassword)
                    }
                },
                testTag = "forgot_submit_button"
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    val ext = SudarshanTheme.extended
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ext.lossContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ext.loss.copy(alpha = 0.55f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ext.loss,
            modifier = Modifier.padding(12.dp)
        )
    }
}
