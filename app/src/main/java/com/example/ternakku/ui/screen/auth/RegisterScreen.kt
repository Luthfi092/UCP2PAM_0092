@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.screen.auth

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ternakku.ui.components.FieldShape
import com.example.ternakku.ui.components.ternakTextFieldColors
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val registerState by authViewModel.registerState.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val isLoading = registerState is UiState.Loading

    LaunchedEffect(registerState) {
        val state = registerState
        if (state is UiState.Success) {
            Toast.makeText(context, "${state.data}. Silakan login.", Toast.LENGTH_SHORT).show()
            authViewModel.resetRegisterState()
            onRegisterSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun") },
                navigationIcon = {
                    IconButton(onClick = {
                        authViewModel.resetRegisterState()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_xxlarge))
        ) {
            val passwordTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation()

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    authViewModel.clearRegisterError()
                },
                label = { Text("Username") },
                supportingText = { Text("Minimal 3 karakter, tanpa spasi") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                shape = FieldShape,
                colors = ternakTextFieldColors(),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    authViewModel.clearRegisterError()
                },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                shape = FieldShape,
                colors = ternakTextFieldColors(),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    authViewModel.clearRegisterError()
                },
                label = { Text("Password") },
                supportingText = { Text("Minimal 8 karakter") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    TextButton(onClick = { showPassword = !showPassword }) {
                        Text(if (showPassword) "Sembunyikan" else "Lihat")
                    }
                },
                visualTransformation = passwordTransformation,
                shape = FieldShape,
                colors = ternakTextFieldColors(),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    authViewModel.clearRegisterError()
                },
                label = { Text("Konfirmasi Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = passwordTransformation,
                shape = FieldShape,
                colors = ternakTextFieldColors(),
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )

            (registerState as? UiState.Error)?.let { error ->
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
                Text(
                    text = error.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xxlarge)))
            Button(
                onClick = { authViewModel.register(username, email, password, confirmPassword) },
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
                    Text("Daftar")
                }
            }
        }
    }
}
