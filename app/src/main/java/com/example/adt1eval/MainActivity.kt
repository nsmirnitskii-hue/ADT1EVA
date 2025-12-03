package com.example.adt1eval

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.adt1eval.ui.theme.ADT1EvalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ADT1EvalTheme {
                gestorVentanas()
            }
        }
    }
}

@Composable
fun gestorVentanas() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "consultas" ) {
        /**
         * composable("login") define una pantalla dentro del navHost
         * login es la ruta o nombre de pantalla
         * VentanaLogin es la funcion composable que contiene el código de la ventana
         * argumentos
         * navController: para tener la capacidad de gestionar un cambio de ventana
         * modifier: para gestionar el inne
         */
        composable("login") { VentanaLogin(navController) }
        composable("consultas") { VentanaConsultas(navController, modifier=Modifier) }
    }
}