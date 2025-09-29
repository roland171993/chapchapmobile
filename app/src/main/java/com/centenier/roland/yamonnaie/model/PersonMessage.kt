package com.centenier.roland.yamonnaie.model

import android.database.Cursor
import android.provider.BaseColumns
import android.provider.Telephony
import android.util.Log
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.enums.MessageType
import com.centenier.roland.yamonnaie.enums.Operators
import com.centenier.roland.yamonnaie.presenters.ConfigManager
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import org.json.JSONObject
import java.util.*
import java.util.concurrent.CopyOnWriteArrayList

class PersonMessage {
    private val TAG = this.javaClass.simpleName

    var body: String? = null
    var phoneNumber: String? = null

    @Volatile
    var dateTime: Long = 0
    var tag:ComTag = ComTag.UNKNOWN
    var isLog :Boolean = false

    var personPhone: String? = null
    var money = 0
    var reference: String? = null
    var idOnMobileDb: String? = null
    var phone3UniqueID: String? = null
    var creator: String? = null
    var dateInMoBileDB: String? = null
    var dateSent: String? = null
    var errorCode: String? = null
    var lockedBoolAsString: String? = null
    var idPersonInConversation: String? = null
    var protocol: String? = null
    var read: String? = null
    var seen: String? = null
    var serviceCenter: String? = null
    var subject: String? = null
    var suscriptionID: String? = null
    var conversationThreadID: String? = null


