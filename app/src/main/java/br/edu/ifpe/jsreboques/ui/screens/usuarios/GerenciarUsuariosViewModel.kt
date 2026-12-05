package br.edu.ifpe.jsreboques.ui.screens.usuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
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

    private val db: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }
    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    init {
        carregarUsuarios()
    }

    fun carregarUsuarios() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                if (db == null) {
                    val localList = listOf(
                        UsuarioUiModel("1", "Admin JS Reboques", "jsreboqueseservicos@gmail.com", "ADMINISTRADOR", true),
                        UsuarioUiModel("2", "Funcionário Padrão", "funcionario@jsreboques.com", "FUNCIONARIO", true)
                    )
                    _uiState.update { it.copy(usuarios = localList, isLoading = false) }
                    return@launch
                }

                val snapshot = db.collection("usuarios").get().await()
                val lista = snapshot.documents.map { doc ->
                    UsuarioUiModel(
                        uid = doc.id,
                        nome = doc.getString("nome") ?: "Sem nome",
                        email = doc.getString("email") ?: "",
                        tipoUsuario = doc.getString("tipoUsuario") ?: "FUNCIONARIO",
                        ativo = doc.getBoolean("ativo") ?: true
                    )
                }
                val finalLista = if (lista.isEmpty()) {
                    listOf(
                        UsuarioUiModel("1", "Admin JS Reboques", "jsreboqueseservicos@gmail.com", "ADMINISTRADOR", true),
                        UsuarioUiModel("2", "Funcionário Padrão", "funcionario@jsreboques.com", "FUNCIONARIO", true)
                    )
                } else lista
                _uiState.update { it.copy(usuarios = finalLista, isLoading = false) }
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

                if (auth == null || db == null) {
                    val novo = UsuarioUiModel(java.util.UUID.randomUUID().toString(), nome, email, tipoUsuario, true)
                    val atualizada = _uiState.value.usuarios + novo
                    _uiState.update {
                        it.copy(
                            usuarios = atualizada,
                            isLoading = false,
                            isDialogCadastroOpen = false,
                            successMessage = "Usuário $email cadastrado com sucesso (Modo Local)!"
                        )
                    }
                    return@launch
                }

                // Use secondary FirebaseApp instance to create user in Auth without signing out the admin
                val primaryApp = FirebaseApp.getInstance()
                val secondaryAppName = "SecondaryAuthApp"
                val secondaryApp = try {
                    FirebaseApp.getInstance(secondaryAppName)
                } catch (_: Exception) {
                    FirebaseApp.initializeApp(primaryApp.applicationContext, primaryApp.options, secondaryAppName)
                }
                val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

                val result = secondaryAuth.createUserWithEmailAndPassword(email, senha).await()
                val uid = result.user?.uid ?: throw IllegalStateException("UID não gerado")
                secondaryAuth.signOut()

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
                        successMessage = "Usuário $email cadastrado com sucesso no Firebase!"
                    )
                }
                carregarUsuarios()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Erro ao cadastrar usuário: ${e.localizedMessage ?: e.message ?: "Tente novamente."}"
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
