package com.centenier.roland.yamonnaie.enums

enum class SocketDataFormat(val value: Int) {
    UTF_8(1), BINARY(2), PONG_PACKET(10), UNKNOW(4);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): SocketDataFormat {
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