package com.centenier.roland.yamonnaie.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.PowerManager.WakeLock
import androidx.annotation.RawRes
import androidx.core.app.NotificationCompat
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.MainActivity
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.interfaces.ObserverListener
import com.centenier.roland.yamonnaie.model.MessageEB
import com.centenier.roland.yamonnaie.model.PersonMessage
import com.centenier.roland.yamonnaie.presenters.*
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import io.reactivex.Flowable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.math.ln


/**
 * Created by Obrina.KIMI on 1/10/2018.
 */
class MainService : Service(), LoggerListener,ObserverListener {
    private val TAG = javaClass.simpleName

    private var allCount = 0
    @Volatile
    lateinit var pm:PermissionUtil
    lateinit var wakeLock: WakeLock
    var alarmPlayer: MediaPlayer? = null

    @Volatile
    var isUploading: Boolean = false
    var schUpload: ScheduledExecutorService? = null
    val compositeDisposable = CompositeDisposable()
    var cpuCount : Int = 0
    lateinit var responseManager: ResponseHandler

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        toLog("onCreate Fired")
        testInstance = this
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val notificationIntent = Intent(this, MainActivity::class.java)
                val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0)
                val channel = NotificationChannel(
                    Constants.APP_CHANNEL_ID,
                    Constants.APP_NAME, NotificationManager.IMPORTANCE_DEFAULT
                )
                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(
                    channel
                )
                val notification: Notification = NotificationCompat.Builder(this, Constants.APP_CHANNEL_ID)
                    .setContentTitle(getString(R.string.service_title))
                    .setContentIntent(pendingIntent)
                    .setSmallIcon(R.drawable.ic_notification_default)
                    .setContentText(getString(R.string.service_body)).build()
                startForeground(Constants.NOTIFICATION_APP_ID, notification)
            }
            isRunning = true

            register()
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (er: Error) {
            er.printStackTrace()
        }
        pm = PermissionUtil(baseContext)
        if (pm.isAllPermissionsGranded()) {
            try {
                val powerManager: PowerManager = getSystemService(POWER_SERVICE) as PowerManager
                wakeLock = powerManager.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    TAG
                )
                wakeLock.acquire()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        toLog("onStartCommand Fired")
        if (pm != null && pm.isAllPermissionsGranded()) {
            toLog("Permission Granted")
            startTask()
        }

        // Start and Keep running
        return START_STICKY
    }

    override fun onDestroy() {
        unRegister()
        compositeDisposable.clear()
        responseManager.onDestroyOrUnMounted()
        if (wakeLock != null) {
            wakeLock.release()
        }
        isRunning = false
        super.onDestroy()
    }

    fun startSMSUpload() {
        val duplicatedDetected = Save.defaultLoadBoolean(Constants.PREF_SEND_DUPLICATED,this)
        if (duplicatedDetected){
            playAlarm( R.raw.alarm_danger)
            return
        }else{
            toLog("startSMSUpload Started")
            compositeDisposable.add(Flowable.timer(Constants.DELAY_UPLOAD_SMS, TimeUnit.MILLISECONDS)
                .repeat() //to perform your task every 5 seconds
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    // Step 1
                    if (isUploading){
                        return@subscribe
                    }else{
                        isUploading = true
                        // Reading
                        val smsReader = SMSManager(applicationContext!!)
                        smsReader.read1000SMS({error->
                            run {
                                toLog("Error sources: $error")
                                isUploading = false
                            }
                        },{
                            // Case Succes
                            run {
                                isUploading = false
                            }
                        })
                    }
                })
        }
    }

    private fun sendToServer(item: PersonMessage?) {
        item?.let {obj ->
            val dataString = obj.toStringJSON()
            val sender = RequestSender()
            toLog("sendToServer idOnMobileDb ${item.idOnMobileDb}")
//            if (!sender.uploadSynchroneOk(this,obj.phone3UniqueID!!,dataString)){
//                toLog("sendToServer SendToFailed")
//            }else{
//                toLog("sendToServer SendToSucces ")
//            }
        }

    }

    fun playAlarm(@RawRes id: Int){
        if (!Utils.isNull(alarmPlayer)){
            // Stop old
            stopAlarm()
        }
        alarmPlayer = MediaPlayer.create(this, id)
        alarmPlayer?.let {
            val pm = PermissionUtil(this)
            if (!pm.isAllPermissionsGranded()) {
                //permission not granted
            } else {
                // get WakeLock
                // Set Volume 70%
                // Set Volume 70%
                val MAX_VOLUME = 100
                val VOLUME_70_PERCENT = 70

                val volume = (1 - ln((MAX_VOLUME - VOLUME_70_PERCENT).toDouble()) / ln(MAX_VOLUME.toDouble())).toFloat()
                it.setVolume(volume, volume)
                it.setScreenOnWhilePlaying(true)
                it.setOnCompletionListener(MediaPlayer.OnCompletionListener {
                    // can stop stopAlarm will fire OnCompletionListener again
                })
                it.setOnErrorListener(MediaPlayer.OnErrorListener { mediaPlayer, i, i1 ->
                    try {
                        // can Play
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } catch (er: Error) {
                        er.printStackTrace()
                    }
                    false
                })
                it.setOnInfoListener(MediaPlayer.OnInfoListener { mediaPlayer, i, i1 ->
                    try {
                        // can Play
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } catch (er: Error) {
                        er.printStackTrace()
                    }
                    false
                })
                if (it.isPlaying || it.isLooping) {
                    toLog("alarmPlayer ALREADY isPlaying or isLooping")
                    // Dont play X2
                    return
                } else {
                    it.start()
                    it.isLooping = true
                }
            }
        }
    }

    private fun stopAlarm(){
        if (alarmPlayer == null) {
            //bad
            return
        } else {
            if (alarmPlayer!!.isLooping){
                alarmPlayer!!.isLooping = false
            }
            alarmPlayer!!.stop()
            alarmPlayer!!.release()
            alarmPlayer = null
        }

    }


    fun startTask() {
        continuAlarmAfterRestart()
        responseManager = ResponseHandler(this)

        println(" CPU "+Runtime.getRuntime().availableProcessors())
        cpuCount = Runtime.getRuntime().availableProcessors()


//        responseManager.startListing()
//
//        startSMSUpload()
//        startSendingSMSorTransfert()

    }

    private fun continuAlarmAfterRestart() {
        if (AppController.isOperatorUpdateErrorExist(this)){
            val signal = MessageEB()
            signal.classSender = this.javaClass.simpleName
            signal.tag         = ComTag.CLIENT_OPERATOR_DECODE_MSG_FAILED
            signal.alarmId     = R.raw.alarm_danger
            playAlarm(signal.alarmId!!)
            sendSignal(signal)
        }
        if (AppController.isBuySMSErrorExist(this)){
            val signal = MessageEB()
            signal.classSender = this.javaClass.simpleName
            signal.tag         = ComTag.CLIENT_BUY_SMS_FAILED
            signal.alarmId     = R.raw.alarm_error_happen
            playAlarm(signal.alarmId!!)
            sendSignal(signal)
        }
    }

    fun startSendingSMSorTransfert() {
        toLog("startSendingSMSorTransfert")
        compositeDisposable.add(Flowable.timer(Constants.DELAY_RETRY_SEND_TRANSFERT, TimeUnit.MILLISECONDS)
            .repeat() //to perform your task every 5 seconds
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                // Step 1
                if (stopRetry){
                    return@subscribe
                }else{
                    stopRetry = true

                    if (ConfigManager.isRetraitPhone){
                        // Case Phone for Transfert Only
                        if (RequestSender.isDoing){
                            stopRetry = false
                            return@subscribe
                        }else{
                            // Say I'M free
                        }
                    }else{
                        // Case Phone to Send SMS To Person Only
                        if (SMSManager.isDoing){
                            stopRetry = false
                            return@subscribe
                        }else{
                            // Say I'M free
                        }
                    }
                }
            })
    }


    companion object {
        @Volatile
        var stopRetry: Boolean = false
        // var index:Int = 0
        @get:Synchronized
        @Volatile
        var isRunning = false
            set(isRunning) {
                synchronized(MainService::class.java) { field = isRunning }
            }
        var testInstance:MainService? = null
    }

    override fun toLog(s: String) {
        Utils.toLog("$TAG  $s")
    }

    fun stopGettingTransfertFromServer() {
        stopRetry =  true
        // Stop Sending SMS Received To SERVER
        isUploading = true
    }

    fun resumeGettingTransfertFromServer() {
        // allow fetch
        stopRetry =  false
        // Resume Sending SMS Received To SERVER
        isUploading = true
    }

    override fun register() {
        try {
            if (!EventBus.getDefault().isRegistered(this@MainService)) {
                EventBus.getDefault().register(this@MainService)
            }
        } catch (ex: Exception) {
            Utils.toLog(TAG,"register",ex)
        }
    }

    override fun unRegister() {
        try {
            if (EventBus.getDefault().isRegistered(this@MainService)) {
                EventBus.getDefault().unregister(this@MainService)
            }
        } catch (ex: Exception) {
            Utils.toLog(TAG,"unRegister",ex)
        }
    }

    override fun sendSignal(msg: MessageEB) {
        if (!msg.isValid(null,null)){
            toLog("sendSignal msg not valid")
            return
        }else{
            try {
                EventBus.getDefault().post(msg)
                // Enable Realtime
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @Subscribe
    fun onEvent(mMsg: MessageEB){
        val  app = AppController.instance
        if (Utils.isNull(app)){
            toLog("onEventMsg app is Null")
            return
        }else{
            app!!.removeLastSignal()
        }
        if (!mMsg.isValid(null,null)){
            return
        }else{
            if (mMsg.classSender!!.trim().contentEquals(MainService::class.java.simpleName)) {
                return
            }else{
                when(mMsg.tag){
                    ComTag.CLIENT_STOP_ALARM ->{
                        stopAlarm()
                        return
                    }
                    ComTag.CLIENT_OPERATOR_DECODE_MSG_FAILED ->{
                        if (!mMsg.isValid(true,null)){
                            toLog("SIGNAL CLIENT_OPERATOR_DECODE_MSG_FAILED but msg is not valid")
                            return
                        }else{
                            stopGettingTransfertFromServer()
                            playAlarm(mMsg.alarmId!!)
                            toLog("SIGNAL CLIENT_OPERATOR_DECODE_MSG_FAILED play Alarm and stopGettingTransfertFromServer and stop sendingSMS fired")
                            return
                        }
                    }
                    else ->{
                        toLog("SIGNAL onEvent Not Implemented${mMsg.tag!!.name}")
                    }
                }
            }
        }
    }
    fun showToast(msg:String){
        Utils.showToast(this,msg)
    }
}