package com.networkswitcher.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.networkswitcher.app.data.model.ThemeMode
import com.networkswitcher.app.databinding.ActivitySettingsBinding
import com.networkswitcher.app.ui.dialog.IOSStyleDialog
import com.networkswitcher.app.ui.viewmodel.MainViewModelFactory
import com.networkswitcher.app.ui.viewmodel.SettingsViewModel
import com.networkswitcher.app.util.AccessibilityUtils
import com.networkswitcher.app.util.SimUtils

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels { MainViewModelFactory(application) }

    private val requestPhonePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            updatePermissionStatuses()
            if (!granted &&
                !shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE)
            ) {
                // Permanently denied — guide user to app settings
                Toast.makeText(
                    this, R.string.sim_permission_denied, Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        // ----- Theme segmented control -----
        binding.themeGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = when (checkedId) {
                R.id.themeLight -> ThemeMode.LIGHT
                R.id.themeDark -> ThemeMode.DARK
                else -> ThemeMode.AUTO
            }
            if (viewModel.theme.value != mode) viewModel.setTheme(mode)
        }

        viewModel.theme.observe(this) { mode ->
            val target = when (mode) {
                ThemeMode.LIGHT -> R.id.themeLight
                ThemeMode.DARK -> R.id.themeDark
                ThemeMode.AUTO -> R.id.themeAuto
            }
            if (binding.themeGroup.checkedButtonId != target) {
                binding.themeGroup.check(target)
            }
        }

        // ----- Haptic toggle -----
        binding.switchHaptic.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setHaptic(isChecked)
        }
        viewModel.haptic.observe(this) { binding.switchHaptic.isChecked = it }

        // ----- Auto dismiss -----
        binding.switchAutoDismiss.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setAutoDismiss(isChecked)
        }
        viewModel.autoDismiss.observe(this) { binding.switchAutoDismiss.isChecked = it }

        // ----- Accessibility row -----
        binding.rowAccessibility.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            } catch (_: Exception) {
                Toast.makeText(this, R.string.error_open_settings, Toast.LENGTH_SHORT).show()
            }
        }

        // ----- Phone permission row -----
        binding.rowPhonePermission.setOnClickListener {
            when {
                SimUtils.hasPhonePermission(this) -> {
                    // Already granted — offer to revoke via app settings
                    openAppDetails()
                }
                shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE) -> {
                    requestPhonePermission.launch(Manifest.permission.READ_PHONE_STATE)
                }
                else -> {
                    IOSStyleDialog.show(
                        context = this,
                        title = getString(R.string.sim_permission_title),
                        message = getString(R.string.sim_permission_message),
                        positiveText = getString(R.string.sim_permission_grant),
                        negativeText = getString(R.string.cancel),
                        onPositive = {
                            requestPhonePermission.launch(Manifest.permission.READ_PHONE_STATE)
                        }
                    )
                }
            }
        }

        // ----- Clear history -----
        binding.rowClearHistory.setOnClickListener {
            IOSStyleDialog.show(
                context = this,
                title = getString(R.string.clear_history_title),
                message = getString(R.string.clear_history_message),
                positiveText = getString(R.string.clear),
                negativeText = getString(R.string.cancel),
                onPositive = {
                    viewModel.clearHistory()
                    Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show()
                }
            )
        }

        viewModel.history.observe(this) { list ->
            binding.historyCount.text = getString(R.string.history_count, list.size)
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatuses()
    }

    private fun updatePermissionStatuses() {
        val a11yOn = AccessibilityUtils.isServiceEnabled(this)
        binding.accessibilityStatus.text =
            getString(if (a11yOn) R.string.a11y_enabled else R.string.a11y_disabled)
        binding.accessibilityStatus.setTextColor(
            getColor(if (a11yOn) R.color.ios_green else R.color.ios_red)
        )

        val phoneOn = SimUtils.hasPhonePermission(this)
        binding.phonePermissionStatus.text =
            getString(if (phoneOn) R.string.sim_permission_granted else R.string.sim_permission_not_granted)
        binding.phonePermissionStatus.setTextColor(
            getColor(if (phoneOn) R.color.ios_green else R.color.ios_red)
        )
    }

    private fun openAppDetails() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, R.string.error_open_settings, Toast.LENGTH_SHORT).show()
        }
    }
}
