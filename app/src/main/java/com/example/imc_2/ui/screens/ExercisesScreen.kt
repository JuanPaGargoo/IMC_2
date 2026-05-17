@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.imc_2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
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
import com.example.imc_2.data.FreeExercise
import com.example.imc_2.data.Repository
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors
import kotlinx.coroutines.launch

private data class LevelPalette(val bg: Color, val text: Color, val label: String)

private val LevelPalettes = mapOf(
    "beginner" to LevelPalette(Color(0xFFE8F5E9), VitaColors.Success, "Principiante"),
    "intermediate" to LevelPalette(Color(0xFFFFF8E1), VitaColors.Warning, "Intermedio"),
    "expert" to LevelPalette(Color(0xFFFFEBEE), VitaColors.Error, "Avanzado"),
)

private const val PAGE_SIZE = 15

@Composable
fun ExercisesScreen() {
    var all by remember { mutableStateOf<List<FreeExercise>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(1) }
    var selected by remember { mutableStateOf<FreeExercise?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            runCatching { Repository.fetchAllExercises() }.getOrNull()?.let { all = it }
            loading = false
        }
    }

    val filtered = remember(all, search, category, level) {
        Repository.filterExercises(
            all,
            category.ifBlank { null },
            level.ifBlank { null },
            search.trim().ifBlank { null },
        )
    }
    val paginated = filtered.take(page * PAGE_SIZE)
    val hasMore = paginated.size < filtered.size

    if (loading) {
        Box(Modifier.fillMaxSize().background(VitaColors.Background), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = VitaColors.Info)
                Spacer(Modifier.height(Spacing.md))
                Text("Cargando ejercicios...", style = MaterialTheme.typography.headlineSmall, color = VitaColors.TextPrimary)
                Text("800+ ejercicios disponibles", color = VitaColors.TextSecondary, style = MaterialTheme.typography.bodyLarge)
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(VitaColors.Background)) {
        // Header with search
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Info)
                .padding(Spacing.lg)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Biblioteca de Ejercicios", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "${all.size} ejercicios · ${filtered.size} resultados",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FitnessCenter, null, tint = VitaColors.TextInverse, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(Spacing.md))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it; page = 1 },
                placeholder = { Text("Buscar ejercicio, músculo o equipo...", color = VitaColors.TextSecondary) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = VitaColors.TextSecondary) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        Icon(Icons.Filled.Close, null, tint = VitaColors.TextSecondary,
                            modifier = Modifier.clickable { search = ""; page = 1 })
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Radius.md),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
            )
        }

        // Filter chips
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Surface)
                .padding(vertical = Spacing.sm)
        ) {
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChipBtn("Todas", category.isBlank(), VitaColors.Info) { category = ""; page = 1 }
                Repository.exerciseCategories().forEach { cat ->
                    FilterChipBtn(cat, category == cat, VitaColors.Info) { category = cat; page = 1 }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LevelChip("Todos los niveles", level.isBlank(), VitaColors.TextSecondary) { level = ""; page = 1 }
                Repository.exerciseLevels().forEach { lvl ->
                    val palette = LevelPalettes[lvl]!!
                    LevelChip(palette.label, level == lvl, palette.text) { level = lvl; page = 1 }
                }
            }
        }

        // List
        if (paginated.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Search, null, tint = VitaColors.Border, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(Spacing.md))
                    Text("Sin resultados", color = VitaColors.TextSecondary, style = MaterialTheme.typography.titleMedium)
                    Text("Prueba otro término o quita los filtros", color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(paginated, key = { it.id }) { ex ->
                    ExerciseCard(ex) { selected = ex }
                }
                if (hasMore) {
                    item {
                        OutlinedButton(
                            onClick = { page++ },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = VitaColors.Info.copy(alpha = 0.1f),
                                contentColor = VitaColors.Info,
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, VitaColors.Info.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(Radius.md),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Cargar más (${filtered.size - paginated.size} restantes)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    selected?.let { ex -> ExerciseDetail(ex) { selected = null } }
}

@Composable
private fun FilterChipBtn(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    val bg = if (selected) color else VitaColors.Surface
    val textColor = if (selected) VitaColors.TextInverse else color
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(bg)
            .border(1.5.dp, color, RoundedCornerShape(Radius.full))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun LevelChip(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    val bg = if (selected) color else VitaColors.Surface
    val borderColor = if (selected) color else VitaColors.Border
    val textColor = if (selected) VitaColors.TextInverse else color
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(bg)
            .border(1.5.dp, borderColor, RoundedCornerShape(Radius.full))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun ExerciseCard(ex: FreeExercise, onClick: () -> Unit) {
    val palette = LevelPalettes[ex.level] ?: LevelPalettes["beginner"]!!
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(Radius.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(80.dp)) {
                val img = Repository.exerciseImageUrl(ex)
                if (img != null) {
                    AsyncImage(
                        model = img, contentDescription = ex.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(VitaColors.Info.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.FitnessCenter, null, tint = VitaColors.Info)
                    }
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm)
            ) {
                Text(
                    ex.name, maxLines = 2,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = VitaColors.TextPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Badge(palette.label, palette.text, palette.bg)
                    Badge(ex.category, VitaColors.Info, VitaColors.Info.copy(alpha = 0.1f))
                }
                if (ex.primaryMuscles.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        ex.primaryMuscles.take(2).joinToString(", "),
                        color = VitaColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
            }
            Icon(Icons.Filled.ChevronRight, null, tint = VitaColors.Border, modifier = Modifier.padding(end = 8.dp))
        }
    }
}

@Composable
private fun Badge(text: String, color: Color, bg: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun ExerciseDetail(ex: FreeExercise, onDismiss: () -> Unit) {
    val palette = LevelPalettes[ex.level] ?: LevelPalettes["beginner"]!!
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
            val img = Repository.exerciseImageUrl(ex)
            if (img != null) {
                AsyncImage(
                    model = img, contentDescription = ex.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(VitaColors.Info.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FitnessCenter, null, tint = VitaColors.Info, modifier = Modifier.size(48.dp))
                }
            }
            Column(Modifier.padding(Spacing.lg)) {
                Text(ex.name, style = MaterialTheme.typography.headlineMedium, color = VitaColors.TextPrimary)
                Spacer(Modifier.height(Spacing.md))
                FlowRow {
                    listOfNotNull(
                        Triple(palette.label, palette.text, palette.bg),
                        Triple(ex.category, VitaColors.Info, VitaColors.Info.copy(alpha = 0.1f)),
                        ex.equipment?.let { Triple(it, VitaColors.TextSecondary, VitaColors.Background) },
                        ex.force?.let { Triple(it, VitaColors.Secondary, VitaColors.Secondary.copy(alpha = 0.1f)) },
                    ).forEach { (label, c, bg) ->
                        Box(
                            Modifier
                                .padding(end = 8.dp, bottom = 8.dp)
                                .clip(RoundedCornerShape(Radius.full))
                                .background(bg)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(label, color = c, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                if (ex.primaryMuscles.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.lg))
                    Text("Músculos principales", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
                    Spacer(Modifier.height(Spacing.sm))
                    FlowRow {
                        ex.primaryMuscles.forEach { m ->
                            MuscleChip(m, VitaColors.Error)
                        }
                    }
                }
                if (ex.secondaryMuscles.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.lg))
                    Text("Músculos secundarios", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
                    Spacer(Modifier.height(Spacing.sm))
                    FlowRow {
                        ex.secondaryMuscles.forEach { m ->
                            MuscleChip(m, VitaColors.Info)
                        }
                    }
                }
                if (ex.instructions.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.lg))
                    Text("Instrucciones", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
                    Spacer(Modifier.height(Spacing.sm))
                    ex.instructions.forEachIndexed { i, step ->
                        Row(Modifier.padding(bottom = Spacing.md), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(VitaColors.Info),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("${i + 1}", color = VitaColors.TextInverse, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            Spacer(Modifier.width(Spacing.md))
                            Text(step, color = VitaColors.TextSecondary, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuscleChip(name: String, color: Color) {
    Box(
        Modifier
            .padding(end = 8.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(Radius.full))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(5.dp))
            Text(
                name.replaceFirstChar { it.uppercase() },
                color = color,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

