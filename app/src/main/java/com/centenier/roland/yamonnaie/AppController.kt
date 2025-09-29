package com.centenier.roland.yamonnaie

import android.app.Application
import android.content.Context
import com.centenier.roland.yamonnaie.service.MainService
import com.centenier.roland.yamonnaie.ussdlibrary.USSDController
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.LogManager
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import org.greenrobot.eventbus.EventBus
import java.util.concurrent.TimeUnit


class AppController: Application() {
    private val TAG = javaClass.simpleName
    val compositeDisposable = CompositeDisposable()
    companion object{
        var instance:AppController? = null
        @JvmField
        var alreadyOn: Boolean = false

        fun isOperatorUpdateErrorExist(context: Context): Boolean {
            val body = Save.defaultLoadString(Constants.PREF_OPERATOR_DECODE_FAILED,context)
            if (Utils.isNullOrEmpty(body)){
                return false
            }else{
                return true
            }
        }
        fun isBuySMSErrorExist(context: Context):Boolean{
            val body = Save.defaultLoadString(Constants.PREF_BUY_SMS_ERROR,context)
            if (Utils.isNullOrEmpty(body)){
                return false
            }else{
                return true
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        instance = this
        alreadyOn = USSDController.verifyAccesibilityAccess(this)
        LogManager.caughtExceptionOrError(this)
    }
    
    fun removeLastSignal(){
        // Destroy All Previous Fired or Not
        compositeDisposable.clear()
        compositeDisposable.add(
            Completable.complete()
                .subscribeOn(Schedulers.computation())
                .delay(5, TimeUnit.SECONDS)
                .doOnComplete {
                    // System.out.println("Time to complete " + (System.currentTimeMillis() - start))
                    cleanCaches()
                }
                .subscribe()
        )

    }

    fun cleanCaches() {
        try {
            EventBus.clearCaches()
        } catch (e: Exception) {
            Utils.toLog(TAG,"removeLastSignal",e)
        }
    }
}