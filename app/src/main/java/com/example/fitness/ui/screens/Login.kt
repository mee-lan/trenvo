package com.example.fitness.ui.screens

import android.app.Activity
import android.graphics.drawable.shapes.Shape
import android.util.Log
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitness.ui.HomeScreenViewModel
import com.example.fitness.ui.model.AuthState
import com.example.fitness.ui.theme.ExtraLargeSize
import com.example.fitness.ui.theme.ExtraTinyPadding
import com.example.fitness.ui.theme.FitnessTheme
import com.example.fitness.ui.theme.LargePadding
import com.example.fitness.ui.theme.LargeSize
import com.example.fitness.ui.theme.MediumPadding
import com.example.fitness.ui.theme.SmallPadding
import com.example.fitness.ui.theme.TinyPadding
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(
    viewModel: HomeScreenViewModel,
    activity: Activity,
    launcher: androidx.activity.result.ActivityResultLauncher<IntentSenderRequest>
) {
    val coroutineScope = rememberCoroutineScope()
    val authState by viewModel.authState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(authState) {

    }
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,

        ) { paddingValues ->

        LoginScreenContent(
            onLoginClick = { email, password ->
                coroutineScope.launch {
                    viewModel.loginUser(email, password)
                }

            },
            onSignUpClick = { name, email, password ->
                coroutineScope.launch {
                    viewModel.signUpUser(name, email, password)
                }
            },
            paddingValues = paddingValues,
            onSignUpWithGoogleClick = {
                viewModel.signUpWithGoogle(
                    activity = activity,
                    launcher = launcher
                )
            },
            authState = authState
        )

        if (authState is AuthState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(ExtraLargeSize))
            }
        }

        LaunchedEffect(authState) {

            when (val authState = authState) {
                is AuthState.SignUpSuccess -> {
                    viewModel.resetAuthState()
                    snackbarHostState.showSnackbar(
                        message = "Sign Up Successful. Please Login.",
                        duration = SnackbarDuration.Short
                    )

                }

                is AuthState.LoginSuccess -> {
                    viewModel.resetAuthState()
                    snackbarHostState.showSnackbar(
                        message = "Login Successful",
                        duration = SnackbarDuration.Short
                    )

                }

                is AuthState.Error -> {
                    snackbarHostState.showSnackbar(
                        message = (authState as AuthState.Error).message,
                        duration = SnackbarDuration.Short
                    )

                }

                else -> {}

            }
        }
    }

}

@Composable
fun LoginScreenContent(
    onLoginClick: (String, String) -> Unit,
    onSignUpClick: (String, String, String) -> Unit,
    onSignUpWithGoogleClick: () -> Unit,
    paddingValues: PaddingValues,
    authState: AuthState,
) {
    val isLogin = remember { mutableStateOf(true) }
    if (authState is AuthState.SignUpSuccess) isLogin.value =
        true // Go to login view on successful signup

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(
                top = paddingValues.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding(),
                //                    start = SmallPadding,
                //                    end = SmallPadding
            )
            .fillMaxSize()
    ) {


        Text(
            text = "Fitness",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(SmallPadding))

        // Subtitle
        Text(
            text = "Track your Workouts and reach your fitness goals",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(LargePadding))

        // Login / Sign Up Bar
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(38.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ExtraTinyPadding),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (isLogin.value) MaterialTheme.colorScheme.onPrimary else Color.Transparent)
                        .weight(0.5f)
                        .clickable { isLogin.value = true },
                    contentAlignment = Alignment.Center,

                    ) {
                    Text(
                        "Login",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.width(SmallPadding))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (!isLogin.value) MaterialTheme.colorScheme.onPrimary else Color.Transparent)
                        .weight(0.5f)
                        .clickable { isLogin.value = false },


                    ) {
                    Text(
                        "Sign Up",

                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(MediumPadding))


        if (isLogin.value) LoginCard(
            onLoginClick = { email, password ->
                onLoginClick(email, password)
            },
            onSignUpWithGoogleClick = { onSignUpWithGoogleClick() }
        )
        else SignupCard(
            onLoginClick = { email, password ->
                onLoginClick(email, password)
            },
            onSignUpClick = { name, email, password ->
                onSignUpClick(name, email, password)
            },
            onSignUpWithGoogleClick = { onSignUpWithGoogleClick() }
        )


    }
}


