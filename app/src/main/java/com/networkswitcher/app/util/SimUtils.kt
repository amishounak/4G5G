package com.networkswitcher.app.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import com.networkswitcher.app.data.model.SimSlot

object SimUtils {

    fun hasPhonePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Returns the list of active SIMs/subscriptions, or empty list if permission
     * is missing or the API call fails.
     */
    fun getActiveSims(context: Context): List<SimSlot> {
        if (!hasPhonePermission(context)) return emptyList()
        val sm = ContextCompat.getSystemService(context, SubscriptionManager::class.java)
            ?: return emptyList()
        return try {
            @Suppress("MissingPermission")
            sm.activeSubscriptionInfoList
                ?.sortedBy { it.simSlotIndex }
                ?.map {
                    SimSlot(
                        subscriptionId = it.subscriptionId,
                        slotIndex = it.simSlotIndex,
                        carrierName = it.carrierName?.toString().orEmpty(),
                        displayName = it.displayName?.toString().orEmpty()
                    )
                } ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Returns the default data subscription ID, or [SubscriptionManager.INVALID_SUBSCRIPTION_ID].
     */
    fun getDefaultDataSubId(): Int =
        SubscriptionManager.getDefaultDataSubscriptionId()
}
