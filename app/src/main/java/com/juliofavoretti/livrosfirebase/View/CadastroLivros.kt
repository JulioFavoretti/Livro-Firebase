package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_INDIGO
import com.juliofavoretti.livrosfirebase.ui.theme.SOFT_LILAC
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroLivros(navController: NavController) {
    var titulo by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var Autor by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }

    val dataSource = DataSource()
    var scope = rememberCoroutineScope()

    var DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    //Menu da navegação
    ModalNavigationDrawer(
        drawerState = DrawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "Menu do app Livros", modifier = Modifier
                        .padding(16.dp)
                )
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
        Scaffold(modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Cadastrar Livro") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SOFT_LILAC,
                        titleContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    DrawerState.apply {
                                        if (isClosed) open() else close()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu, contentDescription = "Icone do Menu",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                BottomAppBar(modifier = Modifier.height(70.dp) , containerColor = SOFT_INDIGO) {
                    //Text("rodapé")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { novoTitulo ->
                        titulo = novoTitulo
                    },
                    label = { Text(text = "Titulo do Livro") }
                )
                OutlinedTextField(
                    value = Autor,
                    onValueChange = { novoAutor ->
                        Autor = novoAutor
                    },
                    label = { Text("Autor") }
                )
                OutlinedTextField(
                    value = genero,
                    onValueChange = { novoGenero ->
                        genero = novoGenero
                    },
                    label = { Text("Gênero") }
                )
                Button(
                    onClick = {
                        if (titulo.isNotBlank() && genero.isNotBlank() && Autor.isNotBlank() ) {
                            dataSource.salvarLivro(
                                titulo,
                                genero,
                                Autor,
                                onSuccess = {

                                    mensagem = "✅ Livro cadastrado"
                                },
                                onFailure = { erro ->
                                    mensagem = "❌ Erro no cadastro"
                                }
                            )

                            titulo = ""
                            genero = ""
                            Autor = ""
                        }
                    }

                ) {
                    Text(text = "Cadastrar Livro")
                }
                Spacer(modifier = Modifier.size(20.dp))
                Text(mensagem)
            }
        }
    }
}


