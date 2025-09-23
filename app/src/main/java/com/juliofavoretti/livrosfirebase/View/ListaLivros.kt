package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.juliofavoretti.livrosfirebase.DataSource.Authentication
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.Purple40
import com.juliofavoretti.livrosfirebase.ui.theme.WHITE
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaLivros(navController: NavController) {
    val dataSource = DataSource()
    var listaLivros by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var mensagem by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val auth = Authentication()

    // Carregar lista ao abrir a tela
    LaunchedEffect(Unit) {
        dataSource.listarLivros(
            onResult = { livros -> listaLivros = livros },
            onFailure = { erro -> mensagem = "Erro: ${erro.message}" }
        )
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Usuário", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                NavigationDrawerItem(
                    label = { Text(auth.user?.email.toString()) },
                    selected = false,
                    onClick = { }
                )
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    icon = { Icon(Icons.Default.Delete, contentDescription = "") },
                    onClick = {
                        auth.logout()
                        navController.navigate("LoginUsuario")
                    }
                )
                HorizontalDivider()
                Text("Menu de Opções", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)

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
                    title = { Text("Meus Livros", color = WHITE, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Purple40,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.apply {
                                        if (isClosed) open() else close()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Ícone do menu",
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
                verticalArrangement = Arrangement.Top
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    items(listaLivros) { livro ->
                        val titulo = livro["titulo"] as? String ?: "Sem título"
                        val genero = livro["genero"] as? String ?: "Sem gênero"
                        val autor = livro["Autor"] as? String ?: "Sem autor"

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { navController.navigate("detalheLivro/${titulo}") }
                                .padding(10.dp)
                        ) {
                            Row {
                                Text("📌 Título: ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(titulo, fontSize = 18.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Apagar livro",
                                    tint = Color.Red,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clickable {
                                            dataSource.deletarLivro(livro["titulo"].toString())
                                            navController.navigate("ListaLivros")
                                        }
                                )
                            }
                            Row {
                                Text("📌 Autor: ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(autor, fontSize = 18.sp)
                            }
                            Row {
                                Text("📌 Gênero: ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(genero, fontSize = 18.sp)
                            }
                        }
                        HorizontalDivider()
                    }
                }

                Text(mensagem, modifier = Modifier.padding(5.dp), color = Color.Red)
            }
        }
    }
}
