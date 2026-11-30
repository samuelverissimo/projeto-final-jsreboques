// O que faz: Biblioteca central de componentes reutilizáveis Jetpack Compose da aplicação.
// Por que existe: Padroniza cartões, botões, campos de busca, modais e componentes de estado de tela (MensagemCentral).
// O que quebra se sumir: Todas as telas perdem a consistência visual, botões e elementos centrais de mensagem de erro/vazio.

package br.edu.ifpe.jsreboques.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifpe.jsreboques.AppContainer
import br.edu.ifpe.jsreboques.JsReboquesApp
import br.edu.ifpe.jsreboques.domain.StatusEstoque
import br.edu.ifpe.jsreboques.ui.theme.AmareloFundo
import br.edu.ifpe.jsreboques.ui.theme.AmareloTexto
import br.edu.ifpe.jsreboques.ui.theme.VerdeFundo
import br.edu.ifpe.jsreboques.ui.theme.VerdeTexto
import br.edu.ifpe.jsreboques.ui.theme.VermelhoFundo
import br.edu.ifpe.jsreboques.ui.theme.VermelhoTexto
import br.edu.ifpe.jsreboques.ui.theme.WarningCardBg
import br.edu.ifpe.jsreboques.ui.theme.WarningCardText

/** Cria o ViewModel entregando o AppContainer (repositórios) para ele. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline criar: (AppContainer) -> VM): VM {
    val container = (LocalContext.current.applicationContext as JsReboquesApp).container
    return viewModel<VM>(factory = viewModelFactory { initializer { criar(container) } })
}

// ------------------------------------------------------------------ cabeçalho
@Composable
fun CabecalhoTela(
    titulo: String,
    subtitulo: String? = null,
    aoVoltar: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (aoVoltar != null) {
            IconButton(onClick = aoVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        } else {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) { Text("JS", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (subtitulo != null) {
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ------------------------------------------------------------------ cartões
@Composable
fun Cartao(
    modifier: Modifier = Modifier,
    aoClicar: (() -> Unit)? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    val cores = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val borda = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val forma = RoundedCornerShape(12.dp)
    if (aoClicar != null) {
        Card(onClick = aoClicar, modifier = modifier, shape = forma, colors = cores, border = borda, content = conteudo)
    } else {
        Card(modifier = modifier, shape = forma, colors = cores, border = borda, content = conteudo)
    }
}

@Composable
fun CartaoSuave(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        content = conteudo
    )
}

enum class TipoAviso { INFO, SUCESSO, ALERTA, ERRO }

@Composable
fun CartaoAviso(tipo: TipoAviso, titulo: String, texto: String, modifier: Modifier = Modifier) {
    val (fundo, cor, icone) = when (tipo) {
        TipoAviso.INFO -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Outlined.Info)
        TipoAviso.SUCESSO -> Triple(VerdeFundo, VerdeTexto, Icons.Outlined.CheckCircle)
        TipoAviso.ALERTA -> Triple(WarningCardBg, WarningCardText, Icons.Outlined.Warning)
        TipoAviso.ERRO -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, Icons.Outlined.Warning)
    }
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(fundo).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icone, contentDescription = null, tint = cor)
        Column {
            Text(titulo, color = cor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(texto, color = cor, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ------------------------------------------------------------------ status
fun StatusEstoque.cores(): Pair<Color, Color> = when (this) {
    StatusEstoque.NORMAL -> VerdeFundo to VerdeTexto
    StatusEstoque.BAIXO -> AmareloFundo to AmareloTexto
    StatusEstoque.ZERO -> VermelhoFundo to VermelhoTexto
}

@Composable
fun EtiquetaStatus(status: StatusEstoque, texto: String = status.rotulo) {
    val (fundo, cor) = status.cores()
    Row(
        Modifier.clip(CircleShape).background(fundo).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).background(cor, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(texto, color = cor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

// ------------------------------------------------------------------ campos
@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    erro: String? = null,
    ajuda: String? = null
) {
    val apoio = erro ?: ajuda
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        isError = erro != null,
        supportingText = if (apoio != null) {
            { Text(apoio) }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}

/** Dropdown simples (sem APIs experimentais). */
@Composable
fun <T> CampoSelecao(
    rotulo: String,
    textoSelecionado: String,
    opcoes: List<T>,
    textoDe: (T) -> String,
    aoSelecionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    erro: Boolean = false
) {
    var aberto by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = textoSelecionado,
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null) },
            isError = erro,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        // Camada transparente que captura o toque e abre o menu
        Box(Modifier.matchParentSize().clickable { aberto = true })
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(textoDe(opcao)) },
                    onClick = {
                        aoSelecionar(opcao)
                        aberto = false
                    }
                )
            }
        }
    }
}

@Composable
fun CampoBusca(valor: String, aoMudar: (String) -> Unit, dica: String) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        placeholder = { Text(dica) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun FiltroChips(opcoes: List<String>, selecionado: String, aoSelecionar: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opcoes.size, key = { opcoes[it] }) { i ->
            val opcao = opcoes[i]
            val marcado = opcao == selecionado
            FilterChip(
                selected = marcado,
                onClick = { aoSelecionar(opcao) },
                label = { Text(opcao) },
                leadingIcon = if (marcado) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null,
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        }
    }
}

// ------------------------------------------------------------------ botões
@Composable
fun BotaoPrimario(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icone: ImageVector? = null
) {
    PrimaryButton(
        text = texto,
        onClick = aoClicar,
        modifier = modifier,
        enabled = habilitado,
        icon = icone
    )
}

@Composable
fun BotaoSecundario(texto: String, aoClicar: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = aoClicar,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Text(
            texto,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ------------------------------------------------------------------ diversos
@Composable
fun LinhaValor(rotulo: String, valor: String, destaque: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            rotulo,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            valor,
            fontWeight = FontWeight.Bold,
            style = if (destaque) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
        )
    }
}

/** Mostra uma mensagem temporária (Snackbar) e avisa o ViewModel quando acabar. */
@Composable
fun BoxScope.SnackbarDeMensagem(mensagem: String?, aoExibir: () -> Unit) {
    val host = remember { SnackbarHostState() }
    LaunchedEffect(mensagem) {
        if (mensagem != null) {
            host.showSnackbar(mensagem, withDismissAction = true, duration = SnackbarDuration.Long)
            aoExibir()
        }
    }
    SnackbarHost(host, modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp))
}

/** Componente centralizado para os estados Vazio e Erro. */
@Composable
fun MensagemCentral(
    texto: String,
    rotuloBotao: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector = Icons.Outlined.Info
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = texto,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        BotaoPrimario(
            texto = rotuloBotao,
            aoClicar = aoClicar,
            modifier = Modifier.widthIn(min = 200.dp)
        )
    }
}

