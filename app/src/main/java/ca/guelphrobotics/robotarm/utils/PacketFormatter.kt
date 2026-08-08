package ca.guelphrobotics.robotarm.utils

object PacketFormatter {
    fun format(positions: List<Int>): ByteArray {
        require(positions.size == 6) { "Expected 6 positions, got ${positions.size}" }
        val packet = positions.joinToString(",") + "\n"
        return packet.toByteArray(Charsets.US_ASCII)
    }
}
