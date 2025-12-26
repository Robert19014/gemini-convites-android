package com.gemini.convites.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemini.convites.models.InviteStats

@Composable
fun DashboardScreen(
    stats: InviteStats?,
    isLoading: Boolean = false,
    onRefresh: () -> Unit = {},
    onNavigateToInvites: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF0f172a))
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color(0xFF1e293b))
                .padding(16.dp)
        ) {
            Text(
                text = "Convites Gemini",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFb923c)
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFb923c))
            }
        } else if (stats != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Stats Cards
                item {
                    StatCard(
                        title = "Convites Ativos",
                        value = stats.active.toString(),
                        color = Color(0xFF22c55e),
                        description = "Em vigência"
                    )
                }

                item {
                    StatCard(
                        title = "Convites Expirados",
                        value = stats.expired.toString(),
                        color = Color(0xFFef4444),
                        description = "Disponíveis para renovação"
                    )
                }

                item {
                    StatCard(
                        title = "Emails Livres",
                        value = stats.freeEmails.toString(),
                        color = Color(0xFF3b82f6),
                        description = "Com espaço disponível"
                    )
                }

                item {
                    StatCard(
                        title = "Convites Disponíveis",
                        value = stats.availableSlots.toString(),
                        color = Color(0xFFa855f7),
                        description = "Vagas totais livres"
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Button(
                        onClick = onNavigateToInvites,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFb923c)
                        )
                    ) {
                        Text(
                            "Ver Todos os Convites",
                            fontSize = 16.sp,
                            color = Color(0xFF0f172a),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color(0xFF1e293b), shape = RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1e293b))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        color = Color(0xFFcbd5e1),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = value,
                        fontSize = 28.sp,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color(0xFF94a3b8),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
