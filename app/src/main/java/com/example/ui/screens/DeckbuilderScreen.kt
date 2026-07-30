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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.ui.unit.sp
import com.example.data.model.CardEntity
import com.example.data.model.CardRarity
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.EpicGold
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroManaBlue
import com.example.ui.theme.LegendaryPurple
import com.example.ui.theme.RareCyan
import com.example.ui.theme.ShieldGray
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun DeckbuilderScreen(viewModel: GameViewModel) {
    val cards by viewModel.heroCards.collectAsState()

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
                    modifier = Modifier.testTag("deckbuilder_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
                }

                Text(
                    text = "CARD DECKBUILDER",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = GoldPrimary)
                )

                Text(
                    text = "${cards.size} Cards",
                    style = MaterialTheme.typography.bodyMedium.copy(color = HeroManaBlue)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your active combat deck loaded into turn-based dungeon battles.",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(cards) { card ->
                    DeckCardGridItem(card = card)
                }
            }
        }
    }
}

@Composable
fun DeckCardGridItem(card: CardEntity) {
    val rarityColor = when (card.rarity) {
        CardRarity.COMMON -> ShieldGray
        CardRarity.RARE -> RareCyan
        CardRarity.EPIC -> EpicGold
        CardRarity.LEGENDARY -> LegendaryPurple
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .border(1.5.dp, rarityColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(HeroManaBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "${card.cost}", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }

                Text(text = card.cardType.name, style = MaterialTheme.typography.labelSmall.copy(color = rarityColor, fontSize = 10.sp))
            }

            Text(
                text = card.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )

            Text(
                text = card.description,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray, fontSize = 10.sp)
            )

            Text(
                text = "Lvl ${card.cardLevel} • ${card.rarity.name}",
                style = MaterialTheme.typography.labelSmall.copy(color = rarityColor, fontWeight = FontWeight.Bold)
            )
        }
    }
}
