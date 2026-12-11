package com.example.acebook_android

object TokenManager {
    var token: String? = null

    suspend fun tokenOrNull(): String? {
        val currentToken: String = token ?: return null

        val validity: ApiUtil.TokenValidity? = tryAndLogCall { api.checkTokenIsValid("Bearer $currentToken") }

        return if (validity == null || validity.valid == false) null
        else currentToken
    }
}