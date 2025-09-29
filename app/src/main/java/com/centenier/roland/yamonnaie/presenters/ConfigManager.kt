package com.centenier.roland.yamonnaie.presenters

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.text.TextUtils
import android.widget.Toast
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.CaptureActivityPortrait
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.enums.Operators
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import com.centenier.roland.yamonnaie.utils.validator.ResponseValidator
import com.google.zxing.integration.android.IntentIntegrator
import org.json.JSONObject
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.*
import java.util.concurrent.CopyOnWriteArrayList

class ConfigManager(ctx: Context) {
    private var ctx: Context? = ctx
    private val STRING_INVALID = ""

    fun mContext(): Context? {
        return ctx
    }

    fun caseFirstTime(activity:Activity?,callbackError:( error:String?)-> Unit){
        activity?.let {
            Utils.AsyncExecute {
                val ip = getServerIP()
                ip?.let {
                    val port = getServerPort()
                    port?.let{
                        callbackError.invoke("Case Not First Time")
                        return@AsyncExecute
                    }
                }
                scanQRCode(activity,callbackError)
                return@AsyncExecute
            }
        }
    }

    fun scanQRCode(
        activity:Activity?,
        callbackError: (error: String?) -> Unit
    ) {
        activity?.let {
            val intentIntegrator = IntentIntegrator(activity)
            intentIntegrator.setPrompt(activity.getString(R.string.qr_code_scan_title))
            intentIntegrator.setOrientationLocked(true)
            intentIntegrator.setBeepEnabled(true)
            intentIntegrator.captureActivity = CaptureActivityPortrait::class.java
            intentIntegrator.initiateScan()
            return
        }
        callbackError.invoke("Activity is Null")
    }
    fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        act: Activity?,
        callbackError: (error: String?) -> Unit,
        callbackSucces: () -> Unit,
    ) {
        act?.let {
            val intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
            Utils.AsyncExecute{
                if (Utils.isNull(data)){
                    callbackError.invoke("data is null")
                }else{
                    if (intentResult == null) {
                        callbackError.invoke("intentResult is null")
                    }else{
                        if (intentResult.contents == null) {
                            Toast.makeText(act, "Cancelled", Toast.LENGTH_SHORT).show()
                        }else{
                            val content = intentResult.contents
                            val obj = JSONObject(content)
                            if (!obj.has(Constants.JSON_KEY_SERVER_PORT)) {
                                callbackError.invoke(act.getString(R.string.err_server_port_not_found))
                                return@AsyncExecute
                            }else{
                                if (!obj.has(Constants.JSON_KEY_SERVER_IP)) {
                                    callbackError.invoke(act.getString(R.string.err_server_url_not_found))
                                    return@AsyncExecute
                                }else{
                                    val serverPort = obj.getInt(Constants.JSON_KEY_SERVER_PORT)
                                    val serverIP = obj.getString(Constants.JSON_KEY_SERVER_IP)
                                    if (serverPort < 0){
                                        callbackError.invoke(act.getString(R.string.err_server_bad_port))
                                        return@AsyncExecute
                                    }else{
                                        if (Utils.isNullOrEmpty(serverIP)){
                                            callbackError.invoke(act.getString(R.string.err_server_url_not_found))
                                            return@AsyncExecute
                                        }else{
                                            val isIpSaved = Save.defaultSaveString(Constants.PREF_SERVER_IP,serverIP,act)
                                            val isPortSaved = Save.defaultSaveInt(Constants.PREF_SERVER_PORT,serverPort,act)
                                            if (!isIpSaved){
                                                callbackError.invoke(act.getString(R.string.err_save_ip))
                                                return@AsyncExecute
                                            }else{
                                                if (!isPortSaved){
                                                    callbackError.invoke(act.getString(R.string.err_save_port))
                                                    return@AsyncExecute
                                                }else{
                                                    callbackSucces.invoke()
                                                    return@AsyncExecute
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return
        }
        callbackError.invoke("Activity is null")

    }

    fun getConfigServer(callbackError: (error: String?) -> Unit,callbackSucces: (serverPort:Int, serverIP:String, serverUrl:String) -> Unit){
        ctx?.let {
            val port =  getServerPort()
            port?.let {
                if (port <0){
                    callbackError.invoke("Bad port value: $port")
                    return
                }else{
                    val ip = getServerIP()
                    ip?.let {
                        if (Utils.isNullOrEmpty(ip)){
                            callbackError.invoke("ip is Empty")
                            return
                        }else{
                            val serverUrl = "ws://${Utils.clone(ip)}:${Utils.clone(port)}"
                            callbackSucces.invoke(port,ip,serverUrl)
                            return
                        }

                    }
                    callbackError.invoke("ip is Null")
                    return
                }
            }
            callbackError.invoke("port is Null")
            return
        }
        callbackError.invoke("ctx is Null")

    }
    fun getServerIP():String?{
        ctx?.let {
            val data = Save.defaultLoadString(Constants.PREF_SERVER_IP,it)
            if (Utils.isNullOrEmpty(data)){
                return null
            }else{
                return data
            }
        }
        return null
    }

    fun getServerPort():Int?{
        ctx?.let {
            val data = Save.defaultLoadInt(Constants.PREF_SERVER_PORT,it)
            if (Utils.isNull(data)){
                return null
            }else{
                if (data < 0){
                    return null
                }else{
                    return data
                }

            }
        }
        return null

    }

    fun getLocalIp(): String? {
        val ctx = mContext()
        return if (Utils.isNull(ctx)) {
            STRING_INVALID
        } else {
            var actualConnectedToNetwork: String? = null
            try {
                if (ctx == null) {
                    return STRING_INVALID
                } else {
                    val connManager =
                        ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                    if (connManager != null) {
                        val mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)
                        if (mWifi!!.isConnected) {
                            actualConnectedToNetwork = getWifiIp(ctx)
                        }
                    }
                    if (TextUtils.isEmpty(actualConnectedToNetwork)) {
                        actualConnectedToNetwork = getNetworkInterfaceIpAddress()
                    }
                    if (TextUtils.isEmpty(actualConnectedToNetwork)) {
                        actualConnectedToNetwork = "127.0.0.1"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (er: Error) {
                er.printStackTrace()
            }
            if (actualConnectedToNetwork == null) {
                actualConnectedToNetwork = ""
            }
            actualConnectedToNetwork
        }
    }

    private fun getWifiIp(ctx: Context): String? {
        return if (ctx == null) {
            STRING_INVALID
        } else {
            val mWifiManager = ctx.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (mWifiManager != null && mWifiManager.isWifiEnabled) {
                val ip = mWifiManager.connectionInfo.ipAddress
                return ((ip and 0xFF).toString() + "." + (ip shr 8 and 0xFF) + "." + (ip shr 16 and 0xFF) + "."
                        + (ip shr 24 and 0xFF))
            }
            STRING_INVALID
        }
    }
    private fun getNetworkInterfaceIpAddress(): String? {
        try {
            val en = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val networkInterface = en.nextElement()
                val enumIpAddr = networkInterface.inetAddresses
                while (enumIpAddr.hasMoreElements()) {
                    val inetAddress = enumIpAddr.nextElement()
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        val host = inetAddress.getHostAddress()
                        if (!TextUtils.isEmpty(host)) {
                            return host
                        }
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        } catch (er: java.lang.Error) {
            er.printStackTrace()
        }
        return STRING_INVALID
    }

    fun isServerConnected(): Boolean {
        if (Utils.isNullOrEmpty(currentURL)){
            return false
        }else{
            if (Utils.isNull(ctx)){
                return false
            }else{
                val sender = SignalSender(ctx!!,ComTag.IS_SERVER_ONLINE)
                if (!sender.isValid()){
                    return false
                }else{
                    val body = JSONObject()
                    body.put(Constants.JSON_KEY_SIGNAL, true)
                    body.put(Constants.JSON_KEY_TAG,ComTag.SERVER_CONNECTED.value)


                    val res = sender.send()
                    when(ResponseValidator.getCode(Utils.clone(res))){
                        ResponseValidator.Code.BAD_RESPONSE -> return false
                        ResponseValidator.Code.EMPTY -> return false
                        ResponseValidator.Code.GOOD -> {
                            if (res.trim().toLowerCase(Locale.FRANCE).contentEquals(
                                    body.toString().trim().toLowerCase(Locale.FRANCE)
                                )
                            ) {
                                return true
                            }
                        }
                        else -> return false
                    }
                    return false
                }
            }

        }
    }

    companion object {

        private val TAG = ConfigManager::class.java.simpleName

        @Volatile
        var isRetraitPhone = true // No Mean SMSSenderPhone
        @Volatile
        var currentURL:String? = null
        var idJobPhone:Long? = null
        var operatorID:Long? = null // Fast update MobileMoney remain Without Jointure

        @Synchronized
        fun isValid():Boolean{
            if (Utils.isNull(currentURL)){
                return false
            }else{
                if (Utils.isNull(idJobPhone)){
                    return false
                }else{
                    if (Utils.isNull(operatorID)){
                        return false
                    }else{
                        if (currentOperator == Operators.UNKNOW){
                            return false
                        }else{
                            return true
                        }
                    }
                }
            }
        }

        @Synchronized
        fun reset(){
            currentURL= null
            idJobPhone = null
            operatorID = null
            currentOperator = Operators.UNKNOW
        }

        // Replace mobilemoney by a phone number +454
        var currentOperator = Operators.ORANGE
        val orangeDepotServerPhone: String
            get() = "+454"
        val moovDepotServerPhone: String
            get() = "moovmoney"
        val mtnDepotServerPhone: String
            get() = "mobilemoney"
        val mtnAndMoovDepotServerPhoneYamonnaie: String
            get() = "777"
        val mtnPerformRetraitServerPhone: String
            get() = "mobilemoney"
        val orangePerformRetraitServerPhone: String
            get() = "+454"

        // {"item1":"sur","item2":"du"}
        val mtnDepotExtractPersonPhoneSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("sur")
                list.add("du")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val mtnDepotExtractPersonPhoneSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("sur")
                list.add("du")
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain ID transaction Already Check By GetMtnDepotProfPersonList
        val mtnDepotExtractMoneySplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("fcfa du")
                list.add("avez recu")
                // Contain ID transaction Already Check By GetMtnDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        val mtnDepotExtractReferenceSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("id transaction:")
                list.add(".")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val mtnDepotExtractReferenceSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("id transaction:")
                list.add(".")
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain ID transaction Already Check By GetMtnDepotProfPersonList
        val mtnDepotExtractMoneySplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("fcfa du")
                list.add("avez recu")
                // Contain ID transaction Already Check By GetMtnDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        val moovDepotExtractPersonPhoneSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add(". le solde de")
                list.add("le")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val moovDepotExtractPersonPhoneSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add(". le solde de")
                list.add("le")
                return list
            }
        val orangeDepotExtractPersonPhoneSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add(". ref")
                list.add("du")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val orangeDepotExtractPersonPhoneSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add(".frais")
                list.add("le")
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain Ref transaction Already Check By GetMtnDepotProfPersonList
        val orangeDepotExtractMoneySplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("fcfa du")
                list.add("recu un transfert de")
                // Contain Ref transaction Already Check By GetMtnDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain Ref transaction Already Check By GetMtnDepotProfPersonList
        val orangeDepotExtractMoneySplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("f effectue par")
                list.add("pot de")
                // Contain Ref transaction Already Check By GetMtnDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        val orangeDepotExtractReferenceSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("nouveau solde")
                list.add("reference")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val orangeDepotExtractReferenceSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("solde")
                list.add("reference")
                return list
            }
        val mtnDepotProfPersonList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez recu")
                list.add("id transaction")
                return list
            }
        val mtnDepotProfAgencyList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez recu")
                list.add("id transaction")
                return list
            }
        val orangeDepotProfPersonList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez recu")
                list.add("un transfert")
                return list
            }
        val orangeDepotProfAgencyList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("depot")
                list.add("timbre")
                return list
            }

        // fixe Case Unite
        val moovDepotProfPersonList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez recharge")
                list.add("votre compte principal")
                list.add("moov money") // fixe Case Unite
                list.add("ref :")
                return list
            }

        // fixe Case Unite
        val moovDepotProfAgencyList: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez recharge")
                list.add("votre compte principal")
                list.add("moov money") // fixe Case Unite
                list.add("ref :")
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain Ref transaction Already Check By GetMoovDepotProfPersonList
        val moovDepotExtractMoneySplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("fcfa le")
                list.add("avez recharge de")
                // Contain Ref transaction Already Check By GetMoovDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        // Contain Ref transaction Already Check By GetMoovDepotProfPersonList
        val moovDepotExtractMoneySplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("fcfa le")
                list.add("avez recharge de")
                // Contain Ref transaction Already Check By GetMoovDepotProfPersonList
                return list
            }

        // {"item1":"sur","item2":"du"}
        val moovDepotExtractReferenceSplitCasePerson: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("ref :")
                list.add(".")
                return list
            }

        // {"item1":"sur","item2":"du"}
        val moovDepotExtractReferenceSplitCaseAgency: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                // {"item1":"sur","item2":"du"}
                list.add("ref :")
                list.add(".")
                return list
            }
        val mtnPerformRetraitProfWordsSMS: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("vous avez transfere")
                list.add("sur le")
                list.add("compte mobile money")
                list.add("nouveau solde est de")
                list.add("id transaction")
                return list
            }
        val orangePerformRetraitProfWordsSMS: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("votre transfert de")
                list.add("vers le")
                list.add("avec succes")
                list.add("nouveau solde orange money")
                list.add("reference")
                return list
            }
        val orangePerformRetraitProfWordsUSSD: CopyOnWriteArrayList<String>
            get() {
                val list: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
                list.add("transfert")
                list.add("argent effectue avec succes")
                list.add("vers le")
                list.add("sms de confirmation")
                return list
            }
        val orangeMoneyBadEnd: String
            get() = ".00"
        val isDebugEnable: Boolean
            get() = true

    }
}