package com.likithk.spendlens

import com.likithk.spendlens.model.Cents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CentsTest {

    @Test
    fun `parses plain dollars`() {
        assertEquals(Cents(1200), Cents.parse("12"))
    }

    @Test
    fun `parses dollars and cents`() {
        assertEquals(Cents(1250), Cents.parse("12.50"))
    }

    @Test
    fun `parses single decimal digit as tens of cents`() {
        assertEquals(Cents(1250), Cents.parse("12.5"))
    }

    @Test
    fun `parses currency symbols and thousands separators`() {
        assertEquals(Cents(120499), Cents.parse("$1,204.99"))
    }

    @Test
    fun `rejects garbage rather than guessing`() {
        assertNull(Cents.parse(""))
        assertNull(Cents.parse("abc"))
        assertNull(Cents.parse("12.345"))   // sub-cent precision
        assertNull(Cents.parse("1.2.3"))
        assertNull(Cents.parse("-5"))
    }

    @Test
    fun `formats with separators and padded cents`() {
        assertEquals("$1,234.56", Cents(123456).format())
        assertEquals("$0.05", Cents(5).format())
    }

    @Test
    fun `addition never loses cents`() {
        // The classic float bug: 0.1 + 0.2 != 0.3. Integer cents are immune.
        assertEquals(Cents(30), Cents(10) + Cents(20))
    }
}
