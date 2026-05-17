@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.imc_2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.imc_2.data.Meal
import com.example.imc_2.data.MealCategory
import com.example.imc_2.data.Repository
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors
import kotlinx.coroutines.launch

@Composable
fun MealsScreen() {
    var categories by remember { mutableStateOf<List<MealCategory>>(emptyList()) }
    var meals by remember { mutableStateOf<List<Meal>>(emptyList()) }
    var selectedCat by remember { mutableStateOf("Chicken") }
    var loading by remember { mutableStateOf(true) }
    var mealLoading by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<Meal?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun loadMeals(cat: String) {
        mealLoading = true
        runCatching { Repository.mealsByCategory(cat) }
            .getOrNull()?.take(20)?.let { meals = it }
        mealLoading = false
    }

    LaunchedEffect(Unit) {
        scope.launch {
            runCatching { Repository.mealCategories() }
                .getOrNull()?.let { categories = it }
            loadMeals("Chicken")
            loading = false
        }
    }

    if (loading) {
        Box(Modifier.fillMaxSize().background(VitaColors.Background), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = VitaColors.Secondary)
                Spacer(Modifier.height(Spacing.md))
                Text("Cargando recetas...", color = VitaColors.TextSecondary)
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(VitaColors.Background)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Secondary)
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.RestaurantMenu, null, tint = VitaColors.TextInverse, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(Spacing.sm))
            Text("Recetas Saludables", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
            Text("Descubre nuevas recetas cada día", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyLarge)
        }

        // Categories scroll row
        Row(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            categories.take(12).forEach { c ->
                val active = selectedCat == c.strCategory
                Row(
                    Modifier
                        .clip(RoundedCornerShape(Radius.full))
                        .background(if (active) VitaColors.Secondary else VitaColors.Surface)
                        .border(
                            1.5.dp,
                            if (active) VitaColors.Secondary else VitaColors.Border,
                            RoundedCornerShape(Radius.full)
                        )
                        .clickable {
                            selectedCat = c.strCategory
                            scope.launch { loadMeals(c.strCategory) }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = c.strCategoryThumb,
                        contentDescription = c.strCategory,
                        modifier = Modifier.size(20.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        c.strCategory,
                        color = if (active) VitaColors.TextInverse else VitaColors.TextPrimary,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }

        if (mealLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VitaColors.Secondary)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(meals, key = { it.idMeal }) { meal ->
                    MealCard(meal, selectedCat) {
                        scope.launch {
                            runCatching { Repository.mealDetails(meal.idMeal) }
                                .getOrNull()?.let { detail = it }
                        }
                    }
                }
            }
        }
    }

    detail?.let { meal -> MealDetail(meal) { detail = null } }
}

@Composable
private fun MealCard(meal: Meal, fallbackArea: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.md),
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            AsyncImage(
                model = meal.strMealThumb, contentDescription = meal.strMeal,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(130.dp),
            )
            Column(Modifier.padding(Spacing.sm)) {
                Text(
                    meal.strMeal, maxLines = 2,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                    color = VitaColors.TextPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = VitaColors.Secondary, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        meal.strArea?.takeIf { it.isNotBlank() } ?: fallbackArea,
                        color = VitaColors.Secondary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MealDetail(meal: Meal, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VitaColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = Spacing.xxl)
        ) {
            AsyncImage(
                model = meal.strMealThumb, contentDescription = meal.strMeal,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(220.dp),
            )
            Column(Modifier.padding(Spacing.lg)) {
                Text(meal.strMeal, style = MaterialTheme.typography.headlineMedium, color = VitaColors.TextPrimary)
                Spacer(Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    meal.strCategory?.let {
                        MetaBadge(it, VitaColors.Secondary, VitaColors.Secondary.copy(alpha = 0.15f))
                    }
                    meal.strArea?.let {
                        MetaBadge(it, VitaColors.Info, Color(0xFFE3F2FD))
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
                Text("Ingredientes", style = MaterialTheme.typography.headlineSmall, color = VitaColors.TextPrimary)
                Spacer(Modifier.height(Spacing.sm))
                FlowRow {
                    meal.ingredients().forEach { ing ->
                        Row(
                            Modifier
                                .padding(end = 8.dp, bottom = 8.dp)
                                .clip(RoundedCornerShape(Radius.full))
                                .background(VitaColors.Secondary.copy(alpha = 0.1f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(VitaColors.Secondary))
                            Spacer(Modifier.width(6.dp))
                            Text(ing, color = VitaColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.lg))
                Text("Instrucciones", style = MaterialTheme.typography.headlineSmall, color = VitaColors.TextPrimary)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    meal.strInstructions.orEmpty(),
                    color = VitaColors.TextSecondary,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                )
                if (!meal.strYoutube.isNullOrBlank()) {
                    Spacer(Modifier.height(Spacing.md))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.md))
                            .background(Color(0xFFFFF3F3))
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.PlayCircle, null, tint = Color(0xFFFF0000))
                        Spacer(Modifier.width(8.dp))
                        Text("Video disponible en YouTube", color = VitaColors.Error, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaBadge(text: String, color: Color, bg: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}
