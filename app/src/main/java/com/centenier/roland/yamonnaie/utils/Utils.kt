package com.centenier.roland.yamonnaie.utils

import android.content.Context
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.format.DateFormat
import android.util.Log
import android.widget.Toast
import androidx.annotation.StringRes
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import io.reactivex.Flowable
import io.reactivex.schedulers.Schedulers
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.util.*
import java.util.concurrent.Callable
import java.util.concurrent.CopyOnWriteArrayList


object Utils {
    private const val TAG = "Utils"
    private val `object` = Any()


    fun isNull(obj: Any?): Boolean {
        return obj == null
    }

    fun isNullOrEmpty(str: String?): Boolean {
        if (str == null) {
            return true
        }else{
            if (str.trim().contentEquals("")){
                return true
            }else{
                return false
            }
        }
    }
    fun isNullOrEmpty(array: CopyOnWriteArrayList<Int>?): Boolean {
        if (array == null) {
            return true
        }else{
            if (array.size == 0){
                return true
            }else{
                return false
            }
        }
    }

    @JvmName("isNullOrEmpty1")
    fun isNullOrEmpty(array: CopyOnWriteArrayList<String>?): Boolean {
        if (array == null) {
            return true
        }else{
            if (array.size == 0){
                return true
            }else{
                return false
            }
        }
    }

    fun showToast(ctx: Context, txt: String) {
        if (isNull(ctx)) {
            return
        } else {
            if (isNullOrEmpty(txt)) {
                return
            } else {
                Toast.makeText(ctx, txt, Toast.LENGTH_LONG).show()
            }
        }
    }
    fun toLog(
        tag: String?,
        funcName: String,
        e: Exception
    ) {
        AsyncExecute {
            synchronized(`object`) {
                Log.v(tag, " EXCEPTION OR  HAPPEN  funcName $funcName")
                if (isNull(tag)) {
                    Log.d(TAG, " tag is Null")
                    return@AsyncExecute
                } else {
                    var stacktrace = ""
                    if (!isNull(e)) {
                        e.printStackTrace()
                        val result: Writer = StringWriter()
                        val printWriter = PrintWriter(result)
                        e.printStackTrace(printWriter)
                        stacktrace = result.toString()
                        printWriter.close()
                        toLog(tag!!, funcName + "" + stacktrace)
                    }
                }
            }
        }
    }

    val currentTime: Long
        get() = System.currentTimeMillis()

    fun showToastValue(ctx: Context, @StringRes valueString: Int) {
        if (isNull(ctx)) {
            return
        } else {
            Toast.makeText(ctx, valueString, Toast.LENGTH_LONG).show()
        }
    }

    fun isNullOrEmpty(obj: JSONObject): Boolean {
        return if (isNull(obj)) {
            true
        } else {
            val emptyObj = JSONObject()
            if (obj.toString().toLowerCase().toString().trim()
                    .contentEquals(emptyObj.toString().toLowerCase().toString().trim())) {
                true
            } else {
                false
            }
        }
    }

    fun toStringNonNull(value: String): String {
        return if (isNullOrEmpty(value)) {
            ""
        } else {
            value
        }
    }

    //    public void myGenericMethod(Runnable runnable){
    //        common task1;
    //        common task2;
    //        //consider checking if runnable != null to avoid NPE
    //        runnable.run();
    //    }
    @Throws(Exception::class, Error::class)
    fun clone(array: JSONArray): JSONArray? {
        return if (isNull(array)) {
            null
        } else {
            val data: String = array.toString()
            if (isNull(data)) {
                null
            } else {
                JSONArray(data)
            }
        }
    }

    @Throws(Exception::class, Error::class)
    fun clone(`object`: JSONObject): JSONObject? {
        return if (isNull(`object`)) {
            null
        } else {
            val data: String = `object`.toString()
            if (isNull(data)) {
                null
            } else {
                JSONObject(data)
            }
        }
    }

    @Throws(Exception::class, Error::class)
    fun clone(value: String): String {
        // get New Address
        return String(value.toByteArray())
    }
    @Throws(Exception::class, Error::class)
    fun clone(array: CopyOnWriteArrayList<String>): CopyOnWriteArrayList<String> {
        if (array.size == 0){
            return CopyOnWriteArrayList()
        }else{
            val newList = CopyOnWriteArrayList<String>()
            for (item in array){
                newList.add(clone(item))
            }
            return newList
        }
    }

    @JvmName("clone1")
    @Throws(Exception::class, Error::class)
    fun clone(array: CopyOnWriteArrayList<Int>): CopyOnWriteArrayList<Int> {
        if (array.size == 0){
            return CopyOnWriteArrayList()
        }else{
            val newList = CopyOnWriteArrayList<Int>()
            for (item in array){
                newList.add(clone(item))
            }
            return newList
        }
    }

    fun clone(value: Int): Int {
        return Integer.valueOf(value.toString() + "")
    }
    fun clone(value: Long): Long {
        return java.lang.Long.valueOf((value.toString() + ""))
    }


