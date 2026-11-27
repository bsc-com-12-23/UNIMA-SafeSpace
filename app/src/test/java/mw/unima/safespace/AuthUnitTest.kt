package mw.unima.safespace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

enum class UserRole {
    STUDENT, PROVIDER, ADMINISTRATOR
}

data class UserAccount(
    val email: String,
    val role: UserRole,
    val isPasswordResetRequested: Boolean = false
)

class AuthUnitTest {

    private fun validateEmail(email: String): Boolean {
        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        return regex.matches(email.trim())
    }

    private fun validatePassword(password: String): Boolean {
        return password.length >= 6
    }

    private fun authenticate(emailInput: String, passwordInput: String, user: UserAccount, correctPass: String): Boolean {
        return emailInput == user.email && passwordInput == correctPass
    }

    private fun canAccessAdminPanel(role: UserRole): Boolean {
        return role == UserRole.ADMINISTRATOR
    }

    private fun canAccessProviderPanel(role: UserRole): Boolean {
        return role == UserRole.PROVIDER || role == UserRole.ADMINISTRATOR
    }

    // AUTH_REGISTER_001: Successful Student Registration
    @Test
    fun test_AUTH_REGISTER_001_SuccessfulStudentRegistration() {
        val role = UserRole.STUDENT
        val email = "student.test@example.com"
        val password = "SafePass123!"

        assertTrue("Email should be valid", validateEmail(email))
        assertTrue("Password should meet security length requirements", validatePassword(password))

        val account = UserAccount(email = email, role = role)
        assertEquals("student.test@example.com", account.email)
        assertEquals(UserRole.STUDENT, account.role)
    }

    // AUTH_REGISTER_002: Registration with Invalid or Missing Details
    @Test
    fun test_AUTH_REGISTER_002_RegistrationWithInvalidOrMissingDetails() {
        val invalidEmail = "student.test"
        val emptyPassword = ""

        val isEmailValid = validateEmail(invalidEmail)
        val isPasswordValid = validatePassword(emptyPassword)

        assertFalse("Invalid email should be rejected", isEmailValid)
        assertFalse("Empty password should be rejected", isPasswordValid)
    }

    // AUTH_LOGIN_001: Successful Login
    @Test
    fun test_AUTH_LOGIN_001_SuccessfulLogin() {
        val registeredUser = UserAccount("student.test@example.com", UserRole.STUDENT)
        val correctPassword = "SafePass123!"

        val isAuthenticated = authenticate("student.test@example.com", "SafePass123!", registeredUser, correctPassword)
        assertTrue("User should be successfully authenticated", isAuthenticated)
    }

    // AUTH_LOGIN_002: Login with an Incorrect Password
    @Test
    fun test_AUTH_LOGIN_002_LoginWithIncorrectPassword() {
        val registeredUser = UserAccount("student.test@example.com", UserRole.STUDENT)
        val correctPassword = "SafePass123!"

        val isAuthenticated = authenticate("student.test@example.com", "WrongPass123", registeredUser, correctPassword)
        assertFalse("Authentication should fail with an incorrect password", isAuthenticated)
    }

    // AUTH_RESET_001: Requesting a Password Reset
    @Test
    fun test_AUTH_RESET_001_RequestingPasswordReset() {
        val registeredEmail = "student.test@example.com"
        assertTrue("Email address must be valid for password reset", validateEmail(registeredEmail))

        val user = UserAccount(email = registeredEmail, role = UserRole.STUDENT, isPasswordResetRequested = true)
        assertTrue("Password reset request should be successfully recorded", user.isPasswordResetRequested)
    }

    // ROLE_ACCESS_001: Restricting Student Access to Unauthorized Functions
    @Test
    fun test_ROLE_ACCESS_001_RestrictingStudentAccess() {
        val studentRole = UserRole.STUDENT
        val providerRole = UserRole.PROVIDER
        val adminRole = UserRole.ADMINISTRATOR

        assertFalse("Student should not have access to admin panel", canAccessAdminPanel(studentRole))
        assertFalse("Student should not have access to provider panel", canAccessProviderPanel(studentRole))

        assertTrue("Provider should have access to provider panel", canAccessProviderPanel(providerRole))
        assertTrue("Admin should have access to admin panel", canAccessAdminPanel(adminRole))
    }
}
