package com.livreur.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livreur.domain.model.User
import com.livreur.domain.model.UserRole
import com.livreur.domain.repository.DeliveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: DeliveryRepository
) : ViewModel() {
    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun updateEmail(newEmail: String) {
        _email.value = newEmail
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
    }

    fun login(role: UserRole, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val success = repository.login(role, _email.value, _password.value)
            if (success) {
                onSuccess(_email.value)
            } else {
                _error.value = "Invalid email or password"
            }
            _isLoading.value = false
        }
    }

    fun signUp(
        role: UserRole,
        name: String,
        username: String,
        email: String,
        password: String,
        phone: String,
        wilaya: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val user = User(
                id = System.currentTimeMillis().toString(),
                name = name,
                username = username,
                password = password,
                email = email,
                phone = phone,
                wilaya = wilaya,
                role = role,
                isVerified = role == UserRole.CLIENT
            )
            val success = repository.signUp(user)
            if (success) {
                onSuccess(email)
            } else {
                _error.value = "Sign up failed"
            }
            _isLoading.value = false
        }
    }
}