@Composable
fun LoginCard(
    modifier: Modifier = Modifier,
    onLoginClick: (String, String) -> Unit,
    onSignUpWithGoogleClick: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(0.8f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(LargePadding))

            Text(
                "Welcome Back!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Enter your credentials to access your\naccount",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier.height(LargePadding))

            // Email
            Text(
                text = "Email",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(TinyPadding))

            TextField(
                value = email,
                onValueChange = { it ->
                    email = it
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                shape = MaterialTheme.shapes.medium,

                modifier = Modifier
                    .fillMaxWidth()
                //                    .height(ExtraLargeSize)
                //                    .padding(0.dp)
            )

            Spacer(modifier.height(MediumPadding))

            // Password
            Text(
                "Password",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(TinyPadding))

            TextField(
                value = password,
                onValueChange = { it ->
                    password = it
                },
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                shape = MaterialTheme.shapes.large,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()

                //                        .height(ExtraLargeSize)

            )

            Spacer(modifier.height(MediumPadding))

            // Sign In Button (Black in dark/light)
            Button(
                onClick = { /* Handle login */ onLoginClick(email, password) },
                modifier = Modifier
                    .fillMaxWidth(),
                //                    .height(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    "Login",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier.height(MediumPadding))

            // OR CONTINUE WITH
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                )
                Text(
                    "  OR CONTINUE WITH  ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                )
            }

            Spacer(modifier.height(MediumPadding))

            // Continue with Google Button
            OutlinedButton(
                onClick = { onSignUpWithGoogleClick() },
                modifier = Modifier
                    .fillMaxWidth(),
                //                    .height(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                // TODO: Replace with Google icon
                Text(
                    "Sign up with Google",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier.height(LargePadding))
        }
    }
}


@Composable
fun SignupCard(
    modifier: Modifier = Modifier,
    onLoginClick: (String, String) -> Unit,
    onSignUpClick: (name: String, email: String, password: String) -> Unit,
    onSignUpWithGoogleClick: () -> Unit
) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth(0.8f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MediumPadding),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(LargePadding))

            Text(
                "Create Account!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Enter your information to get \nstarted",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier.height(LargePadding))

            // Name
            Text(
                text = "Name",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextField(
                value = name,
                onValueChange = { it ->
                    name = it
                },
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                //                        .height(ExtraLargeSize),
            )

            Spacer(modifier.height(MediumPadding))

            // Email
            Text(
                text = "Email",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextField(
                value = email,
                onValueChange = { it ->
                    email = it
                },
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyMedium,

                modifier = Modifier
                    .fillMaxWidth()
                //                        .height(ExtraLargeSize)
            )

            Spacer(modifier.height(MediumPadding))

            // Password
            Text(
                "Password",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextField(
                value = password,
                onValueChange = { it ->
                    password = it
                },
                textStyle = MaterialTheme.typography.bodyMedium,

                modifier = Modifier.fillMaxWidth()
                //                        .height(ExtraLargeSize)

            )

            Spacer(modifier.height(MediumPadding))

            // Sign In Button (Black in dark/light)
            Button(
                onClick = { onSignUpClick(name, email, password) },
                modifier = Modifier
                    .fillMaxWidth(),
                //                        .height(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    "Sign Up",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier.height(MediumPadding))

            // OR CONTINUE WITH
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                )
                Text(
                    "  OR CONTINUE WITH  ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                )
            }

            Spacer(modifier.height(MediumPadding))

            // Continue with Google Button
            OutlinedButton(
                onClick = { onSignUpWithGoogleClick() },
                modifier = Modifier
                    .fillMaxWidth(),
                //                        .height(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                // TODO: Replace with Google icon
                Text(
                    "Continue with Google",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier.height(LargePadding))


        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun LoginPreview() {
    FitnessTheme {
        LoginScreenContent(
            onLoginClick = { a, b -> },
            onSignUpClick = { name, email, password -> },
            paddingValues = PaddingValues(),
            onSignUpWithGoogleClick = {},
            authState = AuthState.Idle,
        )
    }
}