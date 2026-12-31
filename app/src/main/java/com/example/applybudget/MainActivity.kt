package com.example.applybudget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.applybudget.data.SharedPreferencesBudgetStorage
import com.example.applybudget.ui.navigation.ApplyBudgetApp
import com.example.applybudget.ui.theme.ApplyBudgetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val storage = SharedPreferencesBudgetStorage(applicationContext)
        setContent {
            ApplyBudgetTheme {
                ApplyBudgetApp(storage = storage)
            }
        }
    }
}
