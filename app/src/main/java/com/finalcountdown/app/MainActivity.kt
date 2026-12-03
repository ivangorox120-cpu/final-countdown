package com.finalcountdown.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finalcountdown.app.ui.CountdownViewModel
import com.finalcountdown.app.ui.MainScreen
import com.finalcountdown.app.ui.theme.FinalCountdownTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FinalCountdownTheme {
                val vm: CountdownViewModel = viewModel()
                MainScreen(viewModel = vm)
            }
        }
    }
}
