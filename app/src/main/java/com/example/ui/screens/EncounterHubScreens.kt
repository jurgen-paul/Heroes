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
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.example.data.model.CardType
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun MerchantShopScreen(viewModel: GameViewModel) {
    val hero by viewModel.currentHero.collectAsState()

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
                    onClick = { viewModel.completeNodeAndReturnToMap() },
                    modifier = Modifier.testTag("shop_leave_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Leave Merchant",
                        tint = GoldPrimary
                    )
                }

                Text(
                    text = "MYSTIC MERCHANT TAVERN",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                )

                Text(
                    text = "💰 ${hero?.gold ?: 0}",
                    style = MaterialTheme.typography.titleMedium.copy(color = GoldPrimary)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome traveler! Trade your hard-earned gold for rare spell cards.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(20.dp))

            val shopItems = listOf(
                ShopItem("Infernal Firestorm", CardType.ATTACK, 2, 80),
                ShopItem("Guardian Fortress Shield", CardType.DEFENSE, 1, 60),
                ShopItem("Elixir of Rejuvenation", CardType.HEAL, 1, 75),
                ShopItem("Arcane Surge", CardType.SPECIAL, 0, 100)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(shopItems) { item ->
                    ShopCardRow(
                        item = item,
                        canAfford = (hero?.gold ?: 0) >= item.price,
                        onBuy = {
                            viewModel.buyShopCard(item.name, item.type, item.cost, item.price)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.completeNodeAndReturnToMap() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("shop_done_button"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
            ) {
                Text("LEAVE SHOP & CONTINUE", style = MaterialTheme.typography.titleMedium.copy(color = Color.Black, fontWeight = FontWeight.Bold))
            }
        }
    }
}

data class ShopItem(val name: String, val type: CardType, val cost: Int, val price: Int)

@Composable
fun ShopCardRow(item: ShopItem, canAfford: Boolean, onBuy: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ArcaneSecondary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, tint = ArcaneSecondary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = item.name, style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    Text(text = "${item.type.name} • Cost ${item.cost} Mana", style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray))
                }
            }

            Button(
                onClick = onBuy,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                modifier = Modifier.testTag("buy_${item.name.replace(" ", "_")}")
            ) {
                Text(text = "💰 ${item.price}", style = MaterialTheme.typography.labelMedium.copy(color = Color.Black, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun SanctuaryScreen(viewModel: GameViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = null,
                tint = HeroHealthGreen,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "REST SANCTUARY",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = HeroHealthGreen
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "You stumble upon a glowing crystal shrine. Bask in its radiant light to heal your hero's wounds.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.restAtSanctuary() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("rest_heal_button"),
                colors = ButtonDefaults.buttonColors(containerColor = HeroHealthGreen)
            ) {
                Text(
                    text = "REST & RESTORE 35% MAX HP",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.Black, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun MysteryEventScreen(viewModel: GameViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = null,
                tint = Color.Magenta,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "ANCIENT MYSTERY ALTAR",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Magenta
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "An ancient altar hums with dark magic. Do you dare touch the rune, or pray for a blessing?",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.resolveMysteryEvent(0) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mystery_option_gold"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
            ) {
                Text("REACH INTO THE ALTAR (+GOLD)", style = MaterialTheme.typography.titleSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.resolveMysteryEvent(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mystery_option_blessing"),
                colors = ButtonDefaults.buttonColors(containerColor = ArcaneSecondary)
            ) {
                Text("PRAY FOR A BLESSING (+MAX HP)", style = MaterialTheme.typography.titleSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold))
            }
        }
    }
}
