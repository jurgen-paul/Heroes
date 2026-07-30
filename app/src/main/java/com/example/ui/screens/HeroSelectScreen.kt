package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HeroClassType
import com.example.data.model.HeroEntity
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.theme.HeroManaBlue
import com.example.ui.theme.RubyTertiary
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun HeroSelectScreen(viewModel: GameViewModel) {
    val heroes by viewModel.heroes.collectAsState()
    val selectedHeroId by viewModel.selectedHeroId.collectAsState()
    val currentHero by viewModel.currentHero.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1785063285195),
                    contentDescription = "Infinite Heroes Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DarkAbyssBackground)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INFINITE HEROES",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldPrimary
                            )
                        )
                    }
                    Text(
                        text = "Choose your champion to conquer the infinite dungeons!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "SELECT HERO CLASS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Class Cards Carousel
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(heroes) { hero ->
                    HeroClassCardItem(
                        hero = hero,
                        isSelected = hero.id == selectedHeroId,
                        onSelect = { viewModel.selectHero(hero.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Detailed Selected Hero View
            currentHero?.let { hero ->
                HeroDetailCard(hero = hero)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Confirm Selection Button
            Button(
                onClick = {
                    viewModel.navigateTo(GameUiScreen.Dashboard)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("confirm_hero_button"),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SportsKabaddi,
                    contentDescription = null,
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ENTER HERO DASHBOARD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
            }
        }
    }
}

@Composable
fun HeroClassCardItem(
    hero: HeroEntity,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = if (isSelected) GoldPrimary else Color.Gray.copy(alpha = 0.3f)
    val cardBg = if (isSelected) DarkAbyssSurface else DarkAbyssBackground

    Card(
        modifier = Modifier
            .width(150.dp)
            .height(180.dp)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .testTag("hero_class_${hero.classType.name}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        when (hero.classType) {
                            HeroClassType.KNIGHT -> GoldPrimary.copy(alpha = 0.2f)
                            HeroClassType.MAGE -> HeroManaBlue.copy(alpha = 0.2f)
                            HeroClassType.ARCHER -> HeroHealthGreen.copy(alpha = 0.2f)
                            HeroClassType.NECROMANCER -> RubyTertiary.copy(alpha = 0.2f)
                            HeroClassType.SHADOW_ASSASSIN -> ArcaneSecondary.copy(alpha = 0.2f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (hero.classType) {
                        HeroClassType.KNIGHT -> Icons.Default.Shield
                        HeroClassType.MAGE -> Icons.Default.AutoAwesome
                        HeroClassType.ARCHER -> Icons.Default.FlashOn
                        HeroClassType.NECROMANCER -> Icons.Default.AutoAwesome
                        HeroClassType.SHADOW_ASSASSIN -> Icons.Default.FlashOn
                    },
                    contentDescription = null,
                    tint = when (hero.classType) {
                        HeroClassType.KNIGHT -> GoldPrimary
                        HeroClassType.MAGE -> HeroManaBlue
                        HeroClassType.ARCHER -> HeroHealthGreen
                        HeroClassType.NECROMANCER -> RubyTertiary
                        HeroClassType.SHADOW_ASSASSIN -> ArcaneSecondary
                    },
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = hero.classType.name.replace("_", " "),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Text(
                text = "HP ${hero.hp} | MP ${hero.mana}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
            )

            AnimatedVisibility(visible = isSelected) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SELECTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun HeroDetailCard(hero: HeroEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = hero.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldPrimary
                )
            )
            Text(
                text = "Class: ${hero.classType.name} • Level ${hero.level}",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBadge(label = "Health", value = "${hero.hp}/${hero.maxHp}", color = HeroHealthGreen)
                StatBadge(label = "Mana", value = "${hero.mana}/${hero.maxMana}", color = HeroManaBlue)
                StatBadge(label = "Attack", value = "+${hero.attackBonus}", color = RubyTertiary)
                StatBadge(label = "Defense", value = "+${hero.defenseBonus}", color = GoldPrimary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "STARTING EQUIPMENT:",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "⚔️ ${hero.equippedWeaponName}  •  🛡️ ${hero.equippedArmorName}  •  📿 ${hero.equippedRelicName}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
            )
        }
    }
}

@Composable
fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}
