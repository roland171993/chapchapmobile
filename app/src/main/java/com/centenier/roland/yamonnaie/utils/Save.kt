package com.centenier.roland.yamonnaie.utils

import android.content.Context
import android.preference.PreferenceManager
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*

/**
 * Created by Obrina.KIMI on 12/7/2017.
 */
object Save {
    /**
     * Save string to preferences
     *
     * @param string
     * @param key
     * @param mContext
     * @return
     */
    fun saveString(string: String?, key: String?, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putString(key, string)
        return editor.commit()
    }

    fun saveBoolean(b: Boolean?, key: String?, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putBoolean(key, b!!)
        return editor.commit()
    }

    fun loadBoolean(key: String?, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        return prefs.getBoolean(key, false)
    }

    /**
     * Load string from preferences
     *
     * @param key
     * @param mContext
     * @return
     */
    fun loadString(key: String?, mContext: Context): String? {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        return prefs.getString(key, null)
    }

    fun saveJsonObject(jObject: JSONObject, key: String?, mContext: Context): Boolean {
        val objToString = jObject.toString()
        return saveString(objToString, key, mContext)
    }

    fun loadJsonObject(key: String?, mContext: Context): JSONObject? {
        val jObject: JSONObject
        return try {
            jObject = JSONObject(loadString(key, mContext))
            jObject
        } catch (e: JSONException) {
            e.printStackTrace()
            null
        }
    }

    fun saveJsonArray(jArray: JSONArray, key: String, mContext: Context): Boolean {
        val arrayToString = jArray.toString()
        return defaultSaveString(arrayToString, key, mContext)
    }

