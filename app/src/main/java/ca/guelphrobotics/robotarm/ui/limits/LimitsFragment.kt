package ca.guelphrobotics.robotarm.ui.limits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ca.guelphrobotics.robotarm.data.Axis
import ca.guelphrobotics.robotarm.databinding.FragmentLimitsBinding
import ca.guelphrobotics.robotarm.databinding.ItemLimitsRowBinding
import com.google.android.material.snackbar.Snackbar

class LimitsFragment : Fragment() {

    private var _binding: FragmentLimitsBinding? = null
    private val binding get() = _binding!!

    private val vm: LimitsViewModel by activityViewModels()

    private val rows = mutableListOf<Pair<EditText, EditText>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLimitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        buildRows()

        vm.limits.observe(viewLifecycleOwner) { limits ->
            Axis.ordered.forEachIndexed { i, axis ->
                val lim = limits[axis] ?: return@forEachIndexed
                rows[i].first.setText(lim.min.toString())
                rows[i].second.setText(lim.max.toString())
            }
        }

        vm.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Snackbar.make(binding.root, "Limits saved", Snackbar.LENGTH_SHORT).show()
                vm.clearSaved()
            }
        }

        vm.error.observe(viewLifecycleOwner) { err ->
            if (err != null) {
                Snackbar.make(binding.root, err, Snackbar.LENGTH_LONG).show()
            }
        }

        binding.btnSaveLimits.setOnClickListener { collectAndSave() }
    }

    override fun onResume() {
        super.onResume()
        vm.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        rows.clear()
        _binding = null
    }

    private fun buildRows() {
        val inflater = LayoutInflater.from(requireContext())
        Axis.ordered.forEach { axis ->
            val row = ItemLimitsRowBinding.inflate(inflater, binding.limitsContainer, true)
            row.tvAxisName.text = axis.label
            row.tvHardwareMax.text = "hardware max: ${axis.maxDegrees}deg"
            rows.add(row.etMin to row.etMax)
        }
    }

    private fun collectAndSave() {
        val draft = mutableMapOf<Axis, Pair<Int, Int>>()
        Axis.ordered.forEachIndexed { i, axis ->
            val minStr = rows[i].first.text.toString().trim()
            val maxStr = rows[i].second.text.toString().trim()
            val min = minStr.toIntOrNull()
            val max = maxStr.toIntOrNull()
            if (min == null || max == null) {
                Snackbar.make(binding.root, "${axis.label}: enter valid numbers", Snackbar.LENGTH_LONG).show()
                return
            }
            draft[axis] = min to max
        }
        vm.save(draft)
    }
}
