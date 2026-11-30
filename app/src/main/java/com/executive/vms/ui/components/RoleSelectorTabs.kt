package com.executive.vms.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.executive.vms.model.PortalRole
import com.executive.vms.theme.ChipUnselectedBg
import com.executive.vms.theme.PrimaryButtonBg
import com.executive.vms.theme.PrimaryText
import com.executive.vms.theme.SecondaryText

@Composable
fun RoleSelectorTabs(
    selectedRole: PortalRole,
    onRoleSelected: (PortalRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PortalRole.entries.forEach { role ->
            val isSelected = role == selectedRole
            val bgColor = if (isSelected) PrimaryButtonBg else Color(0xFFEBF3FE)
            val textColor = if (isSelected) Color.White else PrimaryText
            val subtitleColor = if (isSelected) Color.White.copy(alpha = 0.7f) else SecondaryText

            val iconVector = when (role) {
                PortalRole.RESIDENT -> Icons.Default.Home
                PortalRole.GUARD -> Icons.Default.Shield
                PortalRole.ADMIN -> Icons.Default.SupervisorAccount
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .clickable { onRoleSelected(role) }
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = role.title,
                        tint = textColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = role.title,
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = role.subtitle,
                        color = subtitleColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
