package com.mnksh.hermesgo.data.remote.auth

import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import javax.inject.Provider

suspend fun HttpRequestBuilder.authenticate(repoProvider: Provider<ConnectionRepository>) {
    val config = repoProvider.get().getActiveConnection()
    val key = config?.apiKey
    if (!key.isNullOrBlank()) {
        bearerAuth(key)
    }
}
