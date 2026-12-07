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
    Login, RequestCode, ConfirmCode, Register, SignedIn
}

internal class RemoteAccountViewModel(application: Application) : AndroidViewModel(application) {
    private val api = BackendAccountClient(BuildConfig.API_BASE_URL)
    private val store = BackendSessionStore(application)
    private var proof: RegistrationProof? = null
    private var expiryJob: Job? = null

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
            if (saved != null && saved.remainingMillis() > 0) {
                showSession(saved)
            } else if (saved != null) {
                expireSession()
            }
            busy = false
        }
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
        val saved = withContext(Dispatchers.IO) { runCatching { store.save(session) }.isSuccess }
        if (saved) {
            proof = null
            showSession(session)
        } else {
            message = "Oturum cihazda güvenli biçimde saklanamadı. Yeniden giriş yap."
        }
    }

    fun logout() {
        if (busy) return
        busy = true
        expiryJob?.cancel()
        viewModelScope.launch {
            expireSession("Oturum kapatıldı.")
            busy = false
        }
    }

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
        step = RemoteAccountStep.SignedIn
        val remaining = session.remainingMillis()
        expiryJob?.cancel()
        expiryJob = viewModelScope.launch {
            delay(remaining)
            expireSession()
        }
    }

    private suspend fun expireSession(notice: String = "Oturumun süresi doldu. Yeniden giriş yap.") {
        val removed = withContext(Dispatchers.IO) { runCatching { store.clear() }.isSuccess }
        step = RemoteAccountStep.Login
        message = if (removed) notice else "Oturum kapatıldı. Güvenli depolama temizlenemedi."
    }

    private fun normalize(address: String) = address.trim().lowercase(Locale.ROOT)

    private fun serverError(code: Int) = when (code) {
        422 -> "Girilen alanları kontrol et."
        429 -> "Yeni kod istemek için biraz bekle."
        else -> "Sunucu işlemi tamamlayamadı. Daha sonra yeniden dene."
    }

    private class RegistrationProof(val email: String, val value: String, val expiresAt: Long)
}
