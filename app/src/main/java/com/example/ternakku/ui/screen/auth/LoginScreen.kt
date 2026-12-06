package com.example.ternakku.ui.screen.auth

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import com.example.ternakku.ui.components.CardShape
import com.example.ternakku.ui.components.EmeraldGradient
import com.example.ternakku.ui.components.FieldShape
import com.example.ternakku.ui.components.ternakTextFieldColors
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.theme.Charcoal
import com.example.ternakku.ui.theme.Emerald
import com.example.ternakku.ui.theme.Smoke
import com.example.ternakku.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val loginState by authViewModel.loginState.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val isLoading = loginState is UiState.Loading

    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            authViewModel.resetLoginState()
            onLoginSuccess()
        }
    }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.spacing_xxlarge)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.avatar_large))
                        .background(EmeraldGradient, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐄", fontSize = with(LocalDensity.current) { dimensionResource(R.dimen.text_logo).toSp() })
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xlarge)))
                Text(
                    text = buildAnnotatedString {
                        append("Ternak")
                        withStyle(SpanStyle(color = Emerald)) { append("KU") }
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_tiny)))
                Text(
                    text = "Kelola katalog ternak dengan mudah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_huge)))

                Card(
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = Charcoal),
                    border = BorderStroke(dimensionResource(R.dimen.border_width), Smoke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_xlarge))) {
                        Text(
                            text = "Masuk",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gunakan email dan password akunmu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xlarge)))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                authViewModel.clearLoginError()
                            },
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = FieldShape,
                            colors = ternakTextFieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                authViewModel.clearLoginError()
                            },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                TextButton(onClick = { showPassword = !showPassword }) {
                                    Text(if (showPassword) "Sembunyikan" else "Lihat", color = Emerald)
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            enabled = !isLoading,
                            shape = FieldShape,
                            colors = ternakTextFieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { authViewModel.login(email, password) }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        (loginState as? UiState.Error)?.let { error ->
                            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                            Text(
                                text = error.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xxlarge)))
                        Button(
                            onClick = { authViewModel.login(email, password) },
                            enabled = !isLoading,
                            shape = FieldShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                                    strokeWidth = dimensionResource(R.dimen.progress_stroke),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Masuk", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
                TextButton(onClick = onNavigateToRegister, enabled = !isLoading) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                append("Belum punya akun? ")
                            }
                            withStyle(SpanStyle(color = Emerald, fontWeight = FontWeight.Bold)) {
                                append("Daftar")
                            }
                        }
                    )
                }
            }
        }
    }
}
