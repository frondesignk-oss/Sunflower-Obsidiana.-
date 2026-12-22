package com.kyntek.sunflowerobsidiana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private data class Ingredient(val name: String, val quantity: Int)
private data class Season(val name: String, val ingredients: List<Ingredient>)

private val seasons = listOf(
    Season("Primavera", listOf(Ingredient("Celestina", 2), Ingredient("Lunara", 2), Ingredient("Bayas del ocaso", 2), Ingredient("Ruibarbo", 2000), Ingredient("Piedra carmesí", 10))),
    Season("Verano", listOf(Ingredient("Petróleo", 70), Ingredient("Pimiento", 750), Ingredient("Calabacín", 1000), Ingredient("Piedra carmesí", 4))),
    Season("Otoño", listOf(Ingredient("Alcachofa", 30), Ingredient("Brócoli", 750), Ingredient("Ñame", 1000), Ingredient("Oro", 5), Ingredient("Piedra carmesí", 6))),
    Season("Invierno", listOf(Ingredient("Lana merina", 150), Ingredient("Cebolla", 400), Ingredient("Nabo", 200), Ingredient("Piedra carmesí", 5)))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SunflowerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SunflowerApp() {
    val bg = Color(0xFF101914)
    val panel = Color(0xFF1B2921)
    val green = Color(0xFF8BCB79)
    val muted = Color(0xFFB6C6B9)
    var seasonIndex by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var salePrice by remember { mutableStateOf("") }
    val prices = remember { mutableStateMapOf<String, String>() }
    var calculated by remember { mutableStateOf(false) }
    val season = seasons[seasonIndex]
    fun number(value: String): Double = value.trim().replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val totalCost = season.ingredients.sumOf { it.quantity * number(prices[it.name].orEmpty()) }
    val sale = number(salePrice)
    val gain = sale - totalCost
    val currency = NumberFormat.getCurrencyInstance(Locale("es", "AR"))

    MaterialTheme(colorScheme = darkColorScheme(primary = green, secondary = Color(0xFFE2B95B), background = bg, surface = panel, onSurface = Color(0xFFF1F5EF))) {
        Scaffold(containerColor = bg) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Eco, contentDescription = null, tint = green, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("SUNFLOWER", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("Calculadora de obsidiana", color = muted, fontSize = 13.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("TEMPORADA", color = green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = !menuOpen }) {
                            OutlinedTextField(value = season.name, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOpen) })
                            ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                seasons.forEachIndexed { index, item ->
                                    DropdownMenuItem(text = { Text(item.name) }, onClick = { seasonIndex = index; menuOpen = false; calculated = false })
                                }
                            }
                        }
                        Text("Ingresá el precio por unidad de cada ingrediente.", color = muted, fontSize = 12.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("INGREDIENTES", color = green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        season.ingredients.forEach { ingredient ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(Modifier.weight(1f)) {
                                    Text(ingredient.name, color = Color.White, fontWeight = FontWeight.Medium)
                                    Text("Cantidad necesaria: " + ingredient.quantity, color = muted, fontSize = 11.sp)
                                }
                                OutlinedTextField(value = prices[ingredient.name] ?: "", onValueChange = { prices[ingredient.name] = it; calculated = false }, modifier = Modifier.width(132.dp), singleLine = true, placeholder = { Text("$ por unidad", fontSize = 11.sp) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                            }
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("VENTA", color = green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Precio de venta de la obsidiana", color = Color.White)
                        OutlinedTextField(value = salePrice, onValueChange = { salePrice = it; calculated = false }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Ingresá el precio de venta") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    }
                }
                Button(onClick = { calculated = true }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("CALCULAR GANANCIA", fontWeight = FontWeight.Bold)
                }
                if (calculated) {
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("RESULTADO", color = green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            ResultRow("Costo total de ingredientes", currency.format(totalCost), Color.White)
                            ResultRow("Precio de venta", currency.format(sale), Color.White)
                            HorizontalDivider(color = muted.copy(alpha = 0.25f))
                            ResultRow("Ganancia neta", currency.format(gain), if (gain >= 0) green else Color(0xFFFF8178), true)
                        }
                    }
                }
                Text("Los precios se ingresan manualmente. La ganancia es venta menos costo total.", color = muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, color: Color, highlight: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFFB6C6B9), fontSize = if (highlight) 14.sp else 12.sp, fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = color, fontSize = if (highlight) 20.sp else 14.sp, fontWeight = FontWeight.Bold)
    }
}
