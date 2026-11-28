package com.biketrackd.app.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.Locale
import org.json.JSONArray

data class GpxImportPreview(
    val trackName: String?,
    val session: PedalSession,
    val pointCount: Int,
    val hasElevation: Boolean,
    val hasTimestamps: Boolean,
)

class GpxImportException(val reason: Reason, cause: Throwable? = null) : Exception(cause) {
    enum class Reason { NO_TRACK_POINTS, TOO_FEW_POINTS, TOO_MANY_POINTS, INVALID_FILE }
}

object GpxImporter {
    private const val MAX_POINTS = 100_000
    private const val ELEVATION_FILTER_METERS = 2.5
    private const val MIN_MOVING_SPEED_KMH = 3.0
    private const val MAX_SPEED_INTERVAL_SECONDS = 300L

    private data class RawPoint(
        val latitude: Double,
        val longitude: Double,
        var elevation: Double? = null,
        var timestamp: Long = 0L,
        var speedMetersPerSecond: Double? = null,
    )

    fun parse(input: InputStream): GpxImportPreview {
        try {
            val parser = Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
                setInput(input, null)
            }

            val segments = mutableListOf<MutableList<RawPoint>>()
            var activeSegment: MutableList<RawPoint>? = null
            var currentPoint: RawPoint? = null
            var trackName: String? = null
            var insideTrack = false
            var pointCount = 0
            var event = parser.eventType

            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name.lowercase(Locale.ROOT)) {
                        "trk" -> insideTrack = true
                        "trkseg", "rte" -> {
                            activeSegment = mutableListOf()
                            segments.add(activeSegment)
                        }
                        "name" -> if (insideTrack && currentPoint == null && trackName == null) {
                            trackName = parser.nextText().trim().takeIf { it.isNotEmpty() }
                        }
                        "trkpt", "rtept" -> {
                            val lat = parser.getAttributeValue(null, "lat")?.toDoubleOrNull()
                            val lon = parser.getAttributeValue(null, "lon")?.toDoubleOrNull()
                            if (lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0) {
                                if (activeSegment == null) {
                                    activeSegment = mutableListOf()
                                    segments.add(activeSegment)
                                }
                                currentPoint = RawPoint(lat, lon)
                            }
                        }
                        "ele" -> currentPoint?.let { point ->
                            point.elevation = parser.nextText().trim().toDoubleOrNull()?.takeIf { it.isFinite() }
                        }
                        "time" -> currentPoint?.let { point ->
                            point.timestamp = parseTimestamp(parser.nextText().trim())
                        }
                        "speed" -> currentPoint?.let { point ->
                            point.speedMetersPerSecond = parser.nextText().trim().toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
                        }
                    }
                    XmlPullParser.END_TAG -> when (parser.name.lowercase(Locale.ROOT)) {
                        "trkpt", "rtept" -> {
                            currentPoint?.let { point ->
                                val segment = activeSegment ?: mutableListOf<RawPoint>().also {
                                    segments.add(it)
                                    activeSegment = it
                                }
                                segment.add(point)
                                pointCount++
                                if (pointCount > MAX_POINTS) {
                                    throw GpxImportException(GpxImportException.Reason.TOO_MANY_POINTS)
                                }
                            }
                            currentPoint = null
                        }
                        "trkseg", "rte" -> activeSegment = null
                        "trk" -> insideTrack = false
                    }
                }
                event = parser.next()
            }

            val nonEmptySegments = segments.filter { it.isNotEmpty() }
            val allPoints = nonEmptySegments.flatten()
            if (allPoints.isEmpty()) throw GpxImportException(GpxImportException.Reason.NO_TRACK_POINTS)
            if (allPoints.size < 2) throw GpxImportException(GpxImportException.Reason.TOO_FEW_POINTS)

            return createPreview(trackName, nonEmptySegments, allPoints)
        } catch (e: GpxImportException) {
            throw e
        } catch (e: Exception) {
            throw GpxImportException(GpxImportException.Reason.INVALID_FILE, e)
        }
    }

    private fun createPreview(
        trackName: String?,
        segments: List<List<RawPoint>>,
        points: List<RawPoint>,
    ): GpxImportPreview {
        var distanceMeters = 0.0
        var maxSpeedKmh = 0.0
        var movingSeconds = 0L
        var hasTimedSpeedSegment = false

        for (segment in segments) {
            for (index in 1 until segment.size) {
                val previous = segment[index - 1]
                val current = segment[index]
                val distance = distanceMeters(previous, current)
                distanceMeters += distance

                val elapsed = current.timestamp - previous.timestamp
                if (elapsed > 0L && elapsed <= MAX_SPEED_INTERVAL_SECONDS) {
                    hasTimedSpeedSegment = true
                    val speedKmh = distance / elapsed * 3.6
                    maxSpeedKmh = maxOf(maxSpeedKmh, speedKmh)
                    if (speedKmh >= MIN_MOVING_SPEED_KMH) movingSeconds += elapsed
                }
                current.speedMetersPerSecond?.let { speed ->
                    maxSpeedKmh = maxOf(maxSpeedKmh, speed * 3.6)
                }
            }
        }

        val timestamps = points.map { it.timestamp }.filter { it > 0L }
        val hasTimestamps = timestamps.size >= 2
        val startTime = timestamps.minOrNull() ?: System.currentTimeMillis()
        val duration = if (hasTimestamps) (timestamps.maxOrNull()!! - startTime) / 1000L else 0L
        val averageSpeed = if (duration > 0L) distanceMeters / duration * 3.6 else 0.0

        val hasElevation = points.any { it.elevation != null }
        val (gain, loss) = calculateElevation(segments)
        val serializedTrail = JSONArray().apply {
            points.forEach { point ->
                put(JSONArray().apply {
                    put(point.latitude)
                    put(point.longitude)
                    if (point.elevation == null) put(org.json.JSONObject.NULL) else put(point.elevation)
                    if (point.timestamp <= 0L) put(org.json.JSONObject.NULL) else put(point.timestamp)
                })
            }
        }.toString()

        val session = PedalSession(
            timestamp = startTime,
            totalDistance = distanceMeters.toFloat(),
            maxSpeed = maxSpeedKmh.toFloat(),
            avgSpeed = averageSpeed.toFloat(),
            durationSeconds = duration,
            trailData = serializedTrail,
            elevationGain = if (hasElevation) gain.toFloat() else null,
            elevationLoss = if (hasElevation) loss.toFloat() else null,
            movingSeconds = if (hasTimedSpeedSegment) movingSeconds else null,
        )

        return GpxImportPreview(
            trackName = trackName,
            session = session,
            pointCount = points.size,
            hasElevation = hasElevation,
            hasTimestamps = hasTimestamps,
        )
    }

    private fun calculateElevation(segments: List<List<RawPoint>>): Pair<Double, Double> {
        var gain = 0.0
        var loss = 0.0
        for (segment in segments) {
            var reference: Double? = null
            segment.forEach { point ->
                val elevation = point.elevation ?: return@forEach
                val previous = reference
                if (previous == null) {
                    reference = elevation
                } else {
                    val delta = elevation - previous
                    when {
                        delta >= ELEVATION_FILTER_METERS -> {
                            gain += delta
                            reference = elevation
                        }
                        delta <= -ELEVATION_FILTER_METERS -> {
                            loss += -delta
                            reference = elevation
                        }
                    }
                }
            }
        }
        return gain to loss
    }

    private fun distanceMeters(a: RawPoint, b: RawPoint): Double {
        val earthRadius = 6_371_000.0
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val deltaLat = lat2 - lat1
        val deltaLon = Math.toRadians(b.longitude - a.longitude)
        val haversine = Math.sin(deltaLat / 2).let { it * it } +
            Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2).let { it * it }
        return 2 * earthRadius * Math.asin(Math.sqrt(haversine.coerceIn(0.0, 1.0)))
    }

    private fun parseTimestamp(value: String): Long {
        val match = Regex("^(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})(?:\\.(\\d+))?(Z|[+-]\\d{2}:?\\d{2})?$")
            .matchEntire(value) ?: return 0L
        val base = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
            isLenient = false
        }.parse(match.groupValues[1])?.time ?: return 0L
        val fraction = match.groupValues[2].take(3).padEnd(3, '0').toLongOrNull() ?: 0L
        val zone = match.groupValues[3]
        val offsetMillis = if (zone.isNotEmpty() && zone != "Z") {
            val digits = zone.filter { it.isDigit() }
            val hours = digits.take(2).toIntOrNull() ?: 0
            val minutes = digits.drop(2).take(2).toIntOrNull() ?: 0
            val sign = if (zone.startsWith("-")) -1 else 1
            sign * (hours * 60L + minutes) * 60_000L
        } else 0L
        return base + fraction - offsetMillis
    }
}
