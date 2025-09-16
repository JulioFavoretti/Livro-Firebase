package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_INDIGO
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_LILAC
import com.juliofavoretti.livrosfirebase.ui.theme.WHITE

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun detalheLivro(navController: NavController, titulo: String?) {
    val dataSource = DataSource()
    var livro by remember { mutableStateOf<Map<String, Any>?>(null) }
    var mensagem by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Buscar só o livro com o título passado
    LaunchedEffect(Unit) {
        if (titulo != null) {
            dataSource.listarLivros(
                onResult = { livros ->
                    livro = livros.firstOrNull { it["titulo"] == titulo }
                        ?: emptyMap() // se não achar, devolve vazio
                },
                onFailure = { erro -> mensagem = "Erro: ${erro.message}" }
            )
        } else {
            mensagem = "Título inválido"
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do Livro") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SOFT_LILAC,
                    titleContentColor = WHITE
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Voltar",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.height(70.dp),
                containerColor = SOFT_INDIGO
            ) { }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (livro != null && livro!!.isNotEmpty()) {
                val tituloLivro = livro?.get("titulo") as? String ?: "Sem título"
                val genero = livro?.get("genero") as? String ?: "Sem gênero"
                val autor = livro?.get("Autor") as? String ?: "Sem autor"

                Text("📌 $tituloLivro", fontWeight = FontWeight.Bold)
                Text("Autor: $autor", modifier = Modifier.padding(top = 8.dp))
                Text("Gênero: $genero", modifier = Modifier.padding(top = 4.dp))
            } else if (mensagem.isEmpty()) {
                Text("Carregando...", modifier = Modifier.padding(8.dp))
            }

            if (mensagem.isNotEmpty()) {
                Text(text = mensagem, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
