package com.example.team3_furniture_app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class AdminDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AdminUserRoleScreen(
                    onLogout = {
                        AppRepository.logout()
                        startActivity(
                            Intent(this, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun AdminUserRoleScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<UserRole?>(null) }
    var roleDialogUser by remember { mutableStateOf<AppUser?>(null) }

    val green = Color(0xFF146C53)

    val filteredUsers = AppRepository.users.filter { u ->
        val roleMatch = selectedRoleFilter == null || u.role == selectedRoleFilter
        val q = searchQuery.trim().lowercase(Locale.US)
        val qMatch = q.isEmpty() || u.fullName.lowercase(Locale.US).contains(q) || u.email.lowercase(Locale.US).contains(q)
        roleMatch && qMatch
    }

    if (roleDialogUser != null) {
        val targetUser = roleDialogUser!!
        AlertDialog(
            onDismissRequest = { roleDialogUser = null },
            title = { Text("Assign Role: ${targetUser.fullName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(UserRole.CUSTOMER, UserRole.OWNER, UserRole.WAREHOUSE, UserRole.DELIVERY, UserRole.ADMIN).forEach { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    AppRepository.updateUserRole(targetUser.id, r)
                                    Toast.makeText(context, "Role updated to ${r.label}", Toast.LENGTH_SHORT).show()
                                    roleDialogUser = null
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = targetUser.role == r, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(r.label, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { roleDialogUser = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF3F5F3),
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Admin · User Management", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = green)
                        Text("Account Access & Role Permissions", fontSize = 12.sp, color = Color(0xFF777777))
                    }
                    TextButton(onClick = onLogout) {
                        Text("Log Out", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name or email...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { selectedRoleFilter = null },
                    label = { Text("All (${AppRepository.users.size})", fontSize = 11.sp) }
                )
                listOf(UserRole.CUSTOMER, UserRole.OWNER, UserRole.WAREHOUSE, UserRole.DELIVERY, UserRole.ADMIN).forEach { r ->
                    FilterChip(
                        selected = selectedRoleFilter == r,
                        onClick = { selectedRoleFilter = r },
                        label = { Text(r.label, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredUsers, key = { it.id }) { u ->
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (u.isLocked) Color(0xFFFFE5E5) else Color(0xFFDFF3EB)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            u.fullName.take(2).uppercase(),
                                            color = if (u.isLocked) Color(0xFFE53935) else green,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(u.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(u.email, fontSize = 12.sp, color = Color(0xFF777777))
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFE8F4EF))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(u.role.label, color = green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Phone: ${u.phone} · ${u.address}, ${u.city}", fontSize = 12.sp, color = Color(0xFF666666))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { roleDialogUser = u },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("Assign Role", fontSize = 12.sp, color = green, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        AppRepository.toggleUserLock(u.id)
                                        val msg = if (!u.isLocked) "Locked ${u.fullName}" else "Unlocked ${u.fullName}"
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        if (u.isLocked) "Unlock" else "Lock Account",
                                        fontSize = 12.sp,
                                        color = if (u.isLocked) green else Color(0xFFE53935),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
