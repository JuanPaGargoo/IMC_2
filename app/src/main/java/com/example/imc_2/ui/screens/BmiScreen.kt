package com.example.imc_2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors

private data class BmiResult(
    val value: Double,
    val category: String,
    val color: Color,
    val icon: ImageVector,
    val description: String,
    val recommendations: List<String>,
)

private data class BmiBand(val label: String, val range: String, val color: Color)

private val Bands = listOf(
    BmiBand("Bajo peso", "< 18.5", VitaColors.BmiUnderweight),
    BmiBand("Normal", "18.5 - 24.9", VitaColors.BmiNormal),
    BmiBand("Sobrepeso", "25 - 29.9", VitaColors.BmiOverweight),
    BmiBand("Obesidad", "≥ 30", VitaColors.BmiObese),
)

private fun classify(bmi: Double): BmiResult = when {
    bmi < 18.5 -> BmiResult(
        bmi, "Bajo peso", VitaColors.BmiUnderweight, Icons.Filled.TrendingDown,
        "Tu peso está por debajo del rango saludable.",
        listOf(
            "Aumenta el consumo calórico de forma saludable",
            "Incluye proteínas magras en cada comida",
            "Practica ejercicio de fuerza moderado",
            "Consulta a un nutricionista",
        )
    )
    bmi < 25 -> BmiResult(
        bmi, "Peso normal", VitaColors.BmiNormal, Icons.Filled.CheckCircle,
        "¡Felicitaciones! Tu peso está en el rango saludable.",
        listOf(
            "Mantén una dieta equilibrada",
            "Realiza al menos 150 min de ejercicio semanal",
            "Duerme 7-9 horas por noche",
            "Realiza chequeos médicos regulares",
        )
    )
    bmi < 30 -> BmiResult(
        bmi, "Sobrepeso", VitaColors.BmiOverweight, Icons.Filled.TrendingUp,
        "Tu peso está ligeramente por encima del rango saludable.",
        listOf(
            "Reduce el consumo de azúcares y grasas",
            "Incrementa la actividad física gradualmente",
            "Consume más frutas y verduras",
            "Controla el tamaño de las porciones",
        )
    )
    else -> BmiResult(
        bmi, "Obesidad", VitaColors.BmiObese, Icons.Filled.Warning,
        "Tu peso representa un riesgo para la salud.",
        listOf(
            "Consulta a un médico especialista",
            "Sigue un plan alimenticio supervisado",
            "Comienza con ejercicio de bajo impacto",
            "Monitorea regularmente tu peso y salud",
        )
    )
}

@Composable
fun BmiScreen() {
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var male by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<BmiResult?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(VitaColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(
            Modifier
                .fillMaxWidth()
                .background(VitaColors.Primary)
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.MonitorWeight, null, tint = VitaColors.TextInverse, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(Spacing.sm))
            Text("Índice de Masa Corporal", color = VitaColors.TextInverse, style = MaterialTheme.typography.headlineMedium)
            Text(
                "Calcula tu IMC y conoce tu estado de salud",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        // Form Card
        FormCard("Tus datos") {
            FieldLabel("Género")
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                GenderButton("Masculino", Icons.Filled.Male, male, Modifier.weight(1f)) { male = true }
                GenderButton("Femenino", Icons.Filled.Female, !male, Modifier.weight(1f)) { male = false }
            }

            FieldLabel("Altura (cm)")
            NumberField(height, { height = it.filter { c -> c.isDigit() || c == '.' } }, "Ej: 170", "cm", Icons.Filled.Straighten)

            FieldLabel("Peso (kg)")
            NumberField(weight, { weight = it.filter { c -> c.isDigit() || c == '.' } }, "Ej: 70", "kg", Icons.Filled.MonitorWeight)

            FieldLabel("Edad")
            NumberField(age, { age = it.filter { c -> c.isDigit() } }, "Ej: 25", "años", Icons.Filled.CalendarToday)

            Spacer(Modifier.height(Spacing.sm))
            Button(
                onClick = {
                    val h = height.toDoubleOrNull()
                    val w = weight.toDoubleOrNull()
                    if (h != null && w != null && h > 0 && w > 0) {
                        val bmi = w / ((h / 100) * (h / 100))
                        result = classify((bmi * 10).toInt() / 10.0)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VitaColors.Primary),
                shape = RoundedCornerShape(Radius.md),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Filled.Calculate, null, tint = VitaColors.TextInverse, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Calcular IMC", color = VitaColors.TextInverse, fontWeight = FontWeight.SemiBold)
            }
        }

        AnimatedVisibility(visible = result != null, enter = fadeIn()) {
            result?.let { ResultCard(it) }
        }

        FormCard("Tabla de referencia IMC") {
            Bands.forEach { b ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(b.color))
                    Spacer(Modifier.width(Spacing.md))
                    Text(b.label, color = VitaColors.TextPrimary, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(b.range, color = VitaColors.TextSecondary, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                }
                HorizontalDivider(color = VitaColors.Border)
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                "* El IMC es una herramienta de evaluación general. Consulta a un profesional de la salud para un diagnóstico preciso.",
                color = VitaColors.TextSecondary,
                style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
            )
        }

        Spacer(Modifier.height(Spacing.xl))
    }
}

@Composable
private fun FormCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(Radius.lg),
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = VitaColors.TextPrimary)
            Spacer(Modifier.height(Spacing.md))
            content()
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text.uppercase(),
        color = VitaColors.TextSecondary,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier.padding(top = Spacing.sm, bottom = 6.dp)
    )
}

