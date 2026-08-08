package ca.guelphrobotics.robotarm.ui.limits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import ca.guelphrobotics.robotarm.data.Axis
import ca.guelphrobotics.robotarm.data.AxisLimits
import ca.guelphrobotics.robotarm.data.RobotRepository
import ca.guelphrobotics.robotarm.data.defaultLimits

class LimitsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RobotRepository.getInstance(app)

    private val _limits = MutableLiveData<MutableMap<Axis, AxisLimits>>(
        Axis.ordered.associateWith { it.defaultLimits() }.toMutableMap()
    )
    val limits: LiveData<MutableMap<Axis, AxisLimits>> = _limits

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun load() {
        _limits.value = repo.loadLimits().toMutableMap()
    }

    fun save(draft: Map<Axis, Pair<Int, Int>>): Boolean {
        val validated = mutableMapOf<Axis, AxisLimits>()
        for ((axis, pair) in draft) {
            val (min, max) = pair
            if (min < 0 || max > axis.maxDegrees || min >= max) {
                _error.value =
                    "${axis.label}: min must be 0-${axis.maxDegrees - 1}, " +
                    "max must be ${min + 1}-${axis.maxDegrees}"
                return false
            }
            validated[axis] = AxisLimits(min, max)
        }
        _error.value = null
        repo.saveLimits(validated)
        _limits.value = validated.toMutableMap()
        _saved.value = true
        return true
    }

    fun clearSaved() { _saved.value = false }
}
