package com.familycontrol.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Talks only to a privately hosted Family Control gateway.
 * Never embed a paid model provider key in the Android application.
 */
internal object OnlineAiClient {
    fun ask(endpoint: String, accessToken: String, messages: List<Pair<String,String>>): String {
        val url = URL(endpoint.trim())
        require(url.protocol == "https" && !url.host.isNullOrBlank() &&
            url.userInfo == null && url.query == null && url.ref == null) {
            "Укажите HTTPS-адрес вашего AI-сервера."
        }
        require(accessToken.length >= 24) { "Не настроен токен доступа к AI-серверу." }
        val payload = JSONObject().put("messages",JSONArray().apply {
            messages.takeLast(12).forEach { (role,content) ->
                put(JSONObject().put("role",if(role=="user") "user" else "assistant")
                    .put("content",content.take(2000)))
            }
        })
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10000
            connection.readTimeout = 30000
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type","application/json; charset=utf-8")
            connection.setRequestProperty("Accept","application/json")
            connection.setRequestProperty("Authorization","Bearer $accessToken")
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (connection.responseCode !in 200..299) throw IllegalStateException(
                "AI-сервер вернул HTTP ${connection.responseCode}"
            )
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText().take(20000) }
            val answer = JSONObject(response).optString("reply").trim()
            require(answer.isNotEmpty()) { "AI-сервер вернул пустой ответ." }
            return answer.take(6000)
        } finally {
            connection.disconnect()
        }
    }
}
