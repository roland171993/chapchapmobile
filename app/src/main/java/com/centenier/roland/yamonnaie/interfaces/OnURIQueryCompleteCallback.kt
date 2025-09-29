package com.centenier.roland.yamonnaie.interfaces

import com.centenier.roland.yamonnaie.model.PersonMessage
import org.json.JSONArray
import java.util.concurrent.CopyOnWriteArrayList

interface OnURIQueryCompleteCallback {
    fun onError(message: String?)
    fun onSucces(responseString: String?, responseJSON: JSONArray?, size: Long)
    fun onSucces(personList: CopyOnWriteArrayList<PersonMessage>)
}