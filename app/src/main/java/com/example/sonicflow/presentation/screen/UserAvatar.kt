package com.example.sonicflow.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import com.example.sonicflow.domain.model.User

@Composable
fun UserAvatar(
    user: User?,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    val name = user?.username ?: "User"
    val email = user?.email ?: "No email"
    val photo = user?.profileImageUri

    Box {
        // L'avatar cliquable
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PurpleMain.copy(alpha = 0.2f))
                .border(2.dp, PurpleMain, CircleShape)
                .clickable { isMenuExpanded = true }, // Ouvre le menu
            contentAlignment = Alignment.Center
        ) {
            if (!photo.isNullOrEmpty()) {
                AsyncImage(
                    model = photo,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false },
            modifier = Modifier
                .background(SurfaceDark)
                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .width(220.dp)
        ) {
            // Section Informations Utilisateur
            Column(modifier = Modifier.padding(16.dp)) {
                Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(email, color = Color.Gray, fontSize = 12.sp)
            }
            // Option Profil
            DropdownMenuItem(
                text = { Text("Mon Profil", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PurpleMain) },
                onClick = { isMenuExpanded = false }
            )

            Divider(color = Color.Gray.copy(alpha = 0.2f))

            // Option Paramètres
            DropdownMenuItem(
                text = { Text("Paramètres", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = PurpleMain) },
                onClick = {
                    isMenuExpanded = false
                    onSettingsClick()
                }
            )

            Divider(color = Color.Gray.copy(alpha = 0.2f))

            // Option Déconnexion
            DropdownMenuItem(
                text = { Text("Déconnexion", color = PurpleMain) },
                leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = PurpleMain) },
                onClick = {
                    isMenuExpanded = false
                    onLogoutClick()
                }
            )
        }
    }
}