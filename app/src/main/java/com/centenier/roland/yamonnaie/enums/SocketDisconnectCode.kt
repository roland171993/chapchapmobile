package com.centenier.roland.yamonnaie.enums

enum class SocketDisconnectCode(val value: Int) {
    NORMAL_CLOSURE(1000), SERVER_SHUTTING_DOWN_OR_BROWSER_PAGE(1001), PROTOCOL_ERROR(1002), UNEXPECTED_DATA_RECEIVED(
        1003
    ),
    INVALID_PAYLOAD_DATA(1007), MESSAGE_VIOLATES_POLICY(1008), TOO_LARGE_MESSAGE_RECEIVED(1009), EXTENSION_COULD_NOT_NEGOTIATED(
        1010
    ),
    UNEXPECTED_ERROR(1011), UNKNOW(4);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): SocketDisconnectCode {
            var resp = UNKNOW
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