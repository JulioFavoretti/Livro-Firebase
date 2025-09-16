package com.juliofavoretti.livrosfirebase.DataSource

import com.google.firebase.firestore.FirebaseFirestore

class DataSource {
    private val db = FirebaseFirestore.getInstance()

    fun salvarLivro(titulo: String,
                    genero: String,
                    Autor: String,  onSuccess: () -> Unit,
                    onFailure: (Any) -> Unit){
        val livroMap = hashMapOf(
            "titulo" to titulo,
            "genero" to genero,
            "Autor" to Autor
        )

        db.collection("Livros")
            .document(titulo)
            .set(livroMap)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                erro -> onFailure(erro)
            }
    }
    fun listarLivros(onResult: (List<Map<String, Any>>) -> Unit, onFailure: (Exception) -> Unit){
        db.collection("Livros")
            .get()
            .addOnSuccessListener { result ->
                val lista = result.mapNotNull { it.data }
                onResult(lista)
                }
            .addOnFailureListener { erro -> onFailure(erro) }
    }

    fun deletarLivro(titulo: String){
        db.collection("Livros").document(titulo).delete()
    }

}