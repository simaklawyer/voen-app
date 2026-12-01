package com.simak.voenapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.simak.voenapp.R

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    val gold = Color(0xFFE6C36F)
    val forest = Color(0xFF073A1D)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B3A1D), Color(0xFF071F12), Color(0xFF07110C))
                )
            )
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(top = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ПРАВОВОЙ НАВИГАТОР",
                    style = MaterialTheme.typography.labelSmall,
                    color = gold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Поддержка военнослужащих и их семей",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD8CA),
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_brand_emblem),
                    contentDescription = "Эмблема ВоенПраво: щит, весы правосудия и открытая книга",
                    modifier = Modifier.size(252.dp)
                )
                Text(
                    text = "ВоенПраво",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFF4E4BD),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Знай свои права!",
                    style = MaterialTheme.typography.titleLarge,
                    color = gold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Понятные правовые материалы, документы и инструменты для решения важных вопросов.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFCBD8CA),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = gold,
                        contentColor = forest
                    )
                ) {
                    Text("Начать работу", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Справочная информация. Не заменяет индивидуальную юридическую консультацию.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9EAD9F),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
