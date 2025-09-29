package com.centenier.roland.yamonnaie.model

import com.centenier.roland.yamonnaie.presenters.ConfigManager
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.json.JSONObject

class TransfertComplete constructor(private var moneyRemain: Int? = null,
                                    private var personPhone: String? = null,
                                    var msgIdToSendJob: Long? = null,
                                    var msgTracability: String? = null):ServerQuery(msgIdToSendJob,msgTracability) {

    fun fillFromString(data:String){
        val data = JSONObject(data)
        if (Utils.isNull(data)){
            // Skip

        }else{
            personPhone = data.getString(Constants.JSON_KEY_PERSON_PHONE)
            moneyRemain = data.getInt(Constants.JSON_KEY_MOBILE_MONEY_REMAIN)
            idToSendJob = data.getLong(Constants.JSON_KEY_ID_TO_SEND_JOB)
            tracability = data.getString(Constants.JSON_KEY_TRANSFERT_TRACABILITY)
        }
    }
    override fun mBody(): String {
        val data = JSONObject()
        data.put(Constants.JSON_KEY_PERSON_PHONE,personPhone)
        data.put(Constants.JSON_KEY_OPERATOR_ID,ConfigManager.operatorID)
        data.put(Constants.JSON_KEY_MOBILE_MONEY_REMAIN,moneyRemain)
        data.put(Constants.JSON_KEY_ID_TO_SEND_JOB,idToSendJob)
        data.put(Constants.JSON_KEY_TRANSFERT_TRACABILITY,tracability)
        return data.toString()
    }

    override fun isValid(): Boolean {
       if (!isValidBase()){
           return false
       }else{
           if (Utils.isNull(ConfigManager.operatorID)){
               return false
           }else{
               if (Utils.isNull(moneyRemain)){
                   return false
               }else{
                   if (Utils.isNullOrEmpty(personPhone)){
                       return false
                   }else{
                       return true
                   }
               }
           }
       }
    }
}