package com.centenier.roland.yamonnaie.presenters

import android.content.Context
import android.os.Handler
import com.centenier.roland.yamonnaie.enums.SocketDataFormat
import com.centenier.roland.yamonnaie.enums.SocketDisconnectCode
import com.centenier.roland.yamonnaie.enums.SocketErrors
import com.centenier.roland.yamonnaie.interfaces.OnSocketLoadingCompleteListener
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import ipworksws.*
import java.util.concurrent.TimeUnit

class SocketPresenter protected constructor(
    ctx: Context,
    mCallback: OnSocketLoadingCompleteListener
) {
    private val TAG = this.javaClass.simpleName
    private var ctx: Context? = null

    @Volatile
    private var socketClient: Websocketclient? = null

    var callback: OnSocketLoadingCompleteListener? = null
    private fun getServerURL(serverIP: String?, serverPort: Int): String {
        return "ws://$serverIP:$serverPort"
    }


//    fun onMountOrCreate() {}
//    fun onUnMountOrDestroy() {
//        try {
//            if (!Utils.isNull(socketClient)) {
//                socketClient!!.disconnect()
//                socketClient!!.removeWebsocketclientEventListener(this)
//            }
//        } catch (e: Exception) {
//            Utils.addToLog(TAG, "onUnMountOrDestroy", e, null)
//        } catch (er: Error) {
//            Utils.addToLog(TAG, "onUnMountOrDestroy", null, er)
//        }
//        socketClient = null
//    }
//
//    fun sendText(msg: String) {
//        Utils.toLog(TAG, " sendText start")
//        if (Utils.isNullOrEmpty(msg)) {
//            Utils.toLog(TAG, " sendText stop cause msg is null or empty")
//            return
//        } else {
//            try {
//                if (!socketClient!!.isConnected()) {
//                    Utils.toLog(
//                        TAG,
//                        " sendText stop cause socketClient is not connected"
//                    )
//                    return
//                } else {
//                    socketClient!!.sendText(msg)
//                    Utils.toLog(TAG, " sendText socketClient.sendText(msg) FIRED")
//                }
//            } catch (e: Exception) {
//                Utils.addToLog(TAG, "sendText", e, null)
//            } catch (er: Error) {
//                Utils.addToLog(TAG, "sendText", null, er)
//            }
//        }
//    }
//
//    fun testIfServerOnlive() {
//        Utils.toLog(TAG, " testIfServerOnlive start")
//        try {
//            // Ping -> PONG
//            if (Utils.isNull(socketClient)) {
//                Utils.toLog(
//                    TAG,
//                    " sendText stop cause socketClient is not connected"
//                )
//                return
//            } else {
//                socketClient!!.ping()
//                Utils.toLog(TAG, " sendText socketClient.ping() FIRED")
//            }
//        } catch (e: Exception) {
//            Utils.addToLog(TAG, "testIfServerOnlive", e, null)
//        } catch (er: Error) {
//            Utils.addToLog(TAG, "testIfServerOnlive", null, er)
//        }
//    }

//    fun updateServerConfig(callbackSucces: ()-> Unit, callbackError:()->Unit) {
//        if (Utils.isNull(callback)) {
//            Utils.toLog(TAG, " updateServerConfig stop cause callback is null")
//            return
//        } else {
//            try {
//                if (Utils.isNull(socketClient)) {
//                    Utils.toLog(
//                        TAG,
//                        " updateServerConfig stop cause socketClient is not connected"
//                    )
//                    callbackError.invoke()
//                    return
//                } else {
//                    val confInstance: ConfigManager = ConfigManager.getInstance()
//                    if (Utils.isNull(confInstance)) {
//                        Utils.toLog(TAG, " updateServerConfig stop cause confInstance is null")
//                        callbackError.invoke()
//                        return
//                    } else {
//                        confInstance.getConfigServer(object : OnConfigDataLoadingComplete() {
//                            fun onFailed() {
//                                if (Utils.isNull(callback)) {
//                                    Utils.toLog(
//                                        TAG,
//                                        " updateServerConfig stop cause onFailed callback is null"
//                                    )
//                                    return
//                                } else {
//                                    // forward
//                                    callback.onFailed()
//                                }
//                            }
//
//                            fun onSucces(serverPort: Int, serverIP: String?, serverTime: Long) {
//                                try {
//                                    if (Utils.isNull(callback)) {
//                                        Utils.toLog(
//                                            TAG,
//                                            " updateServerConfig stop cause onFailed callback is null"
//                                        )
//                                        return
//                                    } else {
//                                        if (serverPort < 0) {
//                                            Utils.toLog(
//                                                TAG,
//                                                " updateServerConfig stop cause onFailed serverPort is negative"
//                                            )
//                                            callback.onFailed()
//                                            return
//                                        } else {
//                                            if (serverTime < 0) {
//                                                Utils.toLog(
//                                                    TAG,
//                                                    " updateServerConfig stop cause onFailed serverTime is negative"
//                                                )
//                                                callback.onFailed()
//                                                return
//                                            } else {
//                                                if (Utils.isNullOrEmpty(serverIP)) {
//                                                    Utils.toLog(
//                                                        TAG,
//                                                        " updateServerConfig stop cause onFailed serverIP is null or empty"
//                                                    )
//                                                    callback.onFailed()
//                                                    return
//                                                } else {
//                                                    if (socketClient!!.isConnected()) {
//                                                        socketClient!!.disconnect()
//                                                    }
//                                                    val serverURL =
//                                                        getServerURL(serverIP, serverPort)
//                                                    if (Utils.isNullOrEmpty(serverURL)) {
//                                                        Utils.toLog(
//                                                            TAG,
//                                                            " updateServerConfig stop cause onFailed serverURL is null or empty"
//                                                        )
//                                                        callback.onFailed()
//                                                        return
//                                                    } else {
//                                                        socketClient!!.connect(serverURL)
//                                                        Utils.toLog(
//                                                            TAG,
//                                                            " sendText socketClient!!.connect(serverURL) FIRED"
//                                                        )
//                                                        callback.onDone()
//                                                        return
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }
//                                } catch (e: Exception) {
//                                    Utils.addToLog(TAG, "updateServerConfig", e, null)
//                                    callback.onFailed()
//                                    return
//                                } catch (er: Error) {
//                                    Utils.addToLog(TAG, "updateServerConfig", null, er)
//                                    callback.onFailed()
//                                    return
//                                }
//                            }
//
//                            fun onShowToastIfActivity(stringID: Int) {
//                                if (Utils.isNull(callback)) {
//                                    return
//                                } else {
//                                    // forward
//                                    callback.onShowToastIfActivity(stringID)
//                                }
//                            }
//                        })
//                    }
//                }
//            } catch (e: Exception) {
//                Utils.addToLog(TAG, "updateServerConfig", e, null)
//            } catch (er: Error) {
//                Utils.addToLog(TAG, "updateServerConfig", null, er)
//            }
//        }
//    }

