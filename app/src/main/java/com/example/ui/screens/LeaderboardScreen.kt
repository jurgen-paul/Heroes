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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.model.LeaderboardEntity
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkPurplePrimary
import com.example.ui.theme.ElegantDarkBackground
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantTextMuted
import com.example.ui.theme.ElegantTextPrimary
import com.example.ui.theme.ElegantTextSecondary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.theme.RubyTertiary
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.LeaderboardMetric

@Composable
fun LeaderboardScreen(viewModel: GameViewModel) {
    val selectedMetric by viewModel.selectedLeaderboardMetric.collectAsState()
    val currentHero by viewModel.currentHero.collectAsState()

    val leaderboardList by when (selectedMetric) {
        LeaderboardMetric.TOTAL_SCORE -> viewModel.topScores.collectAsState()
        LeaderboardMetric.HIGHEST_FLOOR -> viewModel.topScoresByFloor.collectAsState()
        LeaderboardMetric.BOSS_KILLS -> viewModel.topScoresByBossKills.collectAsState()
    }

    // Find current user's rank
    val userIndex = leaderboardList.indexOfFirst { it.isCurrentUser || (currentHero != null && it.heroName == currentHero?.name) }
    val userRank = if (userIndex >= 0) userIndex + 1 else 1
    val userRecord = if (userIndex >= 0) leaderboardList[userIndex] else null

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ElegantDarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameUiScreen.Dashboard) },
                    modifier = Modifier.testTag("leaderboard_back_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkPurplePrimary)
                }

                Text(
                    text = "HALL OF HEROES",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElegantTextPrimary,
                        letterSpacing = 1.sp
                    )
                )

                Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = GoldPrimary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // User Ranking Summary Card
            UserRankingCard(
                userRank = userRank,
                totalPlayers = leaderboardList.size.coerceAtLeast(10),
                userRecord = userRecord,
                currentHeroName = currentHero?.name ?: "Current Hero"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Metric Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedMetric == LeaderboardMetric.TOTAL_SCORE,
                    onClick = { viewModel.setLeaderboardMetric(LeaderboardMetric.TOTAL_SCORE) },
                    label = { Text("SCORE", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DarkPurplePrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = ElegantDarkSurface,
                        labelColor = ElegantTextPrimary
                    ),
                    modifier = Modifier.testTag("metric_chip_score")
                )

                FilterChip(
                    selected = selectedMetric == LeaderboardMetric.HIGHEST_FLOOR,
                    onClick = { viewModel.setLeaderboardMetric(LeaderboardMetric.HIGHEST_FLOOR) },
                    label = { Text("TOP FLOOR", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.MilitaryTech, null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DarkPurplePrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = ElegantDarkSurface,
                        labelColor = ElegantTextPrimary
                    ),
                    modifier = Modifier.testTag("metric_chip_floor")
                )

                FilterChip(
                    selected = selectedMetric == LeaderboardMetric.BOSS_KILLS,
                    onClick = { viewModel.setLeaderboardMetric(LeaderboardMetric.BOSS_KILLS) },
                    label = { Text("BOSS KILLS", fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Default.Shield, null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DarkPurplePrimary,
                        selectedLabelColor = Color.Black,
                        containerColor = ElegantDarkSurface,
                        labelColor = ElegantTextPrimary
                    ),
                    modifier = Modifier.testTag("metric_chip_boss")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Leaderboard List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(leaderboardList) { index, record ->
                    val isCurrent = record.isCurrentUser || (currentHero != null && record.heroName == currentHero?.name)
                    LeaderboardRow(index = index + 1, record = record, isCurrentUser = isCurrent, selectedMetric = selectedMetric)
                }
            }
        }
    }
}

@Composable
fun UserRankingCard(userRank: Int, totalPlayers: Int, userRecord: LeaderboardEntity?, currentHeroName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, DarkPurplePrimary, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkPurplePrimary.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DarkPurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.PersonPin, contentDescription = null, tint = Color.Black, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "YOUR GLOBAL RANK",
                        style = MaterialTheme.typography.labelSmall.copy(color = DarkPurplePrimary, fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = currentHeroName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ElegantTextPrimary)
                    )
                    Text(
                        text = "Floor ${userRecord?.floorReached ?: 1} • Bosses: ${userRecord?.bossKills ?: 0}",
                        style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "#$userRank",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = GoldPrimary)
                )
                Text(
                    text = "${userRecord?.totalScore ?: 0} PTS",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkPurplePrimary)
                )
            }
        }
    }
}

@Composable
fun LeaderboardRow(index: Int, record: LeaderboardEntity, isCurrentUser: Boolean, selectedMetric: LeaderboardMetric) {
    val rankBadge = when (index) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "#$index"
    }

    val borderColor = when {
        isCurrentUser -> DarkPurplePrimary
        index == 1 -> GoldPrimary
        index == 2 -> Color(0xFFC0C0C0)
        index == 3 -> Color(0xFFCD7F32)
        else -> ElegantDarkBorder
    }

    val containerBg = when {
        isCurrentUser -> DarkPurplePrimary.copy(alpha = 0.2f)
        else -> ElegantDarkSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.width(42.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = rankBadge,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (index <= 3) Color.Unspecified else DarkPurplePrimary
                        )
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = record.heroName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrentUser) DarkPurplePrimary else ElegantTextPrimary
                            )
                        )
                        if (isCurrentUser) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = DarkPurplePrimary
                            ) {
                                Text(
                                    text = "YOU",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${record.classType.name} • Floor ${record.floorReached} • Bosses: ${record.bossKills}",
                        style = MaterialTheme.typography.bodySmall.copy(color = ElegantTextSecondary)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val primaryMetricVal = when (selectedMetric) {
                    LeaderboardMetric.TOTAL_SCORE -> "${record.totalScore} PTS"
                    LeaderboardMetric.HIGHEST_FLOOR -> "Floor ${record.floorReached}"
                    LeaderboardMetric.BOSS_KILLS -> "${record.bossKills} Boss Kills"
                }

                Text(
                    text = primaryMetricVal,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldPrimary
                    )
                )

                Text(
                    text = if (record.victory) "VICTORIOUS" else "FELL IN DUNGEON",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (record.victory) HeroHealthGreen else RubyTertiary
                    )
                )
            }
        }
    }
}
