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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.betwise.data.CategoryEntity
import com.example.betwise.data.SessionEntity
import com.example.betwise.viewmodel.AuthViewModel
import com.example.betwise.viewmodel.CategoryViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    // You can instantiate your repository/viewmodel factory pattern here
    private val categoryViewModel: CategoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BetWiseAuthApp(
                        authViewModel = authViewModel,
                        categoryViewModel = categoryViewModel
                    )
                }
            }
        }
    }
}

enum class AuthScreen {
    LOGIN,
    REGISTER,
    CATEGORY_LIST,
    CATEGORY_DETAILS
}

@Composable
fun BetWiseAuthApp(
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel
) {
    var currentScreen by rememberSaveable { mutableStateOf(AuthScreen.LOGIN) }
    var selectedCategoryId by rememberSaveable { mutableStateOf(-1) }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AuthScreen.LOGIN -> {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onNavigateToRegister = {
                            authViewModel.clearLoginMessage()
                            currentScreen = AuthScreen.REGISTER
                        },
                        onLoginSuccess = {
                            authViewModel.clearLoginMessage()
                            currentScreen = AuthScreen.CATEGORY_LIST
                        }
                    )
                }
                AuthScreen.REGISTER -> {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onNavigateToLogin = {
                            authViewModel.clearRegisterMessage()
                            currentScreen = AuthScreen.LOGIN
                        },
                        onRegisterSuccess = {
                            authViewModel.clearRegisterMessage()
                            currentScreen = AuthScreen.LOGIN
                        }
                    )
                }
                AuthScreen.CATEGORY_LIST -> {
                    CategoryListScreen(
                        viewModel = categoryViewModel,
                        onCategoryClick = { id ->
                            selectedCategoryId = id
                            categoryViewModel.selectCategory(id)
                            currentScreen = AuthScreen.CATEGORY_DETAILS
                        },
                        onAddCategoryClick = { /* Implement your dialog logic here */ }
                    )
                }
                AuthScreen.CATEGORY_DETAILS -> {
                    CategoryDetailsScreen(
                        viewModel = categoryViewModel,
                        onBack = { currentScreen = AuthScreen.CATEGORY_LIST }
                    )
                }
            }
        }
    }
}

// -- Login Screen Composable --
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val message by authViewModel.loginMessage.collectAsState()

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
                passwordVisible = !passwordVisible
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
            text = "Log in",
            onClick = {
                authViewModel.loginUser(
                    username = username,
                    password = password,
                    onSuccess = onLoginSuccess
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(text = "Don’t have an account? Register")
        }
    }
}

// -- Register Screen Composable --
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
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val message by authViewModel.registerMessage.collectAsState()

    AuthCardContainer(
        title = "🃏 Creating Account",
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
            placeholder = "Creating a password",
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

// -- Category List Screen Composable --
@Composable
fun CategoryListScreen(
    viewModel: CategoryViewModel,
    onCategoryClick: (Int) -> Unit,
    onAddCategoryClick: () -> Unit
) {
    // Requires Jetpack Compose LiveData integration
    val categories by viewModel.allCategories.observeAsState(emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCategoryClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Category")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                text = "Game Categories",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.Bold
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categories) { category ->
                    CategoryCard(category) { onCategoryClick(category.id) }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: CategoryEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.Gray)
            ) {
                Text(
                    text = "🎰",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 40.sp
                )
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = category.name, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
        }
    }
}

// -- Category Details Screen Composable --
@Composable
fun CategoryDetailsScreen(
    viewModel: CategoryViewModel,
    onBack: () -> Unit
) {
    val data by viewModel.selectedCategoryData

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = data?.category?.name ?: "Details",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        if (data != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Text(
                        text = data!!.category.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "Activity History", fontWeight = FontWeight.Bold)
                }

                if (data!!.sessions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No sessions created in this category yet.",
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    items(data!!.sessions) { session ->
                        SessionItem(session = session)
                    }
                }
            }
        }
    }
}

@Composable
fun SessionItem(session: SessionEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = session.title, fontWeight = FontWeight.Bold)
                Text(text = session.duration, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "R ${session.winLossAmount}",
                color = if (session.winLossAmount >= 0) Color(0xFF4CAF50) else Color.Red,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// -- Supporting UI Components --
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