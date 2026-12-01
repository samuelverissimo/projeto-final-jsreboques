package br.edu.ifpe.jsreboques

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import br.edu.ifpe.jsreboques.data.local.AppDatabase
import br.edu.ifpe.jsreboques.data.repository.JsRepository
import br.edu.ifpe.jsreboques.ui.navigation.NavGraph
import br.edu.ifpe.jsreboques.ui.navigation.NavTarget
import br.edu.ifpe.jsreboques.ui.theme.JSReboquesTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = JsRepository(AppDatabase.getInstance(applicationContext))
        val currentUser = try {
            if (com.google.firebase.FirebaseApp.getApps(applicationContext).isNotEmpty()) {
                FirebaseAuth.getInstance().currentUser
            } else null
        } catch (e: Exception) {
            null
        }
        val startDest = if (currentUser != null) NavTarget.PAINEL.route else NavTarget.LOGIN.route

        setContent {
            JSReboquesTheme {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    repository = repository,
                    startDestination = startDest
                )
            }
        }
    }
}
