package br.edu.ifpe.jsreboques.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.ifpe.jsreboques.data.local.entity.TipoAjuste
import br.edu.ifpe.jsreboques.data.local.relation.AjusteComDetalhes
import br.edu.ifpe.jsreboques.data.local.relation.CompraComDetalhes
import br.edu.ifpe.jsreboques.data.local.relation.VendaComDetalhes
import br.edu.ifpe.jsreboques.ui.theme.VerdeFundo
import br.edu.ifpe.jsreboques.ui.theme.VerdeTexto
import br.edu.ifpe.jsreboques.util.CurrencyFormatter
import br.edu.ifpe.jsreboques.util.DateFormatter

sealed class MovimentacaoUi {
    abstract val id: String
    abstract val timestamp: Long
    abstract val itemNome: String
    abstract val saldoAntes: Int
    abstract val saldoDepois: Int

    data class Venda(val vendaComDetalhes: VendaComDetalhes) : MovimentacaoUi() {
        override val id: String get() = "V_${vendaComDetalhes.venda.id}"
        override val timestamp: Long get() = vendaComDetalhes.venda.dataHoraTimestamp
        override val itemNome: String get() = vendaComDetalhes.reboque.nome
        override val saldoAntes: Int get() = vendaComDetalhes.venda.saldoAntes
        override val saldoDepois: Int get() = vendaComDetalhes.venda.saldoDepois
    }

    data class Compra(val compraComDetalhes: CompraComDetalhes) : MovimentacaoUi() {
        override val id: String get() = "C_${compraComDetalhes.compra.id}"
        override val timestamp: Long get() = compraComDetalhes.compra.dataHoraTimestamp
        override val itemNome: String get() = compraComDetalhes.reboque.nome
        override val saldoAntes: Int get() = compraComDetalhes.compra.saldoAntes
        override val saldoDepois: Int get() = compraComDetalhes.compra.saldoDepois
    }

    data class Ajuste(val ajusteComDetalhes: AjusteComDetalhes) : MovimentacaoUi() {
        override val id: String get() = "A_${ajusteComDetalhes.ajuste.id}"
        override val timestamp: Long get() = ajusteComDetalhes.ajuste.dataHoraTimestamp
        override val itemNome: String get() = ajusteComDetalhes.reboque.nome
        override val saldoAntes: Int get() = ajusteComDetalhes.ajuste.saldoAntes
        override val saldoDepois: Int get() = ajusteComDetalhes.ajuste.saldoDepois
    }
}

@Composable
fun MovimentacaoCard(
    movimentacao: MovimentacaoUi,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Type & Code + Date
            val (headerTitle, subtitle, quantidadeChipText, isPositiveChip, valorText) = when (movimentacao) {
                is MovimentacaoUi.Venda -> {
                    val v = movimentacao.vendaComDetalhes
                    Tuple5(
                        "↗ Venda • ${v.venda.codigoFormatado}",
                        v.cliente.nome,
                        "−${v.venda.quantidade} un.",
                        false,
                        CurrencyFormatter.formatCents(v.venda.valorTotalCents)
                    )
                }
                is MovimentacaoUi.Compra -> {
                    val c = movimentacao.compraComDetalhes
                    Tuple5(
                        "↙ Compra • ${c.compra.codigoFormatado}",
                        "Aquisição • ${CurrencyFormatter.formatCents(c.compra.valorUnitarioCents)} / un.",
                        "+${c.compra.quantidade} un.",
                        true,
                        CurrencyFormatter.formatCents(c.compra.valorTotalCents)
                    )
                }
                is MovimentacaoUi.Ajuste -> {
                    val a = movimentacao.ajusteComDetalhes
                    val sign = if (a.ajuste.tipo == TipoAjuste.ENTRADA) "+" else "−"
                    Tuple5(
                        "⚌ Ajuste • ${a.ajuste.codigoFormatado}",
                        a.ajuste.motivo,
                        "$sign${a.ajuste.quantidade} un.",
                        a.ajuste.tipo == TipoAjuste.ENTRADA,
                        "Sem valor financeiro"
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = DateFormatter.formatShortDate(movimentacao.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Reboque Name & Subtitle
            Text(
                text = movimentacao.itemNome,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quantity Chip & Value Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                val chipColor = if (isPositiveChip) {
                    VerdeTexto
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
                val chipBg = if (isPositiveChip) {
                    VerdeFundo
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = quantidadeChipText,
                        color = chipColor,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = valorText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stock transition row
            Text(
                text = "Estoque: ${movimentacao.saldoAntes} → ${movimentacao.saldoDepois} un.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val a: A, val b: B, val c: C, val d: D, val e: E
)
