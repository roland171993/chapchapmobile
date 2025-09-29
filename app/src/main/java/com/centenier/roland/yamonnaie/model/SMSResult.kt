package com.centenier.roland.yamonnaie.model

import com.centenier.roland.yamonnaie.presenters.ConfigManager
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.json.JSONObject

class SMSResult constructor(mIdToSendJob: Long,
                                   mTracability: String,
                                   val success: Boolean
):ServerQuery(mIdToSendJob,mTracability){
    override fun mBody(): String {
        val data = JSONObject()
        data.put(Constants.JSON_KEY_ID_TO_SEND_JOB,idToSendJob)
        data.put(Constants.JSON_KEY_TRANSFERT_TRACABILITY,tracability)
        data.put(Constants.JSON_KEY_SEND_SMS_SUCCES,success)
        return data.toString()
    }

    override fun isValid(): Boolean {
        if (!isValidBase()){
            return false
        }else{
            if (Utils.isNull(ConfigManager.operatorID)){
                return false
            }else{
                return true
            }
        }

    }
}