    fun loadJsonArray(key: String, mContext: Context): JSONArray? {
        val jArray: JSONArray
        return try {
            jArray = JSONArray(defaultLoadString(key, mContext))
            jArray
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Save int to preferences
     *
     * @param value
     * @param key
     * @param mContext
     * @return
     */
    fun saveInt(value: Int, key: String?, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putInt(key, value)
        return editor.commit()
    }

    fun saveLong(value: Long, key: String?, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putLong(key, value)
        return editor.commit()
    }

    /**
     * Load int from preferences
     *
     * @param key
     * @param mContext
     * @return
     */
    fun loadInt(key: String?, mContext: Context): Int {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        return prefs.getInt(key, -1)
    }

    fun loadLong(key: String?, mContext: Context): Long {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        return prefs.getLong(key, -1)
    }

    /**
     * Save string array to preferences
     *
     * @param array
     * @param arrayName
     * @param mContext
     * @return
     */
    fun saveArray(array: Array<String?>, arrayName: String, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putInt(arrayName + "_size", array.size)
        for (i in array.indices) editor.putString(arrayName + "_" + i, array[i])
        return editor.commit()
    }

    /**
     * Add string to a string element in preferences
     *
     * @param item
     * @param arrayName
     * @param mContext
     * @return
     */
    fun addToArray(item: String?, arrayName: String, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val size = prefs.getInt(arrayName + "_size", 0)
        val editor = prefs.edit()
        editor.putInt(arrayName + "_size", size + 1)
        editor.putString(arrayName + "_" + size, item)
        return editor.commit()
    }

    /**
     * Load string array from preferences
     *
     * @param arrayName
     * @param mContext
     * @return
     */
    fun loadArray(arrayName: String, mContext: Context): Array<String?> {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val size = prefs.getInt(arrayName + "_size", 0)
        val array = arrayOfNulls<String>(size)
        for (i in 0 until size) array[i] = prefs.getString(arrayName + "_" + i, null)
        return array
    }

    /**
     * Save integer array to preferences
     *
     * @param array
     * @param arrayName
     * @param mContext
     * @return
     */
    fun saveArray(array: IntArray, arrayName: String, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val editor = prefs.edit()
        editor.putInt(arrayName + "_size", array.size)
        for (i in array.indices) editor.putInt(arrayName + "_" + i, array[i])
        return editor.commit()
    }

    /**
     * Add integer to integer array in preferences
     *
     * @param item
     * @param arrayName
     * @param mContext
     * @return
     */
    fun addToArray(item: Int, arrayName: String, mContext: Context): Boolean {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val size = prefs.getInt(arrayName + "_size", 0)
        val editor = prefs.edit()
        editor.putInt(arrayName + "_size", size + 1)
        editor.putInt(arrayName + "_" + size, item)
        return editor.commit()
    }

    /**
     * Load integer array from preferences
     *
     * @param arrayName
     * @param mContext
     * @return
     */
    fun loadIntArray(arrayName: String, mContext: Context): IntArray {
        val prefs = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        val size = prefs.getInt(arrayName + "_size", 0)
        val array = IntArray(size)
        for (i in 0 until size) array[i] = prefs.getInt(arrayName + "_" + i, 0)

        //for (int i = 0; i < array.length; i++)
        //   System.out.println("load index :" + i + " content:" + array[i]);
        return array
    }

    /**
     * Remove item from integer array in preferences
     *
     * @param index
     * @param arrayName
     * @param mContext
     * @return
     */
    fun removeFromIntArray(index: Int, arrayName: String, mContext: Context): Boolean {
        val array = loadIntArray(arrayName, mContext)
        //        for (int i = 0; i < array.length; i++)
//            System.out.println("removeFromIntArray index :" + i + " content:" + array[i]);
        val arrayRem = removeElement(array, index)
        //        for (int i = 0; i < arrayRem.length; i++)
//            System.out.println("after removeFromIntArray index :" + i + " content:" + arrayRem[i]);
        removeArray(arrayName, mContext)
        // System.out.println("save :" + saveArray(arrayRem, arrayName, mContext));
        val array2 = loadIntArray(arrayName, mContext)
        //        for (int i = 0; i < array2.length; i++)
//            System.out.println("reload index :" + i + " content:" + array2[i]);
        return true
    }

    /**
     * Destroy array in preferences
     *
     * @param arrayName
     * @param mContext
     * @return
     */
    fun removeArray(arrayName: String, mContext: Context): Boolean {
        val preferences = mContext.getSharedPreferences(Constants.SAVE_PREFERENCE_NAME, 0)
        return preferences.edit().remove(arrayName + "_size").commit()
    }

    /**
     * Remove element at index from array
     *
     * @param index
     * @param arrayName
     * @param mContext
     * @return
     */
    fun removeFromArray(index: Int, arrayName: String, mContext: Context): Boolean {
        val array = loadArray(arrayName, mContext)
        val arrayRem = removeElement(array, index)
        removeArray(arrayName, mContext)
        return saveArray(arrayRem, arrayName, mContext)
    }

    /**
     * Remove element from array
     *
     * @param input   - input array
     * @param element - index of element
     * @return - output array
     */
    private fun removeElement(input: IntArray, element: Int): IntArray {
        val list: MutableList<Int> = ArrayList()
        for (index in input.indices) {
            list.add(input[index])
        }
        //        for (int i = 0; i < list.size(); i++)
//            System.out.println("removeElement index :" + i + " " + list.get(i));
        list.removeAt(element)
        val output = IntArray(input.size - 1)
        for (i in list.indices) output[i] = list[i]
        return output
    }

    /**
     * Remove element from array
     *
     * @param input   -        input array
     * @param element - index of element
     * @return- output array
     */
    private fun removeElement(input: Array<String?>, element: Int): Array<String?> {
        val list: MutableList<String?> = ArrayList()
        for (index in input.indices) {
            list.add(input[index])
        }
        list.removeAt(element)
        val output = arrayOfNulls<String>(input.size - 1)
        for (i in list.indices) output[i] = list[i]
        return output
    }

    fun defaultSaveString(key: String, value: String, context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = prefs.edit()
        editor.putString(key, value)
        return editor.commit()
    }

    fun defaultSaveStringAsyn(key: String, value: String, context: Context) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = prefs.edit()
        editor.putString(key, value)
        editor.apply()
    }

    @Throws(Exception::class)
    fun defaultLoadString(key: String, context: Context): String? {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getString(key, "")
    }

    fun defaultSaveInt(key: String, value: Int, context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = prefs.edit()
        editor.putInt(key, value)
        return editor.commit()
    }

    fun defaultLoadInt(key: String, context: Context): Int {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getInt(key, 0)
    }

    fun defaultSaveBoolean(key: String, value: Boolean, context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = prefs.edit()
        editor.putBoolean(key, value)
        return editor.commit()
    }

    fun defaultLoadBoolean(key: String, context: Context): Boolean {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return prefs.getBoolean(key, false)
    }
}