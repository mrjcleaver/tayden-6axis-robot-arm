package ca.guelphrobotics.robotarm.data

data class Pose(
    val name: String,
    val positions: List<Int>
) {
    companion object {
        fun home(): Pose = Pose(
            name = "Home",
            positions = listOf(135, 135, 135, 135, 90, 90)
        )
    }
}
