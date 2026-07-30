package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AchievementItem
import com.example.data.model.HeroEntity
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkPurpleContainerActive
import com.example.ui.theme.DarkPurplePrimary
import com.example.ui.theme.ElegantDarkBackground
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantTextMuted
import com.example.ui.theme.ElegantTextPrimary
import com.example.ui.theme.ElegantTextSecondary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.theme.HeroManaBlue
import com.example.ui.theme.RubyTertiary
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(viewModel: GameViewModel) {
    val currentHero by viewModel.currentHero.collectAsState()
    val achievements = remember(currentHero) { viewModel.getAchievementsForHero() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Stats, 1: Customize, 2: Achievements

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ElegantDarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameUiScreen.Dashboard) },
                    modifier = Modifier.testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkPurplePrimary
                    )
                }

                Text(
                    text = "PLAYER PROFILE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElegantTextPrimary,
                        letterSpacing = 1.sp
                    )
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkPurplePrimary.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkPurplePrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = DarkPurplePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lvl ${currentHero?.level ?: 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkPurplePrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Header Banner
            currentHero?.let { hero ->
                HeroProfileHeaderCard(hero = hero, onCustomizeClick = { selectedTab = 1 })
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ElegantDarkSurface,
                contentColor = DarkPurplePrimary,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = DarkPurplePrimary
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("STATISTICS", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("profile_tab_stats")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("AVATAR", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("profile_tab_customize")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("ACHIEVEMENTS", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("profile_tab_achievements")
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (selectedTab) {
                0 -> currentHero?.let { StatisticsSection(hero = it) }
                1 -> currentHero?.let { CustomizeAvatarSection(hero = it, viewModel = viewModel) }
                2 -> AchievementsSection(achievements = achievements)
            }
        }
    }
}

@Composable
fun HeroProfileHeaderCard(hero: HeroEntity, onCustomizeClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, DarkPurplePrimary.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with Frame
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(DarkPurplePrimary.copy(alpha = 0.2f))
                        .border(2.5.dp, DarkPurplePrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = hero.avatarIcon, fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DarkPurplePrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = hero.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkPurplePrimary,
                                letterSpacing = 0.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = hero.name,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ElegantTextPrimary
                        )
                    )

                    Text(
                        text = "${hero.classType.name} • Frame: ${hero.avatarFrame}",
                        style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                    )
                }

                IconButton(
                    onClick = onCustomizeClick,
                    modifier = Modifier.testTag("edit_avatar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Avatar",
                        tint = DarkPurplePrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level XP Progress
            val xpMax = hero.level * 100
            val progress = (hero.xp.toFloat() / xpMax.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LEVEL ${hero.level} PROGRESS",
                    style = MaterialTheme.typography.labelSmall.copy(color = ElegantTextMuted, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${hero.xp} / $xpMax XP",
                    style = MaterialTheme.typography.labelSmall.copy(color = DarkPurplePrimary, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = DarkPurplePrimary,
                trackColor = ElegantDarkBorder
            )
        }
    }
}

@Composable
fun StatisticsSection(hero: HeroEntity) {
    val totalGames = hero.wins + hero.losses
    val winRate = if (totalGames > 0) (hero.wins.toFloat() / totalGames.toFloat() * 100).toInt() else 0
    val hours = hero.playTimeMinutes / 60
    val mins = hero.playTimeMinutes % 60

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "CAREER PERFORMANCE",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ElegantTextMuted
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Total Score",
                value = "${hero.totalScore} PTS",
                icon = Icons.Default.EmojiEvents,
                color = GoldPrimary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Win Rate",
                value = "$winRate%",
                icon = Icons.Default.Star,
                color = HeroHealthGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Highest Floor",
                value = "Floor ${hero.highestFloor}",
                icon = Icons.Default.MilitaryTech,
                color = ArcaneSecondary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Boss Kills",
                value = "${hero.bossKills} Slain",
                icon = Icons.Default.Shield,
                color = RubyTertiary,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Play Time",
                value = "${hours}h ${mins}m",
                icon = Icons.Default.Schedule,
                color = DarkPurplePrimary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Dungeons Cleared",
                value = "${hero.dungeonsCleared} Cleared",
                icon = Icons.Default.CheckCircle,
                color = HeroHealthGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.labelSmall.copy(color = ElegantTextMuted))
                Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextPrimary))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeAvatarSection(hero: HeroEntity, viewModel: GameViewModel) {
    val icons = listOf("🛡️", "🧙‍♂️", "🏹", "💀", "🗡️", "👑", "🔥", "⚡")
    val frames = listOf("Gold Honor", "Arcane Glow", "Obsidian Shield", "Dragon Flame", "Emerald Rune")
    val titles = listOf(
        "The Eternal Vanguard",
        "Grand Archmage",
        "Shadow Stalker",
        "Dungeon Conqueror",
        "Slayer of Dragons",
        "Legendary Titan"
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "CHOOSE AVATAR ICON",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextMuted)
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(icons) { icon ->
                val isSelected = hero.avatarIcon == icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) DarkPurplePrimary.copy(alpha = 0.3f) else ElegantDarkSurface)
                        .border(2.dp, if (isSelected) DarkPurplePrimary else ElegantDarkBorder, CircleShape)
                        .clickable { viewModel.updateAvatarIcon(icon) }
                        .testTag("avatar_icon_$icon"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 28.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "CHOOSE AVATAR FRAME",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextMuted)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            frames.forEach { frame ->
                val isSelected = hero.avatarFrame == frame
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.updateAvatarFrame(frame) },
                    label = { Text(frame, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DarkPurplePrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = ElegantDarkSurface,
                        labelColor = ElegantTextPrimary
                    ),
                    modifier = Modifier.testTag("frame_${frame.replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "CHOOSE HERO TITLE",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextMuted)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            titles.forEach { title ->
                val isSelected = hero.title == title
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (isSelected) DarkPurplePrimary else ElegantDarkBorder, RoundedCornerShape(12.dp))
                        .clickable { viewModel.updateHeroTitle(title) }
                        .testTag("title_${title.replace(" ", "_")}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DarkPurplePrimary.copy(alpha = 0.2f) else ElegantDarkSurface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkPurplePrimary else ElegantTextPrimary
                            )
                        )
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = DarkPurplePrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsSection(achievements: List<AchievementItem>) {
    val unlockedCount = achievements.count { it.isUnlocked }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EARNED ACHIEVEMENTS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextMuted)
            )
            Text(
                text = "$unlockedCount / ${achievements.size} Unlocked",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkPurplePrimary)
            )
        }

        achievements.forEach { achievement ->
            AchievementCardItem(achievement = achievement)
        }
    }
}

@Composable
fun AchievementCardItem(achievement: AchievementItem) {
    val progressRatio = (achievement.currentProgress.toFloat() / achievement.maxProgress.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (achievement.isUnlocked) HeroHealthGreen.copy(alpha = 0.6f) else ElegantDarkBorder,
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.isUnlocked) ElegantDarkSurface else ElegantDarkSurface.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (achievement.isUnlocked) HeroHealthGreen.copy(alpha = 0.2f) else ElegantDarkBorder),
                contentAlignment = Alignment.Center
            ) {
                Text(text = achievement.icon, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (achievement.isUnlocked) ElegantTextPrimary else ElegantTextMuted
                        )
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (achievement.isUnlocked) HeroHealthGreen.copy(alpha = 0.2f) else ElegantDarkBorder
                    ) {
                        Text(
                            text = if (achievement.isUnlocked) "UNLOCKED" else "${achievement.currentProgress}/${achievement.maxProgress}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (achievement.isUnlocked) HeroHealthGreen else ElegantTextMuted
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (achievement.isUnlocked) HeroHealthGreen else DarkPurplePrimary,
                    trackColor = ElegantDarkBorder
                )
            }
        }
    }
}