    @Throws(Exception::class, Error::class)
    fun clone(value: Double): Double? {
        return if (isNull(value)) {
            null
        } else {
            // get New Address
            java.lang.Double.valueOf(value.toString() + "")
        }
    }

    fun AsyncExecute(runnable: Callable<Unit>) {
        Flowable.fromCallable(runnable) // Execute in IO thread, i.e. background thread.
            .subscribeOn(Schedulers.io()) // report or post the result to main thread.
            .subscribe()
    }

    fun isServerPhoneNumber(value: String): Boolean {
        if (isNullOrEmpty(value)) {
            return false
        } else {
            val content = value.toString().trim()
            if (!isPhoneNumber(content)) {
                toLog(TAG, " fillFromCursorOK isSeverPhoneNumber PhoneNumber")
                return false
            } else {
                if (content.length > Constants.SIZE_FIVE) {
                    toLog(TAG, " fillFromCursorOK isSeverPhoneNumber Morethan SIZE_FIVE content$content length: ${content.length}")
                    return false
                } else {
                    // Only 5 and lower
                    return true
                }
            }
        }
    }

    fun isCIPhoneNumber(content: String): Boolean {
        return if (!isPhoneNumber(content)) {
            false
        } else {
            if (content.length != Constants.SIZE_TEN) {
                false
            } else {
                // Only 10 Allow .. No Name
                true
            }
        }
    }

    fun isPhoneNumber(data: String): Boolean {
        if (isNullOrEmpty(data)) {
            toLog(TAG, " fillFromCursorOK isPhoneNumber isNullOrEmpty ")
            return false
        } else {
            try {
                val content: String = clone(data)
                if (content.length <= Constants.SIZE_TWO) {
                    return false
                } else {
                    val step1 = content.replace("+", "")
                    val step2 = step1.replace("-", "")
                    val step3 = step2.replace(".", "")
                    val step4 = step3.replace(" ", "")
                    val step5 = step4.replace("(", "")
                    val valueFinal = step5.replace(")", "")
                    try {
                        // Will Throw Exception if not number
                        val value = valueFinal.toLong()
                        return true
                    } catch (e: Exception) {
                        // toLog(TAG," isPhoneNumber ",e )
                        return false
                    }
                }

            } catch (e: Exception) {

            }
            return false
        }
    }

    fun toLog(tag:String, s: String) {
        toLog(tag + s)
    }


    private var handler: Handler? = null
    private var logData = ""

    private val writeDailyLog = Runnable {
        try {
            // Get Directory
            synchronized(`object`) {
                if (isNull(logData)) {
                    Log.v(TAG, " writeDailyLog logData is Null")
                    return@Runnable
                } else {
                    if (isNull(AppController.instance)) {
                        Log.v(TAG, " writeDailyLog MainActivity.activity is Null")
                        return@Runnable
                    } else {
                        val ctx: Context = AppController.instance!!.applicationContext
                        if (isNull(ctx)) {
                            Log.v(TAG, " writeDailyLog ctx is Null")
                            return@Runnable
                        } else {
                            val directory = Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_DOCUMENTS + "/" + ctx.getString(R.string.app_name)
                            ).absoluteFile
                            if (!directory.exists() && !directory.mkdirs()) {
                                //Log.v(Constants.APP_NAME, TAG + "Error creating directory " + directory);
                                return@Runnable
                            }
                            val backupName = "AppAndServiceLog " + getTodayNoHH()
                            val FILE_EXTENSION_BKP = ".txt"
                            val bkpPath = backupName + FILE_EXTENSION_BKP
                            val bkp = File(directory, bkpPath)
                            val fos = FileOutputStream(bkp, true) // save
                            fos.write(logData.toByteArray())
                            fos.close()
                            logData =""
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (er: java.lang.Error) {
            er.printStackTrace()
        }
    }

    fun getTodayNoHH(): String {
        val dFormat = "yyyy MM dd hh"
        val timeInMillis = System.currentTimeMillis()
        return DateFormat.format(dFormat, timeInMillis).toString()
    }

    fun getToday(): String {
        val dFormat = "yyyy/MM/dd hh:mm:ss"
        val timeInMillis = System.currentTimeMillis()
        return DateFormat.format(dFormat, timeInMillis).toString()
    }

    fun toLog(str: String) {
//        AsyncExecute {
//
//        }
        synchronized(`object`) {
            if (isNull(str)) {
                return
            } else {
                println(str)
                if (isNull(handler)) {
                    handler = Handler(Looper.getMainLooper())
                } else {
                    // Cancel other
                    logData += """${clone(str)}""".trimIndent()
                    handler!!.post(writeDailyLog)
//                        handler!!.removeCallbacks(writeDailyLog)
//                        if (logData.length < 5000) {
//                            // Wait
//                            handler!!.postDelayed(writeDailyLog, TimeUnit.SECONDS.toMillis(10))
//                        } else {
//                            // Save Immediatly to avoid OutOfMemory
//                            handler!!.post(writeDailyLog)
//                        }
                }

            }
        }
    }


}