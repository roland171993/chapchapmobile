package com.centenier.roland.yamonnaie.interfaces

import androidx.annotation.StringRes

interface OnSocketLoadingCompleteListener {
    fun onShowToastIfActivity(@StringRes stringID: Int)
    fun onConnected()
    fun onNotConnected()
    fun onMessageReceived(message: String?)
    fun onErrorOrFailed(message: String?)
}