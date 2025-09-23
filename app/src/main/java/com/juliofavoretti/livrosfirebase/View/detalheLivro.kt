package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.Purple40
import com.juliofavoretti.livrosfirebase.ui.theme.WHITE
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun detalheLivro(navController: NavController, titulo: String?) {
    val dataSource = DataSource()
    var livro by remember { mutableStateOf<Map<String, Any>?>(null) }
    var mensagem by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(titulo) {
        if (titulo != null) {
            dataSource.listarLivros(
                onResult = { livros ->
                    livro = livros.firstOrNull { it["titulo"] == titulo } ?: emptyMap()
                },
                onFailure = { erro -> mensagem = "Erro: ${erro.message}" }
            )
        } else {
            mensagem = "Título inválido"
        }
    }

    val drawerState = rememberDrawerState(initialValue = androidx.compose.material3.DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menu do app livros", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                NavigationDrawerItem(
                    label = { Text("Lista de Livros") },
                    selected = false,
                    onClick = { navController.navigate("ListaLivros") }
                )
                NavigationDrawerItem(
                    label = { Text("Cadastro de Livros") },
                    selected = false,
                    onClick = { navController.navigate("CadastroLivros") }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Detalhe do Livro", color = WHITE, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Purple40
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.apply { if (isClosed) open() else close() }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Ícone do Menu",
                                tint = WHITE,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (livro != null && livro!!.isNotEmpty()) {
                    val tituloLivro = livro?.get("titulo") as? String ?: "Sem título"
                    val genero = livro?.get("genero") as? String ?: "Sem gênero"
                    val autor = livro?.get("Autor") as? String ?: "Sem autor"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(Color(0xFFEDE7F6), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("📌 Título: $tituloLivro", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("📌 Autor: $autor", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("📌 Gênero: $genero", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                } else if (mensagem.isEmpty()) {
                    Text("Carregando...", modifier = Modifier.padding(8.dp))
                }

                if (mensagem.isNotEmpty()) {
                    Text(
                        text = mensagem,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}
