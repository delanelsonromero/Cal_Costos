package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CostosProApp
import com.example.ui.state.CostosViewModel
import com.example.ui.state.CostosViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CostosViewModel = viewModel(
                factory = CostosViewModelFactory(applicationContext)
            )
            CostosProApp(viewModel = viewModel)
        }
    }
}
