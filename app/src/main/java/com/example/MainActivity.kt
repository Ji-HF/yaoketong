package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PharmacyDatabase
import com.example.data.repository.PharmacyRepository
import com.example.ui.PharmacyApp
import com.example.ui.PharmacyViewModel
import com.example.ui.theme.PharmacyCrmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = PharmacyRepository(PharmacyDatabase.getInstance(applicationContext))

        setContent {
            PharmacyCrmTheme {
                val pharmacyViewModel: PharmacyViewModel = viewModel(
                    factory = PharmacyViewModel.factory(repository)
                )
                PharmacyApp(viewModel = pharmacyViewModel)
            }
        }
    }
}
