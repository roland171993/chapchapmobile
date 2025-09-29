package com.centenier.roland.yamonnaie.presenters

import android.app.Activity
import android.app.Service
import android.content.Context
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.MainActivity
import com.centenier.roland.yamonnaie.enums.*
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.model.MessageEB
import com.centenier.roland.yamonnaie.model.ServerMessage
import com.centenier.roland.yamonnaie.service.MainService
import com.centenier.roland.yamonnaie.ussdlibrary.USSDApi
import com.centenier.roland.yamonnaie.ussdlibrary.USSDController
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import ipworksws.*
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

class RequestSender constructor():LoggerListener {
    private val TAG = this.javaClass.simpleName
    private var hasSendPasswordForRetrait:Boolean = false

    companion object{
        @Volatile
        var isDoing = false
        fun connected(connectedEvent: WebsocketclientConnectedEvent,msg:String) {
            Utils.toLog(" WebsocketclientConnectedEvent start $msg")
            val code: Int = connectedEvent.statusCode
            var description: String = connectedEvent.description
            var name: String = SocketErrors.find(code).name
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }
            if (Utils.isNullOrEmpty(description)) {
                description = ""
            }
            val logMsg =
                " code:" + code + " name:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(
                    description
                )
            Utils.toLog("connected(WebsocketclientConnectedEvent connectedEvent) $logMsg $msg")
        }

        fun connectionStatus(statusEvent: WebsocketclientConnectionStatusEvent,msg:String) {
            Utils.toLog(" WebsocketclientConnectionStatusEvent start $msg")
            val code: Int = statusEvent.statusCode
            var event: String = statusEvent.connectionEvent
            var description: String = statusEvent.description
            var name: String = SocketErrors.find(code).name
            if (Utils.isNullOrEmpty(event)) {
                event = ""
            }
            if (Utils.isNullOrEmpty(description)) {
                description = ""
            }
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }
            val logMsg = "event:" + Utils.toStringNonNull(event)
                .toString() + " code:" + code.toString() + " name:" + Utils.toStringNonNull(name)
                .toString() + " description:" + Utils.toStringNonNull(description)
            Utils.toLog("connectionStatus(WebsocketclientConnectionStatusEvent statusEvent) $logMsg $msg")
        }

        fun dataIn(service:Service, data: WebsocketclientDataInEvent, msg:String, callbackError:() ->Unit,callBackSMSExpired:(date:Long) ->Unit, callBackBuySMS:(date:Long,smsCountRemain:Int) ->Unit, callbackStartSendSMS:()->Unit,callBackSendSMS:(idToSendJob:Long,personPhone:String, body:String)-> Unit, callbackStartTransfert:()->Unit,callbackServerHasReceiveTransfert:(idToSendJob:Long)-> Unit, callbackTransfert:(idToSendJob:Long, moneyBeforeSendTransaction:Int,personPhone:String, money:Int, password:String) ->Unit) {
            Utils.toLog(" WebsocketclientDataInEvent start $msg")
            val format: Int = data.dataFormat
            val isEndOfMessage: Boolean = data.EOM
            val bodyTypeBytes: ByteArray = data.text
            if (Utils.isNull(bodyTypeBytes)) {
                Utils.toLog(" WebsocketclientDataInEvent bodyTypeBytes is Null so we stop here $msg")
                return
            } else {
                val body = String(bodyTypeBytes)
                if (Utils.isNullOrEmpty(body)) {
                    Utils.toLog(" WebsocketclientDataInEvent body Is null or Empty $msg")
                    return
                } else {
                    var formatName: String = SocketDataFormat.find(format).name
                    if (Utils.isNullOrEmpty(formatName)) {
                        formatName = ""
                    }
                    // LogParameters for Quick Debut
                    val logMsg = " format:" + format + " formatName:" + Utils.toStringNonNull(formatName) + "isEndOfMessage:" + isEndOfMessage + " body:" + Utils.toStringNonNull(body)
                    Utils.toLog("log(WebsocketclientLogEvent logEvent) $logMsg")
                    val serverMessage = ServerMessage(body,ConfigManager.currentOperator)
                    if (serverMessage.isSignal){
                        when(serverMessage.tag){
                            ComTag.SERVICE_START_SENDING_SMS.value -> {
                                val mainService = service as MainService
                                mainService.startSMSUpload()
                                mainService.startSendingSMSorTransfert()
                                return
                            }
                            ComTag.SERVICE_STOP_SENDING_SMS.value -> {
                                ConfigManager.reset()
                                service.stopSelf()

                            }
                        }
                    }else{
                        if (!serverMessage.isValidDecode(null,null)){
                            Utils.toLog("WebsocketclientLogEvent serverMessage serverMessage not valid(Decode) body: $body")
                            callbackError.invoke()
                            return
                        }else{
                            when(serverMessage.tag){
                                ComTag.SERVER_SAID_NEED_BUY_SMS.value ->{
                                    if (!serverMessage.isValidDecode(true,true)){
                                        Utils.toLog(" SERVER_SAID_NEED_BUY_SMS isValidDecode serverMessage not valid body: $body")
                                        callbackError.invoke()
                                        return
                                    }else{
                                        callBackBuySMS(serverMessage.dateExpired!!,serverMessage.smsCountRemain!!)
                                        return
                                    }
                                }
                                ComTag.SERVER_SAID_SMS_EXPIRED.value ->{
                                    if (!serverMessage.isValidDecode(true,null)){
                                        Utils.toLog(" SERVER_SAID_SMS_EXPIRED isValidDecode serverMessage not valid body: $body")
                                        callbackError.invoke()
                                        return
                                    }else{
                                        callBackSMSExpired(serverMessage.dateExpired!!)
                                        return
                                    }
                                }
                                ComTag.SERVER_SAID_START_TRANSFERT_OR_SMS_TO_PERSON.value ->{
                                    if (ConfigManager.isRetraitPhone){
                                        callbackStartSendSMS()
                                    }else{
                                        callbackStartTransfert()
                                    }
                                    return

                                }
                                ComTag.SERVER_SAID_TRANSFERT_DONE_WELL_RECEIVED.value ->{
                                    callbackServerHasReceiveTransfert.invoke(serverMessage.idToSendJob!!)
                                    return
                                }
                                ComTag.CLIENT_MONEY_SEND_TO_PERSON_START.value ->{
                                    if (!serverMessage.isValidDecode(null,null)){
                                        Utils.toLog(" MONEY_SEND_TO_PERSON_START isValidDecode serverMessage not valid body: $body")
                                        callbackError.invoke()
                                        return
                                    }else{
                                        callbackTransfert(serverMessage.idToSendJob!!,serverMessage.moneyBeforeSendTransaction!!,
                                            serverMessage.phoneNumber!!,serverMessage.money,serverMessage.moneyPassword!!)
                                        return
                                    }
                                }
                                ComTag.CLIENT_SMS_SEND_TO_PERSON_START.value ->{
                                    if (!serverMessage.isValidDecode(null,null)){
                                        Utils.toLog(" CLIENT_SMS_SEND_TO_PERSON_START isValidDecode serverMessage not valid body: $body")
                                        callbackError.invoke()
                                        return
                                    }else{
                                        callBackSendSMS(serverMessage.idToSendJob!!,serverMessage.phoneNumber!!,serverMessage.message!!)
                                        return
                                    }
                                }
                            }
                        }
                    }

                }
            }
        }

        fun disconnected(event: WebsocketclientDisconnectedEvent,msg:String) {
            Utils.toLog(" WebsocketclientDisconnectedEvent start $msg")
            val code: Int = event.statusCode
            var description: String = event.description
            var name: String = SocketDisconnectCode.find(code).name
            if (Utils.isNullOrEmpty(description)) {
                description = ""
            }
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }

            // LogParameters for Quick Debut
            val logMsg = " code:" + code + " codeName:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(description)
            Utils.toLog("log(WebsocketclientLogEvent logEvent) $logMsg")
        }

        fun error(event: WebsocketclientErrorEvent,msg:String) {
            Utils.toLog(" WebsocketclientErrorEvent start $msg")
            val code: Int = event.errorCode
            var description: String = event.description
            var name: String = SocketErrors.find(code).name
            if (Utils.isNullOrEmpty(description)) {
                description = ""
            }
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }
            val logMsg = " code:" + code + " name:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(
                description)
            Utils.toLog("error(WebsocketclientErrorEvent event) $logMsg")
        }

        fun header(hEvent: WebsocketclientHeaderEvent,msg:String) {
            Utils.toLog(" WebsocketclientHeaderEvent start $msg")
            var field: String = hEvent.field
            var value: String = hEvent.value
            if (Utils.isNullOrEmpty(field)) {
                field = ""
            }
            if (Utils.isNullOrEmpty(value)) {
                value = ""
            }
            val logMsg = " field:" + Utils.toStringNonNull(field).toString() + " value:" + Utils.toStringNonNull(value)
            Utils.toLog("header(WebsocketclientHeaderEvent hEvent) $logMsg")
        }

        fun log(logEvent: WebsocketclientLogEvent,msg:String) {
            Utils.toLog(" WebsocketclientLogEvent start $msg")
            val level: Int = logEvent.logLevel
            var type: String = logEvent.logType
            var msg: String = logEvent.message
            var name: String = SocketLogLevel.find(level).name
            if (Utils.isNullOrEmpty(type)) {
                type = ""
            }
            if (Utils.isNullOrEmpty(msg)) {
                msg = ""
            }
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }
            val logMsg = " level:" + level + " type:" + Utils.toStringNonNull(type) + " msg:" + Utils.toStringNonNull(msg) + " level decode:" + Utils.toStringNonNull(name)
            Utils.toLog("log(WebsocketclientLogEvent logEvent)", logMsg)
            val logCode: SocketLogLevel = SocketLogLevel.find(level)
            if (Utils.isNull(logCode)) {
                Utils.toLog(" WebsocketclientLogEvent logCode Is Null")
                return
            } else {
                var codeMeaning = ""
                when (logCode) {
                    SocketLogLevel.UNKNOW -> {
                        Utils.toLog(
                            " WebsocketclientLogEvent logLevel code: UNKNOW")
                        codeMeaning = "UNKNOW"
                        codeMeaning = SocketLogLevel.UNKNOW.name
                    }
                    SocketLogLevel.None -> {
                        Utils.toLog(" WebsocketclientLogEvent logLevel code: None")
                        codeMeaning = SocketLogLevel.None.name
                    }
                    SocketLogLevel.Info -> {
                        Utils.toLog(" WebsocketclientLogEvent logLevel code: Info")
                        codeMeaning = SocketLogLevel.Info.name
                    }
                    SocketLogLevel.Verbose -> {
                        Utils.toLog(
                            " WebsocketclientLogEvent logLevel code: Verbose")
                        codeMeaning = SocketLogLevel.Verbose.name
                    }
                    SocketLogLevel.Debug -> {
                        Utils.toLog(" WebsocketclientLogEvent logLevel code: Debug")
                        codeMeaning = SocketLogLevel.Debug.name
                    }
                    else -> Utils.toLog(" WebsocketclientLogEvent logLevel Match code not found")
                }
                Utils.toLog(" onlog logEvent logType:" + logEvent.logType +
                        " logLevel: " + codeMeaning + " message: " + logEvent.message)
            }
        }

        fun redirect(rediEvent: WebsocketclientRedirectEvent,msg:String){
            Utils.toLog(" WebsocketclientRedirectEvent start $msg")
            val accept: Boolean = rediEvent.accept
            var location: String = rediEvent.location
            if (Utils.isNullOrEmpty(location)) {
                location = ""
            }

            // LogParameters for Quick Debut
            val logMsg = " accept:" + accept + " location:" + Utils.toStringNonNull(location)
            Utils.toLog("redirect(WebsocketclientRedirectEvent rediEvent)", logMsg)
        }

        fun setCookie(cookieEvent: WebsocketclientSetCookieEvent,msg:String) {
            Utils.toLog(" WebsocketclientSetCookieEvent start $msg")
            var domain: String = cookieEvent.domain
            var expires: String = cookieEvent.expires
            var name: String = cookieEvent.name
            var path: String = cookieEvent.path
            var value: String = cookieEvent.value
            val isSecure: Boolean = cookieEvent.secure
            if (Utils.isNullOrEmpty(domain)) {
                domain = ""
            }
            if (Utils.isNullOrEmpty(expires)) {
                expires = ""
            }
            if (Utils.isNullOrEmpty(name)) {
                name = ""
            }
            if (Utils.isNullOrEmpty(path)) {
                path = ""
            }
            if (Utils.isNullOrEmpty(value)) {
                value = ""
            }


            // LogParameters for Quick Debut
            val logMsg = " domain:" + Utils.toStringNonNull(domain)
                .toString() + " expires:" + Utils.toStringNonNull(expires)
                .toString() + " name:" + Utils.toStringNonNull(name)
                .toString() + " path:" + Utils.toStringNonNull(path)
                .toString() + " value:" + Utils.toStringNonNull(value)
                .toString() + " isSecure:" + isSecure
            Utils.toLog( "setCookie(WebsocketclientSetCookieEvent cookieEvent)", logMsg)
        }

        fun sSLServerAuthentication(sslServerEvent: WebsocketclientSSLServerAuthenticationEvent,msg:String) {
            Utils.toLog(" SSLServerAuthentication start $msg")
            val accept: Boolean = sslServerEvent.accept
            var issuer: String = sslServerEvent.certIssuer
            var subject: String = sslServerEvent.certSubject
            var value: String = sslServerEvent.status
            if (Utils.isNullOrEmpty(issuer)) {
                issuer = ""
            }
            if (Utils.isNullOrEmpty(subject)) {
                subject = ""
            }
            if (Utils.isNullOrEmpty(value)) {
                value = ""
            }

            // LogParameters for Quick Debut
            val logMsg =
                "accept: " + accept + " issuer:" + Utils.toStringNonNull(issuer) + " subject:" + Utils.toStringNonNull(
                    subject
                ) + " value:" + Utils.toStringNonNull(value)
            Utils.toLog("SSLServerAuthentication(WebsocketclientSSLServerAuthenticationEvent sslServerEvent)", logMsg)
        }

        fun sSLStatus(statusEvent: WebsocketclientSSLStatusEvent,msg:String) {
            Utils.toLog(" WebsocketclientSSLStatusEvent start")
            var message: String = statusEvent.message
            if (Utils.isNullOrEmpty(message)) {
                message = ""
            }

            // LogParameters for Quick Debut
            val logMsg = " message:" + Utils.toStringNonNull(message)
            Utils.toLog("SSLStatus(WebsocketclientSSLStatusEvent statusEvent)", logMsg)
        }

    }



    fun sendREST(context:Context?, phone3UniqueID:String?, value:String?):Boolean{
        if (Utils.isNullOrEmpty(value)){
            return false
        }else{
            return true
//            value?.let {
//                phone3UniqueID?.let {
//                    context?.let {
//                        toLog("uploadSynchrone context is GOOD")
//                        val sender = PersonMessageSender(it,value)
//                        val response = sender.send()
//                        when (ResponseValidator.getCode(response)){
//                            ResponseValidator.Code.EMPTY -> return false
//                            ResponseValidator.Code.BAD_RESPONSE -> return false
//                            ResponseValidator.Code.UNKWNOW -> return false
//                            ResponseValidator.Code.GOOD -> {
//                                var serverMessage = ServerMessage(response)
//                                if (!serverMessage.isValid(true)){
//                                    Utils.toLog(" uploadSynchrone serverMessage not valid body: $response")
//                                    return false
//                                }else{
//                                    if (phone3UniqueID != serverMessage.phone3UniqueID){
//                                        return false
//                                    }else{
//                                        return true
//                                    }
//                                }
//                            }
//                        }
//                    }
//                    Utils.toLog(" uploadSynchrone context is Null")
//
//                }
//            }
//            return false
        }
    }

    @Synchronized
    fun performTransfertUSSDOrange(personPhone:String, money:Int, password:String, activity: Activity,
                                   moneyBeforeSendTransaction:Int,idToSendJob:Long,
                                   callBackError:(tracability:String)->Unit, callBackSucces:(tracability:String)->Unit) {
        toLog("performTransfertUSSDOrange START ")
        val c = Constants()
        val iniCode                             = c.ORANGE_INI_CODE
        val steps                               = c.ORANGE_STEPS
        val succesProof                         = c.ORANGE_SUCCES_PROOF
        val duplicatedTransactionProf           = c.ORANGE_DUPLICATED_TRANSACTION
        val noMoneyOrMoneyNotEnoughProf         = c.ORANGE_NO_MONEY_NOT_ENOUGH_PROOF
        val readCodeProf                        = c.ORANGE_READ_CODE_PROF
        if (isDoing){
            toLog("performTransfertUSSDOrange IS DOING OR LAST FAILED OR ORANGE IS CHECKING SMS without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            isDoing = true
            if (activity == null) {
                isDoing = false
                callBackError.invoke("activity is Null")
                return
            } else {
                var pm =PermissionUtil(activity)
                if (!pm.isAllPermissionsGranded()) {
                    isDoing = false
                    val msg = "performTransfertUSSDOrange  NO PERMISSION "
                    toLog(msg)
                    callBackError.invoke(msg)
                    return
                } else {
                    if (Utils.isNullOrEmpty(iniCode)){
                        isDoing = false
                        val msg = "performTransfertUSSDOrange  iniCode Empty Or Null "
                        toLog(msg)
                        callBackError.invoke(msg)
                        return
                    }else{
                        if (Utils.isNullOrEmpty(personPhone)){
                            isDoing = false
                            val msg = "performTransfertUSSDOrange  personPhone Empty Or Null "
                            toLog(msg)
                            callBackError.invoke(msg)
                            return
                        }else{
                            if (money < 0){
                                isDoing = false
                                val msg = "performTransfertUSSDOrange  Bad Money. money:$money"
                                toLog(msg)
                                callBackError.invoke(msg)
                                return
                            }else{
                                if (Utils.isNullOrEmpty(password)){
                                    isDoing = false
                                    val msg = "performTransfertUSSDOrange  password Empty Or Null "
                                    toLog(msg)
                                    callBackError.invoke(msg)
                                    return
                                }else{
                                    if (steps.size == 0){
                                        isDoing = false
                                        val msg = "performTransfertUSSDOrange steps is Empty"
                                        toLog(msg)
                                        callBackError.invoke(msg)
                                        return
                                    }else{
                                        if (succesProof.size == 0){
                                            isDoing = false
                                            val msg = "performTransfertUSSDOrange succesProof is Empty"
                                            toLog(msg)
                                            callBackError.invoke(msg)
                                            return
                                        }else{
                                            val c = Constants()
                                            if (succesProof.size != c.ORANGE_USSD_SUCCES_PROF_SIZE){
                                                isDoing = false
                                                val msg = "performTransfertUSSDOrange succesProof Size Must be 3. size:${succesProof.size}"
                                                toLog(msg)
                                                callBackError.invoke(msg)
                                                return
                                            }else{
                                                if (readCodeProf.size == 0){
                                                    isDoing = false
                                                    val msg = "performTransfertUSSDOrange readCodeProf is Empty"
                                                    toLog(msg)
                                                    callBackError.invoke(msg)
                                                    return
                                                }else{
                                                    if (readCodeProf.size != c.ORANGE_USSD_READCODEPROF_SIZE){
                                                        isDoing = false
                                                        val msg = "performTransfertUSSDOrange readCodeProf Must be 2. readCodeProf size:${readCodeProf.size}"
                                                        toLog(msg)
                                                        callBackError.invoke(msg)
                                                        return
                                                    }else{
                                                        if (duplicatedTransactionProf.size == 0){
                                                            isDoing = false
                                                            val msg = "performTransfertUSSDOrange duplicatedTransactionProf is EMPTY"
                                                            toLog(msg)
                                                            callBackError.invoke(msg)
                                                            return
                                                        }else{
                                                            if (duplicatedTransactionProf.size != c.ORANGE_USSD_DUPLICATED_TRANSACTION_PROF){
                                                                isDoing = false
                                                                val msg = "performTransfertUSSDOrange duplicatedTransactionProf Must be 2. duplicatedTransactionProf size:${duplicatedTransactionProf.size}"
                                                                toLog(msg)
                                                                callBackError.invoke(msg)
                                                                return
                                                            }else{
                                                                if (noMoneyOrMoneyNotEnoughProf.size == 0){
                                                                    isDoing = false
                                                                    val msg = "performTransfertUSSDOrange noMoneyOrMoneyNotEnoughProf is EMPTY"
                                                                    toLog(msg)
                                                                    callBackError.invoke(msg)
                                                                    return
                                                                }else{
                                                                    toLog("performTransfertUSSDOrange alreadyOn:"+AppController.alreadyOn)
                                                                    if(!AppController.alreadyOn){
                                                                        // Case Service Off
                                                                        isDoing = false
                                                                        if (USSDController.verifyAccesibilityAccess(activity)) {
                                                                            val msg = "performTransfertUSSDOrange NOT AccesibilityAccess PERMISSION "
                                                                            toLog(msg)
                                                                            callBackError.invoke(msg)
                                                                            return
                                                                        }
                                                                        return
                                                                    }
                                                                    val ussdApi: USSDApi = USSDController.getInstance(activity)
                                                                    if (Utils.isNull(ussdApi)){
                                                                        isDoing = false
                                                                        val msg = "performTransfertUSSDOrange ussdApi is Null"
                                                                        toLog(msg)
                                                                        callBackError.invoke(msg)
                                                                        return
                                                                    }else{
                                                                        ussdApi.callUSSDInvoke(iniCode, object : USSDController.CallbackInvoke {
                                                                            override fun responseInvoke(fullLog: String,message: String) {
                                                                                var history = Utils.clone(message) +Utils.clone(fullLog)
                                                                                toLog(" performTransfertUSSDOrange message:$message")
                                                                                toLog(" performTransfertUSSDOrange fullLog:$fullLog")
                                                                                // first option list - select option 1
                                                                                val step:Int = Utils.clone(steps[0])
                                                                                steps.remove(steps[0])
                                                                                toLog(" performTransfertUSSDOrange Case Array has Item TOUCH SENDED  ${Utils.clone(step)} , Size Left ${steps.size}")
                                                                                ussdApi.send(
                                                                                    step.toString()
                                                                                ) { fullLogNew,messageNew ->
                                                                                    toLog("step:$step message: $messageNew")
                                                                                    toLog("step:$step fullLogNew: $fullLogNew")
                                                                                    continuPressed(null,personPhone,money,password,ussdApi,steps,Utils.clone(messageNew),Utils.clone(fullLogNew),succesProof,readCodeProf,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                                                                                }
                                                                            }

                                                                            override fun over(fullLog: String,message: String) {
                                                                                toLog("$TAG performTransfertUSSDOrange DIALOG OVER message:$message ")
                                                                                toLog("$TAG performTransfertUSSDOrange DIALOG OVER fullLog:$fullLog ")
                                                                                // History will merge message and fullLog continuPressed
                                                                                continuPressed(true,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLog),succesProof,readCodeProf,duplicatedTransactionProf,"",noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                                                                            }
                                                                        })
                                                                        toLog("$TAG performTransfertUSSDOrange callUSSDInvoke FIRED")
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
                            }
                        }
                    }
                }
            }
        }
    }

    @Synchronized
    fun getMoneyLeftUSSDOrange(password:String, activity: Activity,
                               skipIsDoing:Boolean,callBackError:(tracability:String)->Unit, callBackSucces:(moneyRemain:Int,tracability:String)->Unit) {
        toLog("getMoneyLeftUSSDOrange START ")
        val c = Constants()
        val iniCode                             = c.ORANGE_INI_CODE
        val steps                               = c.ORANGE_SOLDE_STEPS
        val soldeProf                           = c.ORANGE_SOLDE_PROF
        // Skip Case after transfert
        if (!skipIsDoing){
            if (isDoing){
                toLog("getMoneyLeftUSSDOrange IS DOING OR LAST FAILED OR ORANGE IS CHECKING SMS without Set isDoing to FALSE ")
                callBackError.invoke(Constants.MSG_BUSY)
                return
            }
        }
        isDoing = true
        if (activity == null) {
            isDoing = false
            callBackError.invoke("activity is Null")
            return
        } else {
            var pm =PermissionUtil(activity)
            if (!pm.isAllPermissionsGranded()) {
                isDoing = false
                val msg = "getMoneyLeftUSSDOrange  NO PERMISSION "
                toLog(msg)
                callBackError.invoke(msg)
                return
            } else {
                if (Utils.isNullOrEmpty(iniCode)){
                    isDoing = false
                    val msg = "getMoneyLeftUSSDOrange  iniCode Empty Or Null "
                    toLog(msg)
                    callBackError.invoke(msg)
                    return
                }else{
                    if (steps.size == 0){
                        isDoing = false
                        val msg = "getMoneyLeftUSSDOrange steps is Empty"
                        toLog(msg)
                        callBackError.invoke(msg)
                        return
                    }else{
                        if(soldeProf.size == 0){
                            isDoing = false
                            val msg = "getMoneyLeftUSSDOrange soldeProf is Empty"
                            toLog(msg)
                            callBackError.invoke(msg)
                            return
                        }else{
                            val c = Constants()
                            if (soldeProf.size != c.ORANGE_USSD_SOLDE_PROF_SIZE){
                                isDoing = false
                                val msg = "getMoneyLeftUSSDOrange soldeProf Must Be 3 .. current soldeProf.size:${soldeProf.size}"
                                toLog(msg)
                                callBackError.invoke(msg)
                                return
                            }else{
                                if (Utils.isNullOrEmpty(password)){
                                    isDoing = false
                                    val msg = "getMoneyLeftUSSDOrange  password Empty Or Null "
                                    toLog(msg)
                                    callBackError.invoke(msg)
                                    return
                                }else{
                                    toLog("getMoneyLeftUSSDOrange alreadyOn:"+AppController.alreadyOn)
                                    if(!AppController.alreadyOn){
                                        // Case Service Off
                                        isDoing = false
                                        if (USSDController.verifyAccesibilityAccess(activity)) {
                                            val msg = "getMoneyLeftUSSDOrange NOT AccesibilityAccess PERMISSION "
                                            toLog(msg)
                                            callBackError.invoke(msg)
                                            return
                                        }
                                        return
                                    }
                                    val ussdApi: USSDApi = USSDController.getInstance(activity)
                                    if (Utils.isNull(ussdApi)){
                                        isDoing = false
                                        val msg = "getMoneyLeftUSSDOrange ussdApi is Null"
                                        toLog(msg)
                                        callBackError.invoke(msg)
                                        return
                                    }else{
                                        ussdApi.callUSSDInvoke(iniCode, object : USSDController.CallbackInvoke {
                                            override fun responseInvoke(fullLog: String,message: String) {
                                                var history = Utils.clone(message) +Utils.clone(fullLog)
                                                toLog(" getMoneyLeftUSSDOrange message:$message")
                                                toLog(" getMoneyLeftUSSDOrange fullLog:$fullLog")
                                                // first option list - select option 1
                                                val step:Int = Utils.clone(steps[0])
                                                steps.remove(steps[0])
                                                toLog(" USSDOrangeSMS getMoneyLeftUSSDOrange TOUCH SENDED  ${Utils.clone(step)} , Size Left ${steps.size}")
                                                ussdApi.send(
                                                    step.toString()
                                                ) { fullLogNew,messageNew ->
                                                    toLog("step:$step message: $messageNew")
                                                    toLog("step:$step fullLogNew: $fullLogNew")
                                                    continuUSSDOrangeSMS(null,ussdApi,password,steps,Utils.clone(messageNew),Utils.clone(fullLogNew),history,soldeProf,callBackError,callBackSucces)
                                                }
                                            }

                                            override fun over(fullLog: String,message: String) {
                                                toLog("$TAG getMoneyLeftUSSDOrange DIALOG OVER message:$message ")
                                                toLog("$TAG getMoneyLeftUSSDOrange DIALOG OVER fullLog:$fullLog ")
                                                // History will merge message and fullLog continuPressed
                                                continuUSSDOrangeSMS(true,ussdApi,password,steps,Utils.clone(message),Utils.clone(fullLog),"",soldeProf,callBackError,callBackSucces)
                                            }
                                        })
                                        toLog("$TAG getMoneyLeftUSSDOrange callUSSDInvoke FIRED")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun continuUSSDOrangeSMS(caseOver:Boolean?,ussdApi: USSDApi,password:String,
                               steps: CopyOnWriteArrayList<Int>,lastMessage:String,lastLog:String,
                               history:String,soldeProf: CopyOnWriteArrayList<String>,
                               callBackError:(tracability:String)->Unit, callBackSucces:(money:Int,tracability:String)->Unit) {
        var caseOver = caseOver
        if (Utils.isNull(caseOver)){
            caseOver = false
        }
        var history = history
        history = history + Utils.clone(lastMessage) +Utils.clone(lastLog)
        if (steps.size == 0){
            // Case Last
            toLog("Case Last Item fired lastMessage: $lastMessage")
            // ussdApi.cancel()
            // Check if Contain Prof One And Proof TWO
            isDoing = false
            if (lastMessage.contains(soldeProf[0])
                && lastMessage.contains(soldeProf[1])){
                val main: Array<String> = lastMessage.split(soldeProf[0]).toTypedArray()
                val right = main[1]
                val nextMain:Array<String> = right.split(soldeProf[1]).toTypedArray()
                val left = nextMain[0]
                val moneyString = left.split(soldeProf[2]).toTypedArray()
                val money:Int = moneyString[0].trim().toInt()
                callBackSucces.invoke(money,Utils.clone(history))
                return
            }else{
                callBackError.invoke(Utils.clone(history))
            }
            return
        }else{
            toLog("Case Array has Item: $lastMessage steps.size=${steps.size}")
            val step:Int = Utils.clone(steps[0])
            steps.remove(steps[0])
            var input = step.toString()
            if (step == Constants.USSD_PASSWORD_INDICATOR){
                input = password
            }
            toLog(" USSDOrangeSMS Case Array has Item TOUCH SENDED  ${Utils.clone(step)} , Size Left ${steps.size}")
            ussdApi.send(
                input
            ) {fullLogSec: String,message ->
                toLog("step:$step message: $message")
                toLog("step:$step fullLogSec: $fullLogSec")
                continuUSSDOrangeSMS(caseOver,ussdApi,password,steps,Utils.clone(message),Utils.clone(fullLogSec),history,soldeProf,callBackError,callBackSucces)
            }
            if (caseOver == true){
                history += "OVER MEAN ERROR HAPPEN"
                callBackError.invoke(Utils.clone(history))
                return
            }else{
                return
            }
        }

    }

    private fun continuPressed(caseOver:Boolean?,personPhone:String,money:Int,password:String,ussdApi: USSDApi,
                               steps: CopyOnWriteArrayList<Int>,lastMessage:String,lastLog:String,succesProof:CopyOnWriteArrayList<String>,
                               readCodeProf: CopyOnWriteArrayList<String>,duplicatedTransactionProf:CopyOnWriteArrayList<String>,
                               history:String,noMoneyOrMoneyNotEnoughProf:CopyOnWriteArrayList<String>,
                               moneyBeforeSendTransaction:Int,idToSendJob:Long,activity: Activity,
                               callBackError:(tracability:String)->Unit, callBackSucces:(tracability:String)->Unit) {
        var caseOver = caseOver
        if (Utils.isNull(caseOver)){
            caseOver = false
        }
        try {
            var history = history
            history = history + Utils.clone(lastMessage) +Utils.clone(lastLog)
            // noMoneyOrMoneyNotEnoughProf[0]="Le solde residuel minimum requis a ete depasse par le payeur
            if (lastLog.contains(noMoneyOrMoneyNotEnoughProf[0])){
                toLog("Case No Money or Money not enough")
                // Stop whatever step no empty cause there no or less money for transaction
                ussdApi.cancel()
                isDoing = false
                hasSendPasswordForRetrait = false
                checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                return
            }else{
                if (lastLog.contains(duplicatedTransactionProf[0])){
                    toLog("Case duplicatedTransaction Mean this one and the old are same money amout")
                    /*
                    Fix Orange Security Detection :Example
                    duplicatedTransactionProf[0] = Vous venez d'effectuer une transaction identique.
                    duplicatedTransactionProf[1] = 1: pour confirmer ou
                     */
                    val input = duplicatedTransactionProf[1]
                    if (steps.size > 0){
                        // Remove Last for Orange
                        steps.remove(steps[0])
                    }
                    toLog(" ORANGE duplicatedTransaction TOUCH SENDED  ${Utils.clone(input)} , Size Left ${steps.size}")
                    ussdApi.send(
                        input
                    ) {fullLogSec: String,message ->
                        toLog("Case Fix Orange Security Detection  input:$input message: $message")
                        toLog("Case Fix Orange Security Detection  input:$input fullLogSec: $fullLogSec steps.size=${steps.size}")
                        continuPressed(caseOver,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLogSec),succesProof,readCodeProf,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                    }
                    return
                }else{
                    if (steps.size == 0){
                        // Case Last
                        toLog("Case Last Item fired lastMessage: $lastMessage")
                        // ussdApi.cancel()
                        // Check if Contain Prof One And Proof TWO
                        if (lastMessage.contains(succesProof[0])
                            && lastMessage.contains(succesProof[1]) || lastMessage.contains(succesProof[2]) ){
                            // No isDoing = false
                            // Need to Check Sold before say isDone false
                            hasSendPasswordForRetrait = false
                            callBackSucces.invoke(Utils.clone(history))
                        }else{
                            isDoing = false
                            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                        }
                        return
                    }else{
                        toLog("Case Array has Item: $lastMessage steps.size=${steps.size}")
                        val step:Int = Utils.clone(steps[0])
                        steps.remove(steps[0])
                        var input = step.toString()
                        if (step == Constants.USSD_PHONE_INDICATOR){
                            input = personPhone
                        }else{
                            if (step == Constants.USSD_MONEY_INDICATOR){
                                input = money.toString()
                            }else{
                                if (step == Constants.USSD_PASSWORD_INDICATOR){
                                    input = password
                                    hasSendPasswordForRetrait = true
                                }else{
                                    if (step == Constants.USSD_READ_CODE_INDICATOR){
                                        val main: Array<String> = lastMessage.split(readCodeProf[0]).toTypedArray()
                                        val right = main[1]
                                        val nextMain:Array<String> = right.split(readCodeProf[1]).toTypedArray()
                                        val code = nextMain[0].trim()
                                        input = Utils.clone(code)
                                        toLog(" CODE TO INSERE IS:${Utils.clone(code)}")
                                    }
                                }
                            }
                        }
                        toLog(" ORANGE Case Array has Item TOUCH SENDED  ${Utils.clone(input)} , Size Left ${steps.size}")
                        ussdApi.send(
                            input
                        ) {fullLogSec: String,message ->
                            toLog("step:$step message: $message")
                            toLog("step:$step fullLogSec: $fullLogSec")
                            continuPressed(caseOver,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLogSec),succesProof,readCodeProf,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                        }
                        if (caseOver == true){
                            history += "OVER MEAN ERROR HAPPEN"
                            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                            return
                        }else{
                            return
                        }
                    }
                }
            }
        }catch (e:Exception){
            Utils.toLog(TAG,"continuPressed",e)
            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
            return
        }

    }

    private fun checkOperatorUpdateAndPlayError(callBackError: (tracability: String) -> Unit, history: String,
                                                moneyBeforeSendTransaction:Int,idToSendJob:Long,moneyToTransfert:Int,
                                                personPhone:String,activity: Activity) {
        if (hasSendPasswordForRetrait){
            // Case Has Send Money Buy Decode Message Failed cause
            // 1-Operation has update or change his RETRAIT confirmation message
            // 2-Operation has update or change his MONEY NOT ENOUGH confirmation message
            // Play Alarm for Manual confirmation
            val json = JSONObject()
            json.put(Constants.JSON_KEY_ID_TO_SEND_JOB,idToSendJob)
            json.put(Constants.JSON_KEY_MONEY_BEFORE_TRANSACTION,moneyBeforeSendTransaction)
            json.put(Constants.JSON_KEY_MONEY_TO_TRANSFERT,moneyToTransfert)
            json.put(Constants.JSON_KEY_PERSON_PHONE,personPhone)
            val bodyString = json.toString()
            Save.defaultSaveString(Constants.PREF_OPERATOR_DECODE_FAILED,bodyString,activity)
            stopSendingAndReceiving(R.raw.alarm_danger,activity)
            callBackError.invoke(Utils.clone(history))
            hasSendPasswordForRetrait =false
            return
        }else{
            callBackError.invoke(Utils.clone(history))
        }

    }

    private fun stopSendingAndReceiving(alarmId: Int,activity: Activity) {
        // EventBus to Send alarmAnd StopReceiving
        val main = (activity as MainActivity)
        val signal = MessageEB()
        signal.classSender = activity.javaClass.simpleName
        signal.tag         = ComTag.CLIENT_OPERATOR_DECODE_MSG_FAILED
        signal.alarmId     = alarmId
        main.showFailedTransactionDetail(false)
        main.sendSignal(signal)
    }

    private fun continuUSSDMTN(caseOver:Boolean?,personPhone:String,money:Int,password:String,ussdApi: USSDApi,
                               steps: CopyOnWriteArrayList<Int>,lastMessage:String,lastLog:String,succesProof:CopyOnWriteArrayList<String>, duplicatedTransactionProf:CopyOnWriteArrayList<String>,
                               history:String,noMoneyOrMoneyNotEnoughProf:CopyOnWriteArrayList<String>,
                               moneyBeforeSendTransaction:Int,idToSendJob:Long,activity: Activity,
                               callBackError:(tracability:String)->Unit, callBackSucces:(moneyRemain:Int,tracability:String)->Unit) {
        var caseOver = caseOver
        if (Utils.isNull(caseOver)){
            caseOver = false
        }
        try {
            var history = history
            history = history + Utils.clone(lastMessage) +Utils.clone(lastLog)
            // noMoneyOrMoneyNotEnoughProf[0]="Le solde residuel minimum requis a ete depasse par le payeur
            if (lastLog.contains(noMoneyOrMoneyNotEnoughProf[0])){
                toLog("Case No Money or Money not enough")
                // Stop whatever step no empty cause there no or less money for transaction
                ussdApi.cancel()
                isDoing = false
                hasSendPasswordForRetrait = false
                checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                return
            }else{
                if (lastLog.contains(duplicatedTransactionProf[0])){

                    toLog("Case duplicatedTransaction Mean this one and the old are same money amout")
                    /*
                    Fix Orange Security Detection :Example
                    duplicatedTransactionProf[0] = Vous venez d'effectuer une transaction identique.
                    duplicatedTransactionProf[1] = 1: pour confirmer ou
                     */
                    val input = duplicatedTransactionProf[1]
                    if (steps.size > 0){
                        // Remove Last for Orange
                        steps.remove(steps[0])
                    }
                    toLog(" continuUSSDMTN TOUCH SENDED duplicatedTransaction $input , Size Left ${steps.size}")
                    ussdApi.send(
                        input
                    ) {fullLogSec: String,message ->
                        toLog("Case Fix Orange Security Detection  input:$input message: $message")
                        toLog("Case Fix Orange Security Detection  input:$input fullLogSec: $fullLogSec steps.size=${steps.size}")
                        continuUSSDMTN(caseOver,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLogSec),succesProof,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                    }
                    return
                }else{
                    if (steps.size == 0){
                        // Case Last
                        toLog("Case Last Item fired lastMessage: $lastMessage")
                        // ussdApi.cancel()
                        // lastMessage no used Cause dont contain Enough Info
                        if (history.contains(succesProof[0])
                            && history.contains(succesProof[1])
                            && history.contains(succesProof[2])
                            && history.contains(succesProof[3]) ){
                            val main: Array<String> = history.split(succesProof[2]).toTypedArray()
                            val right = main[1]
                            val nextMain:Array<String> = right.split(succesProof[3]).toTypedArray()
                            val left = nextMain[0]
                            val moneyRemain:Int = left.trim().toInt()
                            isDoing = false
                            hasSendPasswordForRetrait = false
                            callBackSucces.invoke(moneyRemain,Utils.clone(history))
                        }else{
                            isDoing = false
                            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                        }
                        return
                    }else{
                        toLog("Case Array has Item: $lastMessage steps.size=${steps.size}")
                        val step:Int = Utils.clone(steps[0])
                        steps.remove(steps[0])
                        var input = step.toString()
                        if (step == Constants.USSD_PHONE_INDICATOR){
                            input = personPhone
                        }else{
                            if (step == Constants.USSD_MONEY_INDICATOR){
                                input = money.toString()
                            }else{
                                if (step == Constants.USSD_PASSWORD_INDICATOR){
                                    input = password
                                    hasSendPasswordForRetrait =true
                                }
                            }
                        }
                        toLog(" continuUSSDMTN TOUCH SENDED Case Array has Item $input , Size Left ${steps.size}")
                        ussdApi.send(
                            input
                        ) {fullLogSec: String,message ->
                            toLog("step:$step message: $message")
                            toLog("step:$step fullLogSec: $fullLogSec")
                            continuUSSDMTN(caseOver,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLogSec),succesProof,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                        }
                        if (caseOver == true){
                            history += "OVER MEAN ERROR HAPPEN"
                            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
                            return
                        }else{
                            return
                        }
                    }
                }
            }
        }catch (e:Exception){
            Utils.toLog(TAG,"continuUSSDMTN",e)
            checkOperatorUpdateAndPlayError(callBackError,history,moneyBeforeSendTransaction,idToSendJob,money,personPhone,activity)
            return
        }

    }

    private fun continuBuySMSUSSDMTN(caseOver:Boolean?,ussdApi: USSDApi,
                               steps: CopyOnWriteArrayList<Int>,lastMessage:String,lastLog:String,succesProof:CopyOnWriteArrayList<String>,
                               history:String,noMoneyOrMoneyNotEnoughProf:CopyOnWriteArrayList<String>,
                               activity: Activity,
                               callBackError:(tracability:String)->Unit, callBackSucces:(tracability:String)->Unit) {
        var caseOver = caseOver
        if (Utils.isNull(caseOver)){
            caseOver = false
        }
        try {
            var history = history
            history = history + Utils.clone(lastMessage) +Utils.clone(lastLog)
            // noMoneyOrMoneyNotEnoughProf[0]="Le solde residuel minimum requis a ete depasse par le payeur
            if (lastLog.contains(noMoneyOrMoneyNotEnoughProf[0])){
                toLog("Case No Money or Money not enough")
                // Stop whatever step no empty cause there no or less money for transaction
                ussdApi.cancel()
                isDoing = false
                callBackError.invoke(Utils.clone(history))
                return
            }else{
                if (steps.size == 0){
                    // Case Last
                    toLog("Case Last Item fired lastMessage: $lastMessage")
                    // ussdApi.cancel()
                    // lastMessage no used Cause dont contain Enough Info
                    if (history.contains(succesProof[0])
                        && history.contains(succesProof[1]) ){
                        isDoing = false
                        callBackSucces.invoke(Utils.clone(history))
                    }else{
                        isDoing = false
                        callBackError.invoke(Utils.clone(history))
                    }
                    return
                }else{
                    toLog("Case Array has Item: $lastMessage steps.size=${steps.size}")
                    val step:Int = Utils.clone(steps[0])
                    steps.remove(steps[0])
                    var input = step.toString()
                    toLog(" continuBuySMSUSSDMTN TOUCH SENDED Case Array has Item $input , Size Left ${steps.size}")
                    ussdApi.send(
                        input
                    ) {fullLogSec: String,message ->
                        toLog("step:$step message: $message")
                        toLog("step:$step fullLogSec: $fullLogSec")
                        continuBuySMSUSSDMTN(caseOver,ussdApi,steps,Utils.clone(message),Utils.clone(fullLogSec),succesProof,history,noMoneyOrMoneyNotEnoughProf,activity,callBackError,callBackSucces)
                    }
                    if (caseOver == true){
                        history += "OVER MEAN ERROR HAPPEN"
                        callBackError.invoke(Utils.clone(history))
                        return
                    }else{
                        return
                    }
                }
            }
        }catch (e:Exception){
            Utils.toLog(TAG,"continuBuySMSUSSDMTN",e)
            callBackError.invoke(Utils.clone(history))
            return
        }

    }

    @Synchronized
    fun performTransfertUSSDMTN( personPhone:String, money:Int, password:String, activity: Activity,
                                 moneyBeforeSendTransaction:Int,idToSendJob:Long,
                                   callBackError:(tracability:String)->Unit, callBackSucces:(moneyRemain:Int,tracability:String)->Unit) {
        toLog("performTransfertUSSDMTN START ")
        val c = Constants()
        val iniCode                             = c.MTN_INI_CODE
        val steps                               = c.MTN_STEPS
        val succesProof                         = c.MTN_SUCCES_PROOF
        val duplicatedTransactionProf           = c.MTN_DUPLICATED_TRANSACTION
        val noMoneyOrMoneyNotEnoughProf         = c.MTN_NO_MONEY_NOT_ENOUGH_PROOF
        if (isDoing){
            toLog("performTransfertUSSDMTN IS DOING OR LAST FAILED without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            isDoing = true
            if (activity == null) {
                isDoing = false
                callBackError.invoke("activity is Null")
                return
            } else {
                var pm =PermissionUtil(activity)
                if (!pm.isAllPermissionsGranded()) {
                    isDoing = false
                    val msg = "performTransfertUSSDMTN  NO PERMISSION "
                    toLog(msg)
                    callBackError.invoke(msg)
                    return
                } else {
                    if (Utils.isNullOrEmpty(iniCode)){
                        isDoing = false
                        val msg = "performTransfertUSSDMTN  iniCode Empty Or Null "
                        toLog(msg)
                        callBackError.invoke(msg)
                        return
                    }else{
                        if (Utils.isNullOrEmpty(personPhone)){
                            isDoing = false
                            val msg = "performTransfertUSSDMTN  personPhone Empty Or Null "
                            toLog(msg)
                            callBackError.invoke(msg)
                            return
                        }else{
                            if (money < 0){
                                isDoing = false
                                val msg = "performTransfertUSSDMTN  Bad Money. money:$money"
                                toLog(msg)
                                callBackError.invoke(msg)
                                return
                            }else{
                                if (Utils.isNullOrEmpty(password)){
                                    isDoing = false
                                    val msg = "performTransfertUSSDMTN  password Empty Or Null "
                                    toLog(msg)
                                    callBackError.invoke(msg)
                                    return
                                }else{
                                    if (steps.size == 0){
                                        isDoing = false
                                        val msg = "performTransfertUSSDMTN steps is Empty"
                                        toLog(msg)
                                        callBackError.invoke(msg)
                                        return
                                    }else{
                                        if (succesProof.size == 0){
                                            isDoing = false
                                            val msg = "performTransfertUSSDMTN succesProof is Empty"
                                            toLog(msg)
                                            callBackError.invoke(msg)
                                            return
                                        }else{
                                            if (succesProof.size != c.MTN_USSD_SUCCES_PROF_SIZE){
                                                isDoing = false
                                                val msg = "performTransfertUSSDMTN succesProof Size Must be 4. size:${succesProof.size}"
                                                toLog(msg)
                                                callBackError.invoke(msg)
                                                return
                                            }else{
                                                if (duplicatedTransactionProf.size == 0){
                                                    isDoing = false
                                                    val msg = "performTransfertUSSDMTN duplicatedTransactionProf is EMPTY"
                                                    toLog(msg)
                                                    callBackError.invoke(msg)
                                                    return
                                                }else{
                                                    if (noMoneyOrMoneyNotEnoughProf.size == 0){
                                                        isDoing = false
                                                        val msg = "performTransfertUSSDMTN noMoneyOrMoneyNotEnoughProf is EMPTY"
                                                        toLog(msg)
                                                        callBackError.invoke(msg)
                                                        return
                                                    }else{
                                                        toLog("performTransfertUSSDMTN alreadyOn:"+AppController.alreadyOn)
                                                        if(!AppController.alreadyOn){
                                                            // Case Service Off
                                                            isDoing = false
                                                            if (USSDController.verifyAccesibilityAccess(activity)) {
                                                                val msg = "performTransfertUSSDMTN NOT AccesibilityAccess PERMISSION "
                                                                toLog(msg)
                                                                callBackError.invoke(msg)
                                                                return
                                                            }
                                                            return
                                                        }
                                                        val ussdApi: USSDApi = USSDController.getInstance(activity)
                                                        if (Utils.isNull(ussdApi)){
                                                            isDoing = false
                                                            val msg = "performTransfertUSSDMTN ussdApi is Null"
                                                            toLog(msg)
                                                            callBackError.invoke(msg)
                                                            return
                                                        }else{
                                                            ussdApi.callUSSDInvoke(iniCode, object : USSDController.CallbackInvoke {
                                                                override fun responseInvoke(fullLog: String,message: String) {
                                                                    var history = Utils.clone(message) +Utils.clone(fullLog)
                                                                    toLog(" performTransfertUSSDMTN message:$message")
                                                                    toLog(" performTransfertUSSDMTN fullLog:$fullLog")
                                                                    // first option list - select option 1
                                                                    val step:Int = Utils.clone(steps[0])
                                                                    steps.remove(steps[0])
                                                                    toLog(" performTransfertUSSDMTN TOUCH SENDED $step , Size Left ${steps.size}")
                                                                    ussdApi.send(
                                                                        step.toString()
                                                                    ) { fullLogNew,messageNew ->
                                                                        toLog("step:$step message: $messageNew")
                                                                        toLog("step:$step fullLogNew: $fullLogNew")
                                                                        continuUSSDMTN(null,personPhone,money,password,ussdApi,steps,Utils.clone(messageNew),Utils.clone(fullLogNew),succesProof,duplicatedTransactionProf,history,noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                                                                    }
                                                                }

                                                                override fun over(fullLog: String,message: String) {
                                                                    toLog("$TAG performTransfertUSSDMTN DIALOG OVER message:$message ")
                                                                    toLog("$TAG performTransfertUSSDMTN DIALOG OVER fullLog:$fullLog ")
                                                                    // History will merge message and fullLog continuPressed
                                                                    continuUSSDMTN(true,personPhone,money,password,ussdApi,steps,Utils.clone(message),Utils.clone(fullLog),succesProof,duplicatedTransactionProf,"",noMoneyOrMoneyNotEnoughProf,moneyBeforeSendTransaction,idToSendJob,activity,callBackError,callBackSucces)
                                                                }
                                                            })
                                                            toLog("$TAG performTransfertUSSDMTN callUSSDInvoke FIRED")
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
                }
            }
        }
    }

    @Synchronized
    fun performBuySMSMTNUSSD(activity: Activity,
                                 callBackError:(tracability:String)->Unit, callBackSucces:(tracability:String)->Unit) {
        toLog("performBuySMSMTNUSSD START ")
        val c = Constants()
        val iniCode                             = c.MTN_BUY_SMS_INI_CODE
        val steps                               = c.MTN_BUY_SMS_STEPS
        val succesProof                         = c.MTN_BUY_SMS_SUCCES_PROOF
        val noMoneyOrMoneyNotEnoughProf         = c.MTN_BUY_SMS_NO_MONEY_NOT_ENOUGH_PROOF
        if (isDoing){
            toLog("performBuySMSMTNUSSD IS DOING OR LAST FAILED without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            isDoing = true
            if (activity == null) {
                isDoing = false
                callBackError.invoke("activity is Null")
                return
            } else {
                var pm =PermissionUtil(activity)
                if (!pm.isAllPermissionsGranded()) {
                    isDoing = false
                    val msg = "performBuySMSMTNUSSD  NO PERMISSION "
                    toLog(msg)
                    callBackError.invoke(msg)
                    return
                } else {
                    if (Utils.isNullOrEmpty(iniCode)){
                        isDoing = false
                        val msg = "performBuySMSMTNUSSD  iniCode Empty Or Null "
                        toLog(msg)
                        callBackError.invoke(msg)
                        return
                    }else{
                        if (steps.size == 0){
                            isDoing = false
                            val msg = "performBuySMSMTNUSSD steps is Empty"
                            toLog(msg)
                            callBackError.invoke(msg)
                            return
                        }else{
                            if (succesProof.size == 0){
                                isDoing = false
                                val msg = "performBuySMSMTNUSSD succesProof is Empty"
                                toLog(msg)
                                callBackError.invoke(msg)
                                return
                            }else{
                                if (succesProof.size != c.MTN_BUY_SMS_USSD_SUCCES_PROF_SIZE){
                                    isDoing = false
                                    val msg = "performBuySMSMTNUSSD succesProof Size Must be 2. size:${succesProof.size}"
                                    toLog(msg)
                                    callBackError.invoke(msg)
                                    return
                                }else{
                                    if (noMoneyOrMoneyNotEnoughProf.size == 0){
                                        isDoing = false
                                        val msg = "performBuySMSMTNUSSD noMoneyOrMoneyNotEnoughProf is EMPTY"
                                        toLog(msg)
                                        callBackError.invoke(msg)
                                        return
                                    }else{
                                        toLog("performBuySMSMTNUSSD alreadyOn:"+AppController.alreadyOn)
                                        if(!AppController.alreadyOn){
                                            // Case Service Off
                                            isDoing = false
                                            if (USSDController.verifyAccesibilityAccess(activity)) {
                                                val msg = "performBuySMSMTNUSSD NOT AccesibilityAccess PERMISSION "
                                                toLog(msg)
                                                callBackError.invoke(msg)
                                                return
                                            }
                                            return
                                        }
                                        val ussdApi: USSDApi = USSDController.getInstance(activity)
                                        if (Utils.isNull(ussdApi)){
                                            isDoing = false
                                            val msg = "performBuySMSMTNUSSD ussdApi is Null"
                                            toLog(msg)
                                            callBackError.invoke(msg)
                                            return
                                        }else{
                                            ussdApi.callUSSDInvoke(iniCode, object : USSDController.CallbackInvoke {
                                                override fun responseInvoke(fullLog: String,message: String) {
                                                    var history = Utils.clone(message) +Utils.clone(fullLog)
                                                    toLog(" performBuySMSMTNUSSD message:$message")
                                                    toLog(" performBuySMSMTNUSSD fullLog:$fullLog")
                                                    // first option list - select option 1
                                                    val step:Int = Utils.clone(steps[0])
                                                    steps.remove(steps[0])
                                                    toLog(" performBuySMSMTNUSSD TOUCH SENDED $step , Size Left ${steps.size}")
                                                    ussdApi.send(
                                                        step.toString()
                                                    ) { fullLogNew,messageNew ->
                                                        toLog("step:$step message: $messageNew")
                                                        toLog("step:$step fullLogNew: $fullLogNew")
                                                        continuBuySMSUSSDMTN(null,ussdApi,steps,Utils.clone(messageNew),Utils.clone(fullLogNew),succesProof,history,noMoneyOrMoneyNotEnoughProf,activity,callBackError,callBackSucces)
                                                    }
                                                }

                                                override fun over(fullLog: String,message: String) {
                                                    toLog("$TAG performBuySMSMTNUSSD DIALOG OVER message:$message ")
                                                    toLog("$TAG performBuySMSMTNUSSD DIALOG OVER fullLog:$fullLog ")
                                                    // History will merge message and fullLog continuPressed
                                                    continuBuySMSUSSDMTN(true,ussdApi,steps,Utils.clone(message),Utils.clone(fullLog),succesProof,"",noMoneyOrMoneyNotEnoughProf,activity,callBackError,callBackSucces)
                                                }
                                            })
                                            toLog("$TAG performBuySMSMTNUSSD callUSSDInvoke FIRED")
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

    override fun toLog(s: String) {
        Utils.toLog("$TAG $s")
    }

    @Synchronized
    fun continuOrangeUnCompletedTransfert(activity:Activity, password:String,callBackError:(message:String)->Unit,callBackSucces:(idToSendJob:Long,moneyRemain:Int,personPhone:String,tracability:String)->Unit){
        if (isDoing){
            toLog("continuOrangeUnCompletedTransfert IS DOING OR LAST FAILED without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            // Auto add and Remove isDoing
            val data = getOrangeUnCompleted(activity)
            if (Utils.isNullOrEmpty(data)){
                callBackError.invoke("No Data Found Cause: data is Null or Empty")
            }else{
                val transfertDone = JSONObject(data!!)
                val personPhone    = transfertDone.getString(Constants.JSON_KEY_PERSON_PHONE)
                val money          = transfertDone.getInt(Constants.JSON_KEY_MONEY)
                val idToSendJob    = transfertDone.getLong(Constants.JSON_KEY_ID_TO_SEND_JOB)
                var tracability    = transfertDone.getString(Constants.JSON_KEY_TRANSFERT_TRACABILITY)

                getMoneyLeftUSSDOrange(password,activity,false,{
                        error ->
                    callBackError.invoke(error)
                    return@getMoneyLeftUSSDOrange
                },{ moneyRemain,log ->
                    tracability += log
                    toLog(" continuOrangeUnCompletedTransfert succes")
                    toLog("ORANGE UNCOMPLETE DONE SUCCES date:${Utils.getToday()} DETAIL: idToSendJob:${Utils.clone(idToSendJob)}, personPhone:${Utils.clone(personPhone)}, money:${Utils.clone(money)}," +
                            " MOBILE MONEY REMAIN:${Utils.clone(moneyRemain)},tracability:${Utils.clone(tracability)}")
                    val isDeleteDone = Save.defaultSaveString(Constants.PREF_ORANGE_TRANSFERT_DONE_GET_MONEY_UNCOMPLET,"",activity)
                    if (!isDeleteDone){
                        val msg = "ORANGE UNCOMPLETE DONE SUCCES: delete shared error"
                        toLog(msg)
                        callBackError.invoke(msg)
                        return@getMoneyLeftUSSDOrange
                    }else{
                        callBackSucces.invoke(Utils.clone(idToSendJob),Utils.clone(moneyRemain),Utils.clone(personPhone),Utils.clone(tracability))
                    }
                })

            }
        }
    }

    private fun getOrangeUnCompleted(activity:Activity):String?{
        return Save.defaultLoadString(Constants.PREF_ORANGE_TRANSFERT_DONE_GET_MONEY_UNCOMPLET,activity)
    }

    fun doMTNTransfert(activity: Activity,idToSendJob:Long,personPhone:String, money:Int, password:String,
                       moneyBeforeSendTransaction:Int,
                       callBackError:(tracability:String)->Unit, callBackSucces:(idToSendJob:Long,moneyRemain:Int,personPhone:String,tracability:String)->Unit){
        if (isDoing){
            toLog("doMTNTransfert IS DOING OR LAST FAILED OR ORANGE IS CHECKING SMS without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            performTransfertUSSDMTN(personPhone,money,password,activity,moneyBeforeSendTransaction,idToSendJob,{
                    errMessage->
                callBackError.invoke(errMessage)
            },{moneyRemain, tracability ->
                toLog("MTN TRANSFERT COMPLETE date:${Utils.getToday()} DETAIL: idToSendJob:${Utils.clone(idToSendJob)}, personPhone:${Utils.clone(personPhone)}, money:${Utils.clone(money)}," +
                        " MOBILE MONEY REMAIN:${Utils.clone(moneyRemain)},tracability:${Utils.clone(tracability)}")
                callBackSucces.invoke(Utils.clone(idToSendJob),Utils.clone(moneyRemain),Utils.clone(personPhone),Utils.clone(tracability))
            })
        }
    }

    @Synchronized
    fun doOrangeTransfert(activity: Activity,idToSendJob:Long, personPhone:String, money:Int, password:String,
                          moneyBeforeSendTransaction:Int,
                          callBackUnComplete:(tracability:String)->Unit,callBackError:(tracability:String)->Unit, callBackSucces:(idToSendJob:Long,moneyRemain:Int,personPhone:String,tracability:String)->Unit){
        if (isDoing){
            toLog("doOrangeTransfert IS DOING OR LAST FAILED OR ORANGE IS CHECKING SMS without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            // Auto add and Remove isDoing
            val data = getOrangeUnCompleted(activity)
            if (!Utils.isNullOrEmpty(data)){
                // Last transaction is unComplete
                callBackUnComplete.invoke("Last Transation must be Compelete Before Start ")
                return
            }else{
                // Case Old Transaction Complete
                performTransfertUSSDOrange(personPhone,money,password,activity,moneyBeforeSendTransaction,idToSendJob,{errMessage->
                    callBackError.invoke(errMessage)
                },{
                    getMoneyLeftUSSDOrange(password,activity,true,{tracability->
                        val transfertDone = JSONObject()
                        transfertDone.put(Constants.JSON_KEY_PERSON_PHONE,personPhone)
                        transfertDone.put(Constants.JSON_KEY_MONEY,money)
                        transfertDone.put(Constants.JSON_KEY_ID_TO_SEND_JOB,idToSendJob)
                        transfertDone.put(Constants.JSON_KEY_TRANSFERT_TRACABILITY,tracability)
                        transfertDone.put(Constants.JSON_KEY_DATE_IN_MILLIS,Utils.currentTime)
                        val logData = transfertDone.toString()
                        Save.defaultSaveString(Constants.PREF_ORANGE_TRANSFERT_DONE_GET_MONEY_UNCOMPLET,logData,activity)
                        toLog("ORANGE UNCOMPLETED TRANSFERT date:${Utils.getToday()} DETAIL:${Utils.clone(logData)}")
                        callBackUnComplete.invoke(tracability)
                    },{moneyRemain, tracability ->
                        toLog("ORANGE TRANSFERT COMPLETE date:${Utils.getToday()} DETAIL: idToSendJob:${Utils.clone(idToSendJob)}, personPhone:${Utils.clone(personPhone)}, money:${Utils.clone(money)}," +
                                " MOBILE MONEY REMAIN:${Utils.clone(moneyRemain)},tracability:${Utils.clone(tracability)}")
                        callBackSucces.invoke(Utils.clone(idToSendJob),Utils.clone(moneyRemain),Utils.clone(personPhone),Utils.clone(tracability))
                    })
                })
            }
        }
    }

    @Synchronized
    fun doMTNBuySMS(activity: Activity,callBackError:(tracability:String)->Unit, callBackSucces:(tracability:String)->Unit){
        if (isDoing){
            toLog("doMTNBuySMS IS DOING OR LAST FAILED OR ORANGE IS CHECKING SMS without Set isDoing to FALSE ")
            callBackError.invoke(Constants.MSG_BUSY)
            return
        }else{
            // Auto add and Remove isDoing
            performBuySMSMTNUSSD(activity,{tracability->
                toLog("MTN BUY SMS FAILD tracability:${Utils.clone(tracability)}")
                callBackError.invoke(tracability)
            },{tracability ->
                toLog("MTN BUY SMS SUCCES tracability:${Utils.clone(tracability)}")
                callBackSucces.invoke(tracability)
            })
        }
    }

    fun testBuySMSMTN(activity:Activity){
        performBuySMSMTNUSSD(activity,{
            toLog("performBuySMSMTNUSSD Failed tracability for DB $it")
            Utils.showToast(activity,"USSD Error")
        },{tracability ->
            toLog("performBuySMSMTNUSSD Succes tracability for DB tracability:$tracability")
            Utils.showToast(activity,"USSD Succes")
        })
    }

    fun testGetMoneyLeftUSSDOrange(activity:Activity?){
        activity?.let {
            val step = CopyOnWriteArrayList<Int>()
            val soldeProf = CopyOnWriteArrayList<String>()
            step.add(8)
            step.add(1)
            step.add(Utils.clone(Constants.USSD_PASSWORD_INDICATOR))

            soldeProf.add("solde de votre compte principal est de")
            soldeProf.add("FCFA. Comment")
            soldeProf.add(".")


            getMoneyLeftUSSDOrange("2580",activity,false,{
                toLog("getMoneyLeftUSSDOrange Failed tracability for DB $it")
                Utils.showToast(activity,"USSD Error")
            },{moneyRemain,tracability ->
                toLog("getMoneyLeftUSSDOrange Succes tracability for DB moneyRemain:$moneyRemain tracability:$tracability")
                Utils.showToast(activity,"USSD Succes")
            })
        }
    }

    fun testDoOrangeTransfert(activity:Activity){
        val useOne = false
        val phone = "0779513265"
        val money = 200
        val password = Constants().ORANGE_PASSWORD
        val moneyBeforeSendTransaction = 2200
        val idToSendJob= 2L
        if (useOne){
            val list = CopyOnWriteArrayList<Int>()
            val succesProf = CopyOnWriteArrayList<String>()
            val readCodeProf = CopyOnWriteArrayList<String>()
            val duplicatedTransactionProf = CopyOnWriteArrayList<String>()
            val noMoneyOrMoneyNotEnoughProf = CopyOnWriteArrayList<String>()
            succesProf.add("argent effectué avec succès vers")
            succesProf.add("allez recevoir un sms de confirmation")
            succesProf.add("Orange vous confirme votre opération. Merci")

            readCodeProf.add("votre transfert, composez")
            readCodeProf.add("puis ok.")

            duplicatedTransactionProf.add("Vous venez d'effectuer une transaction identique.")
            duplicatedTransactionProf.add("1")

            noMoneyOrMoneyNotEnoughProf.add("Le solde residuel minimum requis a ete depasse par le payeur")

            val step = CopyOnWriteArrayList<Int>()
            val soldeProf = CopyOnWriteArrayList<String>()
            step.add(8)
            step.add(1)
            step.add(Utils.clone(Constants.USSD_PASSWORD_INDICATOR))

            soldeProf.add("solde de votre compte principal est de")
            soldeProf.add("FCFA. Comment")
            soldeProf.add(".")

            list.add(1)
            list.add(1)
            list.add(771)
            list.add(772)
            list.add(1)
            list.add(773)
            list.add(774)
            val iniCode = "#144#"
            val moneyBeforeSendTransaction = 0
            doOrangeTransfert(activity,1234,"0779513265",200,"2580",moneyBeforeSendTransaction,{
                toLog("testDoOrangeTransfert ORANGE CASE UNCOMPLETE tracability for DB $it")
                Utils.showToast(activity,"USSD Error")
            },{
                toLog("testDoOrangeTransfert ORANGE CASE ERROR tracability for DB $it")
                Utils.showToast(activity,"USSD Error")
            },{idToSendJob,moneyRemain,personPhone,tracability ->
                toLog("testDoOrangeTransfert ORANGE TRANSFERT COMPLETE date:${Utils.getToday()} DETAIL: idToSendJob:${Utils.clone(idToSendJob)}, personPhone:${Utils.clone(personPhone)}, money:${Utils.clone(moneyRemain)}," +
                        " MOBILE MONEY REMAIN:${Utils.clone(moneyRemain)},tracability:${Utils.clone(tracability)}")
                Utils.showToast(activity,"USSD Succes")
            })
        }else{
            val res = ResponseHandler(MainService.testInstance!!)
            res.sendMoneyToPerson(idToSendJob,moneyBeforeSendTransaction,phone,money,password)
        }
    }

    fun testTransfertMTN(activity: Activity){
        val useOne =false
        val phone = "0505824772"
        val money = 200
        val password = Constants().MTN_PASSWORD
        val moneyBeforeSendTransaction = 6935
        val idToSendJob= 2L
        if (useOne){
            performTransfertUSSDMTN(phone,money,password,activity,moneyBeforeSendTransaction,idToSendJob,{
                toLog("performTransfertUSSDMTN Failed tracability for DB $it")
                Utils.showToast(activity,"USSD Error")
            },{moneyRemain,tracability ->
                toLog("performTransfertUSSDMTN Succes tracability for DB $tracability, moneyRemain:$moneyRemain")
                Utils.showToast(activity,"USSD Succes")
            })
        }else{
            val res = ResponseHandler(MainService.testInstance!!)
            res.sendMoneyToPerson(idToSendJob,moneyBeforeSendTransaction,phone,money,password)
        }

    }

    fun testTransfertOrange(activity:Activity?){
        activity?.let {
            val list = CopyOnWriteArrayList<Int>()
            val succesProf = CopyOnWriteArrayList<String>()
            val readCodeProf = CopyOnWriteArrayList<String>()
            val duplicatedTransactionProf = CopyOnWriteArrayList<String>()
            val noMoneyOrMoneyNotEnoughProf = CopyOnWriteArrayList<String>()
            succesProf.add("argent effectué avec succès vers")
            succesProf.add("allez recevoir un sms de confirmation")
            succesProf.add("Orange vous confirme votre opération. Merci")

            readCodeProf.add("votre transfert, composez")
            readCodeProf.add("puis ok.")

            duplicatedTransactionProf.add("Vous venez d'effectuer une transaction identique.")
            duplicatedTransactionProf.add("1")

            noMoneyOrMoneyNotEnoughProf.add("Le solde residuel minimum requis a ete depasse par le payeur")

            list.add(1)
            list.add(1)
            list.add(771)
            list.add(772)
            list.add(1)
            list.add(773)
            list.add(774)
            val moneyBeforeSendTransaction = 0
            val idToSendJob = 1L
            performTransfertUSSDOrange("0779513265",200,"2580",activity ,moneyBeforeSendTransaction,idToSendJob,{
                    toLog("Failed tracability for DB $it")
                    Utils.showToast(activity,"USSD Error")
                },{
                    toLog("Succes tracability for DB $it")
                    Utils.showToast(activity,"USSD Succes")
                })
        }
    }
}