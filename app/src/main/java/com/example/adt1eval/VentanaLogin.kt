package com.example.adt1eval

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlin.text.trim
@Composable
fun VentanaLogin(navController: NavController) {
    val context = LocalContext.current
    var email = remember { mutableStateOf("") }
    var pass = remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            singleLine = true
        )
        OutlinedTextField(
            value = pass.value,
            onValueChange = { pass.value = it },
            label = { Text("Password") },
            singleLine = true
        )
        Button(onClick = {
            val auth = FirebaseAuth.getInstance()
            val emailTrimmed = email.value.trim()
            auth.signInWithEmailAndPassword(emailTrimmed, pass.value).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    navController.navigate("consultas")
                } else {
                    val exception = task.exception
                    Toast.makeText(context, exception?.message, Toast.LENGTH_LONG).show()
                }
            }
        }) {
            Text("Iniciar Sesión")
        }
    }
}