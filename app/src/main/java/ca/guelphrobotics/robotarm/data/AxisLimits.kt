package ca.guelphrobotics.robotarm.data

data class AxisLimits(val min: Int, val max: Int) {
    fun clamp(value: Int): Int = value.coerceIn(min, max)
}

fun Axis.defaultLimits() = AxisLimits(min = 0, max = maxDegrees)
