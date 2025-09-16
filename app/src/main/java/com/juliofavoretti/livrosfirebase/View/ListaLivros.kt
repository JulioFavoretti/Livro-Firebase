package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_INDIGO
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_LILAC
import com.juliofavoretti.livrosfirebase.ui.theme.WHITE
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaLivros(navController: NavController) {
    val dataSource = DataSource()
    var listaLivros by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var mensagem by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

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
                Text("Menu do app livros", modifier = Modifier.padding(16.dp))
                HorizontalDivider()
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
                    title = { Text("Meus Livros") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SOFT_LILAC,
                        titleContentColor = WHITE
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
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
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

                                Text("📌Titulo: ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 25.dp, bottom = 10.dp), fontSize = 16.sp)
                                Text("$titulo", fontSize = 18.sp)

                                Spacer(modifier = Modifier.weight(1f))

                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Apagar livro",
                                    tint = Color.Red,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable {
                                            dataSource.deletarLivro(livro["titulo"].toString())
                                            navController.navigate("ListaLivros")
                                        }
                                )
                            }
                            Row{
                                Text("📌Autor: ",modifier = Modifier.padding(start = 25.dp, bottom = 10.dp),fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("$autor", fontSize = 18.sp)
                            }

                            Row {

                                Text("📌Genero: ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 25.dp, bottom = 10.dp), fontSize = 16.sp)
                                Text("$genero", fontSize = 18.sp)
                            }


                        }
                        HorizontalDivider()
                    }
                }

                Text(text = mensagem, modifier = Modifier.padding(8.dp))
            }
        }
    }
}
