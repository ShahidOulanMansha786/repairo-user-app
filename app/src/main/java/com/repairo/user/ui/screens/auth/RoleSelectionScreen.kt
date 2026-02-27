package com.repairo.user.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BackgroundGray = Color(0xFFF5F5F5)
val CarBlue = Color(0xFF3B82F6)
val CarBlueBg = Color(0xFFEFF6FF)
val ShopOrangeBg = Color(0xFFFFF7ED)

@Composable
fun RoleSelectionScreen(
    onSelectOwner: () -> Unit,
    onSelectShop: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var selected by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Logo
            Text(
                text = "Repairo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = OrangePrimary
            )

            Spacer(modifier = Modifier.weight(0.3f))

            Text(
                text = "Welcome to Repairo",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Please select your account type to continue.",
                fontSize = 14.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Car Owner Card
            RoleCard(
                title = "I am a Car Owner",
                subtitle = "Manage your vehicle and service history",
                icon = Icons.Default.DirectionsCar,
                iconTint = CarBlue,
                iconBg = CarBlueBg,
                isSelected = selected == "OWNER",
                onClick = { selected = "OWNER" }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Repair Shop Card
            RoleCard(
                title = "I am a Repair Shop",
                subtitle = "Grow your business and manage customers",
                icon = Icons.Default.Build,
                iconTint = OrangePrimary,
                iconBg = ShopOrangeBg,
                isSelected = selected == "SHOP",
                onClick = { selected = "SHOP" }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Continue button
            Button(
                onClick = {
                    when (selected) {
                        "OWNER" -> onSelectOwner()
                        "SHOP" -> onSelectShop()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangePrimary,
                    disabledContainerColor = OrangePrimary.copy(alpha = 0.5f)
                ),
                enabled = selected != null
            ) {
                Text(
                    "Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextGray, fontSize = 12.sp)) {
                        append("By continuing, you agree to our ")
                    }
                    withStyle(SpanStyle(
                        color = OrangePrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )) {
                        append("Terms of Service")
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(
                if (isSelected)
                    Modifier.border(2.dp, OrangePrimary, RoundedCornerShape(16.dp))
                else
                    Modifier.border(1.dp, BorderGray, RoundedCornerShape(16.dp))
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = TextGray,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}