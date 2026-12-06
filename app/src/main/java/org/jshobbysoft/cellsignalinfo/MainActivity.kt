package org.jshobbysoft.cellsignalinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import org.jshobbysoft.cellsignalinfo.ui.MainScreen
import org.jshobbysoft.cellsignalinfo.ui.MainViewModel
import org.jshobbysoft.cellsignalinfo.ui.theme.CellSignalInfoTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CellSignalInfoTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
