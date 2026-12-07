package com.afterlifevault.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
                    serverAccountSelected && serverAccount != null && profile != null -> key(profile.email) {
                        MainCoordinator(account = profile, remotePeopleAccount = serverAccount, remoteVaultAccount = serverAccount.takeIf {
                            BuildConfig.VAULT_RECOVERY_TEST_ENABLED
                        }, onSignOut = {
                            serverAccountSelected = false
                            serverAccount.logout()
                        })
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
