package com.centenier.roland.yamonnaie.utils.validator

import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.validator.ResponseValidator.Code

/**
 * Created by admin on 16/11/2018.
 */
object ResponseValidator {
    private const val TAG = "ResponseValidator"
    fun getCode(response: String): Code {
        var cd = Code.UNKWNOW
        cd = if (response.toString().trim() != ""
            && !response.toString().trim()
                .contentEquals(Constants.SERVER_ERROR)
            && !response.toString().trim()
                .contentEquals(Constants.RESPONSE_EMPTY)
            && !response.toString().trim()
                .contains(Constants.SERVER_ERROR_FAILURE)
            && !response.toString().trim().contains("{\"error\":{")
        ) {
            Code.GOOD
        } else {
            Code.BAD_RESPONSE
        }
        if (response.toString().trim()
                .contentEquals(Constants.RESPONSE_EMPTY) || response.toString().trim()
                .contentEquals(Constants.RESPONSE_EMPTY_OTHER) || response.toString().trim()
                .contentEquals(Constants.RESPONSE_EMPTY_OBJ)) {
            cd = Code.EMPTY
        }
        return cd
    }

    enum class Code(private val data: Int) {
        BAD_RESPONSE(0), EMPTY(1), GOOD(2), UNKWNOW(3);

        fun _equals(value: Int): Boolean {
            return data == value
        }

        companion object {
            fun find(value: Int): Code {
                var resp = UNKWNOW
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
}