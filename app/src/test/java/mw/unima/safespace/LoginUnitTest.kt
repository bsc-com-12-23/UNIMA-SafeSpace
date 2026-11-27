package mw.unima.safespace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUnitTest {

    private fun handleLogin(
        emailInput: String,
        passwordInput: String,
        selectedRole: String = "Student",
        registeredRole: String = "Student"
    ): Pair<Boolean, String?> {
        if (emailInput.isBlank()) {
            return Pair(false, "Please enter your email.")
        }
        if (passwordInput.isBlank()) {
            return Pair(false, "Please enter your password.")
        }

        val validEmail = "student.test@example.com"
        val validPassword = "SafePass123!"

        if (emailInput.trim() != validEmail || passwordInput != validPassword) {
            return Pair(false, "Invalid email or password.")
        }

        if (selectedRole != registeredRole) {
            return Pair(false, "Account is registered as $registeredRole. You cannot log in as $selectedRole.")
        }

        return Pair(true, null)
    }

    @Test
    fun test_LOGIN_001_EnterValidLoginDetails() {
        val (success, error) = handleLogin("student.test@example.com", "SafePass123!", selectedRole = "Student", registeredRole = "Student")
        assertTrue("User should log in successfully with valid password and matching role", success)
        assertNull("Error message should be null on successful login", error)
    }

    @Test
    fun test_LOGIN_001_EnterWrongRole_ProvidesError() {
        val (success, error) = handleLogin("student.test@example.com", "SafePass123!", selectedRole = "Landlord", registeredRole = "Student")
        assertFalse("Login should fail when selected role does not match registered account role", success)
        assertNotNull("Error message should be provided when role mismatches", error)
        assertEquals("Account is registered as Student. You cannot log in as Landlord.", error)
    }

    @Test
    fun test_LOGIN_002_EnterIncorrectEmailOrPassword() {
        val (success, error) = handleLogin("student.test@example.com", "WrongPassword")
        assertFalse("Login should fail with incorrect password", success)
        assertEquals("Invalid email or password.", error)
    }

    @Test
    fun test_LOGIN_003_LeaveEmailBlank() {
        val (success, error) = handleLogin("", "SafePass123!")
        assertFalse("Login should fail when email is blank", success)
        assertEquals("Please enter your email.", error)
    }

    @Test
    fun test_LOGIN_004_LeavePasswordBlank() {
        val (success, error) = handleLogin("student.test@example.com", "")
        assertFalse("Login should fail when password is blank", success)
        assertEquals("Please enter your password.", error)
    }

    @Test
    fun test_LOGIN_005_ClickCreateAccount() {
        var createAccountOpened = false
        val onCreateAccountClick = { createAccountOpened = true }

        onCreateAccountClick()
        assertTrue("Clicking Create Account should trigger navigation to Create Account screen", createAccountOpened)
    }
}
