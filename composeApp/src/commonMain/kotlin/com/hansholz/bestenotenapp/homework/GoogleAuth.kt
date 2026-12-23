package com.hansholz.bestenotenapp.homework

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_google_connect_failed
import bestenotenapp.composeapp.generated.resources.message_google_connect_failed_reason
import bestenotenapp.composeapp.generated.resources.message_google_login_timeout
import bestenotenapp.composeapp.generated.resources.message_google_permissions_missing
import bestenotenapp.composeapp.generated.resources.message_google_unreachable
import com.hansholz.bestenotenapp.api.PlatformOidcConstants
import com.hansholz.bestenotenapp.api.codeAuthFlowFactory
import com.hansholz.bestenotenapp.security.kSafeProvider
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.getString
import org.publicvalue.multiplatform.oidc.OpenIdConnectClient
import org.publicvalue.multiplatform.oidc.OpenIdConnectException
import org.publicvalue.multiplatform.oidc.appsupport.CodeAuthFlowFactory
import org.publicvalue.multiplatform.oidc.types.CodeChallengeMethod
import org.publicvalue.multiplatform.oidc.types.remote.AccessTokenResponse
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

interface GoogleAuthProvider {
    suspend fun signIn()

    suspend fun getAccessToken(forceRefresh: Boolean = false): String?

    suspend fun signOut()
}

class MissingGoogleAuthException(
    message: String,
) : IllegalStateException(message)

class KSafeGoogleAuthProvider(
    private val kSafe: KSafe,
    private val factory: CodeAuthFlowFactory = codeAuthFlowFactory,
) : GoogleAuthProvider {
    private val scopes =
        "https://www.googleapis.com/auth/calendar.app.created " +
            "https://www.googleapis.com/auth/calendar.calendarlist.readonly"
    private val googleClient =
        OpenIdConnectClient {
            endpoints {
                authorizationEndpoint = "https://accounts.google.com/o/oauth2/v2/auth"
                tokenEndpoint = "https://oauth2.googleapis.com/token"
            }

            clientId = PlatformOidcConstants.googleClientId
            clientSecret = PlatformOidcConstants.googleClientSecret.ifBlank { null }
            scope = scopes
            codeChallengeMethod = CodeChallengeMethod.S256
            redirectUri = PlatformOidcConstants.googleRedirectUrl

            disableNonce = true
        }

    override suspend fun signIn() {
        val flow = factory.createAuthFlow(googleClient)
        val request =
            CoroutineScope(Dispatchers.Main).async {
                flow.getAccessToken(
                    configureAuthUrl = {
                        parameters.append("access_type", "offline")
                        parameters.append("prompt", "consent")
                        parameters.append("include_granted_scopes", "true")
                    },
                    configureTokenExchange = null,
                )
            }
        return try {
            val response = withTimeoutOrNull(5.minutes) { request.await() } ?: error(getString(Res.string.message_google_login_timeout))
            val grantedScopes =
                response.scope
                    .orEmpty()
                    .split(' ')
                    .toSet()
            if (scopes.split(' ').all { it in grantedScopes }) {
                save(response)
            } else {
                error(getString(Res.string.message_google_permissions_missing))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw MissingGoogleAuthException(
                e.message?.let { getString(Res.string.message_google_connect_failed_reason, it) } ?: getString(Res.string.message_google_connect_failed),
            )
        } finally {
            request.cancel()
        }
    }

    override suspend fun getAccessToken(forceRefresh: Boolean): String? {
        val accessToken = kSafeProvider(kSafe) { get("homeworkGoogleAccessToken", "") }.takeIf { it.isNotBlank() }
        val expiresAt = kSafeProvider(kSafe) { get("homeworkGoogleAccessTokenExpiresAt", 0L) }
        val now = Clock.System.now().epochSeconds
        // Google access tokens live at most an hour, a later expiry means the device clock was ahead when it was saved
        if (!forceRefresh && accessToken != null && now < expiresAt - 60 && expiresAt - now <= 3600) {
            return accessToken
        }

        val refreshToken = kSafeProvider(kSafe) { get("homeworkGoogleRefreshToken", "") }.takeIf { it.isNotBlank() } ?: return null
        return try {
            val response = googleClient.refreshToken(refreshToken)
            save(response, refreshToken)
            response.access_token
        } catch (_: OpenIdConnectException.TechnicalFailure) {
            currentCoroutineContext().ensureActive()
            error(getString(Res.string.message_google_unreachable))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun save(
        response: AccessTokenResponse,
        previousRefreshToken: String? = null,
    ) {
        kSafeProvider(kSafe) {
            putSecure("homeworkGoogleAccessToken", response.access_token)
            putSecure("homeworkGoogleRefreshToken", response.refresh_token ?: previousRefreshToken.orEmpty())
            put("homeworkGoogleAccessTokenExpiresAt", Clock.System.now().epochSeconds + (response.expires_in ?: 3600))
        }
    }

    override suspend fun signOut() {
        listOf(
            "homeworkGoogleAccessToken",
            "homeworkGoogleRefreshToken",
            "homeworkGoogleAccessTokenExpiresAt",
        ).forEach { kSafe.deleteDirect(it) }
    }
}
