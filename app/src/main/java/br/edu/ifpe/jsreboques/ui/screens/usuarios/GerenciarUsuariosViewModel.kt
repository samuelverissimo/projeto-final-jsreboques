package br.edu.ifpe.jsreboques.ui.screens.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class UsuarioUiModel(
    val uid: String = "",
    val nome: String = "",
    val email: String = "",
    val tipoUsuario: String = "COMUM",
    val ativo: Boolean = true
)

data class GerenciarUsuariosUiState(
    val usuarios: List<UsuarioUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val isDialogCadastroOpen: Boolean = false
)

class GerenciarUsuariosViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GerenciarUsuariosUiState())
    val uiState: StateFlow<GerenciarUsuariosUiState> = _uiState.asStateFlow()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    init {
        verificarOuCriarPlaceholders()
    }

    private fun verificarOuCriarPlaceholders() {
        viewModelScope.launch {
            try {
                // 1. Admin account: jsreboqueseservicos@gmail.com / Samuel01@
                val adminDocRef = db.collection("usuarios").document("admin_jsreboques")
                val adminDoc = adminDocRef.get().await()
                if (!adminDoc.exists()) {
                    val adminData = mapOf(
                        "nome" to "Admin JS Reboques",
                        "email" to "jsreboqueseservicos@gmail.com",
                        "tipoUsuario" to "ADMINISTRADOR",
                        "ativo" to true,
                        "dataCriacao" to System.currentTimeMillis()
                    )
                    adminDocRef.set(adminData).await()
                }

                // 2. Placeholder user: samukagames009@gmail.com / samukagames009
                val userDocRef = db.collection("usuarios").document("placeholder_samuka")
                val userDoc = userDocRef.get().await()
                if (!userDoc.exists()) {
                    val userData = mapOf(
                        "nome" to "Samuka Games",
                        "email" to "samukagames009@gmail.com",
                        "tipoUsuario" to "COMUM",
                        "ativo" to true,
                        "dataCriacao" to System.currentTimeMillis()
                    )
                    userDocRef.set(userData).await()
                }
                carregarUsuarios()
            } catch (_: Exception) {
                carregarUsuarios()
            }
        }
    }

    fun carregarUsuarios() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val snapshot = db.collection("usuarios").get().await()
                val lista = snapshot.documents.map { doc ->
                    UsuarioUiModel(
                        uid = doc.id,
                        nome = doc.getString("nome") ?: "Sem nome",
                        email = doc.getString("email") ?: "",
                        tipoUsuario = doc.getString("tipoUsuario") ?: "COMUM",
                        ativo = doc.getBoolean("ativo") ?: true
                    )
                }
                _uiState.update { it.copy(usuarios = lista, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Erro ao carregar usuários: ${e.localizedMessage}") }
            }
        }
    }

    fun abrirDialogCadastro() {
        _uiState.update { it.copy(isDialogCadastroOpen = true, errorMessage = null, successMessage = null) }
    }

    fun fecharDialogCadastro() {
        _uiState.update { it.copy(isDialogCadastroOpen = false) }
    }

    fun cadastrarUsuario(nome: String, email: String, senha: String, tipoUsuario: String) {
        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha todos os campos.") }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }

                val result = auth.createUserWithEmailAndPassword(email, senha).await()
                val uid = result.user?.uid ?: java.util.UUID.randomUUID().toString()

                val userMap = mapOf(
                    "nome" to nome,
                    "email" to email,
                    "tipoUsuario" to tipoUsuario,
                    "ativo" to true,
                    "dataCriacao" to System.currentTimeMillis()
                )
                db.collection("usuarios").document(uid).set(userMap).await()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isDialogCadastroOpen = false,
                        successMessage = "Usuário $email cadastrado com sucesso!"
                    )
                }
                carregarUsuarios()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Erro ao cadastrar: ${e.localizedMessage ?: "Tente novamente."}"
                    )
                }
            }
        }
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GerenciarUsuariosViewModel() as T
        }
    }
}
