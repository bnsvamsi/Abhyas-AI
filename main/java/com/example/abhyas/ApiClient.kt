package com.example.abhyas

import android.content.Context
import androidx.activity.ComponentActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {

    private const val BASE_URL =
        "http://192.168.34.214:5000"

    fun post(
        context: Context,
        endpoint: String,
        data: JSONObject,
        callback: (Boolean, String, JSONObject?) -> Unit
    ) {

        val activity = context as? ComponentActivity ?: return

        Thread {

            var success = false
            var message = "Could not connect to server"
            var response: JSONObject? = null

            var connection: HttpURLConnection? = null

            try {

                val url = URL("$BASE_URL/$endpoint")

                connection =
                    url.openConnection() as HttpURLConnection

                connection.apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 15000
                    doOutput = true

                    setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                    )

                    setRequestProperty(
                        "Accept",
                        "application/json"
                    )
                }

                connection.outputStream.use { output ->
                    output.write(
                        data.toString().toByteArray(Charsets.UTF_8)
                    )
                }

                val code = connection.responseCode

                val stream =
                    if (code in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val result = stream?.bufferedReader()?.use {
                    it.readText()
                } ?: ""

                if (result.isNotBlank()) {

                    response = JSONObject(result)

                    success =
                        code in 200..299 &&
                                response?.optBoolean("success", false) == true

                    message = response?.optString(
                        "message",
                        "Unknown server response"
                    ) ?: "Unknown server response"

                } else {

                    message = "Server returned an empty response. HTTP $code"
                }

            } catch (e: Exception) {

                message = "Connection error: ${e.message}"

            } finally {

                connection?.disconnect()
            }

            activity.runOnUiThread {

                if (!activity.isFinishing && !activity.isDestroyed) {
                    callback(success, message, response)
                }
            }

        }.start()
    }
}