package com.example.game

import com.example.data.model.CardEntity

data class Monster(
    val name: String,
    val hp: Int,
    val maxHp: Int,
    val attackPower: Int,
    val shield: Int = 0,
    val iconResName: String = "ic_monster",
    val isBoss: Boolean = false,
    val isElite: Boolean = false,
    val currentIntent: MonsterIntent = MonsterIntent.Attack(attackPower)
)

sealed class MonsterIntent {
    data class Attack(val damage: Int) : MonsterIntent()
    data class Defend(val shieldGain: Int) : MonsterIntent()
    data class Buff(val attackGain: Int) : MonsterIntent()
    data class HeavySmash(val damage: Int) : MonsterIntent()
}

data class CombatState(
    val heroHp: Int,
    val heroMaxHp: Int,
    val heroShield: Int = 0,
    val heroMana: Int = 3,
    val heroMaxMana: Int = 3,
    val monster: Monster,
    val drawPile: List<CardEntity> = emptyList(),
    val handCards: List<CardEntity> = emptyList(),
    val discardPile: List<CardEntity> = emptyList(),
    val turnCount: Int = 1,
    val isPlayerTurn: Boolean = true,
    val isVictory: Boolean = false,
    val isDefeat: Boolean = false,
    val combatLogs: List<String> = emptyList()
)

object MonsterFactory {
    fun createMonsterForFloor(floor: Int, nodeType: String): Monster {
        val hpScale = 1.0 + (floor - 1) * 0.15
        val atkScale = 1.0 + (floor - 1) * 0.10

        return when {
            nodeType == "BOSS" -> Monster(
                name = "Infernus the Ancient Shadow Dragon",
                hp = (180 * hpScale).toInt(),
                maxHp = (180 * hpScale).toInt(),
                attackPower = (22 * atkScale).toInt(),
                shield = 15,
                isBoss = true,
                currentIntent = MonsterIntent.HeavySmash((24 * atkScale).toInt())
            )
            nodeType == "ELITE_BATTLE" -> Monster(
                name = "Doom Knight Commander",
                hp = (90 * hpScale).toInt(),
                maxHp = (90 * hpScale).toInt(),
                attackPower = (14 * atkScale).toInt(),
                shield = 10,
                isElite = true,
                currentIntent = MonsterIntent.Attack((14 * atkScale).toInt())
            )
            else -> {
                val types = listOf("Goblin Skirmisher", "Skeleton Spearman", "Shadow Stalker", "Orc Berserker")
                val selected = types.random()
                val baseHp = when(selected) {
                    "Goblin Skirmisher" -> 35
                    "Skeleton Spearman" -> 45
                    "Shadow Stalker" -> 40
                    else -> 55
                }
                val baseAtk = when(selected) {
                    "Goblin Skirmisher" -> 7
                    "Skeleton Spearman" -> 9
                    "Shadow Stalker" -> 11
                    else -> 12
                }
                Monster(
                    name = selected,
                    hp = (baseHp * hpScale).toInt(),
                    maxHp = (baseHp * hpScale).toInt(),
                    attackPower = (baseAtk * atkScale).toInt(),
                    shield = 0,
                    currentIntent = MonsterIntent.Attack((baseAtk * atkScale).toInt())
                )
            }
        }
    }
}
