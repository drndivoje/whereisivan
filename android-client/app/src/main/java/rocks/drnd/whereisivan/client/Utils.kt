package rocks.drnd.whereisivan.client

import android.util.Log
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs


const val LOG_LABEL = "Util"

private const val HALF_MIN = 30;
private const val MIN_AND_HALF = 90;
private const val ONE_HOUR = 3600;

private const val ONE_DAY = 86400;

@OptIn(ExperimentalStdlibApi::class)
fun String.md5(): String {
    val md = MessageDigest.getInstance("MD5")
    val digest = md.digest(this.toByteArray())
    return digest.toHexString()
}

fun Long.formatTime(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60
    val remainingSeconds = this % 60
    return String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds)
}

fun convertEpochMillisToDateString(epochMillis: Long): String {
    val instant = Instant.ofEpochMilli(epochMillis)
    val formatter = DateTimeFormatter.ofPattern("HH:mm (d MMM yyyy)")
        .withZone(ZoneId.systemDefault())
    return formatter.format(instant)
}

private fun pluralize(count: Long, unit: String): String =
    if (count == 1L) "$count $unit ago" else "$count ${unit}s ago"

fun timeStampDifferenceString(
    epochMillis: Long,
    now: Long = Instant.now().toEpochMilli()
): String {
    val differenceInSeconds = (now - epochMillis) / 1000
    return when {
        differenceInSeconds < HALF_MIN -> "Just now"
        differenceInSeconds < MIN_AND_HALF -> "1 minute ago"
        differenceInSeconds < ONE_HOUR -> pluralize(differenceInSeconds / 60, "minute")
        differenceInSeconds < ONE_DAY -> pluralize(differenceInSeconds / ONE_HOUR, "hour")
        else -> pluralize(differenceInSeconds / ONE_DAY, "day")
    }
}

fun isLocationChanged(
    fromLatitude: Double,
    fromLongitude: Double,
    toLatitude: Double,
    toLongitude: Double
): Boolean {
    val deltaLatitude = abs(fromLatitude - toLatitude)
    val deltaLongitude = abs(fromLongitude - toLongitude)
    Log.i(LOG_LABEL, "Delta longitude: $deltaLongitude")
    Log.i(LOG_LABEL, "Delta latitude: $deltaLatitude")
    return (deltaLongitude > 0.01 || deltaLatitude > 0.01)

}
