package com.hansholz.bestenotenapp.google

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.language_tag
import bestenotenapp.composeapp.generated.resources.message_google_account_mismatch
import bestenotenapp.composeapp.generated.resources.message_google_connect_failed
import bestenotenapp.composeapp.generated.resources.message_google_connect_failed_reason
import bestenotenapp.composeapp.generated.resources.message_google_connection_expired
import bestenotenapp.composeapp.generated.resources.message_google_login_blocked
import bestenotenapp.composeapp.generated.resources.message_google_login_browser
import bestenotenapp.composeapp.generated.resources.message_google_login_cancelled
import bestenotenapp.composeapp.generated.resources.message_google_login_denied
import bestenotenapp.composeapp.generated.resources.message_google_login_failed
import bestenotenapp.composeapp.generated.resources.message_google_login_invalid
import bestenotenapp.composeapp.generated.resources.message_google_login_timeout
import bestenotenapp.composeapp.generated.resources.message_google_permissions_missing
import bestenotenapp.composeapp.generated.resources.message_google_unreachable
import com.hansholz.bestenotenapp.api.PlatformOidcConstants
import com.hansholz.bestenotenapp.api.codeAuthFlowFactory
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.security.kSafeProvider
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.IOException
import org.jetbrains.compose.resources.getString
import org.publicvalue.multiplatform.oidc.OpenIdConnectClient
import org.publicvalue.multiplatform.oidc.OpenIdConnectException
import org.publicvalue.multiplatform.oidc.appsupport.CodeAuthFlowFactory
import org.publicvalue.multiplatform.oidc.types.CodeChallengeMethod
import org.publicvalue.multiplatform.oidc.types.remote.AccessTokenResponse
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

enum class GoogleFeature(
    val scopes: String,
) {
    CALENDAR(
        "https://www.googleapis.com/auth/calendar.app.created " +
            "https://www.googleapis.com/auth/calendar.calendarlist.readonly",
    ),
    DEVICE_SYNC("https://www.googleapis.com/auth/drive.appdata"),
}

interface GoogleAuthProvider {
    suspend fun connect(
        feature: GoogleFeature,
        otherActiveFeature: GoogleFeature?,
    )

    suspend fun getAccessToken(forceRefresh: Boolean = false): String?

    suspend fun signOut()
}

class MissingGoogleAuthException(
    message: String,
) : IllegalStateException(message)

