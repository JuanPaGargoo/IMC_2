package com.example.imc_2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.imc_2.ui.navigation.Dest
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors

private data class QuickAction(
    val dest: Dest,
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val bg: Color,
)

private data class HealthStat(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val color: Color,
)

@Composable
fun HomeScreen(onNavigate: (Dest) -> Unit) {
    var quote by remember { mutableStateOf<Quote?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        runCatching { Repository.dailyQuotes() }
            .getOrNull()
            ?.firstOrNull()
            ?.let { quote = it }
        loading = false
    }

    val quickActions = listOf(
        QuickAction(Dest.Bmi, "Calcular IMC", Icons.Filled.MonitorWeight, VitaColors.Success, Color(0xFFE8F5E9)),
        QuickAction(Dest.Exercises, "Ejercicios", Icons.Filled.FitnessCenter, VitaColors.Info, Color(0xFFE3F2FD)),
        QuickAction(Dest.Meals, "Recetas", Icons.Filled.RestaurantMenu, VitaColors.Secondary, Color(0xFFFFF3E0)),
        QuickAction(Dest.FoodSearch, "Nutrición", Icons.Filled.LocalDining, VitaColors.Warning, Color(0xFFFFF8E1)),
        QuickAction(Dest.Tips, "Consejos", Icons.Filled.TipsAndUpdates, VitaColors.PurpleAccent, Color(0xFFF3E5F5)),
    )
    val stats = listOf(
        HealthStat("Agua diaria", "2.5L", Icons.Filled.WaterDrop, Color(0xFF42A5F5)),
        HealthStat("Pasos meta", "10,000", Icons.Filled.DirectionsWalk, Color(0xFF66BB6A)),
        HealthStat("Calorías meta", "2,000", Icons.Filled.LocalFireDepartment, Color(0xFFEF5350)),
        HealthStat("Sueño", "8h", Icons.Filled.NightsStay, Color(0xFF7E57C2)),
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(VitaColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Banner
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.PrimaryDark)
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl)
        ) {
            Text("Buenos días 👋", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "¿Cómo está tu salud hoy?",
                color = VitaColors.TextInverse,
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(Spacing.sm))
            Row(
                Modifier
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = Spacing.sm, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = VitaColors.PrimaryLight, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Todo en orden", color = VitaColors.TextInverse, style = MaterialTheme.typography.labelMedium)
            }
        }

        Section("Motivación del día") {
            Card(
                colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(Radius.lg),
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(VitaColors.Primary)
                    )
                    Column(Modifier.padding(Spacing.lg)) {
                        Icon(Icons.Filled.ChatBubbleOutline, null, tint = VitaColors.Primary)
                        Spacer(Modifier.height(Spacing.sm))
                        if (loading) {
                            CircularProgressIndicator(
                                color = VitaColors.Primary,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            val q = quote
                            Text(
                                "\"${q?.text ?: "La salud es la mayor riqueza que posee el hombre."}\"",
                                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                                color = VitaColors.TextPrimary,
                            )
                            if (q != null) {
                                Spacer(Modifier.height(Spacing.sm))
                                Text(
                                    "— ${q.author}",
                                    color = VitaColors.Primary,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }
            }
        }

        Section("Metas diarias") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                stats.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        pair.forEach { s -> StatCard(s, Modifier.weight(1f)) }
                    }
                }
            }
        }

        Section("Acceso rápido") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                quickActions.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        row.forEach { a ->
                            ActionCard(a, Modifier.weight(1f)) { onNavigate(a.dest) }
                        }
                        if (row.size < 3) {
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        Section("") {
            Card(
                onClick = { onNavigate(Dest.Bmi) },
                colors = CardDefaults.cardColors(containerColor = VitaColors.Primary),
                shape = RoundedCornerShape(Radius.lg),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Calcula tu IMC", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
                        Text("Índice de Masa Corporal", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("Descubre si tu peso es saludable", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyLarge)
                    }
                    Icon(Icons.Filled.ArrowForward, null, tint = VitaColors.TextInverse, modifier = Modifier.size(40.dp))
                }
            }
        }

        Spacer(Modifier.height(Spacing.xl))
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md)) {
        if (title.isNotEmpty()) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                color = VitaColors.TextPrimary,
                modifier = Modifier.padding(bottom = Spacing.md)
            )
        }
        content()
    }
}

@Composable
private fun StatCard(s: HealthStat, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(Radius.md),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(s.icon, null, tint = s.color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(s.value, style = MaterialTheme.typography.headlineSmall, color = VitaColors.TextPrimary)
            Text(s.label, style = MaterialTheme.typography.labelMedium, color = VitaColors.TextSecondary)
        }
    }
}

@Composable
private fun ActionCard(a: QuickAction, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = a.bg),
        shape = RoundedCornerShape(Radius.md),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(a.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(a.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                a.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = a.color,
            )
        }
    }
}
