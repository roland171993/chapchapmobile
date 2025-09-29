package com.centenier.roland.yamonnaie.presenters

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import androidx.annotation.RequiresApi
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.model.PersonMessage
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import java.util.*
import java.util.concurrent.CopyOnWriteArrayList

class SMSManager constructor(ctx: Context?):LoggerListener {
    val TAG = this.javaClass.simpleName
    val ctx: Context? = ctx
    companion object{
        @Volatile
        var isDoing = false
    }
    fun read1000SMS(callback:(error:String?)-> Unit,callBackSucces: () -> Unit) {
        ctx?.let {
            if (Utils.isNull(callback)) {
                return
            } else {
                Utils.AsyncExecute {
                    try {
                        var cursor: Cursor? = null
                        val orderFirstSMSInIsFirstOut = "date ASC" // last SMS Will wait
                        cursor = it.contentResolver.query(
                            Telephony.Sms.CONTENT_URI,
                            null,
                            null,
                            null,
                            orderFirstSMSInIsFirstOut
                        )
                        if (cursor == null) {
                            return@AsyncExecute
                        } else {
                            if (cursor.moveToFirst()) {
                                // must check the result to prevent exception
                                do {
                                    val type = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.TYPE))
                                    if (Utils.isNullOrEmpty(type)) {
                                        // Skip him un Peu vaux mieux Que zero
                                        return@AsyncExecute
                                    } else {
                                        val smsMessage = PersonMessage()
                                        if (!smsMessage.fillFromCursorOK(cursor)) {
                                            // Skip
                                        } else {
                                            val confManager = ConfigManager(ctx)
                                            if (!confManager.isServerConnected()){
                                                // Avoid SMS deleted Without sent Depot or other
                                                callback.invoke("Server Not Connected")
                                                return@AsyncExecute
                                            }else{
                                                /*
                                                WE NEED TO DELETE SMS because SMS Can be Send Twice
                                                WHEN  THREAD N°1 is Sending and Wait for Response
                                                ANOTHER THREAD (5,7) can Send It again Because
                                                His has nothing to do .
                                                Image 200 000 Depot X 15 : ATTENTION
                                                 */

                                                // Already valid cause it will be log
                                                val smsId = Utils.clone(smsMessage.idOnMobileDb!!)
                                                val bodyString = smsMessage.toStringJSON()
                                                if (Utils.isNullOrEmpty(bodyString)){
                                                    // Skip
                                                }else{
                                                    if (!deleteSMS(smsId,ctx)){
                                                        callback.invoke("Cannot delete SMS with ID: $smsId")
                                                        return@AsyncExecute
                                                    }else{
                                                        val sender = RequestSender()
                                                        if (!sender.sendREST(ctx,smsMessage.phone3UniqueID,bodyString)){
                                                            Utils.toLog(TAG ," dataIn Upload after SendToFailed")
                                                        }else{
                                                            Utils.toLog(TAG ," dataIn Upload after SendToSucces ")
                                                        }


                                                    }
                                                }

                                            }
                                        }
                                    }
                                } while (cursor.moveToNext())
                            } else {
                                // empty box, no SMS
                            }
                            // Scan Done
                            callBackSucces.invoke()
                            return@AsyncExecute
                        }
                    } catch (e: Exception) {
                        Utils.toLog(TAG, "readSmsPosition", e)
                        callback.invoke("readSmsPosition")
                    }
                }
            }
        }

    }


