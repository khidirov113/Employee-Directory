package com.example.employeedirectory.presentation.screens.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val screenState by viewModel.authState.collectAsState()

    LaunchedEffect(screenState) {
        when (screenState) {
            is AuthScreenState.Error -> {
                val errorMassage = (screenState as AuthScreenState.Error).message
                Toast.makeText(context, errorMassage, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }

            is AuthScreenState.Success -> {
                onClick()
            }

            else -> {}
        }
    }


    if (screenState is AuthScreenState.Success) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        AuthContent(
            email = viewModel.email,
            onEmailChange = {
                viewModel.email = it
                viewModel.emailError = null
            },
            emailError = viewModel.emailError,
            password = viewModel.password,
            onPasswordChange = {
                viewModel.password = it
                viewModel.passwordError = null
            },
            passwordError = viewModel.passwordError,
            screenState = screenState,
            onLoginClicked = { viewModel.onLoginClicked() }
        )
    }
}

@Composable
fun AuthContent(
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    screenState: AuthScreenState,
    onLoginClicked: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Логин",
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp, top = 32.dp),
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = { Text(text = "Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            isError = emailError != null,
            shape = RoundedCornerShape(16.dp),
            supportingText = {
                if (emailError != null) {
                    Text(
                        text = emailError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Password") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            isError = passwordError != null,
            shape = RoundedCornerShape(16.dp),
            supportingText = {
                if (passwordError != null) {
                    Text(
                        text = passwordError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))


        Button(
            onClick = onLoginClicked,
            enabled = screenState !is AuthScreenState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (screenState is AuthScreenState.Loading) Color.Gray else Color.Black,
                disabledContainerColor = if (screenState is AuthScreenState.Loading) Color.Gray else Color.LightGray,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            if (screenState is AuthScreenState.Loading) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = "Войти",
                    fontSize = 16.sp,
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}


@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    AuthContent(
        email = "",
        onEmailChange = {},
        emailError = null,
        password = "",
        onPasswordChange = {},
        passwordError = null,
        screenState = AuthScreenState.Initial,
        onLoginClicked = {}
    )
}
