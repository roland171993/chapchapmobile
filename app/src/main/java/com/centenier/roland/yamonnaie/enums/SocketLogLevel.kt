package com.centenier.roland.yamonnaie.enums

enum class SocketLogLevel(val value: Int) {
    None(0), Info(1), Verbose(2), Debug(3), UNKNOW(4);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): SocketLogLevel {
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