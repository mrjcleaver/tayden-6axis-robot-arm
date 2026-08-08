package ca.guelphrobotics.robotarm.ui.control

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ca.guelphrobotics.robotarm.MainViewModel
import ca.guelphrobotics.robotarm.R
import ca.guelphrobotics.robotarm.data.Axis
import ca.guelphrobotics.robotarm.databinding.FragmentControlBinding
import ca.guelphrobotics.robotarm.databinding.ItemAxisSliderBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class ControlFragment : Fragment() {

    private var _binding: FragmentControlBinding? = null
    private val binding get() = _binding!!

    private val mainVm: MainViewModel by activityViewModels()
    private val vm: ControlViewModel by activityViewModels()

    private val sliderBindings = mutableListOf<ItemAxisSliderBinding>()
    private lateinit var poseAdapter: PoseAdapter
    private var updatingSliders = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentControlBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        buildSliders()
        setupPoses()

        vm.limits.observe(viewLifecycleOwner) { limits ->
            Axis.ordered.forEachIndexed { i, axis ->
                val lim = limits[axis] ?: return@forEachIndexed
                val sb = sliderBindings[i]
                sb.seekBar.max = lim.max - lim.min
                val cur = vm.positions.value?.get(i) ?: lim.min
                sb.seekBar.progress = (cur - lim.min).coerceIn(0, sb.seekBar.max)
                sb.tvMin.text = "${lim.min}deg"
                sb.tvMax.text = "${lim.max}deg"
            }
        }

        vm.positions.observe(viewLifecycleOwner) { positions ->
            if (updatingSliders) return@observe
            val limits = vm.limits.value ?: return@observe
            updatingSliders = true
            Axis.ordered.forEachIndexed { i, axis ->
                val lim = limits[axis] ?: return@forEachIndexed
                val sb = sliderBindings[i]
                sb.seekBar.progress = (positions[i] - lim.min).coerceIn(0, sb.seekBar.max)
                sb.tvValue.text = "${positions[i]}deg"
            }
            updatingSliders = false
        }

        vm.poses.observe(viewLifecycleOwner) { poses ->
            poseAdapter.submitList(poses.toList())
            binding.tvNoPoses.visibility = if (poses.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.btnSavePose.setOnClickListener { showSavePoseDialog() }

        mainVm.isConnected.observe(viewLifecycleOwner) { connected ->
            binding.tvNotConnected.visibility = if (connected) View.GONE else View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        vm.reload()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderBindings.clear()
        _binding = null
    }

    private fun buildSliders() {
        val inflater = LayoutInflater.from(requireContext())
        Axis.ordered.forEachIndexed { i, axis ->
            val sb = ItemAxisSliderBinding.inflate(inflater, binding.sliderContainer, true)
            sb.tvAxisLabel.text = axis.label
            sliderBindings.add(sb)

            sb.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                    if (!fromUser || updatingSliders) return
                    val lim = vm.limits.value?.get(axis) ?: return
                    val degrees = progress + lim.min
                    sb.tvValue.text = "${degrees}deg"
                    vm.setPosition(i, degrees, mainVm.bluetoothService)
                }
                override fun onStartTrackingTouch(bar: SeekBar) {}
                override fun onStopTrackingTouch(bar: SeekBar) {}
            })
        }
    }

    private fun setupPoses() {
        poseAdapter = PoseAdapter(
            onLoad = { pose -> vm.loadPose(pose, mainVm.bluetoothService) },
            onDelete = { pose ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete pose?")
                    .setPositiveButton("Delete") { _, _ -> vm.deletePose(pose) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        binding.rvPoses.adapter = poseAdapter
    }

    private fun showSavePoseDialog() {
        val input = TextInputEditText(requireContext()).apply {
            hint = getString(R.string.pose_name_hint)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.save_pose)
            .setView(input)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = input.text?.toString()?.trim() ?: ""
                if (name.isNotEmpty()) vm.savePose(name)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