    val isValid: Boolean
        get() {
            if (dateTime == 0L) {
                return false
            } else {
                if (isLog){
                    // it already Bad SMS so we change toJSON format to only One Key
                    return true
                }else{
                    if (Utils.isNullOrEmpty(body!!)) {
                        return false
                    } else {
                        if (Utils.isNullOrEmpty(idOnMobileDb!!)) {
                            return false
                        } else {
                            if (Utils.isNullOrEmpty(phone3UniqueID!!)){
                                return false
                            }else{
                                if (Utils.isNullOrEmpty(phoneNumber!!)) {
                                    return false
                                } else {
                                    if (!Utils.isPhoneNumber(phoneNumber!!)){
                                        val currentOperator = ConfigManager.currentOperator
                                        if (currentOperator == Operators.MTN && phoneNumber.toString().toLowerCase(Locale.FRANCE).contentEquals(ConfigManager.mtnDepotServerPhone)){
                                            // Case MTN Depot So change MobileMoney to +454 cause DB need Phone
                                            phoneNumber = ConfigManager.mtnAndMoovDepotServerPhoneYamonnaie
                                            return true
                                        }
                                        if (currentOperator == Operators.MOOV && phoneNumber.toString().toLowerCase(Locale.FRANCE).contentEquals(ConfigManager.moovDepotServerPhone)){
                                            // Case MTN Depot So change MobileMoney to +454 cause DB need Phone
                                            phoneNumber = ConfigManager.mtnAndMoovDepotServerPhoneYamonnaie
                                            return true
                                        }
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

    fun toJSON(): JSONObject? {
        // Cause Cycle Reference if Child have toStringJSONMom
        val value = toStringJSON()
        return if (Utils.isNull(value)) {
            null
        } else {
            try {
                return JSONObject(value)
            } catch (e: Exception) {
                Utils.toLog(TAG, "toJSON", e)
            }
            null
        }
    }

    fun toStringJSON(): String {
        val empty = ""
        return if (!isValid) {
            empty
        } else {
            val o = JSONObject()
            try {
                o.put(Constants.JSON_KEY_BODY, body)
                o.put(Constants.JSON_KEY_PHONE_NUMBER, phoneNumber)
                o.put(Constants.JSON_KEY_DATE_TIME, dateTime)
                o.put(Constants.JSON_KEY_PERSON_PHONE, personPhone)
                o.put(Constants.JSON_KEY_MONEY, money)
                o.put(Constants.JSON_KEY_ID_ON_MOBILE_DB, idOnMobileDb)
                if (isLog){
                    // Compress to Avoid Server detect as Good SMS
                    val log = JSONObject()
                    log.put(Constants.JSON_KEY_BAD_SMS,o.toString())
                    return log.toString()
                }else{
                    return o.toString()
                }
            } catch (e: Exception) {
                Utils.toLog(TAG, "toStringJSONMom", e)
                return empty
            }
        }
    }
    fun fillFromStringOK(content: String?): Boolean {
        return if (Utils.isNull(content)) {
            false
        } else {
            try {
                val obj = JSONObject(content)
                return if (Utils.isNull(obj)) {
                    false
                } else {
                    fillFromJSONOK(obj)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (er: Error) {
                er.printStackTrace()
            }
            false
        }
    }

    fun fillFromJSONOK(`object`: JSONObject): Boolean {
        return if (Utils.isNull(`object`)) {
            false
        } else {
            try {
                if (!(`object`.has(Constants.JSON_KEY_CANCEL_CAUSE_APP_LOCK) && `object`.has(Constants.JSON_KEY_SENDED_AND_WAITING_SERVER_RESPONSE) && `object`.has(
                        Constants.JSON_KEY_BODY
                    )
                            && `object`.has(Constants.JSON_KEY_PHONE_NUMBER) && `object`.has(Constants.JSON_KEY_DATE_TIME) && `object`.has(
                        Constants.JSON_KEY_CATEGORY
                    ))
                ) {
                    // Some Key are missing
                    false
                } else {
                    body                                = `object`.getString(Constants.JSON_KEY_BODY)
                    phoneNumber                         = `object`.getString(Constants.JSON_KEY_PHONE_NUMBER)
                    dateTime                            = `object`.getLong(Constants.JSON_KEY_DATE_TIME)
                    personPhone                         = `object`.getString(Constants.JSON_KEY_PERSON_PHONE)
                    money                               = `object`.getInt(Constants.JSON_KEY_MONEY)
                    idOnMobileDb                        = `object`.getString(Constants.JSON_KEY_ID_ON_MOBILE_DB)
                    tag                                 = ComTag.find(`object`.getInt(Constants.JSON_KEY_TAG))
                    if (!isValid) {
                        false
                    } else {
                        true
                    }
                }
            } catch (e: Exception) {
                Utils.toLog(TAG, "fillFromJSONOK", e)
                false
            }
        }
    }

    private fun fillFromCursorBase(cursor: Cursor){
        if (Utils.isNull(cursor)) {
        } else {
            var idOnMobileDb: Long?              = cursor.getLong(cursor.getColumnIndexOrThrow(BaseColumns._ID))
            var address: String?                 = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.ADDRESS))
            var body: String?                   = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.BODY))
            var creator: String?                 = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.CREATOR))
            var date: String?                    = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.DATE))
            var dateSent: String?                = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.DATE_SENT))
            var errorCode: String?               = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.ERROR_CODE))
            var lockedBoolAsString: String?      = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.LOCKED))
            var idPersonInConversation: String?  = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.PERSON))
            var protocol: String?               = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.PROTOCOL))
            var read: String?                    = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.READ))
            var seen: String?                    = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.SEEN))
            var serviceCenter: String?           = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.SERVICE_CENTER))
            var subject: String?                 = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.SUBJECT))
            var suscriptionID: String?           = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.SUBSCRIPTION_ID))
            var conversationThreadID: String?    = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.THREAD_ID))
            if (Utils.isNullOrEmpty(address)) {
                address = ""
            }
            if (Utils.isNullOrEmpty(body)) {
                body = ""
            }
            if (Utils.isNullOrEmpty(creator)) {
                creator = ""
            }
            if (Utils.isNullOrEmpty(date)) {
                date = ""
            }
            if (Utils.isNullOrEmpty(dateSent)) {
                dateSent = ""
            }
            if (Utils.isNullOrEmpty(errorCode)) {
                errorCode = ""
            }
            if (Utils.isNullOrEmpty(lockedBoolAsString)) {
                lockedBoolAsString = ""
            }
            if (Utils.isNullOrEmpty(idPersonInConversation)) {
                idPersonInConversation = ""
            }
            if (Utils.isNullOrEmpty(protocol)) {
                protocol = ""
            }
            if (Utils.isNullOrEmpty(read)) {
                read = ""
            }
            if (Utils.isNullOrEmpty(seen)) {
                seen = ""
            }
            if (Utils.isNullOrEmpty(serviceCenter)) {
                serviceCenter = ""
            }
            if (Utils.isNullOrEmpty(subject)) {
                subject = ""
            }
            if (Utils.isNullOrEmpty(suscriptionID)) {
                suscriptionID = ""
            }
            if (Utils.isNullOrEmpty(conversationThreadID)) {
                conversationThreadID = ""
            }
            this.idOnMobileDb = idOnMobileDb.toString()// Share With Instance
            this.body = body
            this.phoneNumber = address
            this.dateTime = date!!.toLong()
            this.creator = creator
            this.dateInMoBileDB = date
            this.dateSent = dateSent!!.toLong().toString()
            this.errorCode = errorCode
            this.lockedBoolAsString = lockedBoolAsString
            this.idPersonInConversation = idPersonInConversation
            this.protocol = protocol
            this.read = read
            this.seen = seen
            this.serviceCenter = serviceCenter
            this.subject = subject
            this.suscriptionID = suscriptionID
            this.conversationThreadID = conversationThreadID

            this.phone3UniqueID = UUID.randomUUID().toString() +ConfigManager.currentOperator.name+this.idOnMobileDb
        }
    }

    private fun fillFromCursorDepot(cursor: Cursor, currentOperator: Operators): Boolean {
        // Skip If Not match categorie.. over Cateroy will be get in Next Tsta
        // Example If Want Hacker & SMS is Not HackerSMS we skip cause Person SMS will be get after
        if (Utils.isNull(cursor)){
            return false
        }else{
            try {
                if (!isValidAuthor(false)){
                    return false
                }else{
                    // case SMS_RECEIVED_SERVER_DEPOT
                    when (currentOperator) {
                        Operators.MTN -> {
                            val mtnDepotServerPhone: String = ConfigManager.mtnAndMoovDepotServerPhoneYamonnaie
                            if (Utils.isNullOrEmpty(mtnDepotServerPhone)) {
                                return false
                            }else{
                                if (!phoneNumber!!.toString().trim()
                                        .toLowerCase()
                                        .contentEquals(mtnDepotServerPhone.toString().trim()
                                            .toLowerCase())) {
                                    return false
                                } else {
                                    val mBody = body!!.toString().trim()
                                        .toLowerCase()
                                    if (Utils.isNullOrEmpty(mBody)) {
                                        return false
                                    } else {
                                        val splitWordsCasePerson: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractPersonPhoneSplitCasePerson
                                        val splitWordsCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractPersonPhoneSplitCaseAgency
                                        val splitWordsMoneyCasePerson: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractMoneySplitCasePerson
                                        val splitWordsMoneyCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractMoneySplitCaseAgency
                                        val splitWordsRefCasePerson: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractReferenceSplitCasePerson
                                        val splitWordsRefCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotExtractReferenceSplitCaseAgency
                                        // Case By Person
                                        val wordsPerson: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotProfPersonList
                                        // Case By Agence
                                        val wordsAgency: CopyOnWriteArrayList<String> = ConfigManager.mtnDepotProfAgencyList
                                        isWordsMatch(
                                            splitWordsCasePerson,
                                            splitWordsCaseAgency,
                                            wordsPerson,
                                            wordsAgency,
                                            mBody,
                                            false,
                                            false,
                                            splitWordsMoneyCasePerson,
                                            splitWordsMoneyCaseAgency,
                                            splitWordsRefCasePerson,
                                            splitWordsRefCaseAgency
                                        )
                                    }
                                }
                            }
                        }
                        Operators.MOOV -> {
                            val moovDepotServerPhone: String = ConfigManager.mtnAndMoovDepotServerPhoneYamonnaie
                            if (Utils.isNullOrEmpty(moovDepotServerPhone)){
                                return false
                            }else{
                                if (!phoneNumber!!.toString().trim()
                                        .toLowerCase()
                                        .contentEquals(moovDepotServerPhone.toString().trim()
                                            .toLowerCase())
                                ) {
                                    return false
                                } else {
                                    val mBody = body!!.toString().trim()
                                        .toLowerCase()
                                    if (Utils.isNullOrEmpty(mBody)) {
                                        return false
                                    } else {
                                        val splitWordsCasePerson: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractPersonPhoneSplitCasePerson
                                        val splitWordsCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractPersonPhoneSplitCaseAgency
                                        val splitWordsMoneyCasePerson: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractMoneySplitCasePerson
                                        val splitWordsMoneyCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractMoneySplitCaseAgency
                                        val splitWordsRefCasePerson: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractReferenceSplitCasePerson
                                        val splitWordsRefCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.moovDepotExtractReferenceSplitCaseAgency


                                        // Case By Person
                                        val wordsPerson: CopyOnWriteArrayList<String> = ConfigManager.moovDepotProfPersonList
                                        // Case By Agence
                                        val wordsAgency: CopyOnWriteArrayList<String> = ConfigManager.moovDepotProfAgencyList
                                        isWordsMatch(
                                            splitWordsCasePerson,
                                            splitWordsCaseAgency,
                                            wordsPerson,
                                            wordsAgency,
                                            mBody,
                                            false,
                                            false,
                                            splitWordsMoneyCasePerson,
                                            splitWordsMoneyCaseAgency,
                                            splitWordsRefCasePerson,
                                            splitWordsRefCaseAgency
                                        )
                                    }
                                }
                            }
                        }
                        Operators.ORANGE -> {
                            Utils.toLog(TAG, " SMS_RECEIVED_SERVER_DEPOT ORANGE start Phone $phoneNumber")
                            val orangeDepotServerPhone: String = ConfigManager.orangeDepotServerPhone
                            if (Utils.isNullOrEmpty(orangeDepotServerPhone)){
                                return false
                            }else{
                                if (!phoneNumber!!.toString().trim()
                                        .toLowerCase().contentEquals(
                                            orangeDepotServerPhone.toString().trim()
                                                .toLowerCase())) {
                                    return false
                                } else {
                                    val mBody = body!!.toString().trim()
                                        .toLowerCase()
                                    if (Utils.isNullOrEmpty(mBody)) {
                                        return false
                                    } else {
                                        val splitWordsCasePerson: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractPersonPhoneSplitCasePerson
                                        val splitWordsCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractPersonPhoneSplitCaseAgency
                                        val splitWordsMoneyCasePerson: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractMoneySplitCasePerson
                                        val splitWordsMoneyCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractMoneySplitCaseAgency
                                        val splitWordsRefCasePerson: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractReferenceSplitCasePerson
                                        val splitWordsRefCaseAgency: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotExtractReferenceSplitCaseAgency

                                        // Case By Person
                                        val wordsPerson: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotProfPersonList
                                        // Case By Agence
                                        val wordsAgency: CopyOnWriteArrayList<String> = ConfigManager.orangeDepotProfAgencyList
                                        isWordsMatch(
                                            splitWordsCasePerson,
                                            splitWordsCaseAgency,
                                            wordsPerson,
                                            wordsAgency,
                                            mBody,
                                            true,
                                            true,
                                            splitWordsMoneyCasePerson,
                                            splitWordsMoneyCaseAgency,
                                            splitWordsRefCasePerson,
                                            splitWordsRefCaseAgency
                                        )
                                    }
                                }
                            }
                        }
                        Operators.UNKNOW ->  return false
                    }
                    return isValidObject(MessageType.SMS_RECEIVED_SERVER_DEPOT)
                }
            } catch (e: Exception) {
                Utils.toLog(TAG, "fillFromCursorOK", e)
            }
        }
        return false
    }
    private fun fillFromCursorRetrait(cursor: Cursor, currentOperator: Operators): Boolean {
        // Skip If Not match categorie.. over Cateroy will be get in Next Tsta
        // Example If Want Hacker & SMS is Not HackerSMS we skip cause Person SMS will be get after
        if (Utils.isNull(cursor)){
            return false
        }else{
            try {
                if (!isValidAuthor(true)){
                    return false
                }else{
                    when (currentOperator) {
                        Operators.MTN -> {
                            // For Log Only .. USSD will done Transaction fast
                            val mtnPerformRetraitServerPhone: String = ConfigManager.mtnPerformRetraitServerPhone
                            return if (Utils.isNullOrEmpty(mtnPerformRetraitServerPhone)
                            ) {
                                false
                            } else {
                                if (!phoneNumber!!.toString().trim()
                                        .toLowerCase().contentEquals(
                                            mtnPerformRetraitServerPhone.toString().trim()
                                                .toLowerCase())
                                ) {
                                    false
                                } else {
                                    val mBody = body!!.toString().trim()
                                        .toLowerCase()
                                    if (Utils.isNullOrEmpty(mBody)) {
                                        false
                                    } else {
                                        val performRetraitWords: CopyOnWriteArrayList<String> = ConfigManager.mtnPerformRetraitProfWordsSMS
                                        isMatchPerformRetraitWord(
                                            mBody,
                                            performRetraitWords
                                        )
                                    }
                                }
                            }
                        }
                        Operators.MOOV ->                                                         // Need Implementation
                            false
                        Operators.ORANGE -> {
                            // For Log Only .. USSD will done Transaction fast
                            val orangePerformRetraitServerPhone: String = ConfigManager.orangePerformRetraitServerPhone
                            return if (Utils.isNullOrEmpty(orangePerformRetraitServerPhone)) {
                                false
                            } else {
                                if (!phoneNumber!!.toString().trim()
                                        .toLowerCase().contentEquals(
                                            orangePerformRetraitServerPhone.toString().trim()
                                                .toLowerCase())
                                ) {
                                    false
                                } else {
                                    val mBody = body!!.toString().trim()
                                        .toLowerCase()
                                    if (Utils.isNullOrEmpty(mBody)) {
                                        false
                                    } else {
                                        val performRetraitWords: CopyOnWriteArrayList<String> = ConfigManager.orangePerformRetraitProfWordsSMS
                                        isMatchPerformRetraitWord(
                                            mBody,
                                            performRetraitWords
                                        )
                                    }
                                }
                            }
                        }
                        Operators.UNKNOW -> return false
                    }
                    return isValidObject(MessageType.SMS_RECEIVED_SERVER_TRANSFERT_MEAN_PERFORM_RETRAIT)
                }
            } catch (e: Exception) {
                Utils.toLog(TAG, "fillFromCursorOK", e)
            }
            return false
        }
    }
    private fun fillFromCursorAchat(cursor: Cursor): Boolean {
        // Skip If Not match categorie.. over Cateroy will be get in Next Tsta
        // Example If Want Hacker & SMS is Not HackerSMS we skip cause Person SMS will be get after
        if (Utils.isNull(cursor)){
            return false
        }else{
            try {
                if (!isValidAuthor(true)){
                    return false
                }else{
                    val arrayOfString = body!!.split(' ').toTypedArray()
                    arrayOfString.let {
                        if (it.size > Constants.MAX_ACHAT_LENGTH)
                            return false
                        else
                            return true
                    }
                }
            } catch (e: Exception) {
                Utils.toLog(TAG, "fillFromCursorOK", e)
            }
            return false
        }
    }

    private fun isValidAuthor(isPerson: Boolean): Boolean {
        if (!isValid){
            return false
        }else{
            if (isPerson){
                return Utils.isCIPhoneNumber(phoneNumber!!)
            }else{
                return Utils.isServerPhoneNumber(phoneNumber!!)
            }
        }
    }

    private fun fillFromCursorLog(cursor: Cursor): Boolean {
        // Skip If Not match categorie.. over Cateroy will be get in Next Tsta
        // Example If Want Hacker & SMS is Not HackerSMS we skip cause Person SMS will be get after
        return if (Utils.isNull(cursor)) {
            false
        } else {
            try {
                isLog = true
                return true
            } catch (e:Exception) {
                Utils.toLog(TAG, "fillFromCursorOK", e)
            }
            false
        }
    }

    fun fillFromCursorOK(cursor: Cursor):Boolean{
        fillFromCursorBase(cursor)
        if (fillFromCursorDepot(cursor,ConfigManager.currentOperator)){
            return true
        }else{
            if (fillFromCursorRetrait(cursor,ConfigManager.currentOperator)){
                return true
            }else{
                if (fillFromCursorAchat(cursor)){
                    return true
                }else{
                    return fillFromCursorLog(cursor)
                }
            }
        }

    }


    @Throws(Exception::class, Error::class)
    private fun isWordsMatch(
        splitWordsCasePerson: CopyOnWriteArrayList<String>,
        splitWordsCaseAgency: CopyOnWriteArrayList<String>,
        wordsPerson: CopyOnWriteArrayList<String>,
        wordsAgency: CopyOnWriteArrayList<String>,
        mBody: String,
        isAlreadyRemoved: Boolean,
        isOrangeDontInverse: Boolean,
        splitWordsMoneyCasePerson: CopyOnWriteArrayList<String>,
        splitWordsMoneyCaseAgency: CopyOnWriteArrayList<String>,
        splitWordsRefCasePerson: CopyOnWriteArrayList<String>,
        splitWordsRefCaseAgency: CopyOnWriteArrayList<String>
    ): Boolean {
        Utils.toLog(TAG, "SMS_RECEIVED_SERVER_DEPOT isWordsMatch Start")
        return if (Utils.isNull(splitWordsCasePerson)) {
            false
        } else {
            if (Utils.isNull(splitWordsCaseAgency)) {
                false
            } else {
                if (Utils.isNull(wordsPerson)) {
                    false
                } else {
                    if (Utils.isNull(wordsAgency)) {
                        false
                    } else {
                        if (Utils.isNull(splitWordsMoneyCasePerson)) {
                            false
                        } else {
                            if (Utils.isNull(splitWordsMoneyCaseAgency)) {
                                false
                            } else {
                                if (Utils.isNull(splitWordsRefCasePerson)) {
                                    false
                                } else {
                                    if (Utils.isNull(splitWordsRefCaseAgency)) {
                                        false
                                    } else {
                                        if (Utils.isNullOrEmpty(mBody)) {
                                            false
                                        } else {
                                            // Split Case Person
                                            if (!isFromPerson(mBody, wordsPerson)) {
                                                // Case Not Person So test if is Agency
                                            } else {
                                                if (splitWordsCasePerson.size != Constants.SIZE_TWO) {
                                                    return false
                                                } else {
                                                    val profOne: String =
                                                        splitWordsCasePerson.get(0)
                                                    val profTwo: String =
                                                        splitWordsCasePerson.get(1)
                                                    if (Utils.isNullOrEmpty(profOne)) {
                                                        return false
                                                    } else {
                                                        if (Utils.isNullOrEmpty(profTwo)) {
                                                            return false
                                                        } else {
                                                            // Get Money
                                                            if (splitWordsMoneyCasePerson.size != Constants.SIZE_TWO) {
                                                                return false
                                                            } else {
                                                                val profOneMoney: String =
                                                                    splitWordsMoneyCasePerson.get(0)
                                                                val profTwoMoney: String =
                                                                    splitWordsMoneyCasePerson.get(1)
                                                                if (Utils.isNullOrEmpty(profOneMoney)) {
                                                                    return false
                                                                } else {
                                                                    if (Utils.isNullOrEmpty(
                                                                            profTwoMoney
                                                                        )
                                                                    ) {
                                                                        return false
                                                                    } else {
                                                                        if (splitWordsRefCasePerson.size != Constants.SIZE_TWO) {
                                                                            return false
                                                                        } else {
                                                                            Utils.toLog(
                                                                                TAG,
                                                                                "SMS_RECEIVED_SERVER_DEPOT isWordsMatch Check If Person"
                                                                            )
                                                                            try {
                                                                                var money =
                                                                                    getYaMonnaiePersonMoney(
                                                                                        profOneMoney,
                                                                                        profTwoMoney,
                                                                                        mBody
                                                                                    )
                                                                                // Will throw exception if Bad Money
                                                                                money = money

                                                                                // Get Reference
                                                                                val profOneRef: String =
                                                                                    splitWordsRefCasePerson.get(
                                                                                        0
                                                                                    )
                                                                                val profTwoRef: String =
                                                                                    splitWordsRefCasePerson.get(
                                                                                        1
                                                                                    )
                                                                                if (Utils.isNullOrEmpty(
                                                                                        profOneRef
                                                                                    )
                                                                                ) {
                                                                                    return false
                                                                                } else {
                                                                                    if (Utils.isNullOrEmpty(
                                                                                            profTwoRef
                                                                                        )
                                                                                    ) {
                                                                                        return false
                                                                                    } else {
                                                                                        val ref =
                                                                                            getYaMonnaiePersonRef(
                                                                                                profOneRef,
                                                                                                profTwoRef,
                                                                                                mBody,
                                                                                                isOrangeDontInverse
                                                                                            )
                                                                                        if (Utils.isNullOrEmpty(
                                                                                                ref
                                                                                            )
                                                                                        ) {
                                                                                            // Case Not Person So test if is Agency
                                                                                        } else {
                                                                                            reference =
                                                                                                ref
                                                                                            var yaMonnaiePersonPhone =
                                                                                                ""
                                                                                            yaMonnaiePersonPhone =
                                                                                                getYaMonnaiePersonPhone(
                                                                                                    profOne,
                                                                                                    profTwo,
                                                                                                    mBody,
                                                                                                    isAlreadyRemoved
                                                                                                )
                                                                                            if (Utils.isNullOrEmpty(
                                                                                                    yaMonnaiePersonPhone
                                                                                                )
                                                                                            ) {
                                                                                                // Case Not Person So test if is Agency
                                                                                            } else {
                                                                                                return isRightNumber(
                                                                                                    yaMonnaiePersonPhone,
                                                                                                    mBody,
                                                                                                    wordsPerson,
                                                                                                    wordsAgency,
                                                                                                    splitWordsMoneyCasePerson,
                                                                                                    splitWordsMoneyCaseAgency,
                                                                                                    splitWordsRefCasePerson,
                                                                                                    splitWordsRefCaseAgency
                                                                                                )
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            } catch (e: NumberFormatException) {
                                                                                // Case Not Person So test if is Agency
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Utils.toLog(
                                                TAG,
                                                "SMS_RECEIVED_SERVER_DEPOT isWordsMatch Check If Agency"
                                            )
                                            if (!isFromAgence(mBody, wordsAgency)) {
                                                false
                                            } else {
                                                Utils.toLog(
                                                    TAG,
                                                    " SMS_RECEIVED_SERVER_DEPOT ORANGE Case Split Case Agency start"
                                                )

                                                // Split Case Agency
                                                if (splitWordsCaseAgency.size != Constants.SIZE_TWO) {
                                                    false
                                                } else {
                                                    val profOne: String =
                                                        splitWordsCaseAgency.get(0)
                                                    val profTwo: String =
                                                        splitWordsCaseAgency.get(1)
                                                    if (Utils.isNullOrEmpty(profOne)) {
                                                        false
                                                    } else {
                                                        if (Utils.isNullOrEmpty(profTwo)) {
                                                            false
                                                        } else {
                                                            if (splitWordsMoneyCaseAgency.size != Constants.SIZE_TWO) {
                                                                false
                                                            } else {
                                                                val profOneMoney: String =
                                                                    splitWordsMoneyCaseAgency.get(0)
                                                                val profTwoMoney: String =
                                                                    splitWordsMoneyCaseAgency.get(1)
                                                                if (Utils.isNullOrEmpty(profOneMoney)) {
                                                                    false
                                                                } else {
                                                                    if (Utils.isNullOrEmpty(
                                                                            profTwoMoney
                                                                        )
                                                                    ) {
                                                                        false
                                                                    } else {
                                                                        if (splitWordsRefCaseAgency.size != Constants.SIZE_TWO) {
                                                                            false
                                                                        } else {
                                                                            try {
                                                                                var money =
                                                                                    getYaMonnaiePersonMoney(
                                                                                        profOneMoney,
                                                                                        profTwoMoney,
                                                                                        mBody
                                                                                    )
                                                                                // Will throw exception if Bad Money
                                                                                money = money

                                                                                // Get Reference
                                                                                val profOneRef: String =
                                                                                    splitWordsRefCaseAgency.get(
                                                                                        0
                                                                                    )
                                                                                val profTwoRef: String =
                                                                                    splitWordsRefCaseAgency.get(
                                                                                        1
                                                                                    )
                                                                                if (Utils.isNullOrEmpty(
                                                                                        profOneRef
                                                                                    )
                                                                                ) {
                                                                                    false
                                                                                } else {
                                                                                    if (Utils.isNullOrEmpty(
                                                                                            profTwoRef
                                                                                        )
                                                                                    ) {
                                                                                        false
                                                                                    } else {
                                                                                        val ref =
                                                                                            getYaMonnaiePersonRef(
                                                                                                profOneRef,
                                                                                                profTwoRef,
                                                                                                mBody,
                                                                                                isOrangeDontInverse
                                                                                            )
                                                                                        if (Utils.isNullOrEmpty(
                                                                                                ref
                                                                                            )
                                                                                        ) {
                                                                                            // Case Not Agency & Not Person :: sould Be one
                                                                                            false
                                                                                        } else {
                                                                                            reference =
                                                                                                ref
                                                                                            var yaMonnaiePersonPhone =
                                                                                                ""
                                                                                            yaMonnaiePersonPhone =
                                                                                                getYaMonnaiePersonPhone(
                                                                                                    profOne,
                                                                                                    profTwo,
                                                                                                    mBody,
                                                                                                    isAlreadyRemoved
                                                                                                )
                                                                                            if (Utils.isNullOrEmpty(
                                                                                                    yaMonnaiePersonPhone
                                                                                                )
                                                                                            ) {
                                                                                                // Case Not Agency & Not Person :: sould Be one
                                                                                                false
                                                                                            } else {
                                                                                                isRightNumber(
                                                                                                    yaMonnaiePersonPhone,
                                                                                                    mBody,
                                                                                                    wordsPerson,
                                                                                                    wordsAgency,
                                                                                                    splitWordsMoneyCasePerson,
                                                                                                    splitWordsMoneyCaseAgency,
                                                                                                    splitWordsRefCasePerson,
                                                                                                    splitWordsRefCaseAgency
                                                                                                )
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            } catch (e: NumberFormatException) {
                                                                                // Case Not Agency & Not Person :: sould Be one
                                                                                false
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
        }
    }

    private fun isRightNumber(
        yaMonnaiePersonPhone: String,
        mBody: String,
        wordsPerson: CopyOnWriteArrayList<String>,
        wordsAgency: CopyOnWriteArrayList<String>,
        splitWordsMoneyCasePerson: CopyOnWriteArrayList<String>,
        splitWordsMoneyCaseAgency: CopyOnWriteArrayList<String>,
        splitWordsRefCasePerson: CopyOnWriteArrayList<String>,
        splitWordsRefCaseAgency: CopyOnWriteArrayList<String>
    ): Boolean {
        return if (Utils.isNullOrEmpty(yaMonnaiePersonPhone)) {
            false
        } else {
            if (!Utils.isCIPhoneNumber(yaMonnaiePersonPhone)){
                false
            }else{
                if (Utils.isNullOrEmpty(mBody)) {
                    false
                } else {
                    if (Utils.isNull(wordsPerson)) {
                        false
                    } else {
                        if (Utils.isNull(wordsAgency)) {
                            false
                        } else {
                            if (Utils.isNull(splitWordsMoneyCasePerson)) {
                                false
                            } else {
                                if (Utils.isNull(splitWordsMoneyCaseAgency)) {
                                    false
                                } else {
                                    if (Utils.isNull(splitWordsRefCasePerson)) {
                                        false
                                    } else {
                                        if (Utils.isNull(splitWordsRefCaseAgency)) {
                                            false
                                        } else {
                                            try {
                                                // Stop If is Not Number Throw NumberFormatException
                                                yaMonnaiePersonPhone.toLong()
                                                personPhone = yaMonnaiePersonPhone
                                                Utils.toLog(
                                                    TAG,
                                                    "SMS_RECEIVED_SERVER_DEPOT Will return isValidObject():"
                                                )
                                                isValidObject(MessageType.SMS_RECEIVED_SERVER_DEPOT)
                                            } catch (e: NumberFormatException) {
                                                Utils.toLog(TAG, "isWordsMatch", e)
                                                false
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

    @Throws(Exception::class, Error::class)
    private fun getYaMonnaiePersonPhone(
        profOne: String?,
        profTwo: String?,
        mBody: String?,
        isAlreadyRemoved: Boolean
    ): String {
        val empty = ""
        return if (Utils.isNullOrEmpty(profOne!!)) {
            empty
        } else {
            if (Utils.isNullOrEmpty(profTwo!!)) {
                empty
            } else {
                val main = mBody!!.split(profOne!!).toTypedArray()
                val left = main[0]
                val sub = left.split(profTwo!!).toTypedArray()
                var yaMonnaiePersonPhone = sub[1]
                yaMonnaiePersonPhone = yaMonnaiePersonPhone.toString().trim()
                // Remove +
                yaMonnaiePersonPhone = yaMonnaiePersonPhone.replace(Constants.STRING_PLUS, "")
                if (yaMonnaiePersonPhone.length <= Constants.SIZE_THREE) {
                    empty
                } else {
                    if (!isAlreadyRemoved) {
                        // Remove 225
                        yaMonnaiePersonPhone.substring(Constants.SIZE_THREE)
                    } else {
                        yaMonnaiePersonPhone
                    }
                }
            }
        }
    }

    @Throws(Exception::class, Error::class)
    private fun getYaMonnaiePersonMoney(profOne: String?, profTwo: String?, mBody: String?): Int {
        val errMessage =
            "getYaMonnaiePersonMoney profOne isNull or Empty Cannot return 0 Cause It money not game"
        return if (Utils.isNullOrEmpty(profOne!!)) {
            throw Exception(errMessage)
        } else {
            if (Utils.isNullOrEmpty(profTwo!!)) {
                throw Exception(errMessage)
            } else {
                val main = mBody!!.split(profOne!!).toTypedArray()
                val left = main[0]
                val sub = left.split(profTwo!!).toTypedArray()
                var yaMonnaiePersonMoney = sub[1]
                yaMonnaiePersonMoney = yaMonnaiePersonMoney.toString().trim()
                val orangeBadEnd: String = ConfigManager.orangeMoneyBadEnd
                if (Utils.isNullOrEmpty(orangeBadEnd)) {
                    throw Exception("orangeBadEnd isNull or Empty Cannot return 0 Cause It money not game")
                } else {
                    Utils.toLog(
                        TAG,
                        "SMS_RECEIVED_SERVER_DEPOT getYaMonnaiePersonMoney profOne$profOne profTwo $profTwo"
                    )
                    try {
                        // Will Throw Exception NumberFormatException if Can't
                        val strWithoutOrangePointAndZero =
                            yaMonnaiePersonMoney.replace(".00", "")
                        Integer.valueOf(strWithoutOrangePointAndZero)
                    } catch (e: NumberFormatException) {
                        Utils.toLog(TAG, "getYaMonnaiePersonMoney", e)
                        throw Exception(errMessage)
                    }
                }
            }
        }
    }

    @Throws(Exception::class, Error::class)
    private fun getYaMonnaiePersonRef(
        profOne: String?,
        profTwo: String?,
        mBody: String?,
        isOrangeDontInverse: Boolean
    ): String {
        val empty = ""
        return if (Utils.isNullOrEmpty(profOne!!)) {
            empty
        } else {
            if (Utils.isNullOrEmpty(profTwo!!)) {
                empty
            } else {
                Utils.toLog(
                    TAG,
                    "SMS_RECEIVED_SERVER_DEPOT getYaMonnaiePersonMoney profOne:$profOne profTwo:$profTwo"
                )
                Utils.toLog(TAG, "SMS_RECEIVED_SERVER_DEPOT getYaMonnaiePersonMoney mBody:$mBody")
                var yaMonnaiePersonRef = ""
                yaMonnaiePersonRef = if (isOrangeDontInverse) {
                    val main = mBody!!.split(profOne!!).toTypedArray()
                    val left = main[0]
                    val sub = left.split(profTwo!!).toTypedArray()
                    sub[1]
                } else {
                    // Need Inverse For Mtn & Moov Use Right instead of Left
                    val main = mBody!!.split(profOne!!).toTypedArray()
                    val right = main[1]
                    right.replace(profTwo!!, "")
                }
                Utils.toLog(
                    TAG,
                    "SMS_RECEIVED_SERVER_DEPOT getYaMonnaiePersonMoney right:$yaMonnaiePersonRef"
                )
                yaMonnaiePersonRef = yaMonnaiePersonRef.toString().trim()
                if (Utils.isNullOrEmpty(yaMonnaiePersonRef)) {
                    empty
                } else {
                    yaMonnaiePersonRef
                }
            }
        }
    }

    private fun isMatchPerformRetraitWord(
        mBody: String,
        words: CopyOnWriteArrayList<String>
    ): Boolean {
        return if (Utils.isNull(mBody)) {
            false
        } else {
            if (Utils.isNull(words)) {
                false
            } else {
                if (words.size == 0) {
                    false
                } else {
                    for (wordItem in words) {
                        if (!mBody.contains(wordItem.toString().trim().toLowerCase())) {
                            // Mean On Word in list is not found so We stop cause one Not
                            return false
                        }
                    }
                    // Succes All words Found in SMS
                    Utils.toLog(TAG, "fillFromCursorOK SMS_RECEIVED_SERVER_TRANSFERT_MEAN_PERFORM PhoneNumber:$phoneNumber body:$body")
                    isValidObject(MessageType.SMS_RECEIVED_SERVER_TRANSFERT_MEAN_PERFORM_RETRAIT)
                }
            }
        }
    }

    private fun isFromAgence(mBody: String?, wordsAgency: CopyOnWriteArrayList<String>?): Boolean {
        return if (Utils.isNull(mBody)) {
            false
        } else {

            // Case By Agence
            if (Utils.isNull(wordsAgency)) {
                false
            } else {
                if (wordsAgency!!.size == 0) {
                    false
                } else {
                    var oneNotExist = false
                    for (wordItem in wordsAgency) {
                        if (!mBody!!.contains(wordItem.toString().trim().toLowerCase())) {
                            // Case Not contain Item
                            oneNotExist = true
                            break
                        }
                    }
                    if (oneNotExist) {
                        // Mean On Word in list is not found so We stop cause
                        // it not Person or Agency
                        false
                    } else {
                        // Succes All words Found in SMS
                        Utils.toLog(
                            TAG,
                            "fillFromCursorOK SMS_RECEIVED_SERVER_DEPOT By Agency PhoneNumber:$phoneNumber body:$body"
                        )
                        true
                    }
                }
            }
        }
    }

    private fun isFromPerson(mBody: String?, wordsPerson: CopyOnWriteArrayList<String>?): Boolean {
        return if (Utils.isNull(mBody)) {
            false
        } else {
            // Case By Person
            if (Utils.isNull(wordsPerson)) {
                false
            } else {
                if (wordsPerson!!.size == 0) {
                    false
                } else {
                    var oneNotExist = false
                    for (wordItem in wordsPerson) {
                        if (Utils.isNullOrEmpty(wordItem)) {
                            return false
                        } else {
                            if (!mBody!!.contains(wordItem.toString().trim().toLowerCase())) {
                                // Case Not contain Item
                                oneNotExist = true
                                break
                            }
                        }
                    }
                    if (oneNotExist) {
                        Utils.toLog(TAG,"SMS_RECEIVED_SERVER_DEPOT isFromPerson STOP Mean On Word in list is not found so Go check if Not agency")
                        // Mean On Word in list is not found so Go check if Not agency
                        false
                    } else {
                        Utils.toLog(TAG, "SMS_RECEIVED_SERVER_DEPOT isFromPerson STOP  Succes All words Found in SMS")
                        true
                    }
                }
            }
        }
    }// YOU NEED IMPLEMENT DETECT BAD MESSAGE CODE// YOU NEED IMPLEMENT DETECT BAD MESSAGE CODE// YOU NEED IMPLEMENT DETECT BAD MESSAGE CODE// No Special treatement Require// No Special treatement Require// No Special treatement Require// No Special treatement Require// No Special treatement Require// Allow Money 0 .. BackEnd will Bock and save in DB

    // Allow Money 0 .. BackEnd will Bock and save in DB
     fun isValidObject(type: MessageType): Boolean{
        if (type == MessageType.UNKNOWN_MEAN_LOG){
            return false
        }else{
            if (!Utils.isServerPhoneNumber(phoneNumber!!)){
                return false
            }else{
                when (type) {
                    MessageType.SMS_RECEIVED_SERVER_DEPOT ->  {
                        if (Utils.isNullOrEmpty(personPhone)) {
                            return false
                        } else {
                            if (Utils.isNullOrEmpty(reference)) {
                                return false
                            } else {
                                // Allow Money 0 .. BackEnd will Bock and save in DB
                                return true
                            }
                        }
                    }
                    MessageType.SMS_RECEIVED_SERVER_TRANSFERT_MEAN_PERFORM_RETRAIT -> {
                        if (Utils.isNullOrEmpty(personPhone)) {
                            return false
                        } else {
                            if (Utils.isNullOrEmpty(reference)) {
                                return false
                            } else {
                                // Allow Money 0 .. BackEnd will Bock and save in DB
                                return true
                            }
                    }
                    }
                    else -> return false
                }
            }

        }

     }

    fun fillFromSentResult(
        phone3UniqueID: String?,
        id: String,
        msg: String,
        smsSendFailed: ComTag
    ) {
        this.phone3UniqueID =phone3UniqueID
        this.idOnMobileDb = id
        this.body = msg
    }
}