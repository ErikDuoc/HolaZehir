package com.duoc.holazehir

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.duoc.holazehir.navigation.AppNavigation


// AppCompatActivity (en vez de ComponentActivity) para poder cambiar el idioma con AppCompatDelegate
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()


        }

    }
}
