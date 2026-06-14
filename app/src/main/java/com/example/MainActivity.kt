package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.ChannelRepository
import com.example.ui.ChannelViewModel
import com.example.ui.DeepObsidian
import com.example.ui.StreamDashboard
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Instantiate Local SQLite Persistence using Room Builder
        val database = AppDatabase.getDatabase(this)
        val repository = ChannelRepository(database.channelDao())

        // Inject database repository into VM via a custom factory provider
        val viewModel: ChannelViewModel by viewModels {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ChannelViewModel(repository) as T
                }
            }
        }

        enableEdgeToEdge()
        setContent {
            // Force Dark Theme to keep consistent Cinema Stadium UI backdrop
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepObsidian
                ) {
                    StreamDashboard(viewModel = viewModel)
                }
            }
        }
    }
}
