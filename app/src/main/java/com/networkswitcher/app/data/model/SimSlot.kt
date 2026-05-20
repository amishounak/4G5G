package com.networkswitcher.app.data.model

/**
 * Lightweight representation of an active SIM / subscription.
 */
data class SimSlot(
    val subscriptionId: Int,
    val slotIndex: Int,
    val carrierName: String,
    val displayName: String
) {
    /** Best-effort short label for UI buttons. */
    val shortLabel: String
        get() = displayName.takeIf { it.isNotBlank() && !it.equals(carrierName, ignoreCase = true) }
            ?: carrierName.takeIf { it.isNotBlank() }
            ?: "SIM ${slotIndex + 1}"
}
