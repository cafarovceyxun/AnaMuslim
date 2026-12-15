package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.sqrt

/** Səhnə koordinatları: x sağa, y yuxarı, z tamaşaçıdan uzağa. */
internal data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Float) = Vec3(x * k, y * k, z * k)
    infix fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z
    infix fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun unit(): Vec3 = this * (1f / sqrt(this dot this).coerceAtLeast(1e-6f))
}

/** Perspektivli kamera: [eye]-dan [target]-ə baxır, [center] ekranın həmin nöqtəyə düşən yeridir. */
internal class Camera(val eye: Vec3, target: Vec3, private val center: Offset, private val zoom: Float) {
    private val forward = (target - eye).unit()
    private val right = (Vec3(0f, 1f, 0f) cross forward).unit()
    private val up = forward cross right

    fun project(point: Vec3): Offset {
        val d = point - eye
        val depth = (d dot forward).coerceAtLeast(0.05f)
        return Offset(
            x = center.x + (d dot right) / depth * zoom,
            y = center.y - (d dot up) / depth * zoom,
        )
    }

    fun polygon(points: List<Vec3>): Path = points.map(::project).toPath()
}

internal fun List<Offset>.toPath(): Path = Path().also { path ->
    forEachIndexed { index, point ->
        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
}

/** Nöqtələri əhatə edən qabarıq çoxbucaqlı — cismin yerə düşən kölgəsi üçün. */
internal fun convexHull(points: List<Offset>): List<Offset> {
    if (points.size < 4) return points
    val sorted = points.sortedWith(compareBy({ it.x }, { it.y }))

    fun half(source: List<Offset>): List<Offset> {
        val out = ArrayList<Offset>()
        for (p in source) {
            while (out.size >= 2) {
                val a = out[out.size - 2]
                val b = out[out.size - 1]
                if ((b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x) > 0f) break
                out.removeAt(out.size - 1)
            }
            out += p
        }
        return out.dropLast(1)
    }

    return half(sorted) + half(sorted.reversed())
}

/** [from]-dan [to]-ya qədər 0f..1f yumşaq keçid. */
internal fun smoothStep(from: Float, to: Float, value: Float): Float {
    val t = ((value - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3 - 2 * t)
}
