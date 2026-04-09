package com.example.betwise.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.betwise.data.BetWiseDatabase
import com.example.betwise.data.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    //Calling our dao
    private val userDao = BetWiseDatabase.getDatabase(application).userDao()

    //Tell the User state registration
    private val _registerMessage = MutableStateFlow("")
    val registerMessage: StateFlow<String> = _registerMessage.asStateFlow()

    //State of login
    private val _loginMessage = MutableStateFlow("")
    val loginMessage: StateFlow<String> = _loginMessage.asStateFlow()

    //User data for user table
    fun registerUser(
        fullName: String,
        email: String,
        username: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit = {}
    ) {
        when {
            fullName.isBlank() ||
                    email.isBlank() ||
                    username.isBlank() ||
                    password.isBlank() ||
                    confirmPassword.isBlank() -> {
                _registerMessage.value = "Please complete all fields."
                return
            }

            //Email Validation
            !email.contains("@") || !email.contains(".") -> {
                _registerMessage.value = "Please enter a valid email address."
                return
            }

            //Password length less than 6 then error
            password.length < 6 -> {
                _registerMessage.value = "Password must be at least 6 characters long."
                return
            }

            //Making sure passwords match
            password != confirmPassword -> {
                _registerMessage.value = "Passwords do not match."
                return
            }
        }

        //Launch
        viewModelScope.launch {
            //Got username from dao
            val existingUser = userDao.getUserByUsername(username)

            if (existingUser != null) {
                _registerMessage.value = "That username already exists."
            } else {
                //Insert command is being allowed by the dao
                userDao.insertUser(
                    UserEntity(
                        fullName = fullName.trim(),
                        email = email.trim(),
                        username = username.trim(),
                        password = password
                    )
                )

                _registerMessage.value = "Registration Successful."
                onSuccess()
            }
        }
    }

    fun loginUser(
        username: String,
        password: String,
        onSuccess: () -> Unit = {}
    ) {
        when {
            username.isBlank() || password.isBlank() -> {
                _loginMessage.value = "Please enter both username and password."
                return
            }
        }

        viewModelScope.launch {
            val user = userDao.loginUser(username.trim(), password)

            if (user != null) {
                _loginMessage.value = "Login successful."
                onSuccess()
            } else {
                _loginMessage.value = "Invalid username or password."
            }
        }
    }

    fun clearRegisterMessage() {
        _registerMessage.value = ""
    }

    fun clearLoginMessage() {
        _loginMessage.value = ""
    }
}
