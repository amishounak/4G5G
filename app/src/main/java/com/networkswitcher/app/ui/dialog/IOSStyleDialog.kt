package com.networkswitcher.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.Window
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.networkswitcher.app.R

/**
 * Light helper to build iOS-style alerts with our rounded card background.
 */
object IOSStyleDialog {

    fun show(
        context: Context,
        title: String,
        message: String,
        positiveText: String = "OK",
        negativeText: String? = null,
        onPositive: (() -> Unit)? = null,
        onNegative: (() -> Unit)? = null
    ): Dialog {
        val builder = MaterialAlertDialogBuilder(context, R.style.ThemeOverlay_NetworkSwitcher_Dialog)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveText) { d, _ -> onPositive?.invoke(); d.dismiss() }
        if (negativeText != null) {
            builder.setNegativeButton(negativeText) { d, _ -> onNegative?.invoke(); d.dismiss() }
        }
        val dialog = builder.create()
        dialog.show()
        return dialog
    }
}
