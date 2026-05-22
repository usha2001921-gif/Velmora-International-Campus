package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LmsViewModel
import com.example.ui.screens.LmsMasterContainer
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val lmsViewModel: LmsViewModel = viewModel()
      val isDarkTheme by lmsViewModel.isDarkMode.collectAsState()

      MyApplicationTheme(darkTheme = isDarkTheme) {
        LmsMasterContainer(viewModel = lmsViewModel)
      }
    }
  }
}
