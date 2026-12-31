package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                CampusBackground.toArgb(),
                CampusBackground.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        val repository = CampusFitRepository(applicationContext)
        setContent {
            CampusFitTheme {
                val campusFitViewModel: CampusFitViewModel = viewModel(
                    factory = CampusFitViewModel.Factory(repository),
                )
                CampusFitApp(viewModel = campusFitViewModel)
            }
        }
    }
}
