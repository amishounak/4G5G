package com.networkswitcher.app.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.networkswitcher.app.data.model.NetworkMode

/**
 * Accessibility Service that automates the selection of the desired network
 * mode on the system's "Preferred network type" screen.
 *
 * Flow:
 *  1. MainActivity sets [targetMode] and [active] = true.
 *  2. MainActivity launches the system network-type chooser.
 *  3. onAccessibilityEvent fires when that screen appears.
 *  4. We try to click a matching option directly (some OEMs show a list).
 *     If we only see a Spinner, click it to expand the dropdown first,
 *     then click the matching option once it appears.
 *  5. After clicking, press BACK a couple of times to dismiss the system UI.
 */
class NetworkSwitchAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var spinnerClicked = false
    private var finished = false

    companion object {
        private const val TAG = "NetSwitchA11y"

        @Volatile var targetMode: NetworkMode? = null
        @Volatile var targetSubId: Int = -1
        @Volatile var active: Boolean = false

        /** Set by the service when a switch attempt finishes; observed by callers. */
        @Volatile var lastResultSuccess: Boolean? = null

        fun beginSwitch(mode: NetworkMode, subId: Int) {
            targetMode = mode
            targetSubId = subId
            active = true
            lastResultSuccess = null
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!active || finished) return
        val target = targetMode ?: return
        val type = event?.eventType ?: return
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        val root = rootInActiveWindow ?: return

        // 1) Try matching the desired option text directly
        if (tryClickMatchingOption(root, target)) {
            scheduleDismiss(success = true)
            return
        }

        // 2) Otherwise, look for a spinner / dropdown trigger and tap it once
        if (!spinnerClicked) {
            val spinner = findSpinnerOrDropdown(root)
            if (spinner != null) {
                if (spinner.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    spinnerClicked = true
                    Log.d(TAG, "Spinner clicked, waiting for options to appear")
                }
            }
        }
    }

    private fun tryClickMatchingOption(
        root: AccessibilityNodeInfo,
        target: NetworkMode
    ): Boolean {
        for (label in target.systemUiLabels) {
            val nodes = root.findAccessibilityNodeInfosByText(label) ?: continue
            for (node in nodes) {
                val nodeText = node.text?.toString()?.trim().orEmpty()

                // Prefer exact / case-insensitive equality; reject substring partial hits
                // that would otherwise grab the wrong row.
                if (!nodeText.equals(label, ignoreCase = true)) {
                    val cls = node.className?.toString().orEmpty()
                    val acceptableClasses = listOf(
                        "android.widget.CheckedTextView",
                        "android.widget.TextView",
                        "android.widget.RadioButton"
                    )
                    if (acceptableClasses.none { cls.endsWith(it.substringAfterLast('.')) }) continue
                    // Allow if it's the only/exact match in the row
                    if (!nodeText.equals(label, ignoreCase = true)) continue
                }

                val clickable = findClickableSelf(node) ?: findClickableAncestor(node)
                if (clickable != null && clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    Log.d(TAG, "Clicked option for $label")
                    return true
                }
            }
        }
        return false
    }

    private fun findSpinnerOrDropdown(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val byClass = findNodeByClassName(root, "android.widget.Spinner")
        if (byClass != null && byClass.isClickable) return byClass

        // Some screens use a TextView labelled "Preferred network type" / "Set Preferred Network Type"
        val candidates = listOf(
            "Set Preferred Network Type",
            "Preferred network type",
            "Network mode",
            "Preferred network mode"
        )
        for (label in candidates) {
            val nodes = root.findAccessibilityNodeInfosByText(label) ?: continue
            for (n in nodes) {
                val clickable = findClickableSelf(n) ?: findClickableAncestor(n)
                if (clickable != null) return clickable
            }
        }
        return byClass
    }

    private fun findNodeByClassName(
        node: AccessibilityNodeInfo?,
        className: String
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.className?.toString() == className) return node
        for (i in 0 until node.childCount) {
            val r = findNodeByClassName(node.getChild(i), className)
            if (r != null) return r
        }
        return null
    }

    private fun findClickableSelf(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? =
        if (node != null && node.isClickable) node else null

    private fun findClickableAncestor(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var cur = node?.parent
        var hops = 0
        while (cur != null && hops < 8) {
            if (cur.isClickable) return cur
            cur = cur.parent
            hops++
        }
        return null
    }

    private fun scheduleDismiss(success: Boolean) {
        finished = true
        lastResultSuccess = success
        // Give the system UI a beat to register the click, then back out.
        mainHandler.postDelayed({
            performGlobalAction(GLOBAL_ACTION_BACK)
            mainHandler.postDelayed({
                performGlobalAction(GLOBAL_ACTION_BACK)
                reset()
            }, 250)
        }, 350)
    }

    private fun reset() {
        active = false
        targetMode = null
        targetSubId = -1
        spinnerClicked = false
        finished = false
    }

    override fun onInterrupt() {
        reset()
    }

    override fun onDestroy() {
        super.onDestroy()
        reset()
    }
}
