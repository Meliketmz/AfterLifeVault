package com.afterlifevault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.afterlifevault.app.ui.main.MainCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            AfterLifeVaultTheme {

                MainCoordinator()
            }
        }
    }
}