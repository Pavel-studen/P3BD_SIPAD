package com.example.sipad.data.remote

import com.google.gson.JsonParser
import retrofit2.Response

class UnauthorizedException(message: String) : Exception(message)

object ApiErrorParser {

    /**
     * Extracts the first validation field error or top-level `message`
     * from a Laravel JSON error response, matching `formatApiError()` in SIPAD_FE.
     */
    fun parseMessage(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback

        return runCatching {
            val obj = JsonParser.parseString(rawBody).asJsonObject
            val errorsObj = obj.get("errors")?.takeIf { it.isJsonObject }?.asJsonObject
            if (errorsObj != null) {
                for (entry in errorsObj.entrySet()) {
                    val value = entry.value
                    if (value.isJsonArray && value.asJsonArray.size() > 0) {
                        val firstMsg = value.asJsonArray[0].asString
                        if (firstMsg.isNotBlank()) return firstMsg
                    } else if (value.isJsonPrimitive && value.asString.isNotBlank()) {
                        return value.asString
                    }
                }
            }

            val message = obj.get("message")?.takeIf { it.isJsonPrimitive }?.asString
            if (!message.isNullOrBlank()) {
                message
            } else {
                fallback
            }
        }.getOrDefault(fallback)
    }

    fun <T> toException(response: Response<T>, fallbackPrefix: String): Exception {
        val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
        val parsed = parseMessage(rawBody, "$fallbackPrefix (HTTP ${response.code()})")
        return if (response.code() == 401) {
            UnauthorizedException(parsed)
        } else {
            Exception(parsed)
        }
    }
}
