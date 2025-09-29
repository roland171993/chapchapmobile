package com.centenier.roland.yamonnaie.presenters

import android.content.Context
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils

class PersonMessageSender constructor(ctx:Context,private var body:String): Sender() {
    val context:Context = ctx

    override fun send():String{
        return sendBase(false)
    }

    override fun mUsingPost(): Boolean {
        return true
    }

    override fun mUsingDelete(): Boolean {
        return false
    }

    override fun mContext(): Context {
        return context
    }

    override fun mBody(): String {
        return body
    }

    override fun mUrl(): String {
        if (Utils.isNullOrEmpty(ConfigManager.currentURL)){
            return Constants.INVALID_CONFIG_MSG
        }else{
            return ConfigManager.currentURL + Constants.PERSON_URL
        }
    }
}