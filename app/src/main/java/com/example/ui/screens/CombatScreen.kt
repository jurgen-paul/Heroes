package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CardEntity
import com.example.data.model.CardRarity
import com.example.data.model.CardType
import com.example.game.CombatState
import com.example.game.MonsterIntent
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.EpicGold
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.theme.HeroManaBlue
import com.example.ui.theme.LegendaryPurple
import com.example.ui.theme.RareCyan
import com.example.ui.theme.RubyTertiary
import com.example.ui.theme.ShieldGray
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun CombatScreen(viewModel: GameViewModel) {
    val combatState by viewModel.combatState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        combatState?.let { state ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Monster Display Header
                    MonsterCombatCard(state = state)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Hero Combat Header
                    HeroCombatHeader(state = state)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Combat Log Drawer
                    CombatLogBox(logs = state.combatLogs)

                    Spacer(modifier = Modifier.weight(1f))

                    // Player Action Cards Hand
                    Text(
                        text = "YOUR ACTION HAND (MANA: ${state.heroMana}/${state.heroMaxMana})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = HeroManaBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.handCards) { card ->
                            CombatActionCardItem(
                                card = card,
                                canAfford = state.heroMana >= card.cost,
                                onPlay = { viewModel.playCard(card) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // End Turn Button
                    Button(
                        onClick = { viewModel.endTurn() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("end_turn_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RubyTertiary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = state.isPlayerTurn && !state.isVictory && !state.isDefeat
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "END TURN (MONSTER ACTION)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }

                // Victory / Defeat Modal Overlay
                if (state.isVictory || state.isDefeat) {
                    CombatOutcomeOverlay(
                        isVictory = state.isVictory,
                        monsterName = state.monster.name,
                        onContinue = {
                            if (state.isVictory) {
                                viewModel.completeNodeAndReturnToMap()
                            } else {
                                viewModel.navigateTo(GameUiScreen.Dashboard)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MonsterCombatCard(state: CombatState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (state.monster.isBoss) 2.dp else 1.dp,
                if (state.monster.isBoss) RubyTertiary else GoldPrimary.copy(alpha = 0.4f),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RubyTertiary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsKabaddi,
                            contentDescription = null,
                            tint = RubyTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = state.monster.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = if (state.monster.isBoss) "🔥 BOSS ENCOUNTER" else "MONSTER",
                            style = MaterialTheme.typography.labelSmall.copy(color = RubyTertiary)
                        )
                    }
                }

                // Intent Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RubyTertiary.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (val intent = state.monster.currentIntent) {
                                is MonsterIntent.Attack -> "⚔️ Attacking ${intent.damage}"
                                is MonsterIntent.HeavySmash -> "💥 Heavy Smash ${intent.damage}"
                                is MonsterIntent.Defend -> "🛡️ Shielding ${intent.shieldGain}"
                                is MonsterIntent.Buff -> "⚡ Buffing +${intent.attackGain}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = RubyTertiary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Monster HP Bar
            val monsterHpProgress = (state.monster.hp.toFloat() / state.monster.maxHp.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "HP: ${state.monster.hp} / ${state.monster.maxHp}",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray)
                )
                if (state.monster.shield > 0) {
                    Text(
                        text = "🛡️ Shield: ${state.monster.shield}",
                        style = MaterialTheme.typography.labelSmall.copy(color = ShieldGray)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { monsterHpProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = RubyTertiary,
                trackColor = Color.DarkGray
            )
        }
    }
}

@Composable
fun HeroCombatHeader(state: CombatState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🛡️ Hero Shield: ${state.heroShield}", style = MaterialTheme.typography.bodySmall.copy(color = ShieldGray, fontWeight = FontWeight.Bold))
                }

                // Mana Orbs
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(state.heroMaxMana) { i ->
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (i < state.heroMana) HeroManaBlue else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mana ${state.heroMana}/${state.heroMaxMana}",
                        style = MaterialTheme.typography.bodySmall.copy(color = HeroManaBlue, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val heroHpProgress = (state.heroHp.toFloat() / state.heroMaxHp.toFloat()).coerceIn(0f, 1f)
            Text(
                text = "HERO HP: ${state.heroHp} / ${state.heroMaxHp}",
                style = MaterialTheme.typography.labelSmall.copy(color = HeroHealthGreen)
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { heroHpProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = HeroHealthGreen,
                trackColor = Color.DarkGray
            )
        }
    }
}

@Composable
fun CombatLogBox(logs: List<String>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            logs.takeLast(6).forEach { log ->
                Text(
                    text = "• $log",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (log.contains("VICTORY")) GoldPrimary else if (log.contains("DEFEAT")) RubyTertiary else Color.LightGray
                    )
                )
            }
        }
    }
}

@Composable
fun CombatActionCardItem(
    card: CardEntity,
    canAfford: Boolean,
    onPlay: () -> Unit
) {
    val rarityColor = when (card.rarity) {
        CardRarity.COMMON -> ShieldGray
        CardRarity.RARE -> RareCyan
        CardRarity.EPIC -> EpicGold
        CardRarity.LEGENDARY -> LegendaryPurple
    }

    Card(
        modifier = Modifier
            .width(135.dp)
            .height(180.dp)
            .border(2.dp, if (canAfford) rarityColor else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .clickable(enabled = canAfford) { onPlay() }
            .testTag("play_card_${card.name.replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford) DarkAbyssSurface else DarkAbyssBackground.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mana Cost Pill
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(HeroManaBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${card.cost}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Text(
                    text = card.cardType.name,
                    style = MaterialTheme.typography.labelSmall.copy(color = rarityColor)
                )
            }

            Text(
                text = card.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Text(
                text = card.description,
                style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray, fontSize = 10.sp)
            )

            Button(
                onClick = { onPlay() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(containerColor = rarityColor)
            ) {
                Text(text = "PLAY", style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun CombatOutcomeOverlay(
    isVictory: Boolean,
    monsterName: String,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkAbyssSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (isVictory) Icons.Default.EmojiEvents else Icons.Default.SportsKabaddi,
                    contentDescription = null,
                    tint = if (isVictory) GoldPrimary else RubyTertiary,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isVictory) "VICTORY!" else "DEFEATED",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isVictory) GoldPrimary else RubyTertiary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isVictory) "$monsterName was vanquished! Claim your loot and advance." else "You fell in battle against $monsterName. Prepare to rise again!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.LightGray)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("combat_continue_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVictory) GoldPrimary else RubyTertiary
                    )
                ) {
                    Text(
                        text = if (isVictory) "CLAIM LOOT & CONTINUE" else "RETURN TO DASHBOARD",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                }
            }
        }
    }
}
