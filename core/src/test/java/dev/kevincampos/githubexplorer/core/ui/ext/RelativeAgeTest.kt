package dev.kevincampos.githubexplorer.core.ui.ext

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.Instant

class RelativeAgeTest {
    private val now = Instant.parse("2026-01-01T00:00:00Z")

    private fun ago(duration: Duration): RelativeAge = relativeAgeOf(now.minus(duration).toString(), now)

    @Test
    fun `under a minute is just now`() {
        assertEquals(RelativeAge.JustNow, ago(Duration.ofSeconds(59)))
    }

    @Test
    fun `forty-five minutes is minutes, not just now`() {
        assertEquals(RelativeAge.Minutes(45), ago(Duration.ofMinutes(45)))
    }

    @Test
    fun `sixty minutes rolls over to one hour`() {
        assertEquals(RelativeAge.Hours(1), ago(Duration.ofMinutes(60)))
    }

    @Test
    fun `three hours is hours`() {
        assertEquals(RelativeAge.Hours(3), ago(Duration.ofHours(3)))
    }

    @Test
    fun `twenty-four hours rolls over to one day`() {
        assertEquals(RelativeAge.Days(1), ago(Duration.ofHours(24)))
    }

    @Test
    fun `five days is days`() {
        assertEquals(RelativeAge.Days(5), ago(Duration.ofDays(5)))
    }

    @Test
    fun `eleven months is months`() {
        assertEquals(RelativeAge.Months(11), ago(Duration.ofDays(11 * 30)))
    }

    @Test
    fun `two years is years`() {
        assertEquals(RelativeAge.Years(2), ago(Duration.ofDays(2 * 365)))
    }

    @Test
    fun `a future timestamp is bucketed by absolute distance, never a negative age`() {
        assertEquals(RelativeAge.Minutes(5), relativeAgeOf(now.plus(Duration.ofMinutes(5)).toString(), now))
    }
}
