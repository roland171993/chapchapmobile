package com.centenier.roland.yamonnaie.presenters

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.PowerManager
import android.view.View
import android.view.WindowManager
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.interfaces.ObserverListener
import com.centenier.roland.yamonnaie.model.MessageEB
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe

abstract class BaseActivity : AppCompatActivity(), LoggerListener, ObserverListener {
    lateinit var wakeLock: PowerManager.WakeLock
    private val TAG = javaClass.simpleName
    protected var pUtil: PermissionUtil? = null

    companion object {
        // Support vector
        protected var isAllPermissionGranted = false
        protected var showPermissionDialog = false
        protected var isFirstTime = true
        init {
            AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pUtil = PermissionUtil(this)

        //check permission
        isAllPermissionGranted = pUtil!!.isAllPermissionsGranded()
        if (!isAllPermissionGranted) {
            if (BaseActivity.isFirstTime) {
                BaseActivity.showPermissionDialog = false
                kotlin.run {
                    try {
                        //request Permission
                        pUtil!!.requestAllPermissions()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                BaseActivity.isFirstTime = false
            }
        }
        // Ini Presenters case Null
        val  app = AppController.instance
        if (Utils.isNull(app)){
            toLog("onCreate app is Nulll")
            return
        }else{
            app!!.cleanCaches()
        }
        setContentView(myView())
        activityCreated(savedInstanceState)
        keepOn()
        register()

    }

    override fun register() {
        //Register To Tchat
        try {
            if (!EventBus.getDefault().isRegistered(sonActivity)) {
                EventBus.getDefault().register(sonActivity)
            }
        } catch (ex: Exception) {
            Utils.toLog(TAG,"register",ex)
        }
    }

    override fun onDestroy() {
        removeKeepOn()
        unRegister()
        super.onDestroy()
    }

    override fun unRegister() {
        try {
            if (EventBus.getDefault().isRegistered(sonActivity)) {
                EventBus.getDefault().unregister(sonActivity)
            }
        } catch (ex: Exception) {
            Utils.toLog(TAG,"unRegister",ex)
        }
    }

    private fun keepOn() {
        try {
            // Turn screen off
            // getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            val powerManager: PowerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                TAG
            )
            if (wakeLock != null) {
                if (!wakeLock.isHeld()) {
                    wakeLock.acquire()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (er: Error) {
            er.printStackTrace()
        }
    }

    private fun removeKeepOn() {
        try {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (wakeLock != null) {
                wakeLock.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (er: Error) {
            er.printStackTrace()
        }
    }
    override fun onRestart() {
        super.onRestart()
        // Enable check Recovery
        if (showPermissionDialog) pUtil!!.requestAllPermissions()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String?>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            Constants.REQUEST_APP_PERMISSION -> if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                //granted
                showPermissionDialog = false
                isAllPermissionGranted = true
                onPermissionGrantedNow()
            } else {
                showPermissionDialog = true
                // Display on Next launch
                isFirstTime = true
                try {
                    pUtil!!.onAllPermissionError(pUtil!!.permissionsDenied!!)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                //not granted
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        }
    }

    @Subscribe
    fun onEvent(mMsg: MessageEB){
        if (!mMsg.isValid(null,null)){
            return
        }else{
            if (Utils.isNull(sonActivity)){
                return
            }else{
                if (mMsg.classSender!!.trim().contentEquals(sonActivity.javaClass.simpleName)) {
                    return
                }else{
                    onEventMsg(mMsg)
                    return
                }
            }
        }
    }


    @LayoutRes
    abstract fun myView(): Int
    abstract fun activityCreated(savedInstanceState: Bundle?)
    abstract fun onPermissionGrantedNow()
    abstract fun onEventMsg(mMsg: MessageEB)
    abstract val sonActivity: Activity
    abstract val toastLayout: View?
}