package com.example.adt1eval

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
@Composable
fun VentanaConsultas(navController: NavController, modifier: Modifier) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally, // centra horizontalmente
        verticalArrangement = Arrangement.Top // empieza desde arriba
    ) {

        FormaSal(value=nombre,onValueChange = { nombre = it },"Nombre del producto")
        FormaSal(descripcion,{ descripcion = it },"Descripcion")
        FormaSal(precio,{ precio = it },"Precio")
        Spacer(modifier = modifier.height(20.dp))
        Botones("Mostrar todo") { MostrarToda() {mensaje = it} }
        Botones("Consulta Por Nombre") { consultaNombre(nombre) {mensaje = it} }
        Botones("Insertar") { Insertar(nombre, descripcion, precio) {mensaje = it} }
        Botones("Borrar por Nombre") { Borrar(nombre) {mensaje = it} }
        Text(text = "mensaje:")
        Text(text = mensaje)
    }
}

@Composable
fun FormaSal(value: String, onValueChange: (String) -> Unit,desc: String, ej: String = "") {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(desc) },
        placeholder = { Text(ej) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth())
}


@Composable
fun Botones(
    buttonText: String,
    onClick: () -> Unit) {
    Button(
        onClick = { onClick() },
        modifier = Modifier.padding(16.dp)
    ) {
        Text(text = buttonText)
    }
}

fun MostrarToda(callback: (String) -> Unit) {
    val db = FirebaseFirestore.getInstance()

    db.collection("Productos")
        .get()
        .addOnSuccessListener { documents ->
            if(documents.isEmpty){
                callback("No hay productos en la base de datos")
            }else{
                val resultado = StringBuilder("Lista de productos:\n\n")
                for (document in documents) {
                    resultado.append("Nombre: ${document.getString("Nombre") ?: ""}\n")
                    resultado.append("Descripcion: ${document.getString("Descripcion")?: ""}\n")
                    resultado.append("Precio: ${document.getString("Precio")?: ""}\n")
                    resultado.append("--------------------\n")
                }
                callback(resultado.toString())
            }
        }
        .addOnFailureListener {
            callback("Error en la consola")
        }
}
fun Insertar(nombre: String, descripcion: String, precio: String, callback: (String) -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val art = hashMapOf(
        "Nombre" to nombre,
        "Descripcion" to descripcion,
        "Precio" to precio
    )
    db.collection("Productos").add(art)
    callback("Producto Insertado:\nNombre: $nombre\nDescripción: $descripcion\nPrecio: $precio")
}

fun consultaNombre(nombre: String, callback: (String) -> Unit) {
    val db = FirebaseFirestore.getInstance()
    if (nombre.isBlank()) {
        callback("Ingrese un código para consultar")
        return
    }
    db.collection("Productos")
        .whereEqualTo("Nombre",nombre)
        .get()
        .addOnSuccessListener { documents ->
            if (documents.isEmpty){
                callback("No se ha encomtrado documento con codigo $nombre")
            }else{
                val product = documents.documents[0]
                val descripcion = product.getString("Descripcion")?: ""
                val precio = product.getString("Precio")?: ""
                callback("Consulta por nombre: $nombre\n"+
                        "Producto encontrado\n"+
                        "Descripcion: $descripcion\n"+
                        "Precio: $precio")
            }
        }
        .addOnFailureListener { exception ->
            callback("Error en la consulta: ${exception.message}")
        }
}



fun Borrar(nombre: String, callback: (String) -> Unit) {
    val db = FirebaseFirestore.getInstance()
    if (nombre.isBlank()) {
        callback("Ingrese un código para eliminar")
        return
    }
    db.collection("Productos")
        .whereEqualTo("Nombre",nombre)
        .get()
        .addOnSuccessListener { documents ->
            if(documents.isEmpty){
                callback("No se ha encontrado producto con codigo: $nombre")
            }else{
                documents.documents[0].reference.delete()
                    .addOnSuccessListener {
                        callback("Producto: $nombre eliminado correctamente")
                    }
                    .addOnFailureListener {
                        callback("Error al eliminar el producto")
                    }
            }
        }
        .addOnFailureListener {
            callback("Error en la consulta")
        }
}


