package com.centenier.roland.yamonnaie.presenters

import android.content.Context
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.json.JSONObject

class SignalSender constructor(private var ctx: Context, private val tag:ComTag): Sender() {
    override fun mUsingPost(): Boolean {
        return true
    }

    fun isValid():Boolean{
        if (Utils.isNullOrEmpty(ConfigManager.currentURL)){
            return false
        }else{
            if (Utils.isNull(ConfigManager.idJobPhone)){
                return false
            }else{
                when(tag){
                    ComTag.UNKNOWN -> return false
                    ComTag.IS_SERVER_ONLINE -> return true
                }
                return false
            }
        }

    }

    override fun mUsingDelete(): Boolean {
        return false
    }

    override fun mContext(): Context {
        return ctx
    }

    override fun mBody(): String {
        val body = JSONObject()
        body.put(Constants.JSON_KEY_SIGNAL, true)
        body.put(Constants.JSON_KEY_TAG,tag.name)
        body.put(Constants.JSON_KEY_ID_JOB_PHONE,ConfigManager.idJobPhone)
        return body.toString()
    }

    override fun mUrl(): String {
        if (Utils.isNullOrEmpty(ConfigManager.currentURL)){
            return Constants.INVALID_CONFIG_MSG
        }else{
            return ConfigManager.currentURL + Constants.SIGNAL_URL
        }
    }

    override fun send(): String {
        return sendBase(false)
    }

}