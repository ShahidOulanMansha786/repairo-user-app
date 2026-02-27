package com.repairo.user.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.repairo.user.ui.viewmodel.AuthState
import com.repairo.user.ui.viewmodel.SignupViewModel

@Composable
fun CarOwnerSignupScreen(
    onSignupSuccess: (email: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SignupViewModel = hiltViewModel()
) {
    val state by viewModel.signupState.collectAsState()
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state) {
        when (val s = state) {
            is AuthState.Success -> onSignupSuccess(email)
            is AuthState.Error -> snackbarHostState.showSnackbar(s.message)
            is AuthState.NetworkError -> snackbarHostState.showSnackbar("Network error. Please try again.")
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = DarkNavy,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onNavigateBack() }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Create Account",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sign up as a car owner",
                fontSize = 14.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Email
            SignupFieldLabel("Email")
            Spacer(modifier = Modifier.height(8.dp))
            RepairoTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Enter your email",
                leadingIcon = {
                    Icon(Icons.Default.Email, null, tint = TextGray, modifier = Modifier.size(20.dp))
                },
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Phone
            SignupFieldLabel("Phone Number")
            Spacer(modifier = Modifier.height(8.dp))
            RepairoTextField(
                value = phone,
                onValueChange = { phone = it },
                placeholder = "Enter your phone number",
                leadingIcon = {
                    Icon(Icons.Default.Phone, null, tint = TextGray, modifier = Modifier.size(20.dp))
                },
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password
            SignupFieldLabel("Password")
            Spacer(modifier = Modifier.height(8.dp))
            RepairoTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Create a password",
                leadingIcon = {
                    Icon(Icons.Default.Lock, null, tint = TextGray, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff
                                      else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextGray,
                        modifier = Modifier.size(20.dp).clickable { passwordVisible = !passwordVisible }
                    )
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None
                                       else PasswordVisualTransformation(),
                keyboardType = KeyboardType.Password
            )
            Text(
                "At least 8 characters",
                fontSize = 12.sp,
                color = TextGray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Confirm Password
            SignupFieldLabel("Confirm Password")
            Spacer(modifier = Modifier.height(8.dp))
            RepairoTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "Confirm your password",
                leadingIcon = {
                    Icon(Icons.Default.Lock, null, tint = TextGray, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff
                                      else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextGray,
                        modifier = Modifier.size(20.dp).clickable { confirmPasswordVisible = !confirmPasswordVisible }
                    )
                },
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None
                                       else PasswordVisualTransformation(),
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Create Account button
            Button(
                onClick = {
                    viewModel.registerOwner(
                        name = "",   // name field nahi hai design mein, empty pass kar rahe hain
                        email = email,
                        phone = phone,
                        password = password
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangePrimary,
                    disabledContainerColor = OrangePrimary.copy(alpha = 0.5f)
                ),
                enabled = email.isNotBlank() && phone.isNotBlank() &&
                          password.isNotBlank() && confirmPassword == password &&
                          state !is AuthState.Loading
            ) {
                if (state is AuthState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "Create Account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextGray, fontSize = 12.sp)) {
                            append("By signing up, you agree to our ")
                        }
                        withStyle(SpanStyle(color = OrangePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)) {
                            append("Terms of Service")
                        }
                        withStyle(SpanStyle(color = TextGray, fontSize = 12.sp)) {
                            append(" and ")
                        }
                        withStyle(SpanStyle(color = OrangePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)) {
                            append("Privacy Policy")
                        }
                    }
                )
            }
        }
    }
}

// ─── Shared UI Components ───────────────────────────────────────────────────

@Composable
fun SignupFieldLabel(text: String) {
    androidx.compose.material3.Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = DarkNavy
    )
}

@Composable
fun RepairoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextGray, fontSize = 14.sp) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = BorderGray,
            focusedBorderColor = OrangePrimary,
            unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF8F9FA),
            focusedContainerColor = androidx.compose.ui.graphics.Color.White,
            cursorColor = OrangePrimary
        )
    )
}
