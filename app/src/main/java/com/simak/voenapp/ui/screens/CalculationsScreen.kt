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
import androidx.compose.material3.Checkbox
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

private data class Vvk850Entry(val number: Int, val title: String, val detail: String)
private val vvk850Catalog = listOf(
    Vvk850Entry(1, "ВИЧ-инфекция", "Наличие ВИЧ-инфекции."),
    Vvk850Entry(2, "Хронические вирусные гепатиты", "Хронический вирусный гепатит с умеренным нарушением функции печени и (или) умеренной активностью."),
    Vvk850Entry(3, "Туберкулёз органов дыхания", "Активные формы, в том числе без бактериовыделения и распада; значительные остаточные изменения и последствия операций в предусмотренных пунктом случаях."),
    Vvk850Entry(4, "Туберкулёз других органов и систем", "Активный туберкулёз костей, суставов, мочеполовой системы, лимфатических узлов и иных внелёгочных локализаций в пределах формулировки пункта."),
    Vvk850Entry(5, "Отдельные злокачественные новообразования", "Медленно прогрессирующие злокачественные новообразования лимфоидной, кроветворной и родственных тканей с умеренным или редким обострением."),
    Vvk850Entry(6, "Сахарный диабет", "Сахарный диабет; в тексте пункта нет ограничения только диабетом I типа."),
    Vvk850Entry(7, "Психические и поведенческие расстройства", "Перечень включает предусмотренные приказом органические, психотические, аффективные, тревожные, посттравматические, диссоциативные, связанные с развитием и интеллектуальные расстройства; формулировка изменялась приказом № 286."),
    Vvk850Entry(8, "Эпилепсия", "Эпилепсия с редкими приступами — менее пяти раз в год."),
    Vvk850Entry(9, "Последствия инсульта и цереброваскулярные нарушения", "Последствия инсульта с лёгким нарушением функций, частые преходящие нарушения мозгового кровообращения, энцефалопатия II стадии."),
    Vvk850Entry(10, "Последствия поражений центральной нервной системы", "Последствия травм и иных внешних факторов с парезами, умеренными когнитивными/координационными нарушениями, посттравматической гидроцефалией и иными указанными состояниями."),
    Vvk850Entry(11, "Последствия повреждений периферических нервов", "Повреждения нервов и сплетений с нарушением функции конечности и (или) жизненно важных функций."),
    Vvk850Entry(12, "Определённые показатели остроты зрения", "Пороговые сочетания остроты зрения одного и другого глаза, прямо указанные в пункте перечня."),
    Vvk850Entry(13, "Выраженные изменения век и конъюнктивы", "Анатомические изменения, дефекты или заболевания, существенно нарушающие зрительную или двигательную функцию."),
    Vvk850Entry(14, "Заболевания и последствия травм структур глаза", "Заболевания, травмы и ожоги роговицы, склеры, радужки, хрусталика, сосудистой оболочки, сетчатки и зрительного нерва с выраженным/прогрессирующим снижением зрения либо частыми обострениями."),
    Vvk850Entry(15, "Посттравматическая отслойка сетчатки", "Посттравматическая отслойка сетчатки обоих глаз."),
    Vvk850Entry(16, "Стойкая диплопия после травмы орбиты", "Стойкое двоение вследствие повреждения глазодвигательных мышц после травмы орбиты."),
    Vvk850Entry(17, "Вестибулярные расстройства", "Нестойкие умеренно выраженные вестибулярные нарушения."),
    Vvk850Entry(18, "Стойкое снижение слуха", "Стойкое снижение слуха при пороговых значениях аудиометрии, установленных приказом."),
    Vvk850Entry(19, "Болезни сердца", "Заболевания сердца с сердечной недостаточностью функционального класса III."),
    Vvk850Entry(20, "Гипертоническая болезнь", "Гипертоническая болезнь II стадии в сочетании с цереброваскулярными расстройствами, указанными в пункте."),
    Vvk850Entry(21, "Заболевания и повреждения сосудов", "Врождённые аномалии и повреждения аорты, периферических артерий/вен и лимфатических сосудов с умеренным нарушением функций."),
    Vvk850Entry(22, "Хронические болезни дыхательной системы", "Заболевания, повреждения лёгких и плевры, последствия операций с дыхательной недостаточностью II степени."),
    Vvk850Entry(23, "Бронхиальная астма", "Бронхиальная астма средней степени тяжести."),
    Vvk850Entry(24, "Заболевания гортани и верхней трахеи", "Болезни и последствия травм с устойчивым затруднением дыхания II степени и (или) нарушением голосообразования в указанный срок."),
    Vvk850Entry(25, "Болезни и повреждения челюстно-лицевой области", "Дефекты, деформации и последствия травм челюстей/лица с умеренным нарушением дыхания, жевания, глотания или речи."),
    Vvk850Entry(26, "Неспецифический язвенный колит и энтериты", "Неспецифический язвенный колит и энтериты в предусмотренной приказом формулировке."),
    Vvk850Entry(27, "Последствия операций и повреждений внутренних органов", "Значимые резекции и иные последствия операций/травм органов живота, почки, лёгкого и других органов в случаях, перечисленных приказом."),
    Vvk850Entry(28, "Тяжёлые последствия ожогов кожи", "Незаживающие гипертрофические, келоидные и атрофические рубцы, ограничивающие функцию суставов либо затрудняющие ношение формы/обуви, и иные указанные последствия."),
    Vvk850Entry(29, "Отсутствие пальцев кисти", "Отсутствие пальцев или их частей на одной либо обеих кистях на уровнях, перечисленных в пункте."),
    Vvk850Entry(30, "Деформации кисти и повреждения артерий", "Деформации запястья, кисти и пальцев; повреждения лучевой/локтевой артерий с существенным нарушением кровообращения; контрактуры и последствия переломов."),
    Vvk850Entry(31, "Деформации и повреждения стопы", "Деформации стопы с умеренным нарушением функций, отсутствие пальцев, последствия повреждений пяточной кости и иные случаи пункта."),
    Vvk850Entry(32, "Последствия переломов костей и травм позвоночника", "Компрессионные переломы, повреждения таза и конечностей, укорочение конечности и осложнённые переломы с умеренным нарушением функции в заданных пределах."),
    Vvk850Entry(33, "Заболевания костей и крупных суставов", "Заболевания и повреждения костей, хрящей и суставов с умеренным ограничением движений, нестабильностью, артрозом, остеомиелитом и иными предусмотренными исходами."),
    Vvk850Entry(34, "Дефекты костей черепа", "Посттравматические и послеоперационные дефекты костей черепа площадью менее 40 кв. см, с предусмотренными приказом исключениями."),
    Vvk850Entry(35, "Инородное тело в полости черепа или веществе мозга", "Инородное тело в полости черепа и (или) веществе головного мозга при незначительном либо отсутствующем нарушении функций ЦНС.")
)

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
    var debtContractDate by rememberSaveable { mutableStateOf("") }
    var debtContractYears by rememberSaveable { mutableStateOf("1") }
    var debtServiceStatus by rememberSaveable { mutableStateOf("mobilized") }
    var debtBorrower by rememberSaveable { mutableStateOf("contractor") }
    var debtHasCourtAct by rememberSaveable { mutableStateOf(false) }
    var debtHasWrit by rememberSaveable { mutableStateOf(false) }
    var debtHasEnforcement by rememberSaveable { mutableStateOf(false) }
    var debtAmount by rememberSaveable { mutableStateOf("") }
    var holidayApplicant by rememberSaveable { mutableStateOf("contract") }
    var holidayLoanDate by rememberSaveable { mutableStateOf("") }
    var holidayStatusDate by rememberSaveable { mutableStateOf("") }
    var vvkQuery by rememberSaveable { mutableStateOf("") }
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
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("debt" to "Долги и каникулы", "vvk850" to "Перечень ВВК № 850").forEach { (id, label) ->
                    Surface(
                        onClick = { tab = id }, modifier = Modifier.weight(1f),
                        color = if (tab == id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    ) { Text(label, Modifier.padding(vertical = 12.dp, horizontal = 8.dp), style = MaterialTheme.typography.labelMedium) }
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
            "debt" -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Проверка условий прекращения долга", style = MaterialTheme.typography.titleLarge)
                            Text("Специальный механизм ч. 1 ст. 2.1 Закона № 377-ФЗ (в редакции № 156-ФЗ).", color = VoenColors.onSurfaceVariant)
                            Text("Кто заключил контракт?", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(
                                listOf("Мобилизованный" to "mobilized", "Срочник (не курсант)" to "conscript", "Гражданин, не проходивший службу" to "other"),
                                debtServiceStatus
                            ) { debtServiceStatus = it }
                            Text("Кто является заёмщиком?", style = MaterialTheme.typography.labelLarge)
                            ChoiceRow(listOf("Сам контрактник" to "contractor", "Супруг(а)" to "spouse"), debtBorrower) { debtBorrower = it }
                            OutlinedTextField(debtContractDate, { debtContractDate = it.take(10) }, Modifier.fillMaxWidth(), label = { Text("Дата заключения контракта, ГГГГ-ММ-ДД") }, singleLine = true)
                            OutlinedTextField(debtContractYears, { debtContractYears = it.filter(Char::isDigit).take(2) }, Modifier.fillMaxWidth(), label = { Text("Срок контракта, полных лет") }, singleLine = true)
                            Text("Состояние взыскания на 01.05.2026", style = MaterialTheme.typography.labelLarge)
                            Text("Отметьте хотя бы одно условие, которое уже существовало до 1 мая 2026 года:", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Checkbox(checked = debtHasCourtAct, onCheckedChange = { debtHasCourtAct = it })
                                Text("Вступил в силу судебный акт о взыскании")
                            }
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Checkbox(checked = debtHasWrit, onCheckedChange = { debtHasWrit = it })
                                Text("Выдан исполнительный документ")
                            }
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Checkbox(checked = debtHasEnforcement, onCheckedChange = { debtHasEnforcement = it })
                                Text("Возбуждено ИП или документ предъявлен к исполнению")
                            }
                            OutlinedTextField(debtAmount, { debtAmount = it.take(18) }, Modifier.fillMaxWidth(), label = { Text("Совокупный размер подходящих долгов семьи, ₽") }, singleLine = true)
                        }
                    }
                }
                item {
                    val contractDate = runCatching { LocalDate.parse(debtContractDate) }.getOrNull()
                    val yearsValue = debtContractYears.toIntOrNull() ?: 0
                    val hasPreMayProceedings = debtHasCourtAct || debtHasWrit || debtHasEnforcement
                    val amount = number(debtAmount)
                    val validDate = contractDate != null && !contractDate.isBefore(LocalDate.of(2026, 5, 1)) && !contractDate.isAfter(LocalDate.now())
                    val serviceEligible = debtServiceStatus in setOf("mobilized", "conscript", "other")
                    val eligible = validDate && yearsValue >= 1 && serviceEligible && hasPreMayProceedings && amount > 0
                    val status = when {
                        contractDate == null -> "Укажите корректную дату контракта"
                        contractDate.isAfter(LocalDate.now()) -> "Дата контракта ещё не наступила"
                        contractDate.isBefore(LocalDate.of(2026, 5, 1)) -> "Дата контракта не соответствует ч. 1 ст. 2.1"
                        yearsValue < 1 -> "Срок контракта должен быть не менее одного года"
                        !hasPreMayProceedings -> "Не подтверждена судебная / исполнительная стадия до 01.05.2026"
                        amount <= 0 -> "Укажите совокупную сумму долга"
                        else -> "По введённым данным условия предварительно соблюдены"
                    }
                    val covered = if (eligible) amount.coerceAtMost(10_000_000.0) else 0.0
                    ResultCard("Предварительная проверка", listOf(
                        "Результат" to status,
                        "Заёмщик" to if (debtBorrower == "spouse") "Супруг(а) контрактника" else "Контрактник",
                        "Сумма в пределах совокупного лимита" to if (eligible) rub(covered) else "Не рассчитывается",
                        "Сумма сверх лимита" to if (eligible && amount > 10_000_000.0) rub(amount - 10_000_000.0) else "Нет / не определена"
                    ))
                }
                item {
                    WarningCard("Это проверка только специального основания ч. 1 ст. 2.1 Закона № 377-ФЗ. Контракт должен быть заключён в ВС РФ не ранее 01.05.2026 сроком от года для выполнения задач СВО; для контрактника применимы три указанные законом категории. До 01.05.2026 должен существовать судебный акт о взыскании и/или исполнительная стадия. Лимит 10 млн ₽ общий по подходящим обязательствам. Прекращение долга не происходит по одной отметке в приложении — документы и условия проверяет кредитор.")
                }
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Кредитные каникулы — отдельная мера", style = MaterialTheme.typography.titleMedium)
                            Text("Требование по статье 1 Закона № 377-ФЗ нужно направить кредитору не позднее 31.12.2026. Оно доступно только установленным законом категориям заёмщиков и членов их семей при соблюдении условия о дате кредита относительно мобилизации / участия в СВО.", style = MaterialTheme.typography.bodyMedium)
                            Text("Льготный период обычно рассчитывается как соответствующий период мобилизации, участия в СВО или действия контракта, увеличенный на 180 дней. Отдельно учитываются стационарное лечение вследствие увечья/заболевания и признание безвестно отсутствующим.", style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                            Text("Срок обращения до 31.12.2026 не означает, что любой кредит автоматически получит отсрочку. Проверьте статью 1 и условия договора с банком.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            "vvk850" -> {
                item {
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Перечень № 850 — поиск по 35 позициям", style = MaterialTheme.typography.titleLarge)
                            Text("Поиск по названию или ключевому признаку. Описание сокращено для навигации; перед обращением сверяйте точную формулировку пункта приказа.", style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                            OutlinedTextField(vvkQuery, { vvkQuery = it.take(120) }, Modifier.fillMaxWidth(), label = { Text("Например: диабет, гепатит, зрение, суставы") }, singleLine = true)
                            Text("Найдено: ${vvk850Catalog.count { "${it.number} ${it.title} ${it.detail}".contains(vvkQuery.trim(), ignoreCase = true) }} из 35", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                vvk850Catalog.filter { "${it.number} ${it.title} ${it.detail}".contains(vvkQuery.trim(), ignoreCase = true) }.forEach { itemEntry ->
                    item {
                        PremiumCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("${itemEntry.number}. ${itemEntry.title}", style = MaterialTheme.typography.titleSmall)
                                Text(itemEntry.detail, style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    WarningCard("Приказ МО РФ от 20.12.2025 № 850 с изменениями по приказу № 286 регулирует ограничения при приёме на контракт граждан с категорией годности «В» в период мобилизации, военного положения и в военное время. Это не самостоятельное основание для увольнения уже проходящего службу военнослужащего. Окончательное решение принимается уполномоченной ВВК по документам. ПП РФ № 565 применяется в редакции с изменениями по ПП РФ № 1526, действующими с 28.11.2026.")
                }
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
