package com.centenier.roland.yamonnaie.model

import androidx.annotation.RawRes
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.utils.Utils
import com.journeyapps.barcodescanner.Util

class MessageEB {
    var tag:ComTag? = null
    var classSender: String? = null
    var msg:String? = null
    @RawRes
    var alarmId: Int? = null

    fun isValid(withAlarm:Boolean?,withMsg:Boolean?):Boolean{
        var checkAlarm = false
        var checkMsg = false
        if (!Utils.isNull(withAlarm)){
            checkAlarm = withAlarm!!
        }
        if (!Utils.isNull(withMsg)){
            checkMsg = withMsg!!
        }
        if (Utils.isNull(tag)){
            return false
        }else{
            if (Utils.isNull(classSender)){
                return false
            }else{
                if (checkMsg){
                    if (Utils.isNullOrEmpty(msg)){
                        return false
                    }
                    // Continu Check Other
                }
                if (checkAlarm){
                    if (Utils.isNull(alarmId)){
                        return false
                    }else{
                        return true
                    }
                }else{
                    return true
                }

            }
        }
    }
}