package com.centenier.roland.yamonnaie.presenters

import android.content.Context
import com.centenier.roland.yamonnaie.utils.Constants
import org.apache.http.HttpResponse
import org.apache.http.client.HttpClient
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpPost
import org.apache.http.client.methods.HttpPut
import org.apache.http.entity.StringEntity
import org.apache.http.impl.client.DefaultHttpClient
import org.apache.http.params.BasicHttpParams
import org.apache.http.params.HttpConnectionParams
import org.apache.http.params.HttpParams
import org.json.JSONException
import org.json.JSONObject
import java.io.*
import java.net.HttpURLConnection
import java.net.URL

/**
 * Created by admin on 16/10/2018.
 */
abstract class Sender {
    private val TAG = javaClass.simpleName
    @Throws(Exception::class, Error::class)
    fun sendBase(isPingDone: Boolean): String {
        val result = mBody()
        var response = ""
        val url = mUrl()
        if (mUsingDelete()) {
            val d = DeleteItemNetworkUtilities()
            response = d.getResponseFromHttpUrl(url, isPingDone)
            return response // Stop request here
        }
        response = if (mUsingPost()) {
            // Post
            val p = PostItemNetworkUtilities()
            p.getResponseFromHttpUrl(result, url, isPingDone)
        } else {
            // Put
            val p = PutItemNetworkUtilities()
            p.getResponseFromHttpUrl(result, url, isPingDone)
        }
        return response
    }

