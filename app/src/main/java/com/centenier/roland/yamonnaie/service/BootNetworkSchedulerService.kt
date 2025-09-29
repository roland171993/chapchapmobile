package com.centenier.roland.yamonnaie.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.*
import android.net.ConnectivityManager
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Created by admin on 07/05/2018.
 */
@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
class BootNetworkSchedulerService : JobService() {
    private val screenOnReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!MainService.isRunning) {
                val br = BootConnectivityReceiver()
                br.startMainServ(context)
            }
        }
    }
    private val userPresentReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!MainService.isRunning) {
                val br = BootConnectivityReceiver()
                br.startMainServ(context)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        // Service just started
    }

    /**
     * When the app's NetworkConnectionActivity is created, it starts this service. This is so that the
     * activity and this service can communicate back and forth. See "setUiCallback()"
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    override fun onStartJob(params: JobParameters): Boolean {
        // Detected Screen On
        registerReceiver(screenOnReceiver, IntentFilter(Intent.ACTION_SCREEN_ON))
        // Detected Screen On
        registerReceiver(userPresentReceiver, IntentFilter(Intent.ACTION_USER_PRESENT))

        // Check Runninig service Fix getRunningServices DEPRECATED on Oreo
        // ALWAYS RUNNNNNNN

        // Start Service For Tracking
        if (!MainService.isRunning) {
            val br = BootConnectivityReceiver()
            br.startMainServ(this)
        }

        // Start on Reboot
        if (!isReScheduleDone) {
            registerNextStartJob()
            isReScheduleDone = true
        }
        return true
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun registerNextStartJob() {
        try {
            val myJob =
                JobInfo.Builder(0, ComponentName(this, BootNetworkSchedulerService::class.java))
                    .setRequiresCharging(false)
                    .setMinimumLatency(1000)
                    .setOverrideDeadline(3000)
                    .setPersisted(true)
                    .build()
            val jobScheduler = getSystemService(JOB_SCHEDULER_SERVICE) as JobScheduler
            jobScheduler.schedule(myJob)
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (er: Error) {
            er.printStackTrace()
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    override fun onStopJob(params: JobParameters): Boolean {
        unregisterReceiver(screenOnReceiver)
        unregisterReceiver(userPresentReceiver)
        return true
    }

    companion object {
        @Volatile
        var isReScheduleDone = false
        private val TAG = BootNetworkSchedulerService::class.java.simpleName
    }
}