@Composable
private fun GenderButton(
    label: String, icon: ImageVector, selected: Boolean,
    modifier: Modifier = Modifier, onClick: () -> Unit,
) {
    val bg = if (selected) VitaColors.Primary else VitaColors.Background
    val border = if (selected) VitaColors.Primary else VitaColors.Border
    val tint = if (selected) VitaColors.TextInverse else VitaColors.TextSecondary
    Row(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(Radius.md))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(Radius.md))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = tint, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun NumberField(
    value: String, onChange: (String) -> Unit,
    placeholder: String, unit: String, icon: ImageVector,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        leadingIcon = { Icon(icon, null, tint = VitaColors.Primary) },
        trailingIcon = {
            Text(
                unit,
                color = VitaColors.TextSecondary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(end = 12.dp),
            )
        },
        placeholder = { Text(placeholder, color = VitaColors.TextSecondary) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Spacing.sm),
        shape = RoundedCornerShape(Radius.md),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VitaColors.Primary,
            unfocusedBorderColor = VitaColors.Border,
            focusedContainerColor = VitaColors.Background,
            unfocusedContainerColor = VitaColors.Background,
        )
    )
}

@Composable
private fun ResultCard(r: BmiResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        colors = CardDefaults.cardColors(containerColor = VitaColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(Radius.lg),
        border = androidx.compose.foundation.BorderStroke(2.dp, r.color),
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(4.dp, r.color, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            String.format("%.1f", r.value),
                            color = r.color,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp)
                        )
                        Text("IMC", color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.width(Spacing.lg))
                Column(Modifier.weight(1f)) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(Radius.full))
                            .background(r.color.copy(alpha = 0.15f))
                            .padding(horizontal = Spacing.sm, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(r.icon, null, tint = r.color, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(r.category, color = r.color, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Text(r.description, color = VitaColors.TextSecondary, style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            Text("ESCALA IMC", color = VitaColors.TextSecondary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                Bands.forEach { b ->
                    Box(Modifier.weight(1f).fillMaxHeight().background(b.color))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Bands.forEach { b ->
                    Text(
                        b.range,
                        color = VitaColors.TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            HorizontalDivider(color = VitaColors.Border)
            Spacer(Modifier.height(Spacing.md))
            Text("Recomendaciones personalizadas", style = MaterialTheme.typography.titleMedium, color = VitaColors.TextPrimary)
            Spacer(Modifier.height(Spacing.md))
            r.recommendations.forEach { rec ->
                Row(
                    Modifier.padding(bottom = Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(r.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Check, null, tint = r.color, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(Spacing.sm))
                    Text(rec, color = VitaColors.TextPrimary, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
