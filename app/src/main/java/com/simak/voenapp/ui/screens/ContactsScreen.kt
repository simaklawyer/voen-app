package com.simak.voenapp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors

private const val WEBSITE_URL = "http://xn----7sbbdd8b6acdk7e.xn--p1ai"
private const val COMPANY_EMAIL = "1000@pboitsa.ru"
private const val COMPANY_TELEGRAM = "https://t.me/pravoboitsa"
private const val LAWYER_TELEGRAM = "https://t.me/simlawyer"

@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 54.dp, end = 20.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF1C4938), Color(0xFF14231B))),
                    RoundedCornerShape(28.dp)
                )
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SectionEyebrow("Связь с командой")
                        Spacer(Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFF78C99F).copy(alpha = .15f)) {
                            Text("OFFICIAL", color = Color(0xFF9DE0B8), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                    Text("Мы на связи", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Выберите удобный канал. Без формы обратной связи и без сбора персональных данных.", color = Color(0xFFB9CDBF), style = MaterialTheme.typography.bodyMedium, lineHeight = 21.sp)
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth(), tonalElevation = 3.dp) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary) {
                        Icon(Icons.Outlined.Gavel, "Право бойца", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(13.dp).size(27.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Право бойца", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Официальные контакты компании", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item { ContactActionCard(Icons.Outlined.Language, "Официальный сайт", "право-бойца.рф", "Открыть сайт", Color(0xFF78C99F)) { openUrl(context, WEBSITE_URL) } }
        item { ContactActionCard(Icons.Outlined.Email, "Электронная почта", COMPANY_EMAIL, "Написать письмо", Color(0xFFE0B86C)) { email(context, COMPANY_EMAIL) } }
        item { ContactActionCard(Icons.Outlined.Send, "Telegram компании", "@pravoboitsa", "Открыть Telegram", Color(0xFF79BFE8)) { openUrl(context, COMPANY_TELEGRAM) } }
        item {
            Spacer(Modifier.height(5.dp))
            SectionEyebrow("Личный контакт")
        }
        item { ContactActionCard(Icons.Outlined.Gavel, "Связаться с юристом", "@simlawyer", "Открыть Telegram", Color(0xFFD79A9A)) { openUrl(context, LAWYER_TELEGRAM) } }
        item {
            Text("Контакты предназначены только для перехода к внешним каналам связи. Данные не отправляются и не сохраняются внутри приложения.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun ContactActionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, action: String, accent: Color, onClick: () -> Unit) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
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

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun email(context: Context, address: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))) }
}
