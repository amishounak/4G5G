package com.networkswitcher.app.data.model

/**
 * Represents the three network mode options offered in the UI.
 *
 * [systemUiLabels] are the candidate labels that may appear in the system's
 * "Preferred network type" picker (RadioInfo / Testing screen). They vary by
 * OEM and Android version, so we match flexibly.
 */
enum class NetworkMode(
    val id: String,
    val displayTitle: String,
    val displaySubtitle: String,
    val systemUiLabels: List<String>
) {
    NR_ONLY(
        id = "nr_only",
        displayTitle = "5G",
        displaySubtitle = "NR only — fastest, weakest coverage",
        systemUiLabels = listOf(
            "NR only", "NR Only", "5G only", "5G Only"
        )
    ),
    LTE_ONLY(
        id = "lte_only",
        displayTitle = "4G",
        displaySubtitle = "LTE only — stable, wide coverage",
        systemUiLabels = listOf(
            "LTE only", "LTE Only", "4G only", "4G Only"
        )
    ),
    NR_LTE(
        id = "nr_lte",
        displayTitle = "5G / 4G",
        displaySubtitle = "NR + LTE — automatic fallback",
        systemUiLabels = listOf(
            // Most common stock-Android labels for combined 5G+4G modes
            "NR LTE", "NR/LTE", "LTE/NR",
            "NR LTE GSM WCDMA", "NR LTE CDMA EVDO",
            "NR LTE CDMA EVDO GSM WCDMA",
            "5G/LTE/3G/2G", "5G/4G/3G/2G",
            "5G/LTE", "5G (recommended)", "5G Auto"
        )
    );

    companion object {
        fun fromId(id: String?): NetworkMode? = values().firstOrNull { it.id == id }
    }
}
