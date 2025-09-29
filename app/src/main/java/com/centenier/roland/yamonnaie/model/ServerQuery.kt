package com.centenier.roland.yamonnaie.model

import com.centenier.roland.yamonnaie.utils.Utils


abstract class ServerQuery constructor(protected var idToSendJob: Long? =null,
                                       protected var tracability: String? =null) {
    private val TAG = javaClass.simpleName

    fun isValidBase():Boolean{
        if (Utils.isNull(idToSendJob)){
            return false
        }else{
            if (idToSendJob == 0L){
                return false
            }else{
                if (Utils.isNullOrEmpty(tracability)){
                    return false
                }else{
                    return true
                }
            }

        }
    }


    abstract fun mBody(): String
    abstract fun isValid(): Boolean
}