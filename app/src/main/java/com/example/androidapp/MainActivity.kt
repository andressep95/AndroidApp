package com.example.androidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.androidapp.presentation.navigation.AppNavigation
import com.example.androidapp.ui.theme.AndroidAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidAppTheme {
                AppNavigation(
                    repository           = (application as App).repository,
                    authRepository       = (application as App).authRepository,
                    shiftRepository      = (application as App).shiftRepository,
                    printerService       = (application as App).printerService,
                    organizationRepository = (application as App).organizationRepository,
                )
            }
        }
    }
}