//    fun read1000SMS(callback:(error:String?)-> Unit) {
//        Utils.toLog(TAG, " readSms Start ")
//        ctx?.let {
//            if (Utils.isNull(callback)) {
//                return
//            } else {
//                toLog(" readSms AsyncExecute Will Run ")
//                Utils.AsyncExecute {
//                    try {
//                        toLog(" readSms AsyncExecute Executed ")
//                        var cursor: Cursor? = null
//                        val orderFirstSMSInIsFirstOut = "date ASC" // last SMS Will wait
//                        cursor = it.contentResolver.query(
//                            Telephony.Sms.CONTENT_URI,
//                            null,
//                            null,
//                            null,
//                            orderFirstSMSInIsFirstOut
//                        )
//                        if (cursor == null) {
//                            callback.invoke("cursor is Null")
//                            return@AsyncExecute
//                        } else {
//                            if (cursor.moveToFirst()) {
//                                // must check the result to prevent exception
//                                do {
//                                    val type = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.TYPE))
//                                    if (Utils.isNullOrEmpty(type)) {
//                                        // Skip him un Peu vaux mieux Que zero
//                                    } else {
//                                        val smsMessage = PersonMessage()
//                                        if (!smsMessage.fillFromCursorOK(cursor)) {
//                                            // Skip
//                                        } else {
//                                            /*
//                                            WE NEED TO DELETE SMS because SMS Can be Send Twice
//                                            WHEN  THREAD N°1 is Sending and Wait for Response
//                                            ANOTHER THREAD (5,7) can Send It again Because
//                                            His has nothing to do .
//                                            Image 200 000 Depot X 15 : ATTENTION
//                                             */
//
//                                            val smsId = Utils.clone(smsMessage.idOnMobileDb!!)
//                                            if (!deleteSMS(smsId,ctx)){
//                                                callback.invoke("Cannot delete SMS with ID: $smsId")
//                                                return@AsyncExecute
//                                            }else{
//                                                toLog("sendToServer body ${smsMessage.body}")
//                                                val sender = RequestSender()
//                                                val data = smsMessage.toStringJSON()
//                                                if (!sender.uploadSynchroneOk(ctx,smsMessage.phone3UniqueID!!,data)){
//                                                    callback.invoke("Cannot SEND SMS with ID: $smsId")
//                                                    return@AsyncExecute
//                                                }else{
//                                                    toLog("SEND SMS SUCCES with ID: $smsId")
//                                                }
//                                            }
//
//                                        }
//                                    }
//                                } while (cursor.moveToNext())
//                            } else {
//                                // empty box, no SMS
//                            }
//                            read1000SMS(callback)
//                        }
//                    } catch (e: Exception) {
//                        Utils.toLog(TAG, "readSmsPosition", e)
//                        callback.invoke("readSmsPosition")
//                    }
//                }
//            }
//        }
//
//    }

    fun deleteSMS(
        idOnMobileDB: String,
        ctx: Context
    ):Boolean {
        if (Utils.isNull(idOnMobileDB) || Utils.isNull(ctx)
        ) {
            return false
        } else {

            var mUri: Uri? = null
            mUri = Uri.parse(Telephony.Sms.Inbox.CONTENT_URI.toString() + Constants.SEPARATOR_DB.toString() + idOnMobileDB)
            if (Utils.isNull(mUri)) {
                Utils.toLog("error mUri is null")
                return false
            } else {
//                var count = 0
//                val c = ctx.contentResolver.query(mUri!!, null, null, null, null)
//                if (c!!.moveToFirst()) {
//                    try {
//                        // Delete the SMS
//                        // Will Not work if you specify Sms.Inbox or Sms.Outbox or Sms.Draft or Sms.Sent
//                        // Use the Global Sms.CONTENT_URI
//                        count = ctx.contentResolver.delete(Uri.parse(Telephony.Sms.CONTENT_URI.toString() + Constants.SEPARATOR_DB.toString() + idOnMobileDB),
//                            null,
//                            null
//                        )
//                    } catch (e: Exception) {
//
//                        Utils.addToLog(TAG, "deleteSMS", e, null)
//                    } catch (er: java.lang.Error) {
//                        Utils.addToLog(TAG, "deleteSMS", null, er)
//
//                    }
//                }
//                val cCheck = ctx.contentResolver.query(mUri, null, null, null, null)
//                // Check if Really deleted
//                if (cCheck!!.moveToFirst()) {
//                    Utils.toLog(Constants.APP_NAME, TAG + " deleteSMS NOT SUCCES")
//                    callback.invoke(null,"error cCheck!!.moveToFirst")
//                    return
//                } else {
//                    Utils.toLog(Constants.APP_NAME, TAG + " deleteSMS IS  SUCCES")
//                    callback.invoke("succes",null)
//                    return
//                }
                return true
            }
        }
    }

    // by creating this broadcast receiver we can check whether or not the SMS was sent

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    fun sendSMS(phoneNumber: String, message: String, callBackError:(message:String)->Unit,callBackSucces:()->Unit ) {
        Utils.toLog(TAG, " sendSMS Start")
        try {
            if (RequestSender.isDoing){
                callBackError.invoke(Constants.MSG_BUSY)
                return
            }else{
                isDoing = true
                var message =message
                if (Utils.isNull(ctx)) {
                    Utils.toLog(TAG, "sendSMS  getCtx() Is Null ")
                    isDoing = false
                    callBackError.invoke("ctx is Null 2")
                    return
                } else {
                    if (phoneNumber.toString().trim()
                            .contentEquals("") || message.toString().trim()
                            .contentEquals("")) {
                        Utils.toLog(TAG, "sendSMS  phoneNumber or message is Empty ")
                        isDoing = false
                        callBackError.invoke("phoneNumber or message is Empty")
                        return
                    } else {
                        if (message.length > Constants.MAX_SMS_LENGTH) {
                            message = message.substring(0, Constants.MAX_SMS_LENGTH - 1)
                        }
                        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                            // NOT TESTED
                            /*
                             * getDefault()
                             * This method was deprecated in API level S. Use Context.getSystemService(SmsManager.class) instead
                             * https://developer.android.com/reference/android/telephony/SmsManager
                             * */
                            isDoing = false
                            callBackError.invoke(" sendSMS ANDROID VERSION NOT SUPPORTED ")
                            return
                        } else {
                            // API 30 AND BELOW Q
                            val manager = SmsManager.getDefault()
                            // randomize the intent filter action to avoid using the same receiver
                            val intentFilterAction: String = Constants.INTENT_FILTER_SMS_SENT + UUID.randomUUID().toString()
                            ctx?.let {
                                it.registerReceiver(object : BroadcastReceiver() {
                                    var anyError = false //use to detect if one of the parts failed
                                    override fun onReceive(context: Context, intent: Intent) {
                                        try {
                                            if (Utils.isNull(ctx)) {
                                                Utils.toLog(TAG, "broadcastReceiver  onReceive getCtx() Is Null ")
                                                isDoing = false
                                                callBackError.invoke("ctx is Null")
                                                return
                                            } else {
                                                ctx.unregisterReceiver(this)
                                                when (resultCode) {
                                                    SmsManager.STATUS_ON_ICC_SENT, Activity.RESULT_OK -> {
                                                    }
                                                    SmsManager.RESULT_ERROR_GENERIC_FAILURE, SmsManager.RESULT_ERROR_NO_SERVICE, SmsManager.RESULT_ERROR_NULL_PDU, SmsManager.RESULT_ERROR_RADIO_OFF -> anyError =
                                                        true
                                                }
                                                // trigger the callback only when all the parts have been sent
                                                if (anyError) {
                                                    // callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.ERROR));
                                                    Utils.toLog(TAG, " onReceive Error Happen")
                                                    isDoing = false
                                                    callBackError.invoke("onReceive Error Happen SMS Not sent")
                                                    return
                                                } else {
                                                    isDoing = false
                                                    callBackSucces.invoke()
                                                    return
                                                }
                                            }
                                        } catch (e: Exception) {
                                            isDoing = false
                                            Utils.toLog(TAG, "broadcastReceiver", e)
                                            callBackError.invoke("Exception 2 happen")
                                            return
                                        }
                                    }
                                }, IntentFilter(intentFilterAction))
                                val sentIntent = PendingIntent.getBroadcast(ctx, 0, Intent(intentFilterAction), 0)
                                manager.sendTextMessage(phoneNumber, null, message, sentIntent, null)
                                Utils.toLog(TAG, " sendSMS SEND SMS Fired")
                            }
                        }
                        return
                    }
                }
            }

        } catch (e: Exception) {
            isDoing = false
            Utils.toLog(TAG, "sendSMS", e)
            callBackError.invoke("Exception happen")
        }
    }

    override fun toLog(s: String) {
        Utils.toLog("$TAG $s")
    }


}