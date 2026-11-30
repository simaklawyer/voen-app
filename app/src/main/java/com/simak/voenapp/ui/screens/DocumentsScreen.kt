package com.simak.voenapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.simak.voenapp.data.DocumentDraftStore
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import kotlinx.coroutines.launch

private data class DocumentTemplate(val id: String, val title: String, val summary: String, val request: String, val note: String)
private val documentTemplates = listOf(
    DocumentTemplate("overtime", "Рапорт на оплату выходных", "Денежная компенсация вместо дополнительных суток отдыха", "Прошу проверить основания и произвести расчёт денежной компенсации за указанный период либо предоставить мотивированный письменный ответ.", "Нужны даты периода, сведения о привлечении и документы о предоставленных днях отдыха."),
    DocumentTemplate("pay", "Рапорт о невыплате или перерасчёте довольствия", "Если выплата отсутствует, неполная или без надбавки", "Прошу проверить начисление денежного довольствия за указанный период, предоставить подробный расчёт и при наличии оснований произвести перерасчёт.", "Укажите конкретный период, вид выплаты и приложите расчётные листки."),
    DocumentTemplate("u98", "Рапорт на выплату за ранение", "Обращение по вопросу единовременной выплаты", "Прошу проверить представленные документы, определить наличие оснований для назначения выплаты и письменно сообщить о принятом решении.", "Заполните дату и обстоятельства ранения; приложите справку о ранении и документы о степени тяжести, если они имеются."),
    DocumentTemplate("vvk", "Рапорт на направление на ВВК", "Направление на военно-врачебное освидетельствование", "Прошу организовать направление на военно-врачебное освидетельствование для определения категории годности и, при необходимости, причинной связи заболевания или увечья с военной службой.", "Не указывайте диагнозы, в которых не уверены. Приложите медицинские выписки и заключения."),
    DocumentTemplate("contract", "Рапорт об увольнении по окончании срока контракта", "Обращение по вопросу окончания контракта", "Прошу рассмотреть вопрос о прекращении контракта по соответствующему основанию, проверить наличие предусмотренных законом ограничений и сообщить порядок дальнейших действий.", "Основание и возможность увольнения зависят от действующих специальных правил и обстоятельств службы."),
    DocumentTemplate("copies", "Рапорт о выдаче копий документов", "Получение копий приказов, выписок и справок", "Прошу выдать мне заверенные копии перечисленных ниже документов либо сообщить порядок их получения и правовое основание отказа.", "Точно перечислите документы, даты и номера, если они известны."),
    DocumentTemplate("family", "Заявление семьи о выплате довольствия пропавшего без вести", "Обращение члена семьи по вопросу выплат", "Прошу проверить наличие оснований для назначения предусмотренных выплат членам семьи и сообщить перечень необходимых документов и порядок обращения.", "Право зависит от статуса военнослужащего, состава семьи и подтверждающих документов."),
    DocumentTemplate("prosecutor", "Жалоба в военную прокуратуру", "Обращение при предполагаемом нарушении или бездействии", "Прошу провести проверку изложенных обстоятельств, дать оценку действиям (бездействию) должностных лиц и при наличии оснований принять меры прокурорского реагирования.", "Сначала укажите, куда и когда обращались, и приложите копии обращений и ответов."),
    DocumentTemplate("minimum", "Заявление о сохранении прожиточного минимума", "Обращение по вопросу исполнительного производства", "Прошу рассмотреть заявление о сохранении ежемесячного дохода в размере установленного прожиточного минимума и сообщить о принятом решении.", "Укажите орган исполнения, реквизиты исполнительного производства и выбранный счёт. Проверьте исключения."),
    DocumentTemplate("arrest", "Заявление о снятии ареста со счёта", "Обращение по вопросу ограничений по банковскому счёту", "Прошу проверить законность и объём ограничения, учесть целевое назначение поступающих средств и при наличии оснований отменить ограничение в соответствующей части.", "Приложите постановление, выписку банка и документы о происхождении средств."),
    DocumentTemplate("installment", "Заявление об отсрочке или рассрочке исполнения", "Обращение в суд по вопросу исполнения решения", "Прошу рассмотреть вопрос об отсрочке либо рассрочке исполнения судебного акта с учётом изложенных обстоятельств и приложенных подтверждающих документов.", "Необходимо указать суд, дело, судебный акт и предложенный график исполнения.")
)

@Composable
fun DocumentsScreen() {
    val context = LocalContext.current
    val draftStore = remember(context) { DocumentDraftStore(context) }
    val scope = rememberCoroutineScope()
    var selectedId by rememberSaveable { mutableStateOf(documentTemplates.first().id) }
    val values = remember { mutableStateMapOf<String, String>() }
    LaunchedEffect(draftStore) { values.putAll(draftStore.loadDraft()) }
    var preview by rememberSaveable { mutableStateOf(false) }
    val template = documentTemplates.first { it.id == selectedId }
    val fields = listOf(
        "recipient" to "Кому адресован документ",
        "unit" to "Номер воинской части / орган",
        "fio" to "Ваше ФИО и звание",
        "position" to "Должность и подразделение",
        "address" to "Адрес для ответа",
        "facts" to "Фактические обстоятельства",
        "period" to "Период / даты / номера",
        "attachments" to "Приложения",
        "date" to "Дата составления"
    )
    val generated = buildString {
        appendLine(values["recipient"].orEmpty().ifBlank { "Адресат: __________________" })
        appendLine(values["unit"].orEmpty())
        appendLine()
        appendLine("От: " + values["fio"].orEmpty().ifBlank { "__________________" })
        appendLine(values["position"].orEmpty())
        appendLine(values["address"].orEmpty())
        appendLine()
        appendLine(template.title.uppercase())
        appendLine()
        appendLine("Обстоятельства:")
        appendLine(values["facts"].orEmpty().ifBlank { "__________________" })
        appendLine()
        if (!values["period"].isNullOrBlank()) {
            appendLine("Период / реквизиты: ${values["period"]}")
            appendLine()
        }
        appendLine(template.request)
        appendLine()
        if (!values["attachments"].isNullOrBlank()) appendLine("Приложения: ${values["attachments"]}")
        appendLine()
        appendLine(values["date"].orEmpty().ifBlank { "Дата: ______________" })
        appendLine(values["fio"].orEmpty())
        appendLine("Подпись: __________________")
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Конструктор обращений") }
        item { Text("Документы", style = MaterialTheme.typography.headlineLarge) }
        item { Text("Выберите основу, заполните факты и проверьте готовый текст перед отправкой. Черновик сохраняется только на устройстве и не отправляется на сервер; отдельного шифрования нет — не вводите государственную или служебную тайну.", color = VoenColors.onSurfaceVariant) }
        item {
            PremiumCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Выберите шаблон", style = MaterialTheme.typography.titleMedium)
                    documentTemplates.forEach { item ->
                        Surface(
                            onClick = { selectedId = item.id; preview = false },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (selectedId == item.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(item.summary, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Text(template.note, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (!preview) {
            item {
                PremiumCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Заполните поля", style = MaterialTheme.typography.titleLarge)
                        fields.forEach { (id, label) ->
                            OutlinedTextField(
                                value = values[id].orEmpty(),
                                onValueChange = { newValue ->
                                    values[id] = newValue.take(4000)
                                    scope.launch { draftStore.saveDraft(values.toMap()) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(label) },
                                minLines = if (id == "facts" || id == "attachments") 3 else 1,
                                singleLine = id != "facts" && id != "attachments"
                            )
                        }
                        Button(onClick = { preview = true }, modifier = Modifier.fillMaxWidth()) { Text("Сформировать документ") }
                        TextButton(onClick = { values.clear(); scope.launch { draftStore.clearDraft() } }) { Text("Очистить сохранённый черновик") }
                    }
                }
            }
        } else {
            item {
                PremiumCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Предварительный просмотр", style = MaterialTheme.typography.titleLarge)
                        Text(generated, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, template.title)
                                putExtra(Intent.EXTRA_TEXT, generated)
                            }
                            context.startActivity(Intent.createChooser(intent, "Сохранить или отправить документ"))
                        }, modifier = Modifier.fillMaxWidth()) { Text("Экспортировать / поделиться") }
                        TextButton(onClick = { preview = false }) { Text("Вернуться к редактированию") }
                    }
                }
            }
        }
        item { Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
            Text("Это конструктор черновика, а не юридическое заключение. Проверьте адресата, факты, применимое основание, сроки и актуальную редакцию закона. Не отправляйте документ без проверки.", Modifier.padding(14.dp), color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        } }
    }
}
