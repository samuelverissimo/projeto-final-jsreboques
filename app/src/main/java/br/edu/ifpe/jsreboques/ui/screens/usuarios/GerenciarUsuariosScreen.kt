package br.edu.ifpe.jsreboques.ui.screens.usuarios

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.jsreboques.ui.components.*
import br.edu.ifpe.jsreboques.ui.navigation.NavTarget
import br.edu.ifpe.jsreboques.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerenciarUsuariosScreen(
    viewModel: GerenciarUsuariosViewModel,
    currentRoute: String?,
    onNavigate: (NavTarget) -> Unit,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var nomeInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var senhaInput by remember { mutableStateOf("") }
    var tipoInput by remember { mutableStateOf("FUNCIONARIO") }

    Scaffold(
        topBar = {
            JsTopBar(
                title = "Gerenciar Usuários",
                subtitle = "Controle de acessos do sistema",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            JsBottomBar(currentRoute = currentRoute, onNavigate = onNavigate)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.abrirDialogCadastro() },
                containerColor = JsPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo Usuário", tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                title = "Credenciais do Sistema",
                message = "Admin: jsreboqueseservicos@gmail.com / Samuel01@\nPlaceholder: samukagames009@gmail.com / samukagames009",
                type = InfoCardType.INFO
            )

            if (!state.successMessage.isNullOrEmpty()) {
                InfoCard(message = state.successMessage!!, type = InfoCardType.SUCCESS)
            }
            if (!state.errorMessage.isNullOrEmpty()) {
                InfoCard(message = state.errorMessage!!, type = InfoCardType.ERROR)
            }

            Text(
                text = "Usuários Cadastrados (${state.usuarios.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            if (state.isLoading && state.usuarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = JsPrimary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.usuarios) { user ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = JsPrimary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = user.nome, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = user.email, fontSize = 13.sp, color = JsTextSecondary)
                                    Text(text = "Perfil: ${user.tipoUsuario}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = JsPrimary)
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (user.ativo) StatusNormalBg else StatusZeroBg
                                ) {
                                    Text(
                                        text = if (user.ativo) "Ativo" else "Inativo",
                                        color = if (user.ativo) StatusNormalText else StatusZeroText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isDialogCadastroOpen) {
            AlertDialog(
                onDismissRequest = { viewModel.fecharDialogCadastro() },
                title = { Text("Cadastrar Novo Acesso") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nomeInput,
                            onValueChange = { nomeInput = it },
                            label = { Text("Nome completo") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("E-mail") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = senhaInput,
                            onValueChange = { senhaInput = it },
                            label = { Text("Senha temporária") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Perfil:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            RadioButton(selected = tipoInput == "FUNCIONARIO", onClick = { tipoInput = "FUNCIONARIO" })
                            Text("Funcionário", fontSize = 13.sp)
                            RadioButton(selected = tipoInput == "ADMINISTRADOR", onClick = { tipoInput = "ADMINISTRADOR" })
                            Text("Admin", fontSize = 13.sp)
                        }
                        Text(
                            text = "Nota: Funcionários têm acesso operacional limitado (vendas e estoque), sem permissão para gerenciar usuários.",
                            fontSize = 11.sp,
                            color = JsTextSecondary
                        )
                    }
                },
                confirmButton = {
                    PrimaryButton(
                        text = "Salvar",
                        onClick = {
                            viewModel.cadastrarUsuario(nomeInput, emailInput, senhaInput, tipoInput)
                            nomeInput = ""
                            emailInput = ""
                            senhaInput = ""
                        }
                    )
                },
                dismissButton = {
                    SecondaryButton(
                        text = "Cancelar",
                        onClick = { viewModel.fecharDialogCadastro() }
                    )
                }
            )
        }
    }
}
