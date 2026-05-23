package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.repository.MedicalRepository
import com.example.ui.screens.DashboardMain
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MedicalViewModel

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var repository: MedicalRepository
    private lateinit var viewModel: MedicalViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Retrieve standard thread-safe Singleton database instance
        database = AppDatabase.getInstance(this)

        val medicalDao = database.medicalDao()
        repository = MedicalRepository(medicalDao)

        // Custom Inline Factory Injection for MVVM Architecture
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MedicalViewModel(repository) as T
            }
        }
        
        viewModel = ViewModelProvider(this, factory)[MedicalViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Set up the outer container
                    DashboardMain(viewModel = viewModel)
                }
            }
        }
    }
}
