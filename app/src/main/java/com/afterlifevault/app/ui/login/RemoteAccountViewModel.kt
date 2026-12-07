package com.afterlifevault.app.ui.login

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.security.BackendSessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale

internal enum class RemoteAccountStep {
    Login, RequestCode, ConfirmCode, Register
}

internal data class ServerAccountProfile(val name: String?, val email: String, val expiresAtMillis: Long)

internal class RemoteAccountViewModel(
    application: Application,
    private val api: BackendAccountClient,
    private val store: BackendSessionStore = BackendSessionStore(application, api.origin),
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val checkSession: suspend (BackendSession) -> Unit = api::checkSession,
) : AndroidViewModel(application) {
    constructor(application: Application) : this(application, BackendAccountClient(BuildConfig.API_BASE_URL))

    private var proof: RegistrationProof? = null
    private var expiryJob: Job? = null
    private var verificationJob: Job? = null
    private var session by mutableStateOf<BackendSession?>(null)
    private var pendingSession by mutableStateOf<BackendSession?>(null)

    val accountProfile: ServerAccountProfile?
        get() = session?.takeIf { it.isActiveFor(api.origin, nowMillis()) }
            ?.let { ServerAccountProfile(it.name, it.email, it.expiresAtMillis) }

    val signedInEmail: String?
        get() = accountProfile?.email
    val canRetrySession: Boolean get() = pendingSession != null

    var restoringSession by mutableStateOf(true)
        private set

    var step by mutableStateOf(RemoteAccountStep.Login)
        private set
    var email by mutableStateOf("")
        private set
    var busy by mutableStateOf(true)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching { store.read() }.getOrElse {
                    runCatching { store.clear() }
                    null
                }
            }
            if (saved != null) {
                restoreSession(saved)
            }
            busy = false
            restoringSession = false
        }
    }

    fun retrySession() {
        val saved = pendingSession ?: return
        perform { restoreSession(saved) }
    }

    fun showLogin() {
        if (busy) return
        proof = null
        step = RemoteAccountStep.Login
        message = null
    }

    fun showCodeRequest() {
        if (busy) return
        proof = null
        step = RemoteAccountStep.RequestCode
        message = null
    }

    fun requestCode(address: String) = perform {
        email = normalize(address)
        api.requestCode(email)
        step = RemoteAccountStep.ConfirmCode
        message = "Doğrulama kodu için gelen kutunu kontrol et."
    }

    fun confirmCode(code: String) = perform(onHttpError = {
        if (it == 400) "Kod geçersiz veya süresi dolmuş. Gerekirse yeni kod iste."
        else serverError(it)
    }) {
        val startedAt = SystemClock.elapsedRealtime()
        val value = api.confirmCode(email, code)
        proof = RegistrationProof(email, value, startedAt + 5 * 60_000)
        step = RemoteAccountStep.Register
    }

    fun register(name: String, password: String) {
        if (busy) return
        val registration = proof
        if (registration == null || registration.expiresAt <= SystemClock.elapsedRealtime()) {
            requestNewProof()
            return
        }
        perform(onHttpError = { code ->
            when (code) {
                403 -> {
                    requestNewProof()
                    "Kayıt doğrulaması geçersiz veya süresi dolmuş. Yeni kod iste."
                }
                409 -> {
                    proof = null
                    step = RemoteAccountStep.Login
                    "Bu e-posta zaten kayıtlı. Giriş yapabilirsin."
                }
                else -> serverError(code)
            }
        }) {
            api.register(name.trim(), registration.email, password, registration.value)
            proof = null
            step = RemoteAccountStep.Login
            message = "Hesap oluşturuldu. Şimdi giriş yapabilirsin."
        }
    }

    fun login(address: String, password: String) = perform(onHttpError = {
        if (it == 401) "E-posta veya parola hatalı." else serverError(it)
    }) {
        val session = api.login(normalize(address), password)
        if (!session.isActiveFor(api.origin, nowMillis())) {
            message = SESSION_EXPIRED
            return@perform
        }
        val saved = withContext(Dispatchers.IO) { runCatching { store.save(session) }.isSuccess }
        if (saved) {
            proof = null
            pendingSession = null
            showSession(session)
        } else {
            message = "Oturum cihazda güvenli biçimde saklanamadı. Yeniden giriş yap."
        }
    }

    fun logout() {
        if (busy) return
        closeSession("Oturum kapatıldı.")
    }

    fun activeVaultSession(): BackendSession? = session?.takeIf { it.isActiveFor(api.origin, nowMillis()) }

    fun invalidateVaultSession(expected: BackendSession?) {
        if (expected != null && session === expected) closeSession(SESSION_EXPIRED)
    }

    fun onForeground() {
        val current = session ?: return
        if (!current.isActiveFor(api.origin, nowMillis())) {
            closeSession(SESSION_EXPIRED)
            return
        }
        if (verificationJob?.isActive == true) return
        verificationJob = viewModelScope.launch {
            try {
                checkSession(current)
            } catch (error: AccountHttpException) {
                if (session === current && error.isUnauthorized()) closeSession(SESSION_EXPIRED)
            } catch (_: IOException) {
                // Oturumun yerel son kullanma süresi çevrimdışıyken de uygulanır.
            }
        }
    }

    private suspend fun restoreSession(saved: BackendSession) {
        if (!saved.isActiveFor(api.origin, nowMillis())) {
            pendingSession = null
            clearStoredSession(SESSION_EXPIRED)
            return
        }
        try {
            checkSession(saved)
            pendingSession = null
            if (saved.isActiveFor(api.origin, nowMillis())) showSession(saved)
            else clearStoredSession(SESSION_EXPIRED)
        } catch (error: AccountHttpException) {
            if (error.isUnauthorized()) {
                pendingSession = null
                clearStoredSession(SESSION_EXPIRED)
            } else {
                showSessionRetry(saved)
            }
        } catch (_: IOException) {
            showSessionRetry(saved)
        }
    }

    private fun showSessionRetry(saved: BackendSession) {
        pendingSession = saved
        message = "Kayıtlı oturum doğrulanamadı. Bağlantıyı kontrol edip yeniden dene."
    }

    private fun AccountHttpException.isUnauthorized() = statusCode == 401 || statusCode == 403

    private fun perform(
        onHttpError: (Int) -> String = ::serverError,
        block: suspend () -> Unit,
    ) {
        if (busy) return
        busy = true
        message = null
        viewModelScope.launch {
            try {
                block()
            } catch (error: AccountHttpException) {
                message = onHttpError(error.statusCode)
            } catch (_: SocketTimeoutException) {
                message = "Sunucu zamanında yanıt vermedi. Biraz bekleyip yeniden dene."
            } catch (_: IOException) {
                message = "Sunucuya bağlanılamadı. İnternet bağlantını kontrol et."
            } catch (_: JSONException) {
                message = "Sunucudan beklenmeyen bir yanıt geldi."
            } finally {
                busy = false
            }
        }
    }

    private fun requestNewProof() {
        proof = null
        step = RemoteAccountStep.RequestCode
        message = "Kayıt doğrulaması geçersiz veya süresi dolmuş. Yeni kod iste."
    }

    private fun showSession(session: BackendSession) {
        email = session.email
        step = RemoteAccountStep.Login
        this.session = session
        val remaining = session.remainingMillis(nowMillis())
        expiryJob?.cancel()
        expiryJob = viewModelScope.launch {
            delay(remaining.coerceAtLeast(1))
            expiryJob = null
            closeSession(SESSION_EXPIRED)
        }
    }

    private fun closeSession(notice: String) {
        if (session == null) return
        // Disk temizliği sürerken eski oturumun arayüzde görünmesini engelle.
        session = null
        verificationJob?.cancel()
        verificationJob = null
        expiryJob?.cancel()
        expiryJob = null
        step = RemoteAccountStep.Login
        busy = true
        message = notice
        viewModelScope.launch {
            clearStoredSession(notice)
            busy = false
        }
    }

    private suspend fun clearStoredSession(notice: String) {
        val removed = withContext(Dispatchers.IO) { runCatching { store.clear() }.isSuccess }
        message = if (removed) notice else "Oturum kapatıldı. Güvenli depolama temizlenemedi."
    }

    private fun normalize(address: String) = address.trim().lowercase(Locale.ROOT)

    private fun serverError(code: Int) = when (code) {
        422 -> "Girilen alanları kontrol et."
        429 -> "Yeni kod istemek için biraz bekle."
        else -> "Sunucu işlemi tamamlayamadı. Daha sonra yeniden dene."
    }

    private class RegistrationProof(val email: String, val value: String, val expiresAt: Long)

    private companion object {
        const val SESSION_EXPIRED = "Oturumun süresi doldu. Yeniden giriş yap."
    }
}
