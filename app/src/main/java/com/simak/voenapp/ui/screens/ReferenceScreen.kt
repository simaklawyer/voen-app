package com.simak.voenapp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import org.json.JSONArray
import org.json.JSONObject

private data class HospitalEntry(val region: String, val city: String, val name: String, val phone: String)
private data class PracticeEntry(val id: String, val title: String, val date: String, val court: String, val kind: String, val summary: String, val sourceNote: String, val points: List<String>, val urls: List<String>)
private data class LegalAct(val id: String, val category: String, val title: String, val revision: String, val summary: String, val url: String)
private data class ContactPhone(val label: String, val dial: String)
private data class ContactEmail(val label: String, val address: String)
private data class ExternalLink(val label: String, val url: String)
private data class SupportContact(
    val id: String,
    val category: String,
    val name: String,
    val description: String,
    val phones: List<ContactPhone>,
    val emails: List<ContactEmail>,
    val schedule: String,
    val links: List<ExternalLink>,
    val sources: List<ExternalLink>,
    val caution: String
)

private fun loadJsonAsset(context: Context, name: String): JSONObject =
    JSONObject(context.assets.open("content/$name").bufferedReader().use { it.readText() })

private fun parseLinks(array: JSONArray?): List<ExternalLink> {
    if (array == null) return emptyList()
    return (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val label = item.optString("label")
        val url = item.optString("url")
        if (label.isBlank() || url.isBlank()) null else ExternalLink(label, url)
    }
}

private fun openExternal(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show() }
}

private fun dialNumber(context: Context, phone: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
        .onFailure { Toast.makeText(context, "Не удалось открыть приложение телефона", Toast.LENGTH_SHORT).show() }
}

private fun writeEmail(context: Context, email: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))) }
        .onFailure { Toast.makeText(context, "На устройстве не найдено приложение для почты", Toast.LENGTH_SHORT).show() }
}

