package com.centenier.roland.yamonnaie.utils

import com.centenier.roland.yamonnaie.utils.Utils.isNull
import com.centenier.roland.yamonnaie.utils.Utils.getToday
import android.util.Log
import java.lang.Exception
import java.lang.Thread.UncaughtExceptionHandler
import java.lang.Thread
import android.os.Environment
import android.media.MediaScannerConnection
import android.media.MediaScannerConnection.MediaScannerConnectionClient
import android.media.MediaScannerConnection.OnScanCompletedListener
import android.net.Uri
import android.app.Activity
import android.content.Context
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.MainActivity
import com.centenier.roland.yamonnaie.service.MainService
import java.io.*
import java.lang.Error
import kotlin.system.exitProcess

object LogManager {
    val TAG = LogManager::class.java.simpleName
    fun add(tag: String?, funcName: String, msg: String) {
        Log.v(tag, " EXCEPTION OR  HAPPEN  funcName $funcName")
        // Log Error before Add To DB
        if (isNull(msg)) {
            Log.v(tag, " EXCEPTION OR  HAPPEN  msg IS NULL ")
        } else {
            Utils.toLog(tag!!," EXCEPTION OR  HAPPEN  msg : $msg" )
        }
    }

    fun add(tag: String?, funcName: String, exception: Exception?, error: Error?) {
        Log.v(tag, " EXCEPTION OR  HAPPEN  funcName $funcName")
        // Log Error before Add To DB
        if (!isNull(exception)) {
            exception!!.printStackTrace()
        }
        if (!isNull(error)) {
            error!!.printStackTrace()
        }
    }

    fun caughtExceptionOrError(ctx: Context) {
        // Setup handler for uncaught exceptions.
        Thread.setDefaultUncaughtExceptionHandler(object : UncaughtExceptionHandler {
            override fun uncaughtException(thread: Thread, throwable: Throwable) {
                val CODE_ERROR = -1
                val result: Writer = StringWriter()
                val printWriter = PrintWriter(result)
                throwable.printStackTrace(printWriter)
                val stacktrace = result.toString()
                printWriter.close()
                Log.v("stacktrace", stacktrace)
                add(TAG, "uncaughtException", stacktrace)
                if (isNull(MainService.testInstance)){
                    // SKip
                }else{
                    MainService.testInstance!!.stopSelf()
                }
                if (isNull(MainActivity.activity)){
                    // Skip
                }else{
                    MainActivity.activity!!.finish()
                }
                exitProcess(CODE_ERROR)
            }

            private fun saveInDocumentAndExit(fileContent: String?) {
                try {
                    val ERROR = 1
                    if (fileContent != null) {

                        // Get Directory
                        val directory = Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_DOCUMENTS + "/" + ctx.getString(R.string.app_name)
                        ).absoluteFile
                        if (!directory.exists() && !directory.mkdirs()) {
                            //Log.v(Constants.APP_NAME, TAG + "Error creating directory " + directory);
                            return
                        }
                        val backupName = "CrashLog for " + getToday()
                        val FILE_EXTENSION_BKP = ".txt"
                        val bkpPath = backupName + FILE_EXTENSION_BKP
                        var bkp = File(directory, bkpPath)

//                        if (bkp.exists()){
//                            bkp.delete();
//
//                        }

                        //Add new file
                        bkp = File(directory, bkpPath)
                        val finalBkp = bkp
                        if (fileContent.trim { it <= ' ' }.contentEquals("")) return
                        val fos = FileOutputStream(finalBkp, true) // save
                        fos.write(fileContent.toByteArray())
                        fos.close()

                        // Auto refresh
                        val msc =
                            MediaScannerConnection(ctx, object : MediaScannerConnectionClient {
                                override fun onMediaScannerConnected() {
                                    MediaScannerConnection.scanFile(
                                        ctx,
                                        arrayOf(finalBkp.absolutePath),
                                        null
                                    ) { path, uri ->
                                        //Log.v(Constants.APP_NAME, TAG + " KML BUILD SAVE OK PATH "+ kml.getAbsolutePath() +" IS EXIST "+kml.exists());
                                    }
                                }

                                override fun onScanCompleted(s: String, uri: Uri) {}
                            })
                        if (!msc.isConnected) {
                            msc.connect()
                        }
                        (ctx as Activity).finishAffinity()
                        //System.exit(ERROR);
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } catch (er: Error) {
                    er.printStackTrace()
                }
            }
        })
    }
}