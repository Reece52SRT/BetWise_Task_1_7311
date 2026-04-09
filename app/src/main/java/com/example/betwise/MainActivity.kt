package com.example.betwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.betwise.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    /*
          Creating the connection to it in the main file
          viewModel() is a jet-helper

          Create the viewmodel once

     */
    // enableEdgeToEdge allows our app content to draw nicely edge-to-edge on newer Android devices
    // This is not required for the login/register login, but it is good modern practice.

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            // MaterialTheme gives us default Compose styling such as typography, colors, shapes.
            // For now we are using the default Material 3 Styling to keep things simple

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ){
                    // This is the main Composable function for the whole auth demo
                    // It decides which screen to show: Login or Register
                    BetWiseAuthApp(authViewModel)
                }

            }
        }
    }
}

/*
     This enum class gives us a very simple way to track which screen should currently be shown

     Why we use enum?
     - It makes our code cleaner than using random strings like "login" and "register".
     - It reduces typing mistakes
     - It makes the screen states easy to read and understand.

     So instead of checking :
     if (screen == "login")

     We can check:
     if (screen == AuthScreen.LOGIN)

     Much cleaner. Much less chaos.
*/

enum class AuthScreen
{
    LOGIN,
    REGISTER
}

@Composable
fun BetWiseAuthApp(authViewModel: AuthViewModel)
{
    /*
        CurrentScreen stores which screen the user is currentlylooking at.

        rememberSaveable:
        - remember keeps the value during recomposition
        - rememberSaveable also tries to preserve the value during simple configuration changes
         such as Screen Rotation

         We start on LOGIN screen first.

    */

    //Controls which screen is currently visible

    //Login    /Register

    //Not speaking to the database
    var currentScreen by rememberSaveable{ mutableStateOf(AuthScreen.LOGIN) }

    /*
         Scaffold is a useful top-level layout container in Compose.
         it helps structure the app screen and is commonly used for screens with top bars,
         bottom bars, floating action buttons etc.

         Here we use it mainly as a clean modern container.

    */

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {

            /*
                 We use a when expression to decide which Composable screen to show.

                 This is the "screen switching" functionality.
                 We are NOT opening a new Activity.
                 We are simply changing which Composable is currently displayed.

                 This is one of the big ideas in Jetpack Compose.
            */

            when (currentScreen) {
                AuthScreen.LOGIN -> {
                    LoginScreen(
                        /*
                           When switching we clear out messages
                           Message comes from viewmodel which holds what ever we selected from the db
                       */
                        authViewModel = authViewModel,
                        onNavigateToRegister = {
                            // When the user taps "Register", we switch the current screen
                            // From LOGIN to REGISTER
                            currentScreen = AuthScreen.REGISTER
                        }
                    )
                }
                AuthScreen.REGISTER -> {
                    RegisterScreen(
                        authViewModel = authViewModel,

                        onNavigateToLogin = {
                            authViewModel.clearRegisterMessage()
                            // When the user taps "Login", we switch the current screen
                            // From REGISTER to LOGIN
                            currentScreen = AuthScreen.LOGIN
                        },
                        //Communicating with ViewModel
                        onRegisterSuccess = {
                            currentScreen = AuthScreen.LOGIN
                        }
                    )
                }
            }
        }
    }

}

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister : () -> Unit
) {
    /*
        These variables store whatever the user types into the Login Form

        rememberSaveable = The typed text survives recomposition and simple state changes
    */

    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val message by authViewModel.loginMessage.collectAsState()

    /*
        passwordVisible controls whether the password is currently shown as plaintext
        or hidden eith dots/bullets.

        false = hidden
        true = visible
    */




    /*
        message is used to show validation feedback to the user.
        Example:
        - "Please enter all fields"
        - Login Successful
    */

    /*
        Collect the Login Message
        The ViewModel updates when login fails
        login success

        collectAsState convert a flow into a compose state

        Basically when the db result changes the UI will update
        -Reactive Programming
    */

    //Collect register message
    AuthCardContainer(
        title = "🎰 BetWise Login",
        subtitle = "Log in to continue to your casino session tracker"
    ) {
        AppTextField(
            value = username,
            onValueChange = { username = it },
            label = "Username",
            placeholder = "Enter your username",
            isPassword = false
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "Enter your password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePasswordVisibility = {
                // When this Text Button is tapped, we flip the Boolean Value.
                // If it was false, it becomes true
                // If it was true, it becomes false
                passwordVisible = !passwordVisible
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        /*
            This text only appears if message is not blank.
            That means the app does not waste space showing an empty error label.
        */

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        PrimaryAppButton(
            text = "Log in",
            onClick = {
                /*
                        This is very simple validation logic

                        We check whether the fields are empty,
                        If they are empty, we show a message.
                        if they are filled in, we show a success message.

                        Later, when you teach RoomDB or Firebase,
                        this is where the real login check will happen.

                        Login Starts
                        We are sending the username and password to viewmodel
                        Viewmodel will check
                        1. Validate the input
                        2. Query if the db is using the dao
                        3. Check for the matching user

                        Inside the ViweModel
                        LoginUser is called
                */
                authViewModel.loginUser(
                    username = username,
                    password = password
                )
            }
        )
        /* message = when {
             username.isBlank() || password.isBlank() -> {
                 "Please Enter both Username and Password."
             }
             else -> {
                 "Login Successful (demo)."
             }
         }
    */

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(text = "Don’t have an account? Register")
        }
    }
}

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable {
        mutableStateOf(false) }

    val message by authViewModel.registerMessage.collectAsState()

    AuthCardContainer(
        title = " 🃏 creating Account",
        subtitle = "Register a new BetWise account"
    ) {
        AppTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = "Full Name",
            placeholder = "Enter your full name",
            isPassword = false
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            placeholder = "Enter your email",
            isPassword = false,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppTextField(
            value = username,
            onValueChange = { username = it },
            label = "Username",
            placeholder = "Choose a username",
            isPassword = false
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = " creating a password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePasswordVisibility = {
                passwordVisible = !passwordVisible
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm Password",
            placeholder = "Re-enter your password",
            isPassword = true,
            passwordVisible = confirmPasswordVisible,
            onTogglePasswordVisibility = {
                confirmPasswordVisible = !confirmPasswordVisible
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        PrimaryAppButton(
            text = "Register",
            onClick = {
                authViewModel.registerUser(
                    fullName = fullName,
                    email = email,
                    username = username,
                    password = password,
                    confirmPassword = confirmPassword,
                    onSuccess = {
                        fullName = ""
                        email = ""
                        username = ""
                        password = ""
                        confirmPassword = ""
                        onRegisterSuccess()
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onNavigateToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(text = "Already have an account? Log In")
        }
    }
}


@Composable
fun AuthCardContainer(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Top,
                content = content
            )
        }
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isPassword: Boolean,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(text = label) },
        placeholder = { Text(text = placeholder) },
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Next
        ),
        trailingIcon = {
            if (isPassword && onTogglePasswordVisibility != null) {
                TextButton(onClick = onTogglePasswordVisibility) {
                    Text(text = if (passwordVisible) "Hide" else "Show")
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors()
    )
}

@Composable
fun PrimaryAppButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium
        )
    }
}


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            AuthCardContainer(
                title = "🎰 BetWise Login",
                subtitle = "Log in to continue to your casino session tracker"
            ) {
                Text("Preview")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            AuthCardContainer(
                title = "🃏 Creating Account",
                subtitle = "Register a new BetWise account"
            ) {
                Text("Preview")
            }
        }
    }
}



