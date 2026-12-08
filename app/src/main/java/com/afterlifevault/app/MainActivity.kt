package com.afterlifevault.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import android.net.Uri
import com.afterlifevault.app.security.LocalMediaStore
import com.afterlifevault.app.security.LocalDraftStore
import com.afterlifevault.app.security.LocalDraftSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.afterlifevault.app.data.BackendHealthClient
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.login.AuthCoordinator
import com.afterlifevault.app.ui.login.AuthViewModel
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.main.MainCoordinator
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultOnBackground
import kotlinx.coroutines.launch

private const val BACKEND_HEALTH_ACTION = "com.afterlifevault.app.CHECK_BACKEND_HEALTH"
private const val BACKEND_HEALTH_LOG_TAG = "AfterLifeHealth"


class MainActivity : ComponentActivity() {
    private val localAccount: AuthViewModel by viewModels()
    private val remoteAccount: RemoteAccountViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) checkBackendHealth(intent)

        val serverAccount = if (BuildConfig.API_BASE_URL.isNotBlank()) remoteAccount else null
        setContent {
            AfterLifeVaultTheme {
                var localAuthenticated by rememberSaveable { mutableStateOf(false) }
                var serverAccountSelected by rememberSaveable { mutableStateOf(true) }
                val demoState = remember { lazy { AppState() } }
                val profile = serverAccount?.accountProfile

                when {
                    localAuthenticated -> {
                        val localProfile by localAccount.userProfileState.collectAsState()
                        val localName = listOf(localProfile.firstName, localProfile.lastName)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                            .takeIf { it.isNotBlank() }
                        MainCoordinator(
                            onSignOut = { localAuthenticated = false },
                            demoName = localName,
                            appState = demoState.value,
                        )
                    }
                    serverAccountSelected && serverAccount != null && profile != null -> key(profile.email, serverAccount.activeVaultSession()?.userId) {
                        val session = serverAccount.activeVaultSession()
                        val localStore = remember(session?.origin, session?.userId) {
                            val id = session?.userId
                            if (session != null && id != null && !BuildConfig.VAULT_RECOVERY_TEST_ENABLED) {
                                LocalMediaStore(this@MainActivity, session.origin, id)
                            } else null
                        }
                        val draftStore = remember(session?.origin, session?.userId, localStore) {
                            if (session != null && localStore != null) {
                                LocalDraftStore(this@MainActivity, session.origin, requireNotNull(session.userId))
                            } else null
                        }
                        var mediaState by remember(localStore) { mutableStateOf<AppState?>(null) }
                        var mediaReadFailed by remember(localStore) { mutableStateOf(false) }
                        LaunchedEffect(localStore) {
                            val loaded = if (localStore == null) emptyList() else withContext(Dispatchers.IO) {
                                runCatching { localStore.read() }.getOrNull()
                            }
                            val drafts = if (draftStore == null) LocalDraftSnapshot() else withContext(Dispatchers.IO) {
                                runCatching { draftStore.read() }.getOrNull()
                            }
                            mediaReadFailed = loaded == null || drafts == null
                            val saveDrafts: (String, List<Any>) -> Boolean = { section, items ->
                                val saved = session != null && serverAccount.activeVaultSession() === session &&
                                    draftStore != null && drafts != null &&
                                    runCatching { draftStore.save(section, items) }.isSuccess
                                if (!saved) Toast.makeText(this@MainActivity,
                                    "Emanet kaydedilemedi. Mevcut kayıtlar korundu.", Toast.LENGTH_LONG).show()
                                saved
                            }
                            mediaState = AppState(false, loaded.orEmpty(),
                                saveDrafts = if (BuildConfig.VAULT_RECOVERY_TEST_ENABLED) null else saveDrafts,
                                drafts = drafts ?: LocalDraftSnapshot(),
                            ) { items ->
                                if (session != null && serverAccount.activeVaultSession() === session &&
                                    localStore != null && loaded != null &&
                                    runCatching {
                                        val granted = contentResolver.persistedUriPermissions.filter { it.isReadPermission }
                                            .map { it.uri }.toSet()
                                        require(items.flatMap { it.attachments }.all { Uri.parse(it.uriString) in granted })
                                        localStore.save(items)
                                    }.isSuccess
                                ) true else {
                                    Toast.makeText(this@MainActivity,
                                        "Emanet kaydedilemedi. Dosyayı kalıcı erişim veren bir konumdan seçin.",
                                        Toast.LENGTH_LONG).show()
                                    false
                                }
                            }
                        }
                        val state = mediaState
                        if (state == null) {
                            AppBackground { CircularProgressIndicator(Modifier.align(Alignment.Center)) }
                        } else {
                            LaunchedEffect(mediaReadFailed) {
                                if (mediaReadFailed) Toast.makeText(this@MainActivity,
                                    "Cihazdaki emanet kasası açılamadı. Mevcut kayıtlar korundu.", Toast.LENGTH_LONG).show()
                            }
                            MainCoordinator(
                                appState = state,
                                account = profile,
                                remotePeopleAccount = serverAccount,
                                remoteVaultAccount = serverAccount.takeIf { BuildConfig.VAULT_RECOVERY_TEST_ENABLED },
                                onSignOut = {
                                    serverAccountSelected = false
                                    serverAccount.logout()
                                },
                            )
                        }
                    }
                    serverAccount?.restoringSession == true -> AppBackground {
                        Column(
                            Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            CircularProgressIndicator()
                            Text("Oturum kontrol ediliyor", color = VaultOnBackground)
                        }
                    }
                    else -> Scaffold(Modifier.fillMaxSize()) { innerPadding ->
                        AuthCoordinator(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = localAccount,
                            remoteAccount = serverAccount,
                            onAuthenticated = {
                                serverAccountSelected = false
                                localAuthenticated = true
                            },
                            onRemoteAccountVisibilityChanged = { serverAccountSelected = it },
                        )
                    }
                }
            }
        }
    }


    override fun onResume() {
        super.onResume()
        if (BuildConfig.API_BASE_URL.isNotBlank()) remoteAccount.onForeground()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        checkBackendHealth(intent)
    }

    private fun checkBackendHealth(intent: Intent) {
        if (!BuildConfig.DEBUG || intent.action != BACKEND_HEALTH_ACTION) return

        lifecycleScope.launch {
            val result = BackendHealthClient(BuildConfig.API_BASE_URL).check()
            Log.i(BACKEND_HEALTH_LOG_TAG, result.toString())
        }
    }
}
