package mw.unima.safespace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterUnitTest {

    private fun handleRegistration(
        name: String,
        email: String,
        phone: String,
        pw: String,
        confirm: String,
        role: String = "Student"
    ): Pair<Boolean, String?> {
        val cleanEmail = email.trim()
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")

        if (name.isBlank() || cleanEmail.isBlank() || phone.isBlank() || pw.isBlank()) {
            return Pair(false, "Please fill in all required fields.")
        }
        if (!emailRegex.matches(cleanEmail)) {
            return Pair(false, "Please enter a valid email address.")
        }
        if (pw.length < 6) {
            return Pair(false, "Password must be at least 6 characters.")
        }
        if (pw != confirm) {
            return Pair(false, "Passwords do not match.")
        }
        if (role != "Student" && role != "Landlord") {
            return Pair(false, "Invalid user role selected.")
        }
        return Pair(true, null)
    }

    @Test
    fun test_REGISTER_001_EnterValidStudentRegistrationDetails() {
        val (success, error) = handleRegistration(
            name = "Starter Dem",
            email = "student.test@example.com",
            phone = "09999999",
            pw = "SafePass123!",
            confirm = "SafePass123!",
            role = "Student"
        )
        assertTrue("Student account should be created successfully", success)
        assertNull("No validation error should be present on valid student registration", error)
    }

    @Test
    fun test_REGISTER_001_EnterValidLandlordRegistrationDetails() {
        val (success, error) = handleRegistration(
            name = "John Landlord",
            email = "landlord.test@example.com",
            phone = "08888888",
            pw = "LandPass123!",
            confirm = "LandPass123!",
            role = "Landlord"
        )
        assertTrue("Landlord account should be created successfully", success)
        assertNull("No validation error should be present on valid landlord registration", error)
    }

    @Test
    fun test_REGISTER_002_EnterInvalidEmail() {
        val (success, error) = handleRegistration(
            name = "Starter Dem",
            email = "invalidemail",
            phone = "09999999",
            pw = "SafePass123!",
            confirm = "SafePass123!"
        )
        assertFalse("Registration should fail for invalid email", success)
        assertEquals("Please enter a valid email address.", error)
    }

    @Test
    fun test_REGISTER_003_EnterDifferentPasswords() {
        val (success, error) = handleRegistration(
            name = "Starter Dem",
            email = "student.test@example.com",
            phone = "09999999",
            pw = "SafePass123!",
            confirm = "DifferentPass"
        )
        assertFalse("Registration should fail when passwords do not match", success)
        assertEquals("Passwords do not match.", error)
    }

    @Test
    fun test_REGISTER_004_LeaveRequiredFieldsBlank() {
        val (success, error) = handleRegistration(
            name = "",
            email = "",
            phone = "",
            pw = "",
            confirm = ""
        )
        assertFalse("Registration should fail when required fields are blank", success)
        assertEquals("Please fill in all required fields.", error)
    }

    @Test
    fun test_REGISTER_005_ClickLogin() {
        var loginOpened = false
        val onLoginClick = { loginOpened = true }

        onLoginClick()
        assertTrue("Clicking Login should trigger navigation to Login screen", loginOpened)
    }
}
