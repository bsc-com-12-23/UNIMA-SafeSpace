package mw.unima.safespace

import mw.unima.safespace.ui.theme.AppColors
import org.junit.Assert.assertNotNull
import org.junit.Test

class AppColorsUnitTest {

    @Test
    fun testAppColorsValuesExist() {
        assertNotNull(AppColors.Brown)
        assertNotNull(AppColors.BrownDark)
        assertNotNull(AppColors.Cream)
        assertNotNull(AppColors.Tan)
        assertNotNull(AppColors.TanDark)
        assertNotNull(AppColors.Field)
        assertNotNull(AppColors.TextDark)
        assertNotNull(AppColors.TextMuted)
        assertNotNull(AppColors.Divider)
    }
}
