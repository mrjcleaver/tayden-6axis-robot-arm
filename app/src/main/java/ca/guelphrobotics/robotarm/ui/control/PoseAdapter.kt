package ca.guelphrobotics.robotarm.ui.control

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ca.guelphrobotics.robotarm.data.Pose
import ca.guelphrobotics.robotarm.databinding.ItemPoseBinding

class PoseAdapter(
    private val onLoad: (Pose) -> Unit,
    private val onDelete: (Pose) -> Unit
) : ListAdapter<Pose, PoseAdapter.VH>(DIFF) {

    inner class VH(private val binding: ItemPoseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pose: Pose) {
            binding.tvPoseName.text = pose.name
            binding.tvPoseValues.text = pose.positions.joinToString(", ") { "${it}deg" }
            binding.btnLoad.setOnClickListener { onLoad(pose) }
            binding.btnDelete.setOnClickListener { onDelete(pose) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPoseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Pose>() {
            override fun areItemsTheSame(a: Pose, b: Pose) = a.name == b.name
            override fun areContentsTheSame(a: Pose, b: Pose) = a == b
        }
    }
}