class KSafeGoogleAuthProvider(
    private val kSafe: KSafe,
    private val httpClient: HttpClient,
    private val factory: CodeAuthFlowFactory = codeAuthFlowFactory,
) : GoogleAuthProvider {
    private val tokenMutex = Mutex()

    private fun googleClient(scopes: String? = null) =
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

    override suspend fun connect(
        feature: GoogleFeature,
        otherActiveFeature: GoogleFeature?,
    ) {
        if (otherActiveFeature != null) {
            val grantedScopes = kSafeProvider(kSafe) { get("homeworkGoogleScopes", GoogleFeature.CALENDAR.scopes) }.split(' ')
            if (grantedScopes.containsAll(feature.scopes.split(' '))) {
                getAccessToken(forceRefresh = true) ?: throw MissingGoogleAuthException(getString(Res.string.message_google_connection_expired))
                return
            }
        }

        val scopes = listOfNotNull(otherActiveFeature, feature).joinToString(" ") { it.scopes }
        val flow = factory.createAuthFlow(googleClient(scopes))
        // Browsers block popups that open after a network request, so the existing account is checked after signing in
        val request =
            CoroutineScope(Dispatchers.Main).async {
                flow.getAccessToken(
                    configureAuthUrl = {
                        parameters.append("access_type", "offline")
                        parameters.append("prompt", if (otherActiveFeature == null) "consent" else "select_account consent")
                    },
                    configureTokenExchange = null,
                )
            }
        try {
            val response = withTimeoutOrNull(5.minutes) { request.await() } ?: error(getString(Res.string.message_google_login_timeout))
            val grantedScopes = response.scope.orEmpty()
            if (response.refresh_token == null || !grantedScopes.split(' ').containsAll(scopes.split(' '))) {
                error(getString(Res.string.message_google_permissions_missing))
            }
            if (otherActiveFeature != null) {
                val accessToken = getAccessToken(forceRefresh = true) ?: error(getString(Res.string.message_google_connection_expired))
                if (getAccount(otherActiveFeature, accessToken) != getAccount(otherActiveFeature, response.access_token)) {
                    error(getString(Res.string.message_google_account_mismatch))
                }
            }
            tokenMutex.withLock {
                save(response)
                kSafeProvider(kSafe) { put("homeworkGoogleScopes", grantedScopes) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            throw MissingGoogleAuthException(getString(Res.string.message_google_unreachable))
        } catch (e: Exception) {
            throw MissingGoogleAuthException(
                e.loginFailureReason()?.let { getString(Res.string.message_google_connect_failed_reason, it) }
                    ?: getString(Res.string.message_google_connect_failed),
            )
        } finally {
            request.cancel()
            // Frees the port of the local server for the next attempt
            if (getPlatform() == Platform.DESKTOP) withContext(NonCancellable) { request.join() }
        }
    }

    private suspend fun Exception.loginFailureReason(): String? {
        if (getString(Res.string.language_tag) != "de") return message
        if (this is OpenIdConnectException.AuthenticationCancelled) return getString(Res.string.message_google_login_cancelled)
        if (cause is IOException) return getString(Res.string.message_google_unreachable)
        val code = (this as? OpenIdConnectException.UnsuccessfulTokenRequest)?.errorResponse?.error?.name ?: message?.trim()?.lowercase()
        return when (code) {
            "authentication cancelled", "authentication canceled", "authentification cancelled", "user_cancelled" -> getString(Res.string.message_google_login_cancelled)
            "access_denied", "access denied", "consent_required" -> getString(Res.string.message_google_login_denied)
            "admin_policy_enforced", "org_internal" -> getString(Res.string.message_google_login_blocked)
            "invalid_grant", "bad_verification_code", "invalid state", "invalid nonce", "login_required" -> getString(Res.string.message_google_login_invalid)
            "timeout", "timed out", "authentication timed out" -> getString(Res.string.message_google_login_timeout)
            "server_error", "temporarily_unavailable", "network_error" -> getString(Res.string.message_google_unreachable)
            "desktop does not support browse action" -> getString(Res.string.message_google_login_browser)
            else -> if (this is OpenIdConnectException) getString(Res.string.message_google_login_failed) else message
        }
    }

    private suspend fun getAccount(
        feature: GoogleFeature,
        accessToken: String,
    ): String =
        httpClient
            .get(
                when (feature) {
                    GoogleFeature.CALENDAR -> "https://www.googleapis.com/calendar/v3/users/me/calendarList/primary?fields=id"
                    GoogleFeature.DEVICE_SYNC -> "https://www.googleapis.com/drive/v3/about?fields=user/permissionId"
                },
            ) {
                bearerAuth(accessToken)
                // The HTTP cache does not tell the accounts apart
                header(HttpHeaders.CacheControl, "no-cache, no-store")
            }.orThrow("Google")
            .bodyAsText()

    override suspend fun getAccessToken(forceRefresh: Boolean): String? =
        tokenMutex.withLock {
            val accessToken = kSafeProvider(kSafe) { get("homeworkGoogleAccessToken", "") }.takeIf { it.isNotBlank() }
            val expiresAt = kSafeProvider(kSafe) { get("homeworkGoogleAccessTokenExpiresAt", 0L) }
            val now = Clock.System.now().epochSeconds
            // Google access tokens live at most an hour, a later expiry means the device clock was ahead when it was saved
            if (!forceRefresh && accessToken != null && now < expiresAt - 60 && expiresAt - now <= 3600) {
                return accessToken
            }

            val refreshToken = kSafeProvider(kSafe) { get("homeworkGoogleRefreshToken", "") }.takeIf { it.isNotBlank() } ?: return null
            try {
                val response = googleClient().refreshToken(refreshToken)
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

    override suspend fun signOut() =
        withContext(NonCancellable) {
            tokenMutex.withLock {
                listOf(
                    "homeworkGoogleAccessToken",
                    "homeworkGoogleRefreshToken",
                    "homeworkGoogleAccessTokenExpiresAt",
                    "homeworkGoogleScopes",
                ).forEach { kSafe.deleteDirect(it) }
            }
        }
}
