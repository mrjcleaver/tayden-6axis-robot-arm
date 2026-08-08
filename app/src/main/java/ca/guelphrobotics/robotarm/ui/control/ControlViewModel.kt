package ca.guelphrobotics.robotarm.ui.control

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import ca.guelphrobotics.robotarm.bluetooth.BluetoothService
import ca.guelphrobotics.robotarm.data.Axis
import ca.guelphrobotics.robotarm.data.AxisLimits
import ca.guelphrobotics.robotarm.data.Pose
import ca.guelphrobotics.robotarm.data.RobotRepository
import ca.guelphrobotics.robotarm.data.defaultLimits
import ca.guelphrobotics.robotarm.utils.PacketFormatter

class ControlViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RobotRepository.getInstance(app)

    private val _positions = MutableLiveData<MutableList<Int>>(
        MutableList(6) { i -> Axis.ordered[i].maxDegrees / 2 }
    )
    val positions: LiveData<MutableList<Int>> = _positions

    private val _limits = MutableLiveData<Map<Axis, AxisLimits>>(
        Axis.ordered.associateWith { it.defaultLimits() }
    )
    val limits: LiveData<Map<Axis, AxisLimits>> = _limits

    private val _poses = MutableLiveData<MutableList<Pose>>(mutableListOf())
    val poses: LiveData<MutableList<Pose>> = _poses

    init {
        reload()
    }

    fun reload() {
        _limits.value = repo.loadLimits()
        _poses.value = repo.loadPoses()
        val lims = _limits.value!!
        val cur = _positions.value!!.toMutableList()
        Axis.ordered.forEachIndexed { i, axis ->
            cur[i] = lims[axis]!!.clamp(cur[i])
        }
        _positions.value = cur
    }

    fun setPosition(axisIndex: Int, degrees: Int, service: BluetoothService?) {
        val axis = Axis.ordered[axisIndex]
        val lim = _limits.value?.get(axis) ?: axis.defaultLimits()
        val clamped = lim.clamp(degrees)

        val cur = _positions.value!!.toMutableList()
        cur[axisIndex] = clamped
        _positions.value = cur

        service?.sendPacket(PacketFormatter.format(cur))
    }

    fun savePose(name: String) {
        val pos = _positions.value!!.toList()
        val poses = _poses.value!!.toMutableList()
        val idx = poses.indexOfFirst { it.name.equals(name, ignoreCase = true) }
        val pose = Pose(name.trim(), pos)
        if (idx >= 0) poses[idx] = pose else poses.add(pose)
        _poses.value = poses
        repo.savePoses(poses)
    }

    fun loadPose(pose: Pose, service: BluetoothService?) {
        val lims = _limits.value!!
        val clamped = pose.positions.mapIndexed { i, v ->
            lims[Axis.ordered[i]]!!.clamp(v)
        }.toMutableList()
        _positions.value = clamped
        service?.sendPacket(PacketFormatter.format(clamped))
    }

    fun deletePose(pose: Pose) {
        val poses = _poses.value!!.toMutableList()
        poses.remove(pose)
        _poses.value = poses
        repo.savePoses(poses)
    }
}
