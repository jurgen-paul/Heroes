package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HeroEntity
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkPurplePrimary
import com.example.ui.theme.ElegantDarkBackground
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantTextMuted
import com.example.ui.theme.ElegantTextPrimary
import com.example.ui.theme.ElegantTextSecondary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroManaBlue
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun DashboardScreen(viewModel: GameViewModel) {
    val currentHero by viewModel.currentHero.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ElegantDarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Hero Banner Card
            currentHero?.let { hero ->
                HeroHeaderCard(
                    hero = hero,
                    onSwitch = { viewModel.navigateTo(GameUiScreen.HeroSelect) },
                    onProfileClick = { viewModel.navigateTo(GameUiScreen.Profile) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Action Button - Enter Dungeon
            Button(
                onClick = {
                    viewModel.startNewDungeonRun()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("start_dungeon_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkPurplePrimary,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "START DUNGEON CRAWL",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "MANAGEMENT & HUB",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ElegantTextMuted,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dashboard Grid Cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardNavigationCard(
                    title = "User Profile & Customization",
                    subtitle = "Stats, achievements & custom avatar icons",
                    icon = Icons.Default.AccountCircle,
                    accentColor = DarkPurplePrimary,
                    testTag = "profile_nav_card",
                    onClick = { viewModel.navigateTo(GameUiScreen.Profile) }
                )

                DashboardNavigationCard(
                    title = "Hall of Heroes & Global Leaderboard",
                    subtitle = "Top player rankings across key game metrics",
                    icon = Icons.Default.EmojiEvents,
                    accentColor = GoldPrimary,
                    testTag = "leaderboard_nav_card",
                    onClick = { viewModel.navigateTo(GameUiScreen.Leaderboard) }
                )

                DashboardNavigationCard(
                    title = "Card Deckbuilder",
                    subtitle = "Manage active combat deck & card synergy",
                    icon = Icons.Default.Style,
                    accentColor = HeroManaBlue,
                    testTag = "deckbuilder_nav_card",
                    onClick = { viewModel.navigateTo(GameUiScreen.Deckbuilder) }
                )

                DashboardNavigationCard(
                    title = "Equipment & Gear",
                    subtitle = "Equip weapons, armor & magical relics",
                    icon = Icons.Default.Shield,
                    accentColor = ArcaneSecondary,
                    testTag = "equipment_nav_card",
                    onClick = { viewModel.navigateTo(GameUiScreen.Equipment) }
                )
            }
        }
    }
}

@Composable
fun HeroHeaderCard(hero: HeroEntity, onSwitch: () -> Unit, onProfileClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, DarkPurplePrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DarkPurplePrimary.copy(alpha = 0.2f))
                            .border(2.dp, DarkPurplePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = hero.avatarIcon, fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DarkPurplePrimary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = hero.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkPurplePrimary
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = hero.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ElegantTextPrimary
                            )
                        )
                        Text(
                            text = "Lvl ${hero.level} ${hero.classType.name}",
                            style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElegantDarkBorder.copy(alpha = 0.5f))
                        .clickable { onSwitch() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("switch_hero_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = DarkPurplePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Switch",
                            style = MaterialTheme.typography.labelMedium.copy(color = DarkPurplePrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // XP Bar
            val xpMax = hero.level * 100
            val progress = (hero.xp.toFloat() / xpMax.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "XP: ${hero.xp} / $xpMax",
                    style = MaterialTheme.typography.labelSmall.copy(color = ElegantTextMuted)
                )
                Text(
                    text = "Floor Record: ${hero.highestFloor}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ArcaneSecondary, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = DarkPurplePrimary,
                trackColor = ElegantDarkBorder
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Resources Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResourcePill(icon = "💰", label = "Gold", value = "${hero.gold}")
                ResourcePill(icon = "💎", label = "Gems", value = "${hero.gems}")
                ResourcePill(icon = "⚔️", label = "Wins", value = "${hero.wins}")
                ResourcePill(icon = "👑", label = "Score", value = "${hero.totalScore}")
            }
        }
    }
}

@Composable
fun ResourcePill(icon: String, label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElegantDarkBorder.copy(alpha = 0.4f),
        modifier = Modifier.padding(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = ElegantTextMuted))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElegantTextPrimary
                    )
                )
            }
        }
    }
}

@Composable
fun DashboardNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElegantTextPrimary
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                )
            }
        }
    }
}
