package com.centenier.roland.yamonnaie.enums

enum class MessageType(val value: Int) {
    SMS_RECEIVED_SERVER_DEPOT(1),
    SMS_RECEIVED_SERVER_TRANSFERT_MEAN_PERFORM_RETRAIT(2),
    SMS_RECEIVED_PERSON_ACHAT(3),
    UNKNOWN_MEAN_LOG(4);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): MessageType {
            var resp = UNKNOWN_MEAN_LOG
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