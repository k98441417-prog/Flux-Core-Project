package com.fluxcore.launcher.data

sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

class AuthRepository {
    suspend fun authenticate(nickname: String, password: String): AuthResult {
        // Intentionally no fake success: add the real API call and token storage here.
        if (nickname.isBlank() || password.isBlank()) {
            return AuthResult.Error("Введите ник и пароль.")
        }
        return AuthResult.Error("Сервер авторизации недоступен")
    }
}