//    override fun connected(connectedEvent: WebsocketclientConnectedEvent) {
//        Utils.toLog(TAG, " WebsocketclientConnectedEvent start")
//        val code: Int = connectedEvent.statusCode
//        var description: String = connectedEvent.description
//        var name: String = SocketErrors.find(code).name
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//        if (Utils.isNullOrEmpty(description)) {
//            description = ""
//        }
//        val logMsg =
//            " code:" + code + " name:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(
//                description
//            )
//        Utils.toLog(TAG, "connected(WebsocketclientConnectedEvent connectedEvent) $logMsg")
//    }
//
//    override fun connectionStatus(statusEvent: WebsocketclientConnectionStatusEvent) {
//        Utils.toLog(TAG, " WebsocketclientConnectionStatusEvent start")
//        val code: Int = statusEvent.statusCode
//        var event: String = statusEvent.connectionEvent
//        var description: String = statusEvent.description
//        var name: String = SocketErrors.find(code).name
//        if (Utils.isNullOrEmpty(event)) {
//            event = ""
//        }
//        if (Utils.isNullOrEmpty(description)) {
//            description = ""
//        }
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//        val logMsg = "event:" + Utils.toStringNonNull(event)
//            .toString() + " code:" + code.toString() + " name:" + Utils.toStringNonNull(name)
//            .toString() + " description:" + Utils.toStringNonNull(description)
//        Utils.toLog(TAG, "connectionStatus(WebsocketclientConnectionStatusEvent statusEvent) $logMsg")
//    }
//
//    override fun dataIn(data: WebsocketclientDataInEvent) {
//        Utils.toLog(TAG, " WebsocketclientDataInEvent start")
//        val format: Int = data.dataFormat
//        val isEndOfMessage: Boolean = data.EOM
//        val bodyTypeBytes: ByteArray = data.text
//        if (Utils.isNull(bodyTypeBytes)) {
//            Utils.toLog(
//                TAG,
//                " WebsocketclientDataInEvent bodyTypeBytes is Null so we stop here"
//            )
//            return
//        } else {
//            val body = String(bodyTypeBytes)
//            if (Utils.isNullOrEmpty(body)) {
//                Utils.toLog(
//                    TAG,
//                    " WebsocketclientDataInEvent body Is null or Empty"
//                )
//                return
//            } else {
//                var formatName: String = SocketDataFormat.find(format).name
//                if (Utils.isNullOrEmpty(formatName)) {
//                    formatName = ""
//                }
//                // LogParameters for Quick Debut
//                val logMsg =
//                    " format:" + format + " formatName:" + Utils.toStringNonNull(formatName) + "isEndOfMessage:" + isEndOfMessage + " body:" + Utils.toStringNonNull(
//                        body
//                    )
//                Utils.toLog(TAG, "log(WebsocketclientLogEvent logEvent) $logMsg")
//                if (Utils.isNull(callback)) {
//                    Utils.toLog(TAG, " WebsocketclientDataInEvent getCallBack is Null")
//                    return
//                } else {
//                    callback!!.onMessageReceived(body)
//                }
//            }
//        }
//    }
//
//    override fun disconnected(event: WebsocketclientDisconnectedEvent) {
//        Utils.toLog(TAG, " WebsocketclientDisconnectedEvent start")
//        val code: Int = event.statusCode
//        var description: String = event.description
//        var name: String = SocketDisconnectCode.find(code).name
//        if (Utils.isNullOrEmpty(description)) {
//            description = ""
//        }
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//
//        // LogParameters for Quick Debut
//        val logMsg =
//            " code:" + code + " codeName:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(
//                description
//            )
//        Utils.toLog(TAG, "log(WebsocketclientLogEvent logEvent) $logMsg")
//    }
//
//    override fun error(event: WebsocketclientErrorEvent) {
//        Utils.toLog(TAG, " WebsocketclientErrorEvent start")
//        val code: Int = event.errorCode
//        var description: String = event.description
//        var name: String = SocketErrors.find(code).name
//        if (Utils.isNullOrEmpty(description)) {
//            description = ""
//        }
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//        val logMsg = " code:" + code + " name:" + Utils.toStringNonNull(name) + " description:" + Utils.toStringNonNull(
//                description)
//        Utils.toLog(TAG, "error(WebsocketclientErrorEvent event) $logMsg")
//        if (Utils.isNull(callback)) {
//            Utils.toLog(TAG, " WebsocketclientErrorEvent getCallBack is Null")
//            return
//        } else {
//            callback!!.onErrorOrFailed(name)
//        }
//    }
//
//    override fun header(hEvent: WebsocketclientHeaderEvent) {
//        Utils.toLog(TAG, " WebsocketclientHeaderEvent start")
//        var field: String = hEvent.field
//        var value: String = hEvent.value
//        if (Utils.isNullOrEmpty(field)) {
//            field = ""
//        }
//        if (Utils.isNullOrEmpty(value)) {
//            value = ""
//        }
//        val logMsg =
//            " field:" + Utils.toStringNonNull(field).toString() + " value:" + Utils.toStringNonNull(
//                value
//            )
//        Utils.toLog(TAG, "header(WebsocketclientHeaderEvent hEvent) $logMsg")
//    }
//
//    override fun log(logEvent: WebsocketclientLogEvent) {
//        Utils.toLog(TAG, " WebsocketclientLogEvent start")
//        val level: Int = logEvent.logLevel
//        var type: String = logEvent.logType
//        var msg: String = logEvent.message
//        var name: String = SocketLogLevel.find(level).name()
//        if (Utils.isNullOrEmpty(type)) {
//            type = ""
//        }
//        if (Utils.isNullOrEmpty(msg)) {
//            msg = ""
//        }
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//        val logMsg =
//            " level:" + level + " type:" + Utils.toStringNonNull(type) + " msg:" + Utils.toStringNonNull(
//                msg
//            ) + " level decode:" + Utils.toStringNonNull(name)
//        Utils.LogParameters(TAG, "log(WebsocketclientLogEvent logEvent)", logMsg)
//        val logCode: SocketLogLevel = SocketLogLevel.find(level)
//        if (Utils.isNull(logCode)) {
//            Utils.toLog(TAG, " WebsocketclientLogEvent logCode Is Null")
//            return
//        } else {
//            var codeMeaning = ""
//            when (logCode) {
//                UNKNOW -> {
//                    Utils.toLog(
//                        TAG,
//                        " WebsocketclientLogEvent logLevel code: UNKNOW"
//                    )
//                    codeMeaning = "UNKNOW"
//                    codeMeaning = SocketLogLevel.UNKNOW.name()
//                }
//                None -> {
//                    Utils.toLog(TAG, " WebsocketclientLogEvent logLevel code: None")
//                    codeMeaning = SocketLogLevel.None.name()
//                }
//                Info -> {
//                    Utils.toLog(TAG, " WebsocketclientLogEvent logLevel code: Info")
//                    codeMeaning = SocketLogLevel.Info.name()
//                }
//                Verbose -> {
//                    Utils.toLog(
//                        TAG,
//                        " WebsocketclientLogEvent logLevel code: Verbose"
//                    )
//                    codeMeaning = SocketLogLevel.Verbose.name()
//                }
//                Debug -> {
//                    Utils.toLog(
//                        TAG,
//                        " WebsocketclientLogEvent logLevel code: Debug"
//                    )
//                    codeMeaning = SocketLogLevel.Debug.name()
//                }
//                else -> Utils.toLog(
//                    TAG,
//                    " WebsocketclientLogEvent logLevel Match code not found"
//                )
//            }
//            Utils.toLog(
//                TAG, " onlog logEvent logType:" + logEvent.logType +
//                        " logLevel: " + codeMeaning + " message: " + logEvent.message
//            )
//        }
//    }
//
//    override fun readyToSend(readyEvent: WebsocketclientReadyToSendEvent) {
//        Utils.toLog(TAG, " WebsocketclientReadyToSendEvent start")
//    }
//
//    override fun redirect(rediEvent: WebsocketclientRedirectEvent) {
//        Utils.toLog(TAG, " WebsocketclientRedirectEvent start")
//        val accept: Boolean = rediEvent.accept
//        var location: String = rediEvent.location
//        if (Utils.isNullOrEmpty(location)) {
//            location = ""
//        }
//
//        // LogParameters for Quick Debut
//        val logMsg = " accept:" + accept + " location:" + Utils.toStringNonNull(location)
//        Utils.LogParameters(TAG, "redirect(WebsocketclientRedirectEvent rediEvent)", logMsg)
//    }
//
//    override fun setCookie(cookieEvent: WebsocketclientSetCookieEvent) {
//        Utils.toLog(TAG, " WebsocketclientSetCookieEvent start")
//        var domain: String = cookieEvent.domain
//        var expires: String = cookieEvent.expires
//        var name: String = cookieEvent.name
//        var path: String = cookieEvent.path
//        var value: String = cookieEvent.value
//        val isSecure: Boolean = cookieEvent.secure
//        if (Utils.isNullOrEmpty(domain)) {
//            domain = ""
//        }
//        if (Utils.isNullOrEmpty(expires)) {
//            expires = ""
//        }
//        if (Utils.isNullOrEmpty(name)) {
//            name = ""
//        }
//        if (Utils.isNullOrEmpty(path)) {
//            path = ""
//        }
//        if (Utils.isNullOrEmpty(value)) {
//            value = ""
//        }
//
//
//        // LogParameters for Quick Debut
//        val logMsg = " domain:" + Utils.toStringNonNull(domain)
//            .toString() + " expires:" + Utils.toStringNonNull(expires)
//            .toString() + " name:" + Utils.toStringNonNull(name)
//            .toString() + " path:" + Utils.toStringNonNull(path)
//            .toString() + " value:" + Utils.toStringNonNull(value)
//            .toString() + " isSecure:" + isSecure
//        Utils.LogParameters(TAG, "setCookie(WebsocketclientSetCookieEvent cookieEvent)", logMsg)
//    }
//
//    override fun SSLServerAuthentication(sslServerEvent: WebsocketclientSSLServerAuthenticationEvent) {
//        Utils.toLog(TAG, " SSLServerAuthentication start")
//        val accept: Boolean = sslServerEvent.accept
//        var issuer: String = sslServerEvent.certIssuer
//        var subject: String = sslServerEvent.certSubject
//        var value: String = sslServerEvent.status
//        if (Utils.isNullOrEmpty(issuer)) {
//            issuer = ""
//        }
//        if (Utils.isNullOrEmpty(subject)) {
//            subject = ""
//        }
//        if (Utils.isNullOrEmpty(value)) {
//            value = ""
//        }
//
//        // LogParameters for Quick Debut
//        val logMsg =
//            "accept: " + accept + " issuer:" + Utils.toStringNonNull(issuer) + " subject:" + Utils.toStringNonNull(
//                subject
//            ) + " value:" + Utils.toStringNonNull(value)
//        Utils.LogParameters(
//            TAG,
//            "SSLServerAuthentication(WebsocketclientSSLServerAuthenticationEvent sslServerEvent)",
//            logMsg
//        )
//    }
//
//    override fun SSLStatus(statusEvent: WebsocketclientSSLStatusEvent) {
//        Utils.toLog(TAG, " WebsocketclientSSLStatusEvent start")
//        var message: String = statusEvent.message
//        if (Utils.isNullOrEmpty(message)) {
//            message = ""
//        }
//
//        // LogParameters for Quick Debut
//        val logMsg = " message:" + Utils.toStringNonNull(message)
//        Utils.LogParameters(TAG, "SSLStatus(WebsocketclientSSLStatusEvent statusEvent)", logMsg)
//    }
//
//
//    init {
//        Utils.toLog(TAG, " SocketPresenter Constructor start")
//        onIni(ctx)
//        callback = mCallback
//        if (Utils.isNull(callback)) {
//            return
//        } else {
//            val playError: MyConst = object : MyConst() {
//                fun run() {
//                    if (Utils.isNull(callback)) {
//                        return
//                    } else {
//                        if (this.getValue() === 0) {
//                            // Mean Dont show Toast
//                            callback.onNotConnected()
//                            return
//                        } else {
//                            callback.onShowToastIfActivity(this.getValue())
//                            // Wait Toast show
//                            Handler(Looper.getMainLooper()).postDelayed(
//                                Runnable { callback.onNotConnected() },
//                                TimeUnit.SECONDS.toMillis(Constants.SIZE_THREE)
//                            )
//                        }
//                    }
//                }
//            }
//            try {
//                Utils.toLog(TAG, " SocketPresenter Constructor before is null ctx")
//                if (Utils.isNull(ctx)) {
//                    playError.setValue(R.string.err_socket_ctx_null)
//                    playError.run()
//                    return
//                } else {
//                    val devManager: Utils = DeviceManager.getInstance()
//                    if (Utils.isNull(devManager)) {
//                        playError.setValue(R.string.err_socket_device_null)
//                        playError.run()
//                        return
//                    } else {
//                        Utils.toLog(
//                            TAG,
//                            " SocketPresenter Constructor devManager is Okay"
//                        )
//                        val localIpAddress: String = devManager.getDeviceIpAddress()
//                        if (Utils.isNullOrEmpty(localIpAddress)) {
//                            playError.setValue(R.string.err_socket_not_local_ip)
//                            playError.run()
//                            return
//                        } else {
//                            val config: ConfigManager = ConfigManager.getInstance()
//                            if (Utils.isNull(config)) {
//                                playError.setValue(R.string.err_socket_config_null)
//                                playError.run()
//                                Utils.toLog(TAG, "caseFirstTime config IS NULL")
//                                return
//                            } else {
//                                config.getConfigServer(object : OnConfigDataLoadingComplete() {
//                                    fun onFailed() {
//                                        playError.setValue(R.string.err_load_config)
//                                        playError.run()
//                                        return
//                                    }
//
//                                    fun onSucces(
//                                        serverPort: Int,
//                                        serverIP: String?,
//                                        serverTime: Long
//                                    ) {
//                                        if (serverPort < 0) {
//                                            playError.setValue(R.string.err_load_port)
//                                            playError.run()
//                                            return
//                                        } else {
//                                            if (Utils.isNullOrEmpty(serverIP)) {
//                                                playError.setValue(R.string.err_load_ip)
//                                                playError.run()
//                                                return
//                                            } else {
//                                                if (serverTime < 0) {
//                                                    playError.setValue(R.string.err_load_time)
//                                                    playError.run()
//                                                    return
//                                                } else {
//                                                    try {
//                                                        val serverUrl =
//                                                            getServerURL(serverIP, serverPort)
//                                                        if (Utils.isNullOrEmpty(serverUrl)) {
//                                                            playError.setValue(R.string.err_load_url)
//                                                            playError.run()
//                                                            return
//                                                        } else {
//                                                            socketClient = Websocketclient(ctx)
//                                                            socketClient!!.setRuntimeLicense(Constants.WEB_SOCKET_ACTIVATION_LICENCE)
//                                                            socketClient!!.setAcceptData(true)
//                                                            socketClient!!.setDataFormat(
//                                                                Websocketclient.dfText
//                                                            )
//                                                            socketClient!!.setFollowRedirects(
//                                                                Websocketclient.frNever
//                                                            )
//                                                            socketClient!!.connect(serverUrl)
//                                                            socketClient!!.setLocalHost(localIpAddress)
//                                                            socketClient!!.setLocalPort(Constants.SOCKET_LISTEN_PORT_MOBILE)
//                                                            socketClient!!.setTimeout(Constants.TIME_OUT_SOCKET_INFINI)
//
//                                                            //  to buffer the message internally until the complete message is received
//                                                            socketClient!!.config("BufferMessage=True")
//
//                                                            // Ini listener
//                                                            socketClient!!.addWebsocketclientEventListener(
//                                                                this@SocketPresenter
//                                                            )
//                                                            Utils.toLog(
//                                                                TAG,
//                                                                " SocketPresenter Constructor Config End Connect Fired after addWebsocketclientEventListener"
//                                                            )
//                                                        }
//                                                    } catch (e: Exception) {
//                                                        Utils.addToLog(
//                                                            TAG,
//                                                            "SocketPresenter Constructor onConfig onSucces",
//                                                            e,
//                                                            null
//                                                        )
//                                                    } catch (er: Error) {
//                                                        Utils.addToLog(
//                                                            TAG,
//                                                            "SocketPresenter Constructor onConfig onSucces",
//                                                            null,
//                                                            er
//                                                        )
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }
//
//                                    fun onShowToastIfActivity(stringID: Int) {
//                                        if (Utils.isNull(callback)) {
//                                            return
//                                        } else {
//                                            // forward
//                                            callback.onShowToastIfActivity(stringID)
//                                        }
//                                    }
//                                })
//                            }
//                        }
//                    }
//                }
//            } catch (e: Exception) {
//                Utils.addToLog(TAG, "SocketPresenter constructor", e, null)
//            } catch (er: Error) {
//                Utils.addToLog(TAG, "SocketPresenter constructor", null, er)
//            }
//        }
//    }
}