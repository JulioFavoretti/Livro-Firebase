package com.juliofavoretti.livrosfirebase.View

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.juliofavoretti.livrosfirebase.DataSource.Authentication
import com.juliofavoretti.livrosfirebase.DataSource.DataSource
import com.juliofavoretti.livrosfirebase.ui.theme.Purple40
import com.juliofavoretti.livrosfirebase.ui.theme.WHITE
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroLivros(navController: NavController) {
    var titulo by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var Autor by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }

    val auth = Authentication()
    val dataSource = DataSource()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                NavigationDrawerItem(
                    label = { Text("Usuário", fontWeight = FontWeight.Bold) },
                    selected = false,
                    onClick = { }
                )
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
                    title = { Text("Cadastrar Livro", color = WHITE, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Purple40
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
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { novoTitulo -> titulo = novoTitulo },
                    label = { Text("Título do Livro") }
                )
                OutlinedTextField(
                    value = Autor,
                    onValueChange = { novoAutor -> Autor = novoAutor },
                    label = { Text("Autor") }
                )
                OutlinedTextField(
                    value = genero,
                    onValueChange = { novoGenero -> genero = novoGenero },
                    label = { Text("Gênero") }
                )
                Spacer(modifier = Modifier.size(10.dp))
                Button(
                    onClick = {
                        if (titulo.isNotBlank() && genero.isNotBlank() && Autor.isNotBlank()) {
                            dataSource.salvarLivro(
                                titulo,
                                genero,
                                Autor,
                                onSuccess = {
                                    mensagem = "✅ Livro cadastrado"
                                },
                                onFailure = { _ ->
                                    mensagem = "❌ Erro no cadastro"
                                }
                            )
                            titulo = ""
                            genero = ""
                            Autor = ""
                        } else {
                            mensagem = "Preencha todos os campos!"
                        }
                    }
                ) {
                    Text("Cadastrar Livro")
                }
                Spacer(modifier = Modifier.size(10.dp))
                Text(mensagem, color = Color.Red, modifier = Modifier.padding(5.dp))
            }
        }
    }
}
