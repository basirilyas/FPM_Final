package com.nhmp.fpm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nhmp.fpm.ui.nav.FpmRoot
import com.nhmp.fpm.ui.theme.FpmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServiceLocator.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            FpmTheme {
                FpmRoot()
            }
        }
    }
}
