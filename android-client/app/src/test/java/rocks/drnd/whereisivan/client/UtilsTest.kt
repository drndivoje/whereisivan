package rocks.drnd.whereisivan.client

import org.junit.Assert.assertEquals
import org.junit.Test

class UtilsTest {
    private val now = 1_000_000_000_000L

    private fun ago(seconds: Long) = timeStampDifferenceString(now - seconds * 1000, now)

    @Test
    fun justNow() = assertEquals("Just now", ago(20))

    @Test
    fun halfMinuteRoundsToOneMinute() = assertEquals("1 minute ago", ago(30))

    @Test
    fun singularMinute() = assertEquals("1 minute ago", ago(90))

    @Test
    fun pluralMinutes() = assertEquals("2 minutes ago", ago(150))

    @Test
    fun singularHour() = assertEquals("1 hour ago", ago(3700))

    @Test
    fun pluralHours() = assertEquals("2 hours ago", ago(7300))

    @Test
    fun singularDay() = assertEquals("1 day ago", ago(90000))

    @Test
    fun pluralDays() = assertEquals("2 days ago", ago(200000))
}
