package com.centenier.roland.yamonnaie.interfaces

interface OnAsyncOperationComplete {
    fun onError(errorDetail: String?)
    fun onSucces(succesMsg: String?)
}