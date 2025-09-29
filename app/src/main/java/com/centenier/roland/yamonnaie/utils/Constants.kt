package com.centenier.roland.yamonnaie.utils

import java.util.concurrent.CopyOnWriteArrayList

class Constants {
    companion object {
        const val APP_NAME = "ya_monnaie_server"
        const val PATH = "yamonnaieserver"
        const val PACKAGE_RES_NAME = "com.roland.assoh.yamonnaie."
        const val PREF_PERMISSION = PACKAGE_RES_NAME + "permission_preference"
        const val PREF_SERVER_IP = PACKAGE_RES_NAME + "config.server.ip"
        const val PREF_SERVER_PORT = PACKAGE_RES_NAME + "config.server.port"
        const val PREF_SERVER_TIME = PACKAGE_RES_NAME + "config.server.time"
        const val PREF_SHARED_SMS_ARRAY = PACKAGE_RES_NAME + "shared.array"
        const val PREF_SEND_DUPLICATED = PACKAGE_RES_NAME + "send.duplicated"
        const val PREF_TRANSFERT_COMPLETE_NEED_SEND_TO_SERVER = PACKAGE_RES_NAME + "transfert.complete"
        const val PREF_SMS_COMPLETE_NEED_SEND_TO_SERVER = PACKAGE_RES_NAME + "sms.sended.to.person"
        const val PREF_ORANGE_TRANSFERT_DONE_GET_MONEY_UNCOMPLET = PACKAGE_RES_NAME + "orange.transfert.done"
        const val PREF_BUY_SMS_ERROR = PACKAGE_RES_NAME + "mtn.buy.sms.err"
        const val PREF_OPERATOR_DECODE_FAILED = PACKAGE_RES_NAME +  "operator.decode.failed"
        const val SAVE_PREFERENCE_NAME = APP_NAME + "Save"
        const val REQUEST_GROUP_PERMISSION = 435
        const val REQUEST_APP_PERMISSION = 435
        const val NOTIFICATION_APP_ID = 988770
        const val APP_CHANNEL_ID = "yammonnaie_chan"

        // Call TYPE
        const val CALL_INCOMING = "INCOMING"
        const val CALL_MISSED = "MISSED"
        const val CALL_OUTGOING = "OUTGOING"
        const val CALL_REJECTED = "REJECTED"
        const val CALL_BLOCKED = "BLOCKED"
        const val CALL_VOICEMAIL = "VOICEMAIL"
        const val CALL_ANSWERED_EXTERNALL = "ANSWERED_EXTERNALL"
        const val SMS_DRAFT = "DRAFT"
        const val SMS_SENT = "SENT"
        const val SMS_SENDING_FAILED = "SENDING_FAILED"
        const val SMS_INBOX = "INBOX"

        // SMS
        const val INBOX = "content://sms/inbox"
        const val SENT = "content://sms/sent"
        const val DRAFT = "content://sms/draft"

        // DB
        const val TABLE_LINE = "tlb_line"
        const val TABLE_LINE_KEY_ID = "_id"
        const val TABLE_LINE_CONTENT = "content"
        var MAX_TO_SELECT = 10
        const val SEPARATOR = "\n"
        const val SEPARATOR_DB = "/"
        const val HOUR_24_IN_MIN = 1440
        const val MAX_SMS_LENGTH = 160
        const val MAX_ACHAT_LENGTH = 5
        const val SPLIT_LENGTH = 25
        const val SIZE_25 = SPLIT_LENGTH
        const val SIZE_ONE = 1
        const val SIZE_TWO = 2
        const val SIZE_THREE = 3
        const val SIZE_FIVE = 5
        const val SIZE_TEN = 10
        const val INT_INVALID = -10
        const val STRING_PLUS = "+"

        // DB Setting
        const val DATABASE_NAME = PATH + "db"
        const val DATABASE_VERSION = 1

        // Websocket
        const val WEB_SOCKET_ACTIVATION_LICENCE = "31574A46564231553050305A31305331524445564531305045525343304D0000000000000000000058544746534353450000343950554B584B38464A43410000"
        const val SOCKET_LISTEN_PORT_MOBILE = 7778 // SOCKET_LISTEN_PORT 7777
        const val TIME_OUT_SOCKET_INFINI = 259200 // 72h

        // Log Stuff
        const val LOG_PARAMETERS_TITLE = "LOG PARAMETER FOR QUICK FIX "

        // Timer
        const val DELAY_UPLOAD_SMS:Long = 170
        const val DELAY_RETRY_SEND_TRANSFERT:Long = 170
        const val INTENT_FILTER_SMS_SENT = "SMS_SENT"
        const val SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED"
        const val JSON_KEY_CANCEL_CAUSE_APP_LOCK = "cancelCauseAppLock"
        const val JSON_KEY_SENDED_AND_WAITING_SERVER_RESPONSE = "sendedAndWaitingServerResponse"
        const val JSON_KEY_BODY = "body"
        const val JSON_KEY_ID_JOB_PHONE = "idJobPhone"
        const val JSON_KEY_PHONE_NUMBER = "phoneNumber"
        const val JSON_KEY_DATE_TIME = "dateTime"
        const val JSON_KEY_CATEGORY = "category"
        const val JSON_KEY_BAD_SMS = "badSMSasLog"
        const val JSON_KEY_SERVER_IP = "serverUrl"
        const val JSON_KEY_SERVER_PORT = "serverPort"

        // Bundle
        const val BUNDLE_LIST_LENGHT = "list_length"
        const val BUNDLE_CURRENT_INDEX = "current_index"
        const val BUNDLE_SERVICE_CENTER = "service_center"
        const val BUNDLE_OPERATORS_LIST = "operator_list"
        const val BUNDLE_CALL = "call"
        const val BUNDLE_SMS = "sms"

        // JSON Key
        const val JSON_KEY_ID_ON_MOBILE_DB = "idOnMobileDb"
        const val JSON_KEY_SIGNAL = "signal"
        const val JSON_KEY_PHONE_3_UNIQUE_ID = "phone3UniqueID"
        const val JSON_KEY_TAG = "comtag"
        const val JSON_KEY_CACHED_NORMALIZED_NUMBER = "cachedNormalizedNumber"
        const val JSON_KEY_DATE_IN_MILLIS = "dateInMillis"
        const val JSON_KEY_FEATURES = "features"
        const val JSON_KEY_DATE_SENT = "dateSent"
        const val JSON_KEY_PERSON_PHONE = "personPhone"
        const val JSON_KEY_MONEY = "money"
        const val JSON_KEY_OPERATOR_ID = "idOperator"
        const val JSON_KEY_MOBILE_MONEY_REMAIN = "mobileMoneyRemain"
        const val JSON_KEY_ID_TO_SEND_JOB = "idToSendJob"
        const val JSON_KEY_TRANSFERT_TRACABILITY = "tracability"
        const val JSON_KEY_SEND_SMS_SUCCES = "sendSucces"
        const val JSON_KEY_MONEY_BEFORE_TRANSACTION = "moneyBeforeSendTransaction"
        const val JSON_KEY_MONEY_TO_TRANSFERT = "moneyToTransfert"
        const val JSON_KEY_TIME = "time"
        const val JSON_KEY_REFERENCE = "reference"
        const val JSON_KEY_COMPLETE_MESSAGE_PERFORM_RETRAIT = "ussdCompleteMessage"
        const val SERVER_ERROR = "error"
        const val NETWORK_ERROR = "net_err"
        const val SERVER_ERROR_FAILURE = "{\"Failure\""
        const val RESPONSE_EMPTY_OTHER = "[]"
        const val RESPONSE_EMPTY_OBJ = "{}"
        const val RESPONSE_EMPTY = "{\"reponse\":[]}"
        const val VOLLEY_TIME_OUT = 7200000 //2h

        const val BASE_URL: String =  "YOU URL/"
        const val SIGNAL_URL: String =  "YOU SIGNAL URL/"
        const val PERSON_URL: String =  "YOU PERSON URL/"
        const val INVALID_CONFIG_MSG: String =  "Invalid ConfigManager.currentURL Mean not Ready"
        const val VOLLEY_PING_TIME = 3000 //1 min
        const val AVOID_OUT_MEMORY_SMS_LIMIT = 120 //1 min
        const val USSD_PHONE_INDICATOR = 771
        const val USSD_MONEY_INDICATOR = 772
        const val USSD_PASSWORD_INDICATOR = 773
        const val USSD_READ_CODE_INDICATOR = 774
        const val MSG_BUSY ="Is Doing Other USSD"
        const val NOT_IMPLEMENTED_OR_EXIST = "loulalaMeanNoExistYet"
    }
    val ORANGE_USSD_SUCCES_PROF_SIZE                = 3
    val ORANGE_USSD_READCODEPROF_SIZE               = 2
    val ORANGE_USSD_DUPLICATED_TRANSACTION_PROF     = 2
    val ORANGE_USSD_SOLDE_PROF_SIZE                 = 3

    val MTN_INI_CODE                                = "*133#"
    val ORANGE_INI_CODE                             = "#144#"
    val MTN_BUY_SMS_INI_CODE                        = "*105#"
    val ORANGE_PASSWORD                             = "2580"
    val MTN_PASSWORD                                = "12325"
    val MTN_USSD_SUCCES_PROF_SIZE                   = 4
    val MTN_BUY_SMS_USSD_SUCCES_PROF_SIZE           = 2
    val MTN_BUY_SMS_STEPS :CopyOnWriteArrayList<Int> get() {
        val step = CopyOnWriteArrayList<Int>()
        step.add(3)
        step.add(2)
        step.add(6) // for 1000 FCFA
        step.add(1)
        return step
    }
    val MTN_STEPS :CopyOnWriteArrayList<Int> get() {
        val step = CopyOnWriteArrayList<Int>()
        step.add(3)
        step.add(1)
        step.add(USSD_PHONE_INDICATOR)
        step.add(USSD_MONEY_INDICATOR)
        step.add(1)
        step.add(USSD_PASSWORD_INDICATOR)

        return step
    }

    val ORANGE_STEPS:CopyOnWriteArrayList<Int> get() {
        val step = CopyOnWriteArrayList<Int>()
        step.add(1)
        step.add(1)
        step.add(USSD_PHONE_INDICATOR)
        step.add(USSD_MONEY_INDICATOR)
        step.add(1)
        step.add(USSD_PASSWORD_INDICATOR)
        step.add(USSD_READ_CODE_INDICATOR)

        return step
    }

    val MTN_SUCCES_PROOF :CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("Succes du transfert de ")
        prof.add("F au ")
        prof.add("Solde actuel ")
        prof.add(" F.")
        return prof
    }

    val MTN_BUY_SMS_SUCCES_PROOF :CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("forfait SMS a ete active avec succes")
        prof.add("SMS TOUS RESEAUX valable jusqu'au")
        return prof
    }

    val ORANGE_SUCCES_PROOF:CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("argent effectué avec succès vers")
        prof.add("allez recevoir un sms de confirmation")
        prof.add("Orange vous confirme votre opération. Merci")
        return prof
    }

    val MTN_DUPLICATED_TRANSACTION :CopyOnWriteArrayList<String> get() {
        val duplicated = CopyOnWriteArrayList<String>()
        duplicated.add(Utils.clone(NOT_IMPLEMENTED_OR_EXIST))
        duplicated.add(Utils.clone(NOT_IMPLEMENTED_OR_EXIST))
        return duplicated
    }

    val ORANGE_DUPLICATED_TRANSACTION:CopyOnWriteArrayList<String> get() {
        val duplicated = CopyOnWriteArrayList<String>()
        duplicated.add("Vous venez d'effectuer une transaction identique.")
        duplicated.add("1")
        return duplicated
    }

    val MTN_NO_MONEY_NOT_ENOUGH_PROOF :CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("Fonds insuffisants pour")
        prof.add(" finaliser cette transaction")
        return prof
    }

    val MTN_BUY_SMS_NO_MONEY_NOT_ENOUGH_PROOF :CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("vous n'avez pas de credit suffisant")
        prof.add("souscrire a cette offre")
        return prof
    }

    val ORANGE_NO_MONEY_NOT_ENOUGH_PROOF:CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("Le solde residuel minimum requis a ete depasse par le payeur")
        return prof
    }

    val ORANGE_READ_CODE_PROF :CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("votre transfert, composez")
        prof.add("puis ok.")
        return prof
    }

    val ORANGE_SOLDE_STEPS:CopyOnWriteArrayList<Int> get() {
        val step = CopyOnWriteArrayList<Int>()
        step.add(8)
        step.add(1)
        step.add(USSD_PASSWORD_INDICATOR)
        return step
    }

    val ORANGE_SOLDE_PROF:CopyOnWriteArrayList<String> get() {
        val prof = CopyOnWriteArrayList<String>()
        prof.add("solde de votre compte principal est de")
        prof.add("FCFA. Comment")
        prof.add(".")
        return prof
    }


}