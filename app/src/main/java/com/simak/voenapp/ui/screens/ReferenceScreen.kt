package com.simak.voenapp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import org.json.JSONObject

private data class HospitalEntry(val region: String, val city: String, val name: String, val phone: String)
private data class PracticeEntry(val id: String, val title: String, val date: String, val court: String, val kind: String, val summary: String, val points: List<String>, val urls: List<String>)

private fun loadJsonAsset(context: android.content.Context, name: String): JSONObject =
    JSONObject(context.assets.open("content/$name").bufferedReader().use { it.readText() })

@Composable
fun ReferenceScreen() {
    val context = LocalContext.current
    val hospitals = remember(context) {
        val root = loadJsonAsset(context, "hospital_directory.json")
        val array = root.getJSONArray("items")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            HospitalEntry(item.optString("region"), item.optString("city"), item.optString("name"), item.optString("phone"))
        }
    }
    val practice = remember(context) {
        val array = loadJsonAsset(context, "court_practice.json").getJSONArray("items")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            val points = item.getJSONArray("points")
            val urls = item.getJSONArray("sourceUrls")
            PracticeEntry(
                item.optString("id"), item.optString("title"), item.optString("date"),
                item.optString("court"), item.optString("kind"), item.optString("summary"),
                (0 until points.length()).map { points.getString(it) },
                (0 until urls.length()).map { urls.getString(it) }
            )
        }
    }
    var tab by rememberSaveable { mutableStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    val normalized = query.trim().lowercase().replace('ё', 'е')
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionEyebrow("СПРАВОЧНИК")
            Text("Контакты и судебная практика", style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Госпитали", "Суды", "Фонд").forEachIndexed { index, label ->
                    Surface(
                        onClick = { tab = index; query = ""; expandedId = null },
                        color = if (tab == index) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(label, modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp), color = if (tab == index) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge) }
                }
            }
            if (tab != 2) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, placeholder = { Text(if (tab == 0) "Город, регион или учреждение" else "Название, номер или тема") },
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
        when (tab) {
            0 -> {
                val filtered = hospitals.filter {
                    "${it.region} ${it.city} ${it.name}".lowercase().replace('ё','е').contains(normalized)
                }
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Важно: номера перенесены из пользовательской таблицы. Их актуальность и принадлежность учреждениям не подтверждены. Перед звонком проверьте номер через официальный источник.", modifier = Modifier.padding(14.dp), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item { SectionEyebrow("НАЙДЕНО · ${filtered.size}") }
                    items(filtered) { item ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.city} · ${item.region}", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(item.phone, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phone}"))) }) { Text("Позвонить") }
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("По запросу ничего не найдено.", color = VoenColors.onSurfaceVariant) }
                }
            }
            1 -> {
                val filtered = practice.filter {
                    "${it.title} ${it.court} ${it.id} ${it.summary} ${it.points.joinToString(" ")}".lowercase().replace('ё','е').contains(normalized)
                }
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { SectionEyebrow("СУДЕБНЫЕ АКТЫ · ${filtered.size}") }
                    items(filtered, key = { it.id }) { item ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text("${item.date} · ${item.kind}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                Text(item.court, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(item.summary, style = MaterialTheme.typography.bodyMedium)
                                if (expandedId == item.id) {
                                    item.points.forEachIndexed { index, point ->
                                        Text("${index + 1}. $point", style = MaterialTheme.typography.bodySmall)
                                    }
                                    item.urls.forEachIndexed { index, url ->
                                        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }) { Text(if (index == 0) "Открыть судебный акт" else "Дополнительный источник") }
                                    }
                                }
                                TextButton(onClick = { expandedId = if (expandedId == item.id) null else item.id }) {
                                    Text(if (expandedId == item.id) "Свернуть" else "Правовая позиция и источники")
                                }
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("По запросу ничего не найдено.", color = VoenColors.onSurfaceVariant) }
                    item { Text("Аннотации не заменяют полный судебный акт. Выводы относятся к конкретным обстоятельствам рассмотренных дел.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                }
            }
            else -> {
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Государственный фонд «Защитники Отечества»", style = MaterialTheme.typography.titleLarge)
                                Text("Фонд оказывает поддержку ветеранам и членам семей погибших. Адрес и телефон регионального филиала лучше проверять на официальной странице — сведения могут обновляться.", color = VoenColors.onSurfaceVariant)
                                Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://fzo.gov.ru/filialy-v-regionah/"))) }, modifier = Modifier.fillMaxWidth()) { Text("Найти филиал в своём регионе") }
                                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:117"))) }) { Text("Горячая линия: 117 · уточните добавочный 1") }
                                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://fzo.gov.ru/"))) }) { Text("Официальный сайт фонда") }
                            }
                        }
                    }
                }
            }
        }
    }
}
