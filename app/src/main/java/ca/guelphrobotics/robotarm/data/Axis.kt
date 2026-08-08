package ca.guelphrobotics.robotarm.data

enum class Axis(val label: String, val maxDegrees: Int) {
    BASE("Base", 270),
    SHOULDER("Shoulder", 270),
    ELBOW("Elbow", 270),
    WRIST_PITCH("Wrist Pitch", 270),
    WRIST_ROLL("Wrist Roll", 180),
    GRIPPER("Gripper", 180);

    companion object {
        val ordered: List<Axis> = values().toList()
    }
}
