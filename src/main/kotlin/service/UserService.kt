package service

data class User(val email: String, val password: String)

class UserService {
    private val users = listOf(
        User("subhasannadurai333@gmail.com", "11subhas23"),
        User("testuser@example.com", "password123")
    )

    fun authenticate(email: String, password: String): Boolean {
        return users.any { it.email == email && it.password == password }
    }
}
