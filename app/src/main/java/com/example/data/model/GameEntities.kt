package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HeroClassType {
    KNIGHT,
    MAGE,
    ARCHER,
    NECROMANCER,
    SHADOW_ASSASSIN
}

enum class CardType {
    ATTACK,
    DEFENSE,
    HEAL,
    BUFF,
    SPECIAL
}

enum class CardRarity {
    COMMON,
    RARE,
    EPIC,
    LEGENDARY
}

enum class GearSlot {
    WEAPON,
    ARMOR,
    RELIC,
    RING
}

enum class NodeType {
    BATTLE,
    ELITE_BATTLE,
    MERCHANT,
    SANCTUARY,
    MYSTERY,
    BOSS
}

@Entity(tableName = "heroes")
data class HeroEntity(
    @PrimaryKey val id: String,
    val name: String,
    val classType: HeroClassType,
    val level: Int = 1,
    val xp: Int = 0,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val mana: Int = 3,
    val maxMana: Int = 3,
    val attackBonus: Int = 0,
    val defenseBonus: Int = 0,
    val gold: Int = 150,
    val gems: Int = 10,
    val wins: Int = 0,
    val losses: Int = 0,
    val highestFloor: Int = 1,
    val equippedWeaponName: String = "Starter Blade",
    val equippedArmorName: String = "Leather Vest",
    val equippedRelicName: String = "Novice Amulet",
    val title: String = "The Eternal Vanguard",
    val avatarIcon: String = "🛡️",
    val avatarFrame: String = "Gold Honor",
    val playTimeMinutes: Int = 145,
    val bossKills: Int = 3,
    val dungeonsCleared: Int = 4,
    val totalScore: Int = 1250
)

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heroId: String,
    val name: String,
    val cardType: CardType,
    val cost: Int,
    val effectValue: Int,
    val description: String,
    val rarity: CardRarity,
    val cardLevel: Int = 1,
    val isInDeck: Boolean = true
)

@Entity(tableName = "gears")
data class GearEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heroId: String,
    val name: String,
    val slot: GearSlot,
    val statBonusType: String, // e.g. "ATTACK", "DEFENSE", "MAX_HP", "MAX_MANA"
    val statBonusValue: Int,
    val rarity: CardRarity,
    val description: String,
    val isEquipped: Boolean = false
)

@Entity(tableName = "dungeon_runs")
data class DungeonRunEntity(
    @PrimaryKey val runId: String,
    val heroId: String,
    val currentFloor: Int = 1,
    val currentNodeIndex: Int = 0,
    val currentHp: Int,
    val maxHp: Int,
    val score: Int = 0,
    val runStatus: String = "ACTIVE" // "ACTIVE", "VICTORY", "DEFEATED"
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heroId: String = "",
    val heroName: String,
    val classType: HeroClassType,
    val floorReached: Int,
    val totalScore: Int,
    val bossKills: Int = 0,
    val victory: Boolean,
    val isCurrentUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean,
    val currentProgress: Int,
    val maxProgress: Int,
    val rewardGems: Int
)

