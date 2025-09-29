package com.centenier.roland.yamonnaie.presenters

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.receiver.DeviceAdminSampleReceiver

internal class PostProvisioningHelper(private val mContext: Context) {
    private val mDevicePolicyManager: DevicePolicyManager
    private val mSharedPrefs: SharedPreferences
    fun completeProvisioning() {
        if (isDone) {
            return
        }
        val componentName: ComponentName = DeviceAdminSampleReceiver.getComponentName(mContext)
        // This is the name for the newly created managed profile.
        mDevicePolicyManager.setProfileName(
            componentName,
            mContext.getString(R.string.profile_name)
        )
        // We enable the profile here.
        mDevicePolicyManager.setProfileEnabled(componentName)
    }

    val isDone: Boolean
        get() = mSharedPrefs.getBoolean(PREF_DONE, false)

    companion object {
        private const val PREFS = "post-provisioning"
        private const val PREF_DONE = "done"
    }

    init {
        mDevicePolicyManager =
            mContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        mSharedPrefs = mContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
}