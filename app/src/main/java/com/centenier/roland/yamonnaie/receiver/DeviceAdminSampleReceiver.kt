package com.centenier.roland.yamonnaie.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.UserHandle
import android.widget.Toast
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.MainActivity
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.activity.EnableProfileActivity
import com.centenier.roland.yamonnaie.presenters.PostProvisioningHelper
import com.centenier.roland.yamonnaie.utils.Utils

class DeviceAdminSampleReceiver : DeviceAdminReceiver(),LoggerListener {
    private val TAG = javaClass.simpleName

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val helper = PostProvisioningHelper(context)
        if (!helper.isDone) {
            // EnableProfileActivity is launched with the newly set up profile.
            val launch = Intent(context, EnableProfileActivity::class.java)
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
        }
    }

    companion object{
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(
                context.applicationContext,
                DeviceAdminSampleReceiver::class.java
            )
        }
    }

    private fun showToast(context: Context, msg: String) {
        toLog("admin_receiver_status  $msg")
        Toast.makeText(context, "admin_receiver_status $msg", Toast.LENGTH_SHORT).show()
    }

    override fun onEnabled(context: Context, intent: Intent) {
        val launch = Intent(context, MainActivity::class.java)
        launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        context.getString(R.string.admin_disable_warning)

    override fun onDisabled(context: Context, intent: Intent) =
        showToast(context, context.getString(R.string.admin_disable))

    override fun onPasswordChanged(context: Context, intent: Intent, userHandle: UserHandle) =
        showToast(context, "admin_receiver_status_pw_changed")

    override fun toLog(s: String) {
        Utils.toLog("$TAG  $s")
    }
}