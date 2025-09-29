package com.centenier.roland.yamonnaie.enums

enum class Operators(val value: Int) {
    MTN(1), MOOV(2), ORANGE(3), UNKNOW(4);

    fun _equals(value: Int): Boolean {
        return this.value == value
    }

    companion object {
        fun find(value: Int): Operators {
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