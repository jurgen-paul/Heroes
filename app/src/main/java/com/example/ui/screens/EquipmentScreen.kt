package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GearEntity
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun EquipmentScreen(viewModel: GameViewModel) {
    val gearList by viewModel.heroGear.collectAsState()
    val currentHero by viewModel.currentHero.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameUiScreen.Dashboard) },
                    modifier = Modifier.testTag("equipment_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
                }

                Text(
                    text = "INVENTORY & GEAR",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = GoldPrimary)
                )

                currentHero?.let {
                    Text(
                        text = "⚔️ +${it.attackBonus} | 🛡️ +${it.defenseBonus}",
                        style = MaterialTheme.typography.bodySmall.copy(color = ArcaneSecondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Equip weapons, armor, and relics to empower your hero's attributes.",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(gearList) { gear ->
                    GearItemCard(
                        gear = gear,
                        onEquip = { viewModel.equipGearItem(gear) }
                    )
                }
            }
        }
    }
}

@Composable
fun GearItemCard(gear: GearEntity, onEquip: () -> Unit) {
    val borderColor = if (gear.isEquipped) GoldPrimary else Color.Gray.copy(alpha = 0.3f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(if (gear.isEquipped) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ArcaneSecondary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = ArcaneSecondary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = gear.name, style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    Text(text = "${gear.slot.name} • ${gear.description}", style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray))
                }
            }

            if (gear.isEquipped) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "EQUIPPED", style = MaterialTheme.typography.labelSmall.copy(color = GoldPrimary, fontWeight = FontWeight.Bold))
                }
            } else {
                Button(
                    onClick = onEquip,
                    colors = ButtonDefaults.buttonColors(containerColor = ArcaneSecondary),
                    modifier = Modifier.testTag("equip_${gear.name.replace(" ", "_")}")
                ) {
                    Text(text = "EQUIP", style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
