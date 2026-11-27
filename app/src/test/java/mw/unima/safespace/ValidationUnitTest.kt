package mw.unima.safespace

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUnitTest {

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        return emailRegex.matches(email.trim())
    }

    private fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    private fun doPasswordsMatch(p1: String, p2: String): Boolean {
        return p1 == p2
    }

    @Test
    fun testValidEmailFormat() {
        assertTrue(isValidEmail("1starter1genna@gmail.com"))
        assertTrue(isValidEmail("student@unima.ac.mw"))
        assertTrue(isValidEmail("user.name+test@domain.org"))
    }

    @Test
    fun testInvalidEmailFormat() {
        assertFalse(isValidEmail("invalidemail"))
        assertFalse(isValidEmail("missing@domain"))
        assertFalse(isValidEmail("@domain.com"))
        assertFalse(isValidEmail(""))
    }

    @Test
    fun testPasswordValidation() {
        assertTrue(isValidPassword("123456"))
        assertTrue(isValidPassword("securePass123"))
        assertFalse(isValidPassword("12345"))
        assertFalse(isValidPassword(""))
    }

    @Test
    fun testPasswordMatching() {
        assertTrue(doPasswordsMatch("123456", "123456"))
        assertFalse(doPasswordsMatch("123456", "654321"))
    }
}
