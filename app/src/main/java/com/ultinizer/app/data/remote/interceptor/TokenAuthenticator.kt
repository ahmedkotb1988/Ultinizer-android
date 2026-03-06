package com.ultinizer.app.data.remote.interceptor

import com.ultinizer.app.data.remote.api.AuthApi
import com.ultinizer.app.data.remote.dto.auth.RefreshRequestDto
import com.ultinizer.app.data.storage.TokenStorage
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Provider

class TokenAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val authApiProvider: Provider<AuthApi>,
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        // Don't try to refresh tokens for auth endpoints (login, register, refresh, forgot/reset password)
        val path = response.request.url.encodedPath
        if (path.contains("/auth/login") ||
            path.contains("/auth/register") ||
            path.contains("/auth/refresh") ||
            path.contains("/auth/forgot-password") ||
            path.contains("/auth/reset-password")) {
            return null
        }

        // Avoid infinite loop: if we already retried, stop
        if (responseCount(response) >= 2) {
            tokenStorage.clearTokens()
            return null
        }

        val refreshToken = tokenStorage.refreshToken ?: run {
            tokenStorage.clearTokens()
            return null
        }

        return try {
            val refreshResponse = authApiProvider.get()
                .refreshToken(RefreshRequestDto(refreshToken))
                .execute()

            if (refreshResponse.isSuccessful) {
                val body = refreshResponse.body()
                if (body != null && body.success && body.data != null) {
                    tokenStorage.saveTokens(
                        accessToken = body.data.accessToken,
                        refreshToken = body.data.refreshToken,
                    )
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.data.accessToken}")
                        .build()
                } else {
                    tokenStorage.clearTokens()
                    null
                }
            } else {
                tokenStorage.clearTokens()
                null
            }
        } catch (e: Exception) {
            Timber.e(e, "Token refresh failed")
            tokenStorage.clearTokens()
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
