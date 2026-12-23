package com.phoenix.typ_rgr.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phoenix.typ_rgr.ui.theme.TYP_RGRTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TYP_RGRTheme {
                MainScreen()
            }
        }
    }
}
