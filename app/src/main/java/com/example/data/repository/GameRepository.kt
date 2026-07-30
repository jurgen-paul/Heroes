package com.example.data.repository

import com.example.data.dao.CardDao
import com.example.data.dao.DungeonDao
import com.example.data.dao.GearDao
import com.example.data.dao.HeroDao
import com.example.data.dao.LeaderboardDao
import com.example.data.model.CardEntity
import com.example.data.model.CardRarity
import com.example.data.model.CardType
import com.example.data.model.DungeonRunEntity
import com.example.data.model.GearEntity
import com.example.data.model.GearSlot
import com.example.data.model.HeroClassType
import com.example.data.model.HeroEntity
import com.example.data.model.LeaderboardEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(
    private val heroDao: HeroDao,
    private val cardDao: CardDao,
    private val gearDao: GearDao,
    private val dungeonDao: DungeonDao,
    private val leaderboardDao: LeaderboardDao
) {
    val allHeroes: Flow<List<HeroEntity>> = heroDao.getAllHeroes()
    val topScores: Flow<List<LeaderboardEntity>> = leaderboardDao.getTopScores()
    val topScoresByFloor: Flow<List<LeaderboardEntity>> = leaderboardDao.getTopScoresByFloor()
    val topScoresByBossKills: Flow<List<LeaderboardEntity>> = leaderboardDao.getTopScoresByBossKills()

    fun getHeroById(heroId: String): Flow<HeroEntity?> = heroDao.getHeroById(heroId)
    fun getCardsForHero(heroId: String): Flow<List<CardEntity>> = cardDao.getCardsForHero(heroId)
    fun getDeckCardsForHero(heroId: String): Flow<List<CardEntity>> = cardDao.getDeckCardsForHero(heroId)
    fun getGearForHero(heroId: String): Flow<List<GearEntity>> = gearDao.getGearForHero(heroId)
    fun getActiveRun(heroId: String): Flow<DungeonRunEntity?> = dungeonDao.getActiveRun(heroId)

    suspend fun initializeDefaultDataIfNeeded() {
        val existingHeroes = heroDao.getAllHeroes().firstOrNull() ?: emptyList()
        if (existingHeroes.isNotEmpty()) return

        // Create initial hero classes
        val starterHeroes = listOf(
            HeroEntity(
                id = "hero_knight",
                name = "Aethelgard the Paladin",
                classType = HeroClassType.KNIGHT,
                level = 1,
                hp = 120,
                maxHp = 120,
                mana = 3,
                maxMana = 3,
                attackBonus = 2,
                defenseBonus = 5,
                gold = 200,
                equippedWeaponName = "Iron Vanguard Sword",
                equippedArmorName = "Heavy Plate Armor",
                equippedRelicName = "Shield of Valor"
            ),
            HeroEntity(
                id = "hero_mage",
                name = "Valeria Arcana",
                classType = HeroClassType.MAGE,
                level = 1,
                hp = 85,
                maxHp = 85,
                mana = 4,
                maxMana = 4,
                attackBonus = 6,
                defenseBonus = 1,
                gold = 250,
                equippedWeaponName = "Spellfire Staff",
                equippedArmorName = "Mystic Silk Robe",
                equippedRelicName = "Orb of Eternity"
            ),
            HeroEntity(
                id = "hero_archer",
                name = "Sylvas Swiftshot",
                classType = HeroClassType.ARCHER,
                level = 1,
                hp = 95,
                maxHp = 95,
                mana = 3,
                maxMana = 3,
                attackBonus = 4,
                defenseBonus = 2,
                gold = 180,
                equippedWeaponName = "Falcon Bow",
                equippedArmorName = "Shadow Leather Mail",
                equippedRelicName = "Quiver of Infinite Arrows"
            ),
            HeroEntity(
                id = "hero_necro",
                name = "Mortis Soulweaver",
                classType = HeroClassType.NECROMANCER,
                level = 1,
                hp = 90,
                maxHp = 90,
                mana = 4,
                maxMana = 4,
                attackBonus = 5,
                defenseBonus = 2,
                gold = 220,
                equippedWeaponName = "Bone Scythe",
                equippedArmorName = "Shroud of Doom",
                equippedRelicName = "Skull Pendant"
            ),
            HeroEntity(
                id = "hero_assassin",
                name = "Kael Shadowblade",
                classType = HeroClassType.SHADOW_ASSASSIN,
                level = 1,
                hp = 80,
                maxHp = 80,
                mana = 3,
                maxMana = 3,
                attackBonus = 8,
                defenseBonus = 0,
                gold = 300,
                equippedWeaponName = "Dual Poison Daggers",
                equippedArmorName = "Nightfall Cloak",
                equippedRelicName = "Ring of Shadows"
            )
        )

        starterHeroes.forEach { hero ->
            heroDao.insertHero(hero)
            createStarterCards(hero.id, hero.classType)
            createStarterGear(hero.id, hero.classType)
        }

        // Add rich global leaderboard entries
        val defaultLeaderboard = listOf(
            LeaderboardEntity(
                heroId = "hero_knight",
                heroName = "Aethelgard the Paladin",
                classType = HeroClassType.KNIGHT,
                floorReached = 28,
                totalScore = 14205,
                bossKills = 14,
                victory = true,
                isCurrentUser = true
            ),
            LeaderboardEntity(
                heroName = "Valeria Arcana",
                classType = HeroClassType.MAGE,
                floorReached = 24,
                totalScore = 11400,
                bossKills = 11,
                victory = true
            ),
            LeaderboardEntity(
                heroName = "Sylvas Swiftshot",
                classType = HeroClassType.ARCHER,
                floorReached = 19,
                totalScore = 9800,
                bossKills = 9,
                victory = false
            ),
            LeaderboardEntity(
                heroName = "Kael Shadowblade",
                classType = HeroClassType.SHADOW_ASSASSIN,
                floorReached = 16,
                totalScore = 8500,
                bossKills = 7,
                victory = true
            ),
            LeaderboardEntity(
                heroName = "Mortis Soulweaver",
                classType = HeroClassType.NECROMANCER,
                floorReached = 14,
                totalScore = 7200,
                bossKills = 6,
                victory = false
            ),
            LeaderboardEntity(
                heroName = "Ignis Flamebreaker",
                classType = HeroClassType.MAGE,
                floorReached = 12,
                totalScore = 5900,
                bossKills = 4,
                victory = false
            )
        )

        defaultLeaderboard.forEach { record ->
            leaderboardDao.insertRecord(record)
        }
    }

    private suspend fun createStarterCards(heroId: String, classType: HeroClassType) {
        val cards = mutableListOf<CardEntity>()
        when (classType) {
            HeroClassType.KNIGHT -> {
                repeat(4) { cards.add(CardEntity(heroId = heroId, name = "Shield Bash", cardType = CardType.ATTACK, cost = 1, effectValue = 8, description = "Deal 8 damage and gain 4 Shield.", rarity = CardRarity.COMMON)) }
                repeat(4) { cards.add(CardEntity(heroId = heroId, name = "Iron Guard", cardType = CardType.DEFENSE, cost = 1, effectValue = 12, description = "Gain 12 Shield.", rarity = CardRarity.COMMON)) }
                cards.add(CardEntity(heroId = heroId, name = "Holy Cleave", cardType = CardType.ATTACK, cost = 2, effectValue = 18, description = "Deal 18 Holy Damage.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Divine Light", cardType = CardType.HEAL, cost = 1, effectValue = 15, description = "Restore 15 HP.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Bastion Fortitude", cardType = CardType.BUFF, cost = 2, effectValue = 5, description = "Gain +5 Defense Bonus for the rest of battle.", rarity = CardRarity.EPIC))
            }
            HeroClassType.MAGE -> {
                repeat(4) { cards.add(CardEntity(heroId = heroId, name = "Firebolt", cardType = CardType.ATTACK, cost = 1, effectValue = 12, description = "Deal 12 Elemental Damage.", rarity = CardRarity.COMMON)) }
                repeat(3) { cards.add(CardEntity(heroId = heroId, name = "Frost Barrier", cardType = CardType.DEFENSE, cost = 1, effectValue = 10, description = "Gain 10 Shield.", rarity = CardRarity.COMMON)) }
                cards.add(CardEntity(heroId = heroId, name = "Lightning Storm", cardType = CardType.ATTACK, cost = 2, effectValue = 25, description = "Deal 25 shock damage.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Arcane Recharge", cardType = CardType.SPECIAL, cost = 0, effectValue = 2, description = "Gain +2 Mana this turn.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Meteor Strike", cardType = CardType.SPECIAL, cost = 3, effectValue = 45, description = "Unleash 45 devastation damage!", rarity = CardRarity.LEGENDARY))
            }
            HeroClassType.ARCHER -> {
                repeat(4) { cards.add(CardEntity(heroId = heroId, name = "Quick Shot", cardType = CardType.ATTACK, cost = 1, effectValue = 10, description = "Deal 10 Pierce damage.", rarity = CardRarity.COMMON)) }
                repeat(3) { cards.add(CardEntity(heroId = heroId, name = "Evasive Roll", cardType = CardType.DEFENSE, cost = 1, effectValue = 10, description = "Gain 10 Shield.", rarity = CardRarity.COMMON)) }
                cards.add(CardEntity(heroId = heroId, name = "Volley", cardType = CardType.ATTACK, cost = 2, effectValue = 20, description = "Fire a stream dealing 20 damage.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Focus Aim", cardType = CardType.BUFF, cost = 1, effectValue = 6, description = "+6 Attack Bonus next 2 turns.", rarity = CardRarity.RARE))
            }
            HeroClassType.NECROMANCER -> {
                repeat(3) { cards.add(CardEntity(heroId = heroId, name = "Soul Drain", cardType = CardType.ATTACK, cost = 1, effectValue = 9, description = "Deal 9 damage and heal 4 HP.", rarity = CardRarity.COMMON)) }
                repeat(3) { cards.add(CardEntity(heroId = heroId, name = "Bone Wall", cardType = CardType.DEFENSE, cost = 1, effectValue = 11, description = "Gain 11 Shield.", rarity = CardRarity.COMMON)) }
                cards.add(CardEntity(heroId = heroId, name = "Summon Skeleton", cardType = CardType.SPECIAL, cost = 2, effectValue = 15, description = "Summon minion dealing 15 damage.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Curse of Doom", cardType = CardType.BUFF, cost = 2, effectValue = 8, description = "Apply 8 poison tick.", rarity = CardRarity.EPIC))
            }
            HeroClassType.SHADOW_ASSASSIN -> {
                repeat(4) { cards.add(CardEntity(heroId = heroId, name = "Dagger Strike", cardType = CardType.ATTACK, cost = 1, effectValue = 14, description = "Deal 14 swift physical damage.", rarity = CardRarity.COMMON)) }
                repeat(3) { cards.add(CardEntity(heroId = heroId, name = "Smoke Bomb", cardType = CardType.DEFENSE, cost = 1, effectValue = 12, description = "Gain 12 Stealth Shield.", rarity = CardRarity.COMMON)) }
                cards.add(CardEntity(heroId = heroId, name = "Backstab", cardType = CardType.ATTACK, cost = 2, effectValue = 28, description = "Deal 28 critical assassin damage.", rarity = CardRarity.RARE))
                cards.add(CardEntity(heroId = heroId, name = "Shadow Step", cardType = CardType.SPECIAL, cost = 0, effectValue = 1, description = "Draw 2 cards and gain 1 Mana.", rarity = CardRarity.EPIC))
            }
        }
        cardDao.insertCards(cards)
    }

    private suspend fun createStarterGear(heroId: String, classType: HeroClassType) {
        val gears = listOf(
            GearEntity(
                heroId = heroId,
                name = when(classType) {
                    HeroClassType.KNIGHT -> "Iron Vanguard Sword"
                    HeroClassType.MAGE -> "Spellfire Staff"
                    HeroClassType.ARCHER -> "Falcon Bow"
                    HeroClassType.NECROMANCER -> "Bone Scythe"
                    HeroClassType.SHADOW_ASSASSIN -> "Dual Poison Daggers"
                },
                slot = GearSlot.WEAPON,
                statBonusType = "ATTACK",
                statBonusValue = 5,
                rarity = CardRarity.RARE,
                description = "+5 Attack Power",
                isEquipped = true
            ),
            GearEntity(
                heroId = heroId,
                name = when(classType) {
                    HeroClassType.KNIGHT -> "Heavy Plate Armor"
                    HeroClassType.MAGE -> "Mystic Silk Robe"
                    HeroClassType.ARCHER -> "Shadow Leather Mail"
                    HeroClassType.NECROMANCER -> "Shroud of Doom"
                    HeroClassType.SHADOW_ASSASSIN -> "Nightfall Cloak"
                },
                slot = GearSlot.ARMOR,
                statBonusType = "DEFENSE",
                statBonusValue = 6,
                rarity = CardRarity.RARE,
                description = "+6 Base Armor Shield",
                isEquipped = true
            ),
            GearEntity(
                heroId = heroId,
                name = "Crown of the Hero",
                slot = GearSlot.RELIC,
                statBonusType = "MAX_HP",
                statBonusValue = 25,
                rarity = CardRarity.EPIC,
                description = "+25 Max HP Limit",
                isEquipped = false
            ),
            GearEntity(
                heroId = heroId,
                name = "Amulet of Arcane Energy",
                slot = GearSlot.RING,
                statBonusType = "MAX_MANA",
                statBonusValue = 1,
                rarity = CardRarity.LEGENDARY,
                description = "+1 Max Turn Mana",
                isEquipped = false
            )
        )
        gearDao.insertGears(gears)
    }

    suspend fun updateHero(hero: HeroEntity) = heroDao.updateHero(hero)
    suspend fun insertCard(card: CardEntity) = cardDao.insertCard(card)
    suspend fun updateCard(card: CardEntity) = cardDao.updateCard(card)
    suspend fun deleteCard(cardId: Long) = cardDao.deleteCard(cardId)
    suspend fun insertGear(gear: GearEntity) = gearDao.insertGear(gear)
    suspend fun updateGear(gear: GearEntity) = gearDao.updateGear(gear)
    suspend fun deleteGear(gearId: Long) = gearDao.deleteGear(gearId)
    suspend fun saveDungeonRun(run: DungeonRunEntity) = dungeonDao.saveRun(run)
    suspend fun updateDungeonRun(run: DungeonRunEntity) = dungeonDao.updateRun(run)
    suspend fun addLeaderboardRecord(record: LeaderboardEntity) = leaderboardDao.insertRecord(record)
}
