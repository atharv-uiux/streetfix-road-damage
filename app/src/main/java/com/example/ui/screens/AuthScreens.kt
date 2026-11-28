package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.StreetFixViewModel

@Composable
fun AuthScreen(viewModel: StreetFixViewModel) {
    val isRegistering by viewModel.authIsRegistering.collectAsState()
    val isOtpScreen by viewModel.isOtpScreen.collectAsState()
    val name by viewModel.authName.collectAsState()
    val email by viewModel.authEmail.collectAsState()
    val phone by viewModel.authPhone.collectAsState()
    val password by viewModel.authPassword.collectAsState()
    val confirmPassword by viewModel.authConfirmPassword.collectAsState()
    val isAdminRole by viewModel.authIsAdminRole.collectAsState()
    val isLoading by viewModel.authIsLoading.collectAsState()
    val error by viewModel.authError.collectAsState()

    var showPassword by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("citizen") }
    var showAdminLogin by remember { mutableStateOf(false) }
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminLoginLoading by remember { mutableStateOf(false) }
    var adminError by remember { mutableStateOf<String?>(null) }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = StreetBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Brand Header
            Surface(
                color = StreetGreenContainer,
                shape = CircleShape,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Construction,
                        contentDescription = "StreetFix",
                        tint = StreetGreenPrimary,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "StreetFix",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = StreetGreenPrimary
                )
            )

            Text(
                text = if (isOtpScreen) "Phone OTP Verification"
                else if (isRegistering) "Create Citizen or Admin Account"
                else "Welcome back! Sign in to continue",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = StreetTextSecondary
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            if (showAdminLogin) {

                OutlinedTextField(
                    value = adminEmail,
                    onValueChange = { adminEmail = it },
                    label = { Text("Admin Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = adminPassword,
                    onValueChange = { adminPassword = it },
                    label = { Text("Admin Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    )
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = Color.Red
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.handleAdminLogin(
                            email = adminEmail,
                            password = adminPassword
                        )
                    },
                    enabled = !isLoading &&
                            adminEmail.isNotBlank() &&
                            adminPassword.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Text("Login as Administrator")
                    }
                }

                TextButton(
                    onClick = {
                        showAdminLogin = false
                        viewModel.authError.value = null
                    }
                ) {
                    Text("Back")
                }

            } else {

                Spacer(Modifier.height(24.dp))

                // Google Sign In (Primary Seamless Auth with Credential Manager)
                OutlinedButton(
                    onClick = { viewModel.handleGoogleSignIn() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Google Sign In",
                            tint = StreetGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "User Login",
                            color = StreetTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = StreetOutline.copy(alpha = 0.5f))
                    Text(
                        text = "  or with email  ",
                        fontSize = 12.sp,
                        color = StreetTextSecondary
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = StreetOutline.copy(alpha = 0.5f))
                }

                Spacer(Modifier.height(16.dp))

                // Registration Fields
                if (isRegistering) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.authName.value = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { viewModel.authPhone.value = it },
                        label = { Text("Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_phone_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { viewModel.authEmail.value = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { viewModel.authPassword.value = it },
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (isRegistering) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { viewModel.authConfirmPassword.value = it },
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_confirm_password_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(Modifier.height(12.dp))

                    // Admin Role Toggle for Testing/Admin registration
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StreetGreenContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = StreetGreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Administrator Access",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StreetTextPrimary
                                )
                                Text(
                                    text = "Authorize access to Admin Management Panel",
                                    fontSize = 11.sp,
                                    color = StreetTextSecondary
                                )
                            }
                            Switch(
                                checked = isAdminRole,
                                onCheckedChange = { viewModel.authIsAdminRole.value = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = StreetGreenPrimary
                                )
                            )
                        }
                    }
                }

                // Error message
                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Email Login Button
                Button(
                    onClick = {
                        viewModel.handleEmailAuth()
                    },
                    enabled = !isLoading &&
                            email.isNotBlank() &&
                            password.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Text(if (isRegistering) "Create Account" else "Login")
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        showAdminLogin = true
                        adminEmail = ""
                        adminPassword = ""
                        viewModel.authError.value = null
                    }
                ) {
                    Text(
                        text = "Login as Administrator",
                        color = StreetGreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Quick Demo Bypass Button so user can immediately experience the app

                }
            }
        }
    }

@Composable
private fun OtpVerificationSection(
    phone: String,
    onVerify: () -> Unit,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var timer by remember { mutableStateOf(45) }

    LaunchedEffect(Unit) {
        while (timer > 0) {
            kotlinx.coroutines.delay(1000)
            timer--
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Verification Code Sent",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = StreetTextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "We sent an SMS code to ${phone.ifBlank { "+1 (555) 234-5678" }}",
                fontSize = 13.sp,
                color = StreetTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 6) code = it },
                label = { Text("6-Digit OTP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("otp_input_field"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (timer > 0) "Resend code in ${timer}s" else "Resend Code",
                color = if (timer > 0) StreetTextSecondary else StreetGreenPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = onVerify,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("otp_verify_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StreetGreenPrimary)
            ) {
                Text("Verify & Continue", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = onBack) {
                Text("Back to Registration", color = StreetTextSecondary)
            }
        }
    }
}
