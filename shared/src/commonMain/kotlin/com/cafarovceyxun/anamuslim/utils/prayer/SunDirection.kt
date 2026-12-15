package com.cafarovceyxun.anamuslim.utils.prayer

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

/** Günəşə doğru vahid vektor, müşahidəçinin yerində: şərqə, şimala və yuxarıya. */
data class SunDirection(val east: Double, val north: Double, val up: Double) {
    /** Üfüqdən hündürlük, dərəcə; günəş batıbsa mənfi. */
    val altitudeDeg: Double get() = asin(up.coerceIn(-1.0, 1.0)) * 180.0 / PI
}

/** Günəşin [atMillis] anında zenitdə olduğu nöqtə: `latitude` meyl, `longitude` isə günorta xətti. */
fun subsolarPoint(atMillis: Long): GeoPoint {
    val sun = PrayerMath.solarCoordinates(PrayerMath.julianDay(0) + atMillis / 86_400_000.0)
    val longitude = PrayerMath.unwindAngle(sun.rightAscensionDeg - sun.apparentSiderealTimeDeg)

    return GeoPoint(
        latitude = sun.declinationDeg,
        longitude = if (longitude > 180.0) longitude - 360.0 else longitude,
    )
}

/** Günəşin [at] yerindən [atMillis] anında göründüyü istiqamət (refraksiya nəzərə alınmır). */
fun sunDirection(atMillis: Long, at: GeoPoint): SunDirection {
    val sun = subsolarPoint(atMillis)
    val rad = PI / 180.0
    val hour = (at.longitude - sun.longitude) * rad
    val lat = at.latitude * rad
    val decl = sun.latitude * rad

    return SunDirection(
        east = -cos(decl) * sin(hour),
        north = sin(decl) * cos(lat) - cos(decl) * cos(hour) * sin(lat),
        up = sin(lat) * sin(decl) + cos(lat) * cos(decl) * cos(hour),
    )
}