private fun legalSourceLabel(url: String): String = when {
    url.contains("consultant.ru", ignoreCase = true) -> "КонсультантПлюс"
    url.contains("garant.ru", ignoreCase = true) || url.contains("ivo.garant.ru", ignoreCase = true) -> "ГАРАНТ"
    url.contains("government.ru", ignoreCase = true) -> "Правительство РФ"
    else -> "внешний правовой источник"
}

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
                item.optString("sourceNote"),
                (0 until points.length()).map { points.getString(it) },
                (0 until urls.length()).map { urls.getString(it) }
            )
        }
    }
    val legalRoot = remember(context) { loadJsonAsset(context, "legal_sources.json") }
    val legalActs = remember(legalRoot) {
        val array = legalRoot.getJSONArray("items")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            LegalAct(item.optString("id"), item.optString("category"), item.optString("title"),
                item.optString("revision"), item.optString("summary"), item.optString("url"))
        }
    }
    val contactsRoot = remember(context) { loadJsonAsset(context, "support_contacts.json") }
    val supportContacts = remember(contactsRoot) {
        val array = contactsRoot.getJSONArray("items")
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            val phoneArray = item.optJSONArray("phones") ?: JSONArray()
            val phones = (0 until phoneArray.length()).mapNotNull { phoneIndex ->
                val phone = phoneArray.optJSONObject(phoneIndex) ?: return@mapNotNull null
                val label = phone.optString("label")
                val dial = phone.optString("dial")
                if (label.isBlank() || dial.isBlank()) null else ContactPhone(label, dial)
            }
            val emailArray = item.optJSONArray("emails") ?: JSONArray()
            val emails = (0 until emailArray.length()).mapNotNull { emailIndex ->
                val email = emailArray.optJSONObject(emailIndex) ?: return@mapNotNull null
                val label = email.optString("label")
                val address = email.optString("address")
                if (label.isBlank() || address.isBlank()) null else ContactEmail(label, address)
            }
            SupportContact(
                id = item.optString("id"),
                category = item.optString("category"),
                name = item.optString("name"),
                description = item.optString("description"),
                phones = phones,
                emails = emails,
                schedule = item.optString("schedule"),
                links = parseLinks(item.optJSONArray("links")),
                sources = parseLinks(item.optJSONArray("sources")),
                caution = item.optString("caution")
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
            Text("Нормы права, судебная практика и контакты", style = MaterialTheme.typography.headlineLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Медучреждения", "Практика", "Помощь", "Законы").forEachIndexed { index, label ->
                    Surface(
                        onClick = { tab = index; query = ""; expandedId = null },
                        color = if (tab == index) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(label, modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            color = if (tab == index) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(when (tab) {
                    0 -> "Город, регион или учреждение"
                    1 -> "Название, номер или тема"
                    2 -> "Орган, телефон или вопрос"
                    else -> "Название закона или правовая тема"
                }) },
                shape = RoundedCornerShape(14.dp)
            )
        }

        when (tab) {
            0 -> {
                val filtered = hospitals.filter {
                    "${it.region} ${it.city} ${it.name} ${it.phone}".lowercase().replace('ё','е').contains(normalized)
                }
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Важно: номера перенесены из пользовательской таблицы. Их актуальность и принадлежность учреждениям не подтверждены. Перед звонком проверьте номер через официальный источник.",
                                modifier = Modifier.padding(14.dp), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item { SectionEyebrow("НАЙДЕНО · ${filtered.size}") }
                    items(filtered) { item ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.city} · ${item.region}", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(item.phone, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { dialNumber(context, item.phone) }) { Text("Позвонить") }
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
                    item { SectionEyebrow("ПРАВОВЫЕ МАТЕРИАЛЫ · ${filtered.size}") }
                    items(filtered, key = { it.id }) { item ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text("${item.date} · ${item.kind}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                Text(item.court, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(item.summary, style = MaterialTheme.typography.bodyMedium)
                                if (expandedId == item.id) {
                                    item.points.forEachIndexed { index, point -> Text("${index + 1}. $point", style = MaterialTheme.typography.bodySmall) }
                                    if (item.sourceNote.isNotBlank()) {
                                        Text(item.sourceNote, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                    }
                                    item.urls.forEachIndexed { index, url ->
                                        TextButton(onClick = { openExternal(context, url) }) {
                                            Text(if (index == 0) "Открыть судебный акт" else "Дополнительный источник")
                                        }
                                    }
                                }
                                TextButton(onClick = { expandedId = if (expandedId == item.id) null else item.id }) {
                                    Text(if (expandedId == item.id) "Свернуть" else "Правовая позиция и источники")
                                }
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("По запросу ничего не найдено.", color = VoenColors.onSurfaceVariant) }
                    item { Text("Аннотации не заменяют полный судебный акт. Выводы относятся к конкретным обстоятельствам рассмотренных дел.",
                        color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                }
            }
            2 -> {
                val filtered = supportContacts.filter { contact ->
                    "${contact.category} ${contact.name} ${contact.description} ${contact.phones.joinToString(" ") { it.label }} ${contact.emails.joinToString(" ") { it.address }} ${contact.schedule} ${contact.links.joinToString(" ") { it.label }}".lowercase().replace('ё','е').contains(normalized)
                }
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Проверенные контакты и каналы помощи", style = MaterialTheme.typography.titleMedium)
                                Text(contactsRoot.optString("notice"), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text("Проверено: ${contactsRoot.optString("verifiedAt")}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    item { SectionEyebrow("ОРГАНЫ И СЕРВИСЫ · ${filtered.size}") }
                    items(filtered, key = { it.id }) { contact ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionEyebrow(contact.category.uppercase())
                                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                                Text(contact.description, style = MaterialTheme.typography.bodyMedium)
                                if (contact.schedule.isNotBlank()) {
                                    Text(contact.schedule, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                }
                                contact.phones.forEach { phone ->
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(phone.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                        TextButton(onClick = { dialNumber(context, phone.dial) }) { Text("Позвонить") }
                                    }
                                }
                                contact.emails.forEach { email ->
                                    TextButton(onClick = { writeEmail(context, email.address) }) {
                                        Text("${email.label}: ${email.address}")
                                    }
                                }
                                contact.links.forEach { link ->
                                    TextButton(onClick = { openExternal(context, link.url) }) { Text(link.label) }
                                }
                                if (contact.caution.isNotBlank()) {
                                    Text(contact.caution, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                                contact.sources.forEach { source ->
                                    TextButton(onClick = { openExternal(context, source.url) }) {
                                        Text("Проверить источник: ${source.label}")
                                    }
                                }
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("По запросу ничего не найдено.", color = VoenColors.onSurfaceVariant) }
                }
            }
            else -> {
                val filtered = legalActs.filter {
                    "${it.category} ${it.title} ${it.revision} ${it.summary}".lowercase().replace('ё','е').contains(normalized)
                }
                LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(legalRoot.optString("notice"),
                                    color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text("Подборка обновлена: ${legalRoot.optString("lastUpdated")}",
                                    color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    item { SectionEyebrow("НОРМАТИВНЫЕ АКТЫ · ${filtered.size}") }
                    items(filtered, key = { it.id }) { act ->
                        PremiumCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(act.category.uppercase(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                Text(act.title, style = MaterialTheme.typography.titleMedium)
                                Text(act.revision, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                Text(act.summary, style = MaterialTheme.typography.bodySmall)
                                Text("Источник: ${legalSourceLabel(act.url)}", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                                TextButton(onClick = { openExternal(context, act.url) }) { Text("Открыть текст документа") }
                            }
                        }
                    }
                    if (filtered.isEmpty()) item { Text("По запросу ничего не найдено.", color = VoenColors.onSurfaceVariant) }
                }
            }
        }
    }
}
