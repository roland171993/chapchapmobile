package com.centenier.roland.yamonnaie.enums

enum class ComTag(val value: Int) {
    SMS_SAVE_AND_PROCESS(1),
    SMS_SEND_TO_PERSON(2),
    SMS_SEND_FAILED(3),
    SMS_SEND_SUCCES(4),
    CLIENT_MONEY_SEND_TO_PERSON_START(5),
    MONEY_SEND_TO_PERSON_FAILED(6),
    MONEY_SEND_TO_PERSON_SUCCES(7),
    SERVICE_START_SENDING_SMS(8),
    SERVICE_STOP_SENDING_SMS(9),
    IS_SERVER_ONLINE(10),
    SERVER_CONNECTED(11),
    SERVER_SAID_START_TRANSFERT_OR_SMS_TO_PERSON(12),
    SERVER_DISCONNECTED_OR_LOCK(13),
    SERVER_SAID_TRANSFERT_DONE_WELL_RECEIVED(14),
    CLIENT_OPERATOR_DECODE_MSG_FAILED(15),
    CLIENT_STOP_ALARM(16),
    CLIENT_SMS_SEND_TO_PERSON_START(17),
    CLIENT_BUY_SMS_FAILED(18),
    CLIENT_BUY_SMS_SUCCES(19),
    SERVER_SAID_SMS_EXPIRED(20),
    SERVER_SAID_NEED_BUY_SMS(21),
    UNKNOWN(0);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): ComTag {
            var resp = UNKNOWN
            for (var2 in values().indices) {
                if (values()[var2]._equals(value)) {
                    resp = values()[var2]
                    break
                }
            }
            return resp
        }
    }
}