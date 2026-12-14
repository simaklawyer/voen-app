package com.simak.voenapp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors

private const val WEBSITE_URL = "http://xn----7sbbdd8b6acdk7e.xn--p1ai"
private const val COMPANY_EMAIL = "1000@pboitsa.ru"
private const val COMPANY_TELEGRAM = "https://t.me/pravoboitsa"
private const val LAWYER_TELEGRAM = "https://t.me/simlawyer"
private const val COMPANY_PHONE = "88006000213"
private val Gold = Color(0xFFE0C27A)
private val Deep = Color(0xFF17140F)

@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF302719), Color(0xFF11100D), Color(0xFF1E2A20))),
                    RoundedCornerShape(28.dp)
                )
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SectionEyebrow("ЮРИДИЧЕСКАЯ ПОМОЩЬ")
                        Spacer(Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(50), color = Gold.copy(alpha = .14f)) {
                            Text("НА СВЯЗИ", color = Gold, style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                    CompanyEmblem(Modifier.size(112.dp).align(Alignment.CenterHorizontally))
                    Text("Профсоюз «1000 лучших юристов России»", color = Gold, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    Text("Подразделение в Приморском крае", color = Color(0xFFE8DDBF), style = MaterialTheme.typography.titleSmall)
                    Text("Право без компромиссов", color = Color(0xFFC9B98F), letterSpacing = 3.sp, style = MaterialTheme.typography.labelMedium)
                    Text("Если вы столкнулись с отказом в выплате, проблемой с ВВК, увольнением или нарушением прав — опишите ситуацию юристу. Поможем оценить документы и определить возможный порядок действий.",
                        color = Color(0xFFE7E0D2), style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
                    Button(
                        onClick = { dial(context, COMPANY_PHONE) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Deep)
                    ) {
                        Icon(Icons.Outlined.Phone, contentDescription = null)
                        Text("  Позвонить 8 (800) 600-02-13", fontWeight = FontWeight.Bold)
                    }
                    Text("Бесплатный звонок на номер 8-800 с мобильных и стационарных телефонов в пределах РФ — уточните условия у оператора связи.",
                        color = Color(0xFFBEB39D), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("С какими вопросами можно обратиться", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    listOf(
                        "Военные выплаты, страховые суммы и компенсации",
                        "Отказ или затягивание оформления документов",
                        "ВВК, категория годности и увольнение по состоянию здоровья",
                        "Обжалование решений и бездействия должностных лиц",
                        "Защита прав военнослужащих и членов их семей"
                    ).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.Top) {
                            Text("•", color = Gold, fontWeight = FontWeight.Bold)
                            Text(line, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFF20271F), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Как проходит обращение", color = Gold, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("1. Свяжитесь удобным способом.\n2. Кратко изложите обстоятельства без передачи сведений, составляющих государственную или служебную тайну.\n3. Уточните, какие документы нужны для предварительной оценки.\n4. Обсудите формат, стоимость и условия юридической помощи до заключения договора.",
                        color = Color(0xFFE6E0D4), style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
                }
            }
        }
        item { SectionEyebrow("ДРУГИЕ КАНАЛЫ СВЯЗИ") }
        item { ContactActionCard(Icons.Outlined.Language, "Официальный сайт", "право-бойца.рф", "Открыть сайт", Color(0xFF78C99F)) { openUrl(context, WEBSITE_URL) } }
        item { ContactActionCard(Icons.Outlined.Email, "Электронная почта", COMPANY_EMAIL, "Написать письмо", Gold) { email(context, COMPANY_EMAIL) } }
        item { ContactActionCard(Icons.Outlined.Send, "Telegram компании", "@pravoboitsa", "Открыть Telegram", Color(0xFF79BFE8)) { openUrl(context, COMPANY_TELEGRAM) } }
        item { ContactActionCard(Icons.Outlined.Gavel, "Связаться с юристом", "@simlawyer", "Открыть Telegram", Color(0xFFD79A9A)) { openUrl(context, LAWYER_TELEGRAM) } }
        item {
            Text("Информация носит ознакомительный характер и не является обещанием конкретного результата. Правовая позиция и перспективы зависят от документов, сроков и обстоятельств дела. Условия и стоимость услуг согласуются отдельно до начала работы.",
                color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun CompanyEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Gold
        val w = size.width
        val h = size.height
        val sw = 2.4.dp.toPx()
        val mid = w * .5f
        drawCircle(c, radius = w * .085f, center = androidx.compose.ui.geometry.Offset(mid, h * .12f), style = Stroke(sw))
        drawLine(c, androidx.compose.ui.geometry.Offset(mid, h * .205f), androidx.compose.ui.geometry.Offset(mid, h * .66f), sw, cap = StrokeCap.Round)
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.22f,h*.24f), androidx.compose.ui.geometry.Offset(w*.78f,h*.24f), sw, cap = StrokeCap.Round)
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.28f,h*.24f), androidx.compose.ui.geometry.Offset(w*.18f,h*.43f), sw)
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.72f,h*.24f), androidx.compose.ui.geometry.Offset(w*.82f,h*.43f), sw)
        val left = Path().apply { moveTo(w*.08f,h*.43f); lineTo(w*.28f,h*.43f); lineTo(w*.18f,h*.59f); close() }
        val right = Path().apply { moveTo(w*.72f,h*.43f); lineTo(w*.92f,h*.43f); lineTo(w*.82f,h*.59f); close() }
        drawPath(left,c,style=Stroke(sw)); drawPath(right,c,style=Stroke(sw))
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.38f,h*.66f), androidx.compose.ui.geometry.Offset(w*.62f,h*.66f), sw)
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.34f,h*.72f), androidx.compose.ui.geometry.Offset(w*.66f,h*.72f), sw)
        val book = Path().apply {
            moveTo(w*.12f,h*.78f); quadraticTo(w*.08f,h*.72f,w*.2f,h*.72f)
            lineTo(w*.82f,h*.72f); quadraticTo(w*.94f,h*.72f,w*.9f,h*.8f)
            quadraticTo(w*.85f,h*.86f,w*.9f,h*.91f); quadraticTo(w*.94f,h*.98f,w*.82f,h*.98f)
            lineTo(w*.2f,h*.98f); quadraticTo(w*.08f,h*.98f,w*.12f,h*.91f)
            quadraticTo(w*.16f,h*.85f,w*.12f,h*.78f); close()
        }
        drawPath(book,c,style=Stroke(sw))
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.24f,h*.81f), androidx.compose.ui.geometry.Offset(w*.78f,h*.81f), sw*.7f)
        drawLine(c, androidx.compose.ui.geometry.Offset(w*.24f,h*.88f), androidx.compose.ui.geometry.Offset(w*.72f,h*.88f), sw*.7f)
    }
}

@Composable
private fun ContactActionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, action: String, accent: Color, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = RoundedCornerShape(15.dp), color = accent.copy(alpha = .16f)) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.padding(12.dp).size(24.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(value, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Text(action.uppercase(), color = accent, letterSpacing = 0.8.sp, style = MaterialTheme.typography.labelSmall)
                }
                Icon(Icons.Outlined.ArrowForward, "Открыть", tint = accent)
            }
        }
    }
}

private fun dial(context: Context, number: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))) }
}
private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
private fun email(context: Context, address: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))) }
}
