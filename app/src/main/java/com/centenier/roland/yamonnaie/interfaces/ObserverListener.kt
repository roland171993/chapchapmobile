package com.centenier.roland.yamonnaie.interfaces

import com.centenier.roland.yamonnaie.model.MessageEB

interface ObserverListener {
    fun register()
    fun unRegister()
    fun sendSignal(msg:MessageEB)
}