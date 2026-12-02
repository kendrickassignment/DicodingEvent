package com.kendrick.dicodingevent.ui.setting

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.databinding.FragmentSettingBinding
import com.kendrick.dicodingevent.ui.ViewModelFactory

class SettingFragment : Fragment() {

    private var _binding: FragmentSettingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingViewModel by activityViewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                viewModel.saveDailyReminder(true)
            } else {
                _binding?.switchReminder?.isChecked = false
                Toast.makeText(requireContext(), R.string.permission_denied, Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.darkMode.observe(viewLifecycleOwner) {
            if (binding.switchDarkMode.isChecked != it) binding.switchDarkMode.isChecked = it
        }
        viewModel.dailyReminder.observe(viewLifecycleOwner) {
            if (binding.switchReminder.isChecked != it) binding.switchReminder.isChecked = it
        }

        // Ignore changes that only mirror the stored value (set by the observers above).
        binding.switchDarkMode.setOnCheckedChangeListener { _, checked ->
            if (checked != viewModel.darkMode.value) viewModel.saveDarkMode(checked)
        }
        binding.switchReminder.setOnCheckedChangeListener { _, checked ->
            if (checked != viewModel.dailyReminder.value) onReminderToggled(checked)
        }
    }

    private fun onReminderToggled(enabled: Boolean) {
        if (enabled && needsNotificationPermission()) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.saveDailyReminder(enabled)
        }
    }

    private fun needsNotificationPermission() =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
