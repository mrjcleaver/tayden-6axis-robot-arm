package ca.guelphrobotics.robotarm.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RobotRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("robot_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadPoses(): MutableList<Pose> {
        val json = prefs.getString(KEY_POSES, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<Pose>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun savePoses(poses: List<Pose>) {
        prefs.edit().putString(KEY_POSES, gson.toJson(poses)).apply()
    }

    fun loadLimits(): Map<Axis, AxisLimits> {
        return Axis.ordered.associateWith { axis ->
            val min = prefs.getInt("${axis.name}_min", 0)
            val max = prefs.getInt("${axis.name}_max", axis.maxDegrees)
            AxisLimits(min, max)
        }
    }

    fun saveLimits(limits: Map<Axis, AxisLimits>) {
        val editor = prefs.edit()
        limits.forEach { (axis, lim) ->
            editor.putInt("${axis.name}_min", lim.min)
            editor.putInt("${axis.name}_max", lim.max)
        }
        editor.apply()
    }

    companion object {
        private const val KEY_POSES = "poses"

        @Volatile private var instance: RobotRepository? = null

        fun getInstance(context: Context): RobotRepository =
            instance ?: synchronized(this) {
                instance ?: RobotRepository(context.applicationContext).also { instance = it }
            }
    }
}
