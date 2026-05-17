package com.example.imc_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.imc_2.ui.navigation.MainNav
import com.example.imc_2.ui.theme.IMC_2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IMC_2Theme {
                MainNav()
            }
        }
    }
}
