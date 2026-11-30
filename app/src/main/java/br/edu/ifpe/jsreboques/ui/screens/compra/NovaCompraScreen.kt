package br.edu.ifpe.jsreboques.ui.screens.compra

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifpe.jsreboques.ui.components.FooterNote
import br.edu.ifpe.jsreboques.ui.components.InfoCard
import br.edu.ifpe.jsreboques.ui.components.InfoCardType
import br.edu.ifpe.jsreboques.ui.components.JsBottomBar
import br.edu.ifpe.jsreboques.ui.components.JsTopBar
import br.edu.ifpe.jsreboques.ui.components.MoneyField
import br.edu.ifpe.jsreboques.ui.components.PrimaryButton
import br.edu.ifpe.jsreboques.ui.components.StatusChip
import br.edu.ifpe.jsreboques.ui.navigation.NavTarget
import br.edu.ifpe.jsreboques.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovaCompraScreen(
    viewModel: NovaCompraViewModel,
    currentRoute: String?,
    onNavigate: (NavTarget) -> Unit,
    onBackClick: () -> Unit,
    onCompraConfirmada: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var expandedReboque by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            JsTopBar(
                title = "Nova compra",
                subtitle = "Entrada de estoque",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            JsBottomBar(currentRoute = currentRoute, onNavigate = onNavigate)
        },
        snackbarHost = {
            if (state.showSnackbar) {
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    action = {
                        IconButton(onClick = { viewModel.dismissSnackbar() }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Fechar",
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(state.errorMessage ?: "Não foi possível realizar a operação. Tente novamente.")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Registrar compra",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Entrada de estoque e registro de custos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Dropdown Reboque *
            ExposedDropdownMenuBox(
                expanded = expandedReboque,
                onExpandedChange = { expandedReboque = !expandedReboque }
            ) {
                val reboqueLabel = state.selectedReboque?.let { "${it.reboque.nome} • ${it.reboque.modelo}" } ?: ""

                OutlinedTextField(
                    value = reboqueLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Reboque *") },
                    placeholder = { Text("Selecione um reboque") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedReboque) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedReboque,
                    onDismissRequest = { expandedReboque = false }
                ) {
                    state.reboques.forEach { item ->
                        DropdownMenuItem(
                            text = { Text("${item.reboque.nome} • ${item.reboque.modelo}") },
                            onClick = {
                                viewModel.onReboqueSelected(item)
                                expandedReboque = false
                            }
                        )
                    }
                }
            }

            // Current Stock Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estoque atual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                StatusChip(quantidade = state.saldoAtual, showQuantity = true)
            }

            // Quantidade comprada *
            OutlinedTextField(
                value = state.quantidadeText,
                onValueChange = { viewModel.onQuantidadeChanged(it) },
                label = { Text("Quantidade comprada *") },
                supportingText = { Text("Unidades a serem adicionadas") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Valor de custo unitário (R$) *
            MoneyField(
                valueCents = state.valorUnitarioCents,
                onValueCentsChange = { viewModel.onValorUnitarioCentsChanged(it) },
                label = "Valor de custo unitário *"
            )

            // Card "Resumo da compra"
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Resumo da compra",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${state.quantidade} un. × ${CurrencyFormatter.formatCents(state.valorUnitarioCents)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = CurrencyFormatter.formatCents(state.valorTotalCents),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Custo total",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = CurrencyFormatter.formatCents(state.valorTotalCents),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Saldo após confirmar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${state.saldoAtual} un. → ${state.saldoApos} un.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Info Card
            InfoCard(
                title = "Entrada prevista: +${state.quantidade} unidades",
                message = "Esta é uma prévia. O estoque será incrementado ao confirmar a compra.",
                type = InfoCardType.INFO
            )

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = "Confirmar compra",
                icon = Icons.Default.Check,
                onClick = {
                    viewModel.confirmarCompra { compraId ->
                        onCompraConfirmada(compraId)
                    }
                }
            )

            FooterNote(text = "Dados simulados • Nenhum pagamento real")
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
