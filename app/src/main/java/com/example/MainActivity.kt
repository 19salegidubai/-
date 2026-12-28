package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.SabadchiDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.repository.SabadchiRepository
import com.example.ui.navigation.SabadchiApp
import com.example.ui.viewmodel.SabadchiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = SabadchiDatabase.getInstance(applicationContext)
        val preferences = UserPreferencesDataStore(applicationContext)
        val repository = SabadchiRepository(database, preferences)
        val viewModel = ViewModelProvider(
            this,
            SabadchiViewModel.Factory(repository)
        )[SabadchiViewModel::class.java]

        setContent {
            SabadchiApp(viewModel = viewModel)
        }
    }
}
