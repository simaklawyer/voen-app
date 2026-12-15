package com.simak.voenapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.text.NumberFormat
import java.util.Locale

private fun number(raw: String): Double = raw.trim().replace(" ", "").replace(",", ".").toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: 0.0
private fun rub(value: Double): String = NumberFormat.getCurrencyInstance(Locale("ru", "RU")).format(value)

@Composable
fun CalculationsScreen() {
    var tab by rememberSaveable { mutableStateOf("wound") }
    var after by rememberSaveable { mutableStateOf(true) }
    var severity by rememberSaveable { mutableStateOf("heavy") }
    var disability by rememberSaveable { mutableStateOf(false) }
    var group by rememberSaveable { mutableStateOf(3) }
    var paid by rememberSaveable { mutableStateOf("0") }
    var dismissed by rememberSaveable { mutableStateOf(false) }
    var injuryServiceType by rememberSaveable { mutableStateOf("contract") }
    var postSalary by rememberSaveable { mutableStateOf("") }
    var rankSalary by rememberSaveable { mutableStateOf("") }
    var years by rememberSaveable { mutableStateOf("") }
    var award by rememberSaveable { mutableStateOf(false) }
    var rankGroup by rememberSaveable { mutableStateOf("other") }
    var female by rememberSaveable { mutableStateOf(false) }
    var birth by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Инструменты расчёта") }
        item { Text("Расчёты", style = MaterialTheme.typography.headlineLarge) }
        item { Text("Предварительные ориентиры по введённым данным. Итоговое право и размер выплаты подтверждаются документами и действующими нормами.", color = VoenColors.onSurfaceVariant) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("wound" to "Ранение", "severance" to "Пособие", "age" to "Возраст", "bmi" to "ИМТ").forEach { (id, label) ->
                    Surface(
                        onClick = { tab = id }, modifier = Modifier.weight(1f),
                        color = if (tab == id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    ) { Text(label, Modifier.padding(vertical = 12.dp, horizontal = 5.dp), style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
        when (tab) {
            "wound" -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Выплаты при ранении", style = MaterialTheme.typography.titleLarge)
                            Text("Дата увечья", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("С 13.11.2024" to true, "До 13.11.2024" to false), after) { after = it }
                            Text("Степень тяжести по справке", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Тяжёлое" to "heavy", "Лёгкое" to "light", "Иное" to "other"), severity) { severity = it }
                            Text("Установлена инвалидность", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Нет" to false, "Да" to true), disability) { disability = it }
                            if (disability) {
                                Text("Группа инвалидности", style = MaterialTheme.typography.labelLarge)
                                ChoiceRow(listOf("I" to 1, "II" to 2, "III" to 3), group) { group = it }
                            }
                            OutlinedTextField(paid, { paid = it.take(18) }, Modifier.fillMaxWidth(), label = { Text("Уже выплачено по Указу № 98, ₽") })
                            Text("Увольнение по негодности вследствие военной травмы", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Нет" to false, "Да" to true), dismissed) { dismissed = it }
                            if (dismissed) {
                                Text("Категория службы для пособия по ч. 12 ст. 3 Закона № 306-ФЗ", style = MaterialTheme.typography.labelLarge)
                                ChoiceRow(listOf("Контракт / предусмотренный законом доброволец" to "contract", "Призыв / военные сборы" to "draft"), injuryServiceType) { injuryServiceType = it }
                            }
                        }
                    }
                }
                item {
                    val base = if (disability) 4_000_000.0 else if (!after) 3_000_000.0 else when (severity) { "heavy" -> 3_000_000.0; "light" -> 1_000_000.0; else -> 100_000.0 }
                    val insurance = if (disability) listOf(2_762_446.29, 1_841_630.87, 920_815.44)[group - 1] else when (severity) { "heavy" -> 368_326.17; "light" -> 92_081.53; else -> 0.0 }
                    val topUp = (base - number(paid)).coerceAtLeast(0.0)
                    ResultCard("Предварительный результат", listOf(
                        "Расчётный итог по Указу № 98" to rub(base),
                        "Остаток с учётом указанной выплаты" to rub(topUp),
                        "Страховая сумма по таблице-ориентиру" to if (insurance > 0) rub(insurance) else "Не рассчитана",
                        "Пособие по ч. 12 ст. 3 Закона № 306-ФЗ" to if (dismissed) rub(if (injuryServiceType == "contract") 3_683_261.71 else 1_841_630.87) else "Не учитывается"
                    ))
                }
                item { WarningCard("Ориентиры страховых сумм по 52-ФЗ и пособия по 306-ФЗ обновлены на 2026 год. 3 млн / 1 млн / 100 тыс. по Указу № 98 применяются не за любое ранение: проверяются категория получателя, обстоятельства, дата события и перечень увечий. Страховая выплата по 52-ФЗ — самостоятельный страховой случай. Пособие по ч. 12 ст. 3 Закона № 306-ФЗ зависит от основания увольнения, причинной связи и категории службы. До обращения получите письменный расчёт уполномоченного органа.") }
            }
            "severance" -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Единовременное пособие при увольнении", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(postSalary, { postSalary = it.take(18) }, Modifier.fillMaxWidth(), label = { Text("Оклад по должности, ₽") })
                            OutlinedTextField(rankSalary, { rankSalary = it.take(18) }, Modifier.fillMaxWidth(), label = { Text("Оклад по званию, ₽") })
                            OutlinedTextField(years, { years = it.filter(Char::isDigit).take(2) }, Modifier.fillMaxWidth(), label = { Text("Полных лет выслуги") })
                            Text("Государственная награда или почётное звание", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Нет" to false, "Да" to true), award) { award = it }
                        }
                    }
                }
                if (postSalary.isNotBlank() && rankSalary.isNotBlank() && years.isNotBlank()) {
                    item {
                        val count = (if ((years.toIntOrNull() ?: 0) >= 20) 7 else 2) + if (award) 1 else 0
                        val base = number(postSalary) + number(rankSalary)
                        ResultCard("Ориентировочный расчёт", listOf("Оклад денежного содержания" to rub(base), "Количество окладов" to count.toString(), "Сумма до удержаний" to rub(base * count)))
                    }
                }
                item { WarningCard("Формула использует оклады, введённые пользователем, и полные годы выслуги без округления. Основание увольнения, сохранённый оклад, специальные правила и право на пособие требуют отдельной проверки.") }
            }
            "age" -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Предельный возраст пребывания на службе", style = MaterialTheme.typography.titleLarge)
                            Text("Категория звания", style = MaterialTheme.typography.labelLarge)
                            listOf("other" to "Иное звание — 50 лет", "colonel" to "Полковник / капитан 1 ранга — 55 лет", "general" to "Генерал-майор / генерал-лейтенант и соответствующие звания — 60 лет", "marshal" to "Маршал / генерал армии и соответствующие звания — 65 лет").forEach { (id, label) ->
                                Surface(onClick = { rankGroup = id }, modifier = Modifier.fillMaxWidth(), color = if (rankGroup == id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) { Text(label, Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall) }
                            }
                            Text("Военнослужащая (для базового ориентира 45 лет)", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Нет" to false, "Да" to true), female) { female = it }
                            OutlinedTextField(birth, { birth = it.take(10) }, Modifier.fillMaxWidth(), label = { Text("Дата рождения, ГГГГ-ММ-ДД") })
                        }
                    }
                }
                if (runCatching { LocalDate.parse(birth) }.isSuccess) {
                    item {
                        val age = if (female) 45 else when (rankGroup) { "colonel" -> 55; "general" -> 60; "marshal" -> 65; else -> 50 }
                        val limit = LocalDate.parse(birth).plusYears(age.toLong())
                        val days = ChronoUnit.DAYS.between(LocalDate.now(), limit)
                        ResultCard("Календарный ориентир", listOf("Возрастной предел в модели" to "$age лет", "Дата достижения" to limit.toString(), "До даты" to if (days >= 0) "$days дней" else "Дата прошла"))
                    }
                }
                item { WarningCard("Возрастные пределы зависят от звания, пола, даты и переходных положений законодательства, а также от специальных правил и условий контракта. Результат — не вывод о дате увольнения.") }
            }
            else -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Индекс массы тела", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(height, { height = it.take(6) }, Modifier.fillMaxWidth(), label = { Text("Рост, см") })
                            OutlinedTextField(weight, { weight = it.take(6) }, Modifier.fillMaxWidth(), label = { Text("Вес, кг") })
                        }
                    }
                }
                if (number(height) > 0 && number(weight) > 0) {
                    item {
                        val bmi = number(weight) / ((number(height) / 100.0) * (number(height) / 100.0))
                        val label = when { bmi < 18.5 -> "Недостаточная масса тела"; bmi < 25 -> "Нормальная масса тела"; bmi < 30 -> "Избыточная масса тела"; bmi < 35 -> "Ожирение I степени"; bmi < 40 -> "Ожирение II степени"; else -> "Ожирение III степени" }
                        ResultCard("Результат", listOf("ИМТ" to String.format(Locale("ru"), "%.1f", bmi), "Категория" to label))
                    }
                }
                item { WarningCard("ИМТ — только скрининговый показатель. Категорию годности определяет ВВК по медицинским документам и действующему Расписанию болезней; калькулятор не ставит диагноз и не прогнозирует решение комиссии.") }
            }
        }
        item { Text("Расчёт выполняется локально на устройстве. Не передавайте результат как подтверждение права на выплату или медицинское заключение.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun <T> ChoiceRow(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEach { (label, value) ->
            Surface(onClick = { onSelect(value) }, modifier = Modifier.weight(1f), color = if (selected == value) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                Text(label, Modifier.padding(vertical = 11.dp, horizontal = 5.dp), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun ResultCard(title: String, rows: List<Pair<String, String>>) {
    PremiumCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            rows.forEach { (label, value) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, Modifier.weight(1f), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Text(value, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun WarningCard(text: String) {
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
        Text(text, Modifier.padding(14.dp), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}
