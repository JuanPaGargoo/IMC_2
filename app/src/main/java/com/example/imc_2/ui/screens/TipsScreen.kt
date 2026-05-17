package com.example.imc_2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.imc_2.data.Quote
import com.example.imc_2.data.Repository
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors
import kotlinx.coroutines.launch

private data class Tip(val icon: ImageVector, val color: Color, val bg: Color, val text: String)

private val Tips = listOf(
    Tip(Icons.Filled.WaterDrop, Color(0xFF42A5F5), Color(0xFFE3F2FD),
        "Bebe al menos 8 vasos de agua al día para mantener tu cuerpo hidratado y mejorar el metabolismo."),
    Tip(Icons.Filled.DirectionsWalk, Color(0xFF66BB6A), Color(0xFFE8F5E9),
        "Camina al menos 30 minutos diarios. Reduce el riesgo de enfermedades cardiovasculares en un 30%."),
    Tip(Icons.Filled.NightsStay, Color(0xFF7E57C2), Color(0xFFF3E5F5),
        "Duerme entre 7 y 9 horas cada noche para una correcta recuperación celular y mental."),
    Tip(Icons.Filled.Spa, Color(0xFF26A69A), Color(0xFFE0F2F1),
        "Incluye vegetales de colores en cada comida. Cada color aporta diferentes antioxidantes y vitaminas."),
    Tip(Icons.Filled.FavoriteBorder, Color(0xFFEF5350), Color(0xFFFFEBEE),
        "El estrés crónico eleva el cortisol. Practica meditación o respiración profunda 10 min al día."),
    Tip(Icons.Filled.WbSunny, Color(0xFFFFA726), Color(0xFFFFF3E0),
        "Exponte al sol 15-20 minutos diarios para sintetizar vitamina D y regular tu ciclo circadiano."),
    Tip(Icons.Filled.FitnessCenter, Color(0xFF0288D1), Color(0xFFE1F5FE),
        "El entrenamiento de fuerza 2-3 veces por semana previene la pérdida muscular y mejora la densidad ósea."),
    Tip(Icons.Filled.LocalPizza, Color(0xFF8D6E63), Color(0xFFEFEBE9),
        "Mastica lentamente cada bocado. La digestión comienza en la boca y mejora la absorción de nutrientes."),
)

private data class QuotePalette(val bg: Color, val border: Color)

private val QuotePalettes = listOf(
    QuotePalette(Color(0xFFE8F5E9), VitaColors.Success),
    QuotePalette(Color(0xFFE3F2FD), VitaColors.Info),
    QuotePalette(Color(0xFFFFF3E0), VitaColors.Secondary),
    QuotePalette(Color(0xFFF3E5F5), VitaColors.PurpleAccent),
    QuotePalette(Color(0xFFFFEBEE), VitaColors.Error),
)

@Composable
fun TipsScreen() {
    var quotes by remember { mutableStateOf<List<Quote>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    fun loadQuotes() {
        scope.launch {
            runCatching { Repository.randomQuotes() }.getOrNull()?.let { quotes = it }
            loading = false
        }
    }

    LaunchedEffect(Unit) { loadQuotes() }

    Column(Modifier.fillMaxSize().background(VitaColors.Background)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Purple)
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.TipsAndUpdates, null, tint = VitaColors.TextInverse, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(Spacing.sm))
            Text("Consejos de Salud", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
            Text("Hábitos para una vida más saludable", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyLarge)
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = VitaColors.Surface,
            contentColor = VitaColors.Primary,
        ) {
            listOf(
                Triple("Consejos", Icons.Filled.CheckCircle, 0),
                Triple("Motivación", Icons.Filled.ChatBubbleOutline, 1),
            ).forEach { (label, icon, idx) ->
                val selected = activeTab == idx
                Tab(
                    selected = selected,
                    onClick = { activeTab = idx },
                    selectedContentColor = VitaColors.Primary,
                    unselectedContentColor = VitaColors.TextSecondary,
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(Tips) { i, tip -> TipCard(i + 1, tip) }
            }
        } else {
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = VitaColors.Primary)
                        Spacer(Modifier.height(Spacing.md))
                        Text("Cargando frases motivadoras...", color = VitaColors.TextSecondary)
                    }
                }
            } else if (quotes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.ChatBubbleOutline, null, tint = VitaColors.Border, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(Spacing.md))
                        Text("No se pudieron cargar las frases", color = VitaColors.TextSecondary)
                        Spacer(Modifier.height(Spacing.md))
                        Button(
                            onClick = { loading = true; loadQuotes() },
                            colors = ButtonDefaults.buttonColors(containerColor = VitaColors.Primary),
                        ) {
                            Text("Reintentar", color = VitaColors.TextInverse)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(quotes) { i, q ->
                        QuoteCard(q, QuotePalettes[i % QuotePalettes.size])
                    }
                }
            }
        }
    }
}

@Composable
private fun TipCard(number: Int, tip: Tip) {
    Card(
        shape = RoundedCornerShape(Radius.md),
        colors = CardDefaults.cardColors(containerColor = tip.bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(tip.color))
            Row(
                Modifier.padding(Spacing.md),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(Radius.md))
                        .background(tip.color),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(tip.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(
                        "CONSEJO #$number",
                        color = VitaColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(tip.text, color = VitaColors.TextPrimary, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun QuoteCard(quote: Quote, palette: QuotePalette) {
    Card(
        shape = RoundedCornerShape(Radius.md),
        colors = CardDefaults.cardColors(containerColor = palette.bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(palette.border))
            Column(Modifier.padding(Spacing.lg)) {
                Icon(Icons.Filled.ChatBubbleOutline, null, tint = palette.border, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "\"${quote.text}\"",
                    color = VitaColors.TextPrimary,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                )
                Spacer(Modifier.height(Spacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(20.dp).height(2.dp).background(palette.border))
                    Spacer(Modifier.width(8.dp))
                    Text(quote.author, color = palette.border, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