    fun download(): String {
        var response = ""
        val url = mUrl()
        try {
            val g = GetNetworkUtilities()
            response = g.getResponseFromHttpUrl(url)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return response
    }

    private val context: Context
        private get() = mContext()

    private inner class PutItemNetworkUtilities {
        @Throws(Exception::class)
        fun getResponseFromHttpUrl(obj: String, url: String, isPingDone: Boolean): String {
            try {
                if (isPingDone) {
                    return request(url, obj)
                } else {
                    if (isPingOk) {
                        return request(url, obj)
                    }
                }
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            return Constants.SERVER_ERROR
        }

        @Throws(Exception::class, Error::class)
        private fun request(url: String, obj: String): String {
            val httpclient: HttpClient
            val httpPut = HttpPut(url)
            val response: HttpResponse
            val httpParameters: HttpParams = BasicHttpParams()
            HttpConnectionParams.setConnectionTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
            HttpConnectionParams.setSoTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
            httpclient = DefaultHttpClient(httpParameters)
            httpPut.entity = StringEntity(obj, "UTF-8")
            httpPut.setHeader("Content-type", "application/json")
            response = httpclient.execute(httpPut)
            val reader = BufferedReader(InputStreamReader(response.entity.content, "UTF-8"))
            val builder = StringBuilder()
            var line: String? = null
            while (reader.readLine().also { line = it } != null) {
                builder.append(line).append("\n")
            }
            return builder.toString()
        }
    }

    private inner class DeleteItemNetworkUtilities {
        @Throws(Exception::class)
        fun getResponseFromHttpUrl(mUrl: String, isPingDone: Boolean): String {
            try {
                val url = URL(mUrl)
                if (isPingDone) {
                    return request(url)
                } else {
                    if (isPingOk) {
                        return request(url)
                    }
                }
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return Constants.SERVER_ERROR
        }

        @Throws(Exception::class, Error::class)
        private fun request(url:URL):String {
            val conn = url.openConnection() as HttpURLConnection
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept-Type", "application/json")
            conn.readTimeout = Constants.VOLLEY_TIME_OUT
            conn.connectTimeout = Constants.VOLLEY_TIME_OUT
            conn.requestMethod = "DELETE"
            conn.doInput = true

            // Add body
            val o = JSONObject()
            // o.put("id_android", id)
            conn.doOutput = true
            val outStr = OutputStreamWriter(
                conn.outputStream
            )
            outStr.write(o.toString())
            outStr.close()

            // input stream to read file - with 8k buffer
            val input: InputStream = BufferedInputStream(conn.inputStream)
            val bufferSize = 1024
            val buffer = CharArray(bufferSize)
            val out = StringBuilder()
            var count = 0
            val `in`: Reader = InputStreamReader(input, "UTF-8")
            while (true) {
                count = `in`.read(buffer, 0, buffer.size)
                if (count < 0) break
                out.append(buffer, 0, count)
            }
            input.close()
            return out.toString()
        }
    }

    private inner class PostItemNetworkUtilities {
        @Throws(Exception::class)
        fun getResponseFromHttpUrl(obj: String, url: String, isPingDone: Boolean): String {
            try {
                if (isPingDone) {
                    return request(url, obj)
                } else {
                    if (isPingOk) {
                        return request(url, obj)
                    }
                }
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            return Constants.SERVER_ERROR
        }

        @Throws(Exception::class, Error::class)
        private fun request(url: String, obj: String): String {
            val httpclient: HttpClient
            val httppost = HttpPost(url)
            val response: HttpResponse
            val httpParameters: HttpParams = BasicHttpParams()
            HttpConnectionParams.setConnectionTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
            HttpConnectionParams.setSoTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
            httpclient = DefaultHttpClient(httpParameters)
            httppost.entity = StringEntity(obj, "UTF-8")
            httppost.setHeader("Content-type", "application/json")
            // httppost.setHeader("Authorization",Constants.TOKEN_HEADER_NAME + getToken());
            response = httpclient.execute(httppost)
            val reader = BufferedReader(InputStreamReader(response.entity.content, "UTF-8"))
            val builder = StringBuilder()
            var line: String? = null
            while (reader.readLine().also { line = it } != null) {
                builder.append(line).append("\n")
            }
            return builder.toString()
        }
    }

    inner class GetNetworkUtilities {
        @Throws(Exception::class)
        fun getResponseFromHttpUrl(base_url: String?): String {
            try {
                if (isPingOk) {
                    val httpclient: HttpClient
                    val httpget = HttpGet(base_url)
                    val response: HttpResponse
                    val httpParameters: HttpParams = BasicHttpParams()
                    HttpConnectionParams.setConnectionTimeout(
                        httpParameters,
                        Constants.VOLLEY_TIME_OUT
                    )
                    HttpConnectionParams.setSoTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
                    httpclient = DefaultHttpClient(httpParameters)
                    httpget.setHeader("Content-type", "application/json;charset=UTF-8")
                    httpget.setHeader("Accept-Type", "application/json")
                    // httpget.setHeader("Authorization",Constants.TOKEN_HEADER_NAME + getToken());
                    response = httpclient.execute(httpget)
                    val reader = BufferedReader(InputStreamReader(response.entity.content, "UTF-8"))
                    val builder = StringBuilder()
                    var line: String? = null
                    while (reader.readLine().also { line = it } != null) {
                        builder.append(line).append("\n")
                    }
                    return builder.toString()
                }
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            return Constants.SERVER_ERROR
        }

        @Throws(Exception::class)
        fun getResponseFromHttpUrl(base_url: String, coucheId: Int): String {
            try {
                // multi ping not Work Well for Paging
                val url = base_url + coucheId
                val httpclient: HttpClient
                val httpget = HttpGet(url)
                val response: HttpResponse
                val httpParameters: HttpParams = BasicHttpParams()
                HttpConnectionParams.setConnectionTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
                HttpConnectionParams.setSoTimeout(httpParameters, Constants.VOLLEY_TIME_OUT)
                httpclient = DefaultHttpClient(httpParameters)
                httpget.setHeader("Content-type", "application/json;charset=UTF-8")
                httpget.setHeader("Accept-Type", "application/json")
                // httpget.setHeader("Authorization",Constants.TOKEN_HEADER_NAME + getToken());
                response = httpclient.execute(httpget)
                val reader = BufferedReader(InputStreamReader(response.entity.content, "UTF-8"))
                val builder = StringBuilder()
                var line: String? = null
                while (reader.readLine().also { line = it } != null) {
                    builder.append(line).append("\n")
                }
                return builder.toString()
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            return Constants.SERVER_ERROR
        }
    }// 200 = "OK" && 301 "Google: you again what you want"

    // 5 centi
    @get:Throws(Exception::class)
    val isPingOk: Boolean
        get() {
            val url = URL(Constants.BASE_URL)
            val urlc = url.openConnection() as HttpURLConnection
            urlc.connectTimeout = Constants.VOLLEY_PING_TIME // 5 centi
            urlc.connect()
            return if (urlc.responseCode == 200 || urlc.responseCode == 301) {        // 200 = "OK" && 301 "Google: you again what you want"
                urlc.disconnect()
                true
            } else {
                urlc.disconnect()
                false
            }
        }

    inner class SendRes {
        var value: String? = null
            get() {
                if (field == null) field = ""
                return field
            }
        var state: State? = null
            get() {
                if (field == null) field = State.UNKWNOW
                return field
            }
    }

    enum class RunResult(private val data: Int) {
        TRUE(0), FALSE(1), EXCEPTION_ERROR(2), UNKWNOW(3);

        fun _equals(value: Int): Boolean {
            return data == value
        }

        companion object {
            fun find(value: Int): RunResult {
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

    enum class State(private val data: Int) {
        NEED_SYNCHO(0), STATE_ERROR(1), OK(2), UNKWNOW(3);

        fun _equals(value: Int): Boolean {
            return data == value
        }

        companion object {
            fun find(value: Int): State {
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

    abstract fun mUsingPost(): Boolean
    abstract fun mUsingDelete(): Boolean
    abstract fun mContext(): Context
    abstract fun mBody(): String
    abstract fun mUrl(): String
    abstract fun send(): String
}