package com.centenier.roland.yamonnaie.model

import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.enums.Operators
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

class ServerMessage constructor(msg:String, private val operator: Operators){
    var idOnDBLocal:String? = null
    var phoneNumber: String? = null
    var money = 0
    var reference: String? = null
    var tag:Int? = null
    var message: String? = null
    var phone3UniqueID: String? = null // Fix case Orange Moov Orange
        // upload SMS with same local id  Orange=MOOV=MTN =27
    var idToSendJob:Long?= null
    var moneyBeforeSendTransaction:Int?= null
    var moneyPassword:String? = null
    var isSignal = false
    // Server SMS Will expired
    var dateExpired: Long? = null
    var smsCountRemain: Int? = null



    val messageToTransfer:String
    get() {
        message?.let {
            return it
        }
        return ""
    }
    val isValid:Boolean
    get() {
        if (isSignal){
            if (tag == ComTag.UNKNOWN.value){
                return false
            }else{
                if (operator == Operators.UNKNOW){
                    return false
                }else{
                    return true
                }

            }
        }else{
            if (Utils.isNullOrEmpty(idOnDBLocal)){
                return false
            }else{
                // CHeck If Is fromFromServer is ok and Saved Succes
                if (Utils.isNullOrEmpty(phone3UniqueID)){
                    return false
                }else{
                    if (Utils.isNullOrEmpty(phoneNumber)){
                        return false
                    }else{
                        if (Utils.isNullOrEmpty(message)){
                            return false
                        }else{
                            if (Utils.isNull(tag)){
                                return false
                            }else{
                                if (tag == ComTag.UNKNOWN.value){
                                    return false
                                }else{
                                    if (operator == Operators.UNKNOW){
                                        return false
                                    }else{
                                        return true
                                    }

                                }
                            }
                        }
                    }

                }
            }
        }
    }



    init {
        if (Utils.isNullOrEmpty(msg)){
            // Skip
        }else{
            val dataJSON = JSONObject(msg)
            if (dataJSON.has(Constants.JSON_KEY_SIGNAL)){
                isSignal                = dataJSON.getBoolean(Constants.JSON_KEY_SIGNAL);
            }else{
                if (!dataJSON.has(Constants.JSON_KEY_ID_ON_MOBILE_DB)
                    ||!dataJSON.has(Constants.JSON_KEY_BODY)
                    ||!dataJSON.has(Constants.JSON_KEY_PHONE_NUMBER)
                    ||!dataJSON.has(Constants.JSON_KEY_TAG)
                    ||!dataJSON.has(Constants.JSON_KEY_PHONE_3_UNIQUE_ID)
                    ||!dataJSON.has(Constants.JSON_KEY_MONEY)
                    ||!dataJSON.has(Constants.JSON_KEY_REFERENCE)
                ){
                    // Skip
                }else{
                    idOnDBLocal            = dataJSON.getString(Constants.JSON_KEY_ID_ON_MOBILE_DB)
                    message                = dataJSON.getString(Constants.JSON_KEY_BODY)
                    phoneNumber            = dataJSON.getString(Constants.JSON_KEY_PHONE_NUMBER)
                    tag                    = dataJSON.getInt(Constants.JSON_KEY_TAG)
                    phone3UniqueID         = dataJSON.getString(Constants.JSON_KEY_PHONE_3_UNIQUE_ID)
                    money                  = dataJSON.getInt(Constants.JSON_KEY_MONEY)
                    reference              = dataJSON.getString(Constants.JSON_KEY_REFERENCE)
                }
            }
        }

    }

    fun isValidDecode(caseSMSExpired:Boolean?,caseLowSMS:Boolean?):Boolean{
        var checkExpiredDate = caseSMSExpired != null
        val checkSMSRemain = caseLowSMS != null
        if (!isValid)
            return false
        else
        {
            if (checkSMSRemain){
                checkExpiredDate = true // Check Date Too
                if (Utils.isNull(smsCountRemain)){
                    return false
                }
            }
            if (checkExpiredDate){
                if (Utils.isNull(dateExpired)){
                    return false
                }
            }

            // Continu Check
            if (Utils.isNull(tag)){
                return false
            }else{
                // CHeck If Is fromFromServer is ok and TAG is sendToPerson
                when (tag){
                    ComTag.CLIENT_MONEY_SEND_TO_PERSON_START.value ->{
                        when(operator){
                            Operators.ORANGE ->{
                                if (Utils.isNull(idToSendJob)){
                                    return false
                                }else{
                                    if (Utils.isNullOrEmpty(phoneNumber)){
                                        return false
                                    }else{
                                        if (Utils.isNullOrEmpty(moneyPassword)){
                                            return false
                                        }else{
                                            return true
                                        }
                                    }
                                }
                            }
                        }

                    }
                }
                return false
            }
        }
    }
}