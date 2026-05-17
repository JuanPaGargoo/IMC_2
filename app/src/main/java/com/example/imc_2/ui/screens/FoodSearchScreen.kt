@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.imc_2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.imc_2.data.FoodProduct
import com.example.imc_2.data.Repository
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors
import kotlinx.coroutines.launch

private data class PopularItem(val label: String, val query: String, val emoji: String)

private val Popular = listOf(
    PopularItem("Manzana", "apple", "🍎"),
    PopularItem("Pollo", "chicken breast", "🍗"),
    PopularItem("Avena", "oats", "🌾"),
    PopularItem("Leche", "milk whole", "🥛"),
    PopularItem("Huevo", "egg raw", "🥚"),
    PopularItem("Salmón", "salmon raw", "🐟"),
    PopularItem("Brócoli", "broccoli raw", "🥦"),
    PopularItem("Arroz", "rice white", "🍚"),
    PopularItem("Aguacate", "avocado raw", "🥑"),
    PopularItem("Plátano", "banana raw", "🍌"),
)

@Composable
fun FoodSearchScreen() {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FoodProduct>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<FoodProduct?>(null) }
    var searched by remember { mutableStateOf(false) }
    var lastQuery by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun doSearch(raw: String) {
        val translated = Repository.translateFoodQuery(raw)
        loading = true
        searched = true
        results = emptyList()
        error = ""
        lastQuery = translated
        scope.launch {
            try {
                val data = Repository.searchFood(translated)
                results = data
                if (data.isEmpty()) error = "Sin resultados para \"$translated\""
            } catch (e: Exception) {
                error = if (e.message?.contains("timeout", true) == true)
                    "Tiempo de espera agotado. Verifica tu conexión e intenta de nuevo."
                else "Error al conectar con la base de datos USDA. Intenta de nuevo."
            } finally {
                loading = false
            }
        }
    }

    Column(Modifier.fillMaxSize().background(VitaColors.Background)) {
        // Header
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Warning)
                .padding(Spacing.lg)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Buscar Alimentos", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
                    Text("Base de datos USDA · por 100 g", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.LocalDining, null, tint = VitaColors.TextInverse, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("apple, chicken, oats…", color = VitaColors.TextSecondary) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = VitaColors.TextSecondary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Icon(
                                Icons.Filled.Close, null,
                                tint = VitaColors.TextSecondary,
                                modifier = Modifier.clickable {
                                    query = ""; results = emptyList(); searched = false
                                }
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
                IconButton(
                    onClick = { if (query.isNotBlank()) doSearch(query) },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(Radius.md))
                        .background(Color.Black.copy(alpha = 0.25f)),
                ) {
                    Icon(Icons.Filled.Search, null, tint = VitaColors.TextInverse)
                }
            }
        }

        // Popular chips
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Surface)
                .padding(Spacing.md)
        ) {
            Text("Acceso rápido", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
            Spacer(Modifier.height(Spacing.sm))
            FlowRow {
                Popular.forEach { p ->
                    Row(
                        Modifier
                            .padding(end = 8.dp, bottom = 8.dp)
                            .clip(RoundedCornerShape(Radius.full))
                            .background(VitaColors.Warning.copy(alpha = 0.12f))
                            .border(1.5.dp, VitaColors.Warning.copy(alpha = 0.35f), RoundedCornerShape(Radius.full))
                            .clickable { query = p.label; doSearch(p.query) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.emoji)
                        Spacer(Modifier.width(5.dp))
                        Text(p.label, color = VitaColors.Warning, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = VitaColors.Warning)
                    Spacer(Modifier.height(Spacing.md))
                    Text("Buscando en USDA…", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
                    Text("\"$lastQuery\"", color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                }
            }
            error.isNotEmpty() -> Column(
                Modifier
                    .fillMaxWidth()
                    .padding(Spacing.lg)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Color(0xFFFFEBEE))
                    .border(
                        4.dp, VitaColors.Error,
                        RoundedCornerShape(topStart = Radius.md, bottomStart = Radius.md)
                    )
                    .padding(Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Filled.Warning, null, tint = VitaColors.Error)
                Spacer(Modifier.height(8.dp))
                Text(error, color = VitaColors.Error, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { doSearch(lastQuery) },
                    colors = ButtonDefaults.buttonColors(containerColor = VitaColors.Error)
                ) {
                    Text("Reintentar", color = VitaColors.TextInverse)
                }
            }
            searched -> LazyColumn(
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (results.isNotEmpty()) {
                    item {
                        Text(
                            "${results.size} alimentos encontrados",
                            color = VitaColors.Success,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                items(results, key = { it.id }) { f -> FoodCard(f) { selected = f } }
            }
        }
    }

    selected?.let { food -> FoodDetail(food) { selected = null } }
}

@Composable
private fun FoodCard(food: FoodProduct, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.md),
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(VitaColors.Warning.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(emojiFor(food.productName), style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(food.productName, maxLines = 2, color = VitaColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                food.dataType?.let {
                    Text(it, color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(4.dp))
                FlowRow {
                    food.kcal?.let { Pill("🔥 ${it.toInt()} kcal", VitaColors.Warning, Color(0xFFFFF3E0)) }
                    food.protein?.let { Pill("P ${"%.1f".format(it)}g", VitaColors.Success, Color(0xFFE8F5E9)) }
                    food.carbs?.let { Pill("C ${"%.1f".format(it)}g", VitaColors.Info, Color(0xFFE3F2FD)) }
                    food.fat?.let { Pill("G ${"%.1f".format(it)}g", VitaColors.Error, Color(0xFFFFEBEE)) }
                }
            }
            Icon(Icons.Filled.ChevronRight, null, tint = VitaColors.Border)
        }
    }
}

@Composable
private fun Pill(text: String, color: Color, bg: Color) {
    Box(
        Modifier
            .padding(end = 5.dp, bottom = 5.dp)
            .clip(RoundedCornerShape(Radius.full))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
    }
}

private fun emojiFor(name: String): String {
    val n = name.lowercase()
    return when {
        "chicken" in n -> "🍗"
        "apple" in n -> "🍎"
        "salmon" in n -> "🐟"
        "egg" in n -> "🥚"
        "milk" in n -> "🥛"
        "oat" in n -> "🌾"
        "rice" in n -> "🍚"
        "beef" in n -> "🥩"
        else -> "🥗"
    }
}

@Composable
private fun FoodDetail(food: FoodProduct, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VitaColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg)
                .padding(bottom = Spacing.xxl)
        ) {
            Text(food.productName, style = MaterialTheme.typography.headlineMedium, color = VitaColors.TextPrimary)
            food.dataType?.let {
                Spacer(Modifier.height(Spacing.sm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LibraryBooks, null, tint = VitaColors.Primary, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("USDA · $it", color = VitaColors.Primary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }
            }
            food.kcal?.let { kcal ->
                Spacer(Modifier.height(Spacing.lg))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.md))
                        .background(Color(0xFFFFF8E1))
                        .padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🔥", style = MaterialTheme.typography.displaySmall)
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("${kcal.toInt()}", color = VitaColors.Warning, style = MaterialTheme.typography.headlineLarge)
                        Text("kcal por 100 g", color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            Text("Macronutrientes", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
            Spacer(Modifier.height(Spacing.md))
            NutrientBar("Proteínas", food.protein, 35.0, VitaColors.Success)
            NutrientBar("Carbohidratos", food.carbs, 80.0, VitaColors.Info)
            NutrientBar("Grasas", food.fat, 40.0, VitaColors.Error)
            Spacer(Modifier.height(Spacing.md))
            Text("Otros", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
            Spacer(Modifier.height(Spacing.md))
            NutrientBar("Fibra", food.fiber, 15.0, VitaColors.Secondary)
            NutrientBar("Azúcares", food.sugar, 40.0, VitaColors.Warning)
        }
    }
}

@Composable
private fun NutrientBar(label: String, value: Double?, max: Double, color: Color) {
    val pct = value?.let { (it / max).coerceAtMost(1.0).toFloat() } ?: 0f
    Column(Modifier.padding(bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
            Text(
                value?.let { "${"%.1f".format(it)} g" } ?: "—",
                color = VitaColors.TextPrimary,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(VitaColors.Border)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(pct)
                    .height(8.dp)
                    .background(color)
            )
        }
    }
}
