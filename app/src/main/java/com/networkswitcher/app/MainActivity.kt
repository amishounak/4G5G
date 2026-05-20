package com.networkswitcher.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.networkswitcher.app.data.model.NetworkMode
import com.networkswitcher.app.data.model.SimSlot
import com.networkswitcher.app.databinding.ActivityMainBinding
import com.networkswitcher.app.service.NetworkSwitchAccessibilityService
import com.networkswitcher.app.ui.dialog.IOSStyleDialog
import com.networkswitcher.app.ui.viewmodel.MainViewModel
import com.networkswitcher.app.ui.viewmodel.MainViewModelFactory
import com.networkswitcher.app.util.AccessibilityUtils
import com.networkswitcher.app.util.Constants
import com.networkswitcher.app.util.SimUtils

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(application)
    }

    private val requestPhonePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            refreshSims()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        setFinishOnTouchOutside(true)

        binding.option5g.setOnClickListener { onModeTapped(NetworkMode.NR_ONLY) }
        binding.option4g.setOnClickListener { onModeTapped(NetworkMode.LTE_ONLY) }
        binding.option5g4g.setOnClickListener { onModeTapped(NetworkMode.NR_LTE) }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnClose.setOnClickListener { finish() }

        // Highlight the last-used mode for the *currently selected* SIM
        viewModel.lastModeForSelectedSim.observe(this) { mode -> highlightLast(mode) }

        // Render SIM selector when SIM list changes
        viewModel.sims.observe(this) { sims -> renderSimSelector(sims) }
        viewModel.selectedSubId.observe(this) { _ -> updateSimSelectionUi() }

        viewModel.switchEvent.observe(this) { req ->
            if (req != null) {
                viewModel.consumeSwitchEvent()
                performSwitch(req.mode, req.subId)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSims()
    }

    // ----------------------------------------------------------------
    // SIM handling
    // ----------------------------------------------------------------

    private fun refreshSims() {
        if (!SimUtils.hasPhonePermission(this)) {
            // Show a single "default" pseudo-SIM so the UI still works without permission.
            val defaultSubId = SimUtils.getDefaultDataSubId()
            viewModel.setSims(emptyList(), fallbackSubId = defaultSubId)
            return
        }
        val sims = SimUtils.getActiveSims(this)
        viewModel.setSims(sims, fallbackSubId = SimUtils.getDefaultDataSubId())
    }

    private fun renderSimSelector(sims: List<SimSlot>) {
        binding.simSelector.removeAllViews()

        when {
            // No permission yet — show a small prompt chip
            !SimUtils.hasPhonePermission(this) -> {
                binding.simSelectorContainer.visibility = View.VISIBLE
                val chip = makeSimChip(
                    label = getString(R.string.sim_permission_grant),
                    checked = false
                ) {
                    requestPhonePermission.launch(Manifest.permission.READ_PHONE_STATE)
                }
                binding.simSelector.addView(chip)
            }

            // One or no SIM detected — hide selector
            sims.size <= 1 -> {
                binding.simSelectorContainer.visibility = View.GONE
            }

            // Multiple SIMs — render a chip for each
            else -> {
                binding.simSelectorContainer.visibility = View.VISIBLE
                val selected = viewModel.selectedSubId.value
                sims.forEach { sim ->
                    val chip = makeSimChip(
                        label = sim.shortLabel,
                        checked = sim.subscriptionId == selected
                    ) {
                        viewModel.selectSim(sim.subscriptionId)
                    }
                    binding.simSelector.addView(chip)
                }
            }
        }
    }

    private fun updateSimSelectionUi() {
        // Re-render chips so checked state stays in sync with selectedSubId
        val sims = viewModel.sims.value.orEmpty()
        if (sims.size > 1) renderSimSelector(sims)
    }

    private fun makeSimChip(
        label: String,
        checked: Boolean,
        onClick: () -> Unit
    ): MaterialButton {
        val chip = MaterialButton(
            this, null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        )
        chip.text = label
        chip.isAllCaps = false
        chip.minHeight = 0
        chip.minimumHeight = 0
        chip.setPadding(
            dp(14), dp(6), dp(14), dp(6)
        )
        val lp = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(34)
        )
        lp.marginEnd = dp(8)
        chip.layoutParams = lp
        chip.cornerRadius = dp(17)
        chip.strokeWidth = dp(1)
        if (checked) {
            chip.setBackgroundColor(getColor(R.color.ios_blue))
            chip.setTextColor(getColor(android.R.color.white))
            chip.strokeColor = android.content.res.ColorStateList.valueOf(getColor(R.color.ios_blue))
        } else {
            chip.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            chip.setTextColor(getColor(R.color.ios_blue))
            chip.strokeColor = android.content.res.ColorStateList.valueOf(getColor(R.color.ios_blue))
        }
        chip.textSize = 13f
        chip.setOnClickListener { onClick() }
        return chip
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    // ----------------------------------------------------------------
    // Mode selection
    // ----------------------------------------------------------------

    private fun highlightLast(mode: NetworkMode?) {
        binding.option5g.isSelected = mode == NetworkMode.NR_ONLY
        binding.option4g.isSelected = mode == NetworkMode.LTE_ONLY
        binding.option5g4g.isSelected = mode == NetworkMode.NR_LTE

        binding.check5g.visibility =
            if (mode == NetworkMode.NR_ONLY) View.VISIBLE else View.INVISIBLE
        binding.check4g.visibility =
            if (mode == NetworkMode.LTE_ONLY) View.VISIBLE else View.INVISIBLE
        binding.check5g4g.visibility =
            if (mode == NetworkMode.NR_LTE) View.VISIBLE else View.INVISIBLE
    }

    private fun onModeTapped(mode: NetworkMode) {
        if (!AccessibilityUtils.isServiceEnabled(this)) {
            showAccessibilityRequest()
            return
        }
        if (viewModel.haptic.value != false) lightTick()
        viewModel.onModeSelected(mode)
    }

    private fun performSwitch(mode: NetworkMode, subId: Int) {
        NetworkSwitchAccessibilityService.beginSwitch(mode, subId)

        val candidates = buildList {
            // RadioInfo accepts a SUB_ID extra on AOSP/Pixel
            add(
                Intent().setComponent(
                    ComponentName(
                        "com.android.phone",
                        "com.android.phone.settings.RadioInfo"
                    )
                )
            )
            add(
                Intent().setComponent(
                    ComponentName(
                        "com.android.settings",
                        "com.android.settings.TestingSettings"
                    )
                )
            )
            add(Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
            add(Intent(Settings.ACTION_WIRELESS_SETTINGS))
        }

        var launched = false
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                // Try every known extra for targeting a specific SIM; harmless if ignored
                if (subId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
                    intent.putExtra(Constants.EXTRA_SUB_ID, subId)
                    intent.putExtra(Constants.EXTRA_SUB_ID_LEGACY, subId)
                    intent.putExtra(Constants.EXTRA_SUBSCRIPTION_ID, subId)
                }
                startActivity(intent)
                launched = true
                break
            } catch (_: Exception) { /* try next */ }
        }

        if (!launched) {
            Toast.makeText(
                this,
                getString(R.string.error_no_system_ui),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val simLabel = viewModel.sims.value
            ?.firstOrNull { it.subscriptionId == subId }?.shortLabel
        val toastMsg = if (simLabel != null) {
            getString(R.string.switching_to_on_sim, mode.displayTitle, simLabel)
        } else {
            getString(R.string.switching_to, mode.displayTitle)
        }
        Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()

        finish()
    }

    private fun showAccessibilityRequest() {
        IOSStyleDialog.show(
            context = this,
            title = getString(R.string.a11y_dialog_title),
            message = getString(R.string.a11y_dialog_message),
            positiveText = getString(R.string.a11y_dialog_open),
            negativeText = getString(R.string.cancel),
            onPositive = {
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        R.string.error_open_settings,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun lightTick() {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                mgr.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createOneShot(15, 80))
        } catch (_: Exception) { /* ignore */ }
    }
}
