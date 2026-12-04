package it.marcozanetti.colorindo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.marcozanetti.colorindo.ui.MainScreen
import it.marcozanetti.colorindo.ui.theme.ColorindoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ColorindoTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                state?.let { MainScreen(it, viewModel) }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.flush()
    }
}
