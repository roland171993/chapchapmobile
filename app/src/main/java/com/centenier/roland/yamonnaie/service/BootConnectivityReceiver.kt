package com.centenier.roland.yamonnaie.service

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import com.centenier.roland.yamonnaie.presenters.PermissionUtil
import com.centenier.roland.yamonnaie.utils.Utils

/**
 * Created by admin on 23/03/2018.
 */
class BootConnectivityReceiver : BroadcastReceiver() {
    private val TAG = javaClass.simpleName
    var isServiceRunning = false
    override fun onReceive(context: Context, intent: Intent) {
        val pm = PermissionUtil(context)
        if (pm.isAllPermissionsGranded()) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                try {
                    val manager =
                        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                    for (service in manager.getRunningServices(Int.MAX_VALUE)) {
                        if (MainService::class.java.name == service.service.className) {
                            isServiceRunning = true
                        }
                    }
                    if (!isServiceRunning) {
                        val inte = Intent(context, MainService::class.java)
                        inte.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        context.startService(inte)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } else {
                sendEvent(context)
            }
        }
    }

    fun sendEvent(context: Context) {
        val newIntent = Intent(context, MainService::class.java)
        newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        // Start MainService : Will get User position or Send All trackand Parcelle
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(newIntent)
                toLog(" sendEvent startForegroundService Fired")
            } else {
                context.startService(newIntent)
                toLog(" sendEvent startService Fired")
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun startMainServ(ctx: Context) {
        val b = BootConnectivityReceiver()
        b.sendEvent(ctx)
    }

    fun toLog(s:String){
        Utils.toLog("$TAG $s")
    }
}