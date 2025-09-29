package com.centenier.roland.yamonnaie.presenters

import android.app.Service
import androidx.annotation.RawRes
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.activity.MainActivity
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.enums.Operators
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.model.MessageEB
import com.centenier.roland.yamonnaie.model.SMSResult
import com.centenier.roland.yamonnaie.model.TransfertComplete
import com.centenier.roland.yamonnaie.service.MainService
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import ipworksws.*
import java.util.concurrent.CopyOnWriteArrayList

class ResponseHandler constructor(ctx:Service):LoggerListener{
    private val TAG = this.javaClass.simpleName
    private var service: Service = ctx
    var socketClient:Websocketclient? = null

    var listener:WebsocketclientEventListener =object : WebsocketclientEventListener {
        override fun connected(event: WebsocketclientConnectedEvent?) {
            RequestSender.connected(event!!, TAG)
        }

        override fun connectionStatus(event: WebsocketclientConnectionStatusEvent?) {
            RequestSender.connectionStatus(event!!, TAG)
        }

        override fun dataIn(event: WebsocketclientDataInEvent?) {
            RequestSender.dataIn(service,event!!, TAG, {
                stopSendingAndReceiving(null,R.raw.alarm_error_happen)
            },{date ->
                // Server SMS Expired
                ringExpireAlarm(date)
            },{date,smsCountRemain ->
              // Server need Buy SMS
              buySMS(date,smsCountRemain)

            },{
              // Server Agreed to Start Send SMS
                ConfigManager.isRetraitPhone = false // Mean Dedicated to SEND SMS Only
                saidImFreeForNext()
            },{idToSendJob,personPhone, body ->
                sendSMSToPerson(idToSendJob,personPhone,body)
            },{
                // Server Response Ready to Receive
                // Resume Sending TransfertComplete Failed after Reboot
                val transfertBodyToString = loadTransfertToSend()
                val smsToPersonBody = loadSMSToPersonToSend()

                if (Utils.isNullOrEmpty(transfertBodyToString)){
                    if (Utils.isNullOrEmpty(smsToPersonBody)){
                        // Case Last time Succes SMS to Person and TRANSFERT
                        saidImFreeForNext()
                        return@dataIn
                    }else{
                        sendToServer(smsToPersonBody!!)
                    }
                }else{
                    sendToServer(transfertBodyToString!!)
                }
            },{idToSendJob ->
                // If Same with sharedPref play delete lastFailed else Play Alarm
                confirmAndDeleteShared(idToSendJob)
            },{idToSendJob,moneyBeforeSendTransaction, personPhone, money, password->
                if (!ConfigManager.isValid()){
                    toLog("SERVER ORDER ONE BUT WE STOP CAUSE: ConfigManager is Not valid")
                    return@dataIn
                }else{
                    if (AppController.isOperatorUpdateErrorExist(service)){
                        toLog("SERVER ORDER ONE BUT WE STOP CAUSE: OperatorUpdateErrorExist Found")
                        stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                        return@dataIn
                    }else{
                        toLog("SERVER ORDER ONE TRANSFERT idToSendJob:${Utils.clone(idToSendJob)}," +" moneyBeforeSendTransaction:${Utils.clone(moneyBeforeSendTransaction)}"+
                                " ,personPhone:${Utils.clone(personPhone)} " +
                                ", money:${Utils.clone(money)}, password:${Utils.clone(password)}")
                        sendMoneyToPerson(idToSendJob,moneyBeforeSendTransaction, personPhone, money, password)
                    }
                }

            })
            return

        }

        override fun disconnected(event: WebsocketclientDisconnectedEvent?) {
            RequestSender.disconnected(event!!, TAG)
        }

        override fun error(event: WebsocketclientErrorEvent?) {
            RequestSender.error(event!!, TAG)
        }

        override fun header(event: WebsocketclientHeaderEvent?) {
            RequestSender.header(event!!, TAG)
        }

        override fun log(event: WebsocketclientLogEvent?) {
            RequestSender.log(event!!, TAG)
        }

        override fun readyToSend(event: WebsocketclientReadyToSendEvent?) {
            Utils.toLog(TAG, " WebsocketclientReadyToSendEvent start")


        }

        override fun redirect(event: WebsocketclientRedirectEvent?) {
            RequestSender.redirect(event!!, TAG)
        }

        override fun setCookie(event: WebsocketclientSetCookieEvent?) {
            RequestSender.setCookie(event!!, TAG)
        }

        override fun SSLServerAuthentication(event: WebsocketclientSSLServerAuthenticationEvent?) {
            RequestSender.sSLServerAuthentication(event!!, TAG)
        }

        override fun SSLStatus(event: WebsocketclientSSLStatusEvent?) {
            RequestSender.sSLStatus(event!!, TAG)
        }

    }

    private fun ringExpireAlarm(date: Long) {
        toLog("Server SMS Expired So We Play Song date: $date")
        stopSendingAndReceiving(null,R.raw.alarm_error_happen)
    }

    private fun buySMS(dateExpired: Long,smsCountRemain:Int) {
        toLog("Server LOW SMS NEED Buy SMS current smsCountRemain $smsCountRemain and dateExpired:$dateExpired")
        val sender = RequestSender()
        sender.doMTNBuySMS(MainActivity.activity!!,{tracability->
            Save.defaultSaveString(Constants.PREF_BUY_SMS_ERROR,tracability,service)
            stopSendingAndReceiving(null,R.raw.alarm_error_happen)
        },{
            notifyMainActivity(it)
        })
    }

    private fun confirmAndDeleteShared(idToSendJob: Long) {
        val data = loadTransfertToSend()
        if (Utils.isNullOrEmpty(data)){
            toLog("confirmAndDeleteShared Server said his has Receive Transfert but CANNOT COMPARE WITH SHARED save PREF_COMPLETE_NEED_SEND_TO_SERVER idToSendJob cause Shared is Null " +
                    "or EMPTY")
            stopSendingAndReceiving(null,R.raw.alarm_error_happen)
            return
        }else{
            val transfertShared = TransfertComplete()
            transfertShared.fillFromString(data!!)
            if (!transfertShared.isValid()){
                toLog("confirmAndDeleteShared Server said his has Receive Transfert but CANNOT COMPARE WITH SHARED CAUSE SHARED IS Not Valid ")
                stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                return
            }else{
                if (idToSendJob != transfertShared.msgIdToSendJob){
                    toLog("confirmAndDeleteShared Server said his has Receive Transfert but CANNOT COMPARE WITH SHARED CAUSE SHARED IS Not Valid ")
                    stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                    return
                }else{
                    val isSaved = Save.defaultSaveString(Constants.PREF_TRANSFERT_COMPLETE_NEED_SEND_TO_SERVER,"",service)
                    if (!isSaved){
                        toLog("confirmAndDeleteShared Server said his has Receive Transfert but Clean Failed ")
                        stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                        return
                    }else{
                        toLog("confirmAndDeleteShared Server said his has Receive Transfert CLEAN SUCCES ")
                        saidImFreeForNext()
                    }
                }

            }

        }
    }



    private fun loadTransfertToSend(): String? {
        return Save.defaultLoadString(Constants.PREF_TRANSFERT_COMPLETE_NEED_SEND_TO_SERVER,service)
    }
    private fun loadSMSToPersonToSend(): String? {
        return Save.defaultLoadString(Constants.PREF_SMS_COMPLETE_NEED_SEND_TO_SERVER,service)
    }

    private fun sendSMSToPerson(idToSendJob:Long,personPhone: String, body: String) {
        if (SMSManager.isDoing){
            toLog("sendSMSToPerson Stop Cause DOING OTHER JOB SEND SMS SHOULD NO HAPPEN")
            return
        }else{
            val sender = SMSManager(service)
            sender.sendSMS(personPhone,body,{message ->
            val result = SMSResult(idToSendJob,message,false)
            val bodyToString = result.mBody()
            toLog("sendSMSToPerson Stop Error Happen When Sending: ${Utils.clone(message)}")
            sendToServer(bodyToString)
            },{
                val result = SMSResult(idToSendJob,"sendSucces",true)
                val bodyToString = result.mBody()
                sendToServer(bodyToString)
            })
        }
    }

    fun sendMoneyToPerson(
        idToSendJob: Long,
        moneyBeforeSendTransaction:Int,
        personPhone: String,
        money: Int,
        password: String
    ) {
        if (RequestSender.isDoing){
            toLog("sendMoneyToPerson Stop Cause DOING OTHER TRANSFERT SHOULD NO HAPPEN")
            return
        }else{
            // Stop Get new Transfert from Server
            (service as MainService).stopGettingTransfertFromServer()
            val sender = RequestSender()
            // ConfigManager is AlreadyValid here
            when(ConfigManager.currentOperator){
                Operators.ORANGE ->{
                    sender.doOrangeTransfert(MainActivity.activity!!,idToSendJob,personPhone,money,
                        password,moneyBeforeSendTransaction,{
                                tracability ->
                            toLog("doOrangeTransfert UNCOMPLETED Detected tracability:$tracability")
                            stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                            // Stop Doing Transfert untill fix
                            // Try Again LastTime
                            sender.continuOrangeUnCompletedTransfert(MainActivity.activity!!,password,{
                                    message->
                                toLog("doOrangeTransfert continuOrangeUnCompletedTransfert Failed:$message")
                                stopSendingAndReceiving(true,null)
                            },{
                                    idToSendJobSucces, moneyRemain, personPhoneNumber, tracabil ->
                                tellDoneToServer(idToSendJobSucces,moneyRemain,personPhoneNumber,tracabil)
                            })
                        },{tracability->
                            toLog("doOrangeTransfert ERROR Detected tracability:$tracability")
                            stopSendingAndReceiving(null,R.raw.alarm_error_happen)

                        },{idToSendJobSucces, moneyRemain, personPhoneNumber, tracability ->
                            tellDoneToServer(idToSendJobSucces,moneyRemain,personPhoneNumber,tracability)
                        })
                    return
                }
                Operators.MTN ->{
                    sender.doMTNTransfert(MainActivity.activity!!,idToSendJob,personPhone,money,password,moneyBeforeSendTransaction,{
                            tracability->
                        toLog("doMTNTransfert ERROR Detected tracability:$tracability")
                        stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                    },{idToSendJobSucces, moneyRemain, personPhoneNumber, tracability ->
                        tellDoneToServer(idToSendJobSucces,moneyRemain,personPhoneNumber,tracability)
                    })
                    return
                }
            }

        }
    }

    private fun notifyMainActivity(msg:String){
        val mainService = service as MainService
        val signal = MessageEB()
        signal.classSender = mainService.javaClass.simpleName
        signal.tag         = ComTag.CLIENT_BUY_SMS_SUCCES
        signal.msg         = msg
        mainService.sendSignal(signal)
    }

    private fun stopSendingAndReceiving(onlyStopService:Boolean?,@RawRes audioId: Int?) {
        var onlyStopService = onlyStopService
        if (Utils.isNull(onlyStopService)){
            onlyStopService = false
        }
        val mainService = service as MainService
        if (onlyStopService == true){
            // Stop Doing Transfert untill fix
            mainService.stopGettingTransfertFromServer()
            return
        }else{
            if (Utils.isNull(audioId)){
                toLog("stopSendingAndReceiving audioId  IS NULL SHOULD NOT HAPPEN")
                return
            }else{
                mainService.playAlarm(audioId!!)
                // Stop Doing Transfert untill fix
                mainService.stopGettingTransfertFromServer()
            }
        }

    }

    private fun saidImFreeForNext() {
        val mainService = service as MainService
        // Continu fetch next from Server
        mainService.resumeGettingTransfertFromServer()
    }

    private fun tellDoneToServer(
        idToSendJob: Long,
        moneyRemain: Int,
        personPhone: String,
        tracability: String
    ) {
        val transfertComplete = TransfertComplete(moneyRemain,personPhone,idToSendJob,tracability)
        val bodyToString = transfertComplete.mBody()
        if (Utils.isNull(bodyToString)){
            toLog("tellDoneToServer bodyToString is Null should not happen 1")
            stopSendingAndReceiving(null,R.raw.alarm_error_happen)
            return
        }else{
            val isSaved = Save.defaultSaveString(Constants.PREF_TRANSFERT_COMPLETE_NEED_SEND_TO_SERVER,Utils.clone(bodyToString),service)
            if (!isSaved){
                toLog("tellDoneToServer save PREF_COMPLETE_NEED_SEND_TO_SERVER failed should not happen 3")
                stopSendingAndReceiving(null,R.raw.alarm_error_happen)
                return
            }else{
                sendToServer(bodyToString)
            }
        }
    }

    @Throws
    private fun sendToServer(bodyToString: String) {
        if (Utils.isNull(socketClient)){
            toLog("tellDoneToServer socketClient is Null should not happen 3")
            stopSendingAndReceiving(null,R.raw.alarm_error_happen)
            return
        }else{
            if (!socketClient!!.isConnected){
                // Will send Later
                toLog("tellDoneToServer  Will send Later Server not connected")
                stopSendingAndReceiving(null,R.raw.alarm_server_disconnected)
                return
            }else{
                if (!socketClient!!.isReadyToSend){
                    // Will send Later
                    toLog("tellDoneToServer Will send Later Server not isReadyToSend")
                    stopSendingAndReceiving(null,R.raw.alarm_server_disconnected)
                    return
                }else{
                    socketClient!!.sendText(bodyToString)
                }
            }
        }
    }

    fun startListing(){
        // var url = ConfigManager(it).getServerUrl()
        var url = Constants.BASE_URL
        var localIpAddress = ConfigManager(service).getLocalIp()
        url?.let {serverUrl->
            try {
                socketClient = Websocketclient(MainActivity.activity!!)
                socketClient!!.runtimeLicense = Constants.WEB_SOCKET_ACTIVATION_LICENCE
                socketClient!!.isAcceptData = true
                socketClient!!.dataFormat = Websocketclient.dfText
                socketClient!!.followRedirects = Websocketclient.frNever
                socketClient!!.localHost = localIpAddress
                socketClient!!.localPort = Constants.SOCKET_LISTEN_PORT_MOBILE
                socketClient!!.timeout = Constants.TIME_OUT_SOCKET_INFINI

                //  to buffer the message internally until the complete message is received
                socketClient!!.config("BufferMessage=True")


                socketClient!!.addWebsocketclientEventListener(listener)
                socketClient!!.connect(serverUrl)
            }catch (e:Exception){
                Utils.toLog(TAG, " startListing ",e)
            }

        }
    }

    fun onDestroyOrUnMounted(){
        try {
            socketClient?.let {
                it.disconnect()
                it.removeWebsocketclientEventListener(listener)
            }

        } catch (e: Exception) {
            Utils.toLog(TAG, "onDestroyOrUnMounted", e)
        }
        socketClient = null
    }

    override fun toLog(s: String) {
        Utils.toLog(s)
    }
}