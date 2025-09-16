package com.juliofavoretti.livrosfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.juliofavoretti.livrosfirebase.View.CadastroLivros
import com.juliofavoretti.livrosfirebase.View.ListaLivros
import com.juliofavoretti.livrosfirebase.View.detalheLivro
import com.juliofavoretti.livrosfirebase.ui.theme.LivrosFirebaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LivrosFirebaseTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "CadastroLivros") {
                    composable(route = "CadastroLivros") {
                        CadastroLivros(navController)
                    }
                    composable(route = "ListaLivros"){
                        ListaLivros(navController)
                    }
                    composable(route = "detalhelivro/{titulo}"){ valor ->
                        val titulo = valor.arguments?.getString("titulo")
                        detalheLivro(navController, titulo)
                    }
                }
            }
        }
    }
}

