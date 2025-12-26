package com.gemini.convites.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemini.convites.models.Invite
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun InvitesListScreen(
    invites: List<Invite> = emptyList(),
    isLoading: Boolean = false,
    onRefresh: () -> Unit = {},
    onCreateInvite: () -> Unit = {},
    onEditInvite: (Invite) -> Unit = {},
    onDeleteInvite: (Int) -> Unit = {},
    onRenewInvite: (Int) -> Unit = {}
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Convites",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFb923c)
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Atualizar",
                        tint = Color(0xFFFb923c)
                    )
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFb923c))
            }
        } else if (invites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Nenhum convite encontrado",
                        color = Color(0xFFcbd5e1),
                        fontSize = 16.sp
                    )
                    Button(
                        onClick = onCreateInvite,
                        modifier = Modifier.padding(top = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFb923c)
                        )
                    ) {
                        Text("Criar Convite", color = Color(0xFF0f172a))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(invites) { invite ->
                    InviteCard(
                        invite = invite,
                        onEdit = { onEditInvite(invite) },
                        onDelete = { onDeleteInvite(invite.id) },
                        onRenew = { onRenewInvite(invite.id) }
                    )
                }

                item {
                    Button(
                        onClick = onCreateInvite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFb923c)
                        )
                    ) {
                        Text(
                            "+ Novo Convite",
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
fun InviteCard(
    invite: Invite,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onRenew: () -> Unit = {}
) {
    val daysRemaining = calculateDaysRemaining(invite.expirationDate)
    val statusColor = when (invite.status) {
        "Ativado" -> Color(0xFF22c55e)
        "Expirado" -> Color(0xFFef4444)
        else -> Color(0xFF64748b)
    }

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
            // Client Info
            Text(
                text = invite.clientName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFf1f5f9)
            )
            Text(
                text = invite.clientEmail,
                fontSize = 12.sp,
                color = Color(0xFFcbd5e1),
                modifier = Modifier.padding(top = 4.dp)
            )

            // Seller Email
            Text(
                text = "Vendedor: ${invite.sellerEmail}",
                fontSize = 12.sp,
                color = Color(0xFFfb923c),
                modifier = Modifier.padding(top = 8.dp)
            )

            // Status and Expiration
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Status: ${invite.status}",
                        fontSize = 12.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (daysRemaining > 0) {
                            "$daysRemaining dias restantes"
                        } else {
                            "Expirado há ${-daysRemaining} dias"
                        },
                        fontSize = 11.sp,
                        color = if (daysRemaining > 0) Color(0xFF22c55e) else Color(0xFFef4444),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = Color(0xFF3b82f6),
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (invite.status == "Expirado") {
                    Button(
                        onClick = onRenew,
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF22c55e)
                        )
                    ) {
                        Text("Renovar", fontSize = 11.sp, color = Color(0xFF0f172a))
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Deletar",
                        tint = Color(0xFFef4444),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

fun calculateDaysRemaining(expirationDate: String): Long {
    return try {
        val formatter = DateTimeFormatter.ISO_DATE
        val expDate = LocalDate.parse(expirationDate, formatter)
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, expDate)
    } catch (e: Exception) {
        0L
    }
}
