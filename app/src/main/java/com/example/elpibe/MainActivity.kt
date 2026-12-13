package com.example.elpibe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.elpibe.ui.navegacion.NavegacionElPibe
import com.example.elpibe.ui.tema.TemaElPibe

class MainActivity : ComponentActivity() {

    private val contenedorApp: AppContainer by lazy {
        AppContainer(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaElPibe {
                NavegacionElPibe(contenedorApp = contenedorApp)
            }
        }
    }
}
