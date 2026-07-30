package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GameDatabase
import com.example.data.model.CardEntity
import com.example.data.model.CardRarity
import com.example.data.model.CardType
import com.example.data.model.DungeonRunEntity
import com.example.data.model.GearEntity
import com.example.data.model.HeroClassType
import com.example.data.model.HeroEntity
import com.example.data.model.LeaderboardEntity
import com.example.data.model.NodeType
import com.example.data.repository.GameRepository
import com.example.game.CombatState
import com.example.game.DungeonMapGenerator
import com.example.game.DungeonMapNode
import com.example.game.MonsterFactory
import com.example.game.MonsterIntent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LeaderboardMetric {
    TOTAL_SCORE,
    HIGHEST_FLOOR,
    BOSS_KILLS
}

sealed class GameUiScreen {
    object HeroSelect : GameUiScreen()
    object Dashboard : GameUiScreen()
    object Profile : GameUiScreen()
    object DungeonMap : GameUiScreen()
    object Combat : GameUiScreen()
    object MerchantShop : GameUiScreen()
    object Sanctuary : GameUiScreen()
    object MysteryEvent : GameUiScreen()
    object Deckbuilder : GameUiScreen()
    object Equipment : GameUiScreen()
    object Leaderboard : GameUiScreen()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = GameDatabase.getDatabase(application)
    private val repository = GameRepository(
        heroDao = database.heroDao(),
        cardDao = database.cardDao(),
        gearDao = database.gearDao(),
        dungeonDao = database.dungeonDao(),
        leaderboardDao = database.leaderboardDao()
    )

    private val _selectedHeroId = MutableStateFlow<String>("hero_knight")
    val selectedHeroId: StateFlow<String> = _selectedHeroId.asStateFlow()

    private val _currentScreen = MutableStateFlow<GameUiScreen>(GameUiScreen.HeroSelect)
    val currentScreen: StateFlow<GameUiScreen> = _currentScreen.asStateFlow()

    private val _currentHero = MutableStateFlow<HeroEntity?>(null)
    val currentHero: StateFlow<HeroEntity?> = _currentHero.asStateFlow()

    private val _heroCards = MutableStateFlow<List<CardEntity>>(emptyList())
    val heroCards: StateFlow<List<CardEntity>> = _heroCards.asStateFlow()

    private val _heroGear = MutableStateFlow<List<GearEntity>>(emptyList())
    val heroGear: StateFlow<List<GearEntity>> = _heroGear.asStateFlow()

    val heroes: StateFlow<List<HeroEntity>> = repository.allHeroes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heroCollectionUiState: StateFlow<HeroCollectionUiState> = combine(repository.allHeroes, _selectedHeroId) { heroList, selectedId ->
        val selected = heroList.find { it.id == selectedId } ?: heroList.firstOrNull()
        HeroCollectionUiState(
            heroes = heroList,
            filteredHeroes = heroList,
            selectedHero = selected,
            totalUnlocked = heroList.size,
            maxHeroLevel = heroList.maxOfOrNull { it.level } ?: 1
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HeroCollectionUiState())

    val deckListUiState: StateFlow<DeckListUiState> = combine(_heroCards, _selectedHeroId) { cards, heroId ->
        val deckCards = cards.filter { it.isInDeck }
        val avgMana = if (deckCards.isNotEmpty()) deckCards.map { it.cost }.average().toFloat() else 0f
        DeckListUiState(
            heroId = heroId,
            deckCards = deckCards,
            allCollectedCards = cards,
            filteredDeckCards = deckCards,
            averageManaCost = avgMana,
            deckSize = deckCards.size,
            isDeckValid = deckCards.size >= 4
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeckListUiState())

    fun toggleCardInDeck(card: CardEntity) {
        viewModelScope.launch {
            repository.updateCard(card.copy(isInDeck = !card.isInDeck))
        }
    }

    val topScores: StateFlow<List<LeaderboardEntity>> = repository.topScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topScoresByFloor: StateFlow<List<LeaderboardEntity>> = repository.topScoresByFloor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topScoresByBossKills: StateFlow<List<LeaderboardEntity>> = repository.topScoresByBossKills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedLeaderboardMetric = MutableStateFlow(LeaderboardMetric.TOTAL_SCORE)
    val selectedLeaderboardMetric: StateFlow<LeaderboardMetric> = _selectedLeaderboardMetric.asStateFlow()

    fun setLeaderboardMetric(metric: LeaderboardMetric) {
        _selectedLeaderboardMetric.value = metric
    }

    private val _combatState = MutableStateFlow<CombatState?>(null)
    val combatState: StateFlow<CombatState?> = _combatState.asStateFlow()

    private val _dungeonNodes = MutableStateFlow<List<DungeonMapNode>>(emptyList())
    val dungeonNodes: StateFlow<List<DungeonMapNode>> = _dungeonNodes.asStateFlow()

    private val _currentFloor = MutableStateFlow<Int>(1)
    val currentFloor: StateFlow<Int> = _currentFloor.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
            selectHero("hero_knight")
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectHero(heroId: String) {
        _selectedHeroId.value = heroId
        viewModelScope.launch {
            repository.getHeroById(heroId).collect { hero ->
                _currentHero.value = hero
            }
        }
        viewModelScope.launch {
            repository.getCardsForHero(heroId).collect { cards ->
                _heroCards.value = cards
            }
        }
        viewModelScope.launch {
            repository.getGearForHero(heroId).collect { gear ->
                _heroGear.value = gear
            }
        }
    }

    fun navigateTo(screen: GameUiScreen) {
        _currentScreen.value = screen
    }

    fun startNewDungeonRun() {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            _currentFloor.value = 1
            val nodes = DungeonMapGenerator.generateFloorNodes(1)
            _dungeonNodes.value = nodes

            val run = DungeonRunEntity(
                runId = "run_${System.currentTimeMillis()}",
                heroId = hero.id,
                currentFloor = 1,
                currentNodeIndex = 0,
                currentHp = hero.hp,
                maxHp = hero.maxHp
            )
            repository.saveDungeonRun(run)
            _currentScreen.value = GameUiScreen.DungeonMap
        }
    }

    fun enterMapNode(node: DungeonMapNode) {
        val hero = _currentHero.value ?: return
        val currentDeck = _heroCards.value.filter { it.isInDeck }

        when (node.nodeType) {
            NodeType.BATTLE, NodeType.ELITE_BATTLE, NodeType.BOSS -> {
                val monster = MonsterFactory.createMonsterForFloor(_currentFloor.value, node.nodeType.name)
                val shuffledDeck = currentDeck.shuffled()
                val hand = shuffledDeck.take(4)
                val drawPile = shuffledDeck.drop(4)

                _combatState.value = CombatState(
                    heroHp = hero.hp,
                    heroMaxHp = hero.maxHp,
                    heroShield = hero.defenseBonus,
                    heroMana = hero.mana,
                    heroMaxMana = hero.maxMana,
                    monster = monster,
                    drawPile = drawPile,
                    handCards = hand,
                    discardPile = emptyList(),
                    combatLogs = listOf("Encountered ${monster.name}! Prepare for battle!")
                )
                _currentScreen.value = GameUiScreen.Combat
            }
            NodeType.MERCHANT -> _currentScreen.value = GameUiScreen.MerchantShop
            NodeType.SANCTUARY -> _currentScreen.value = GameUiScreen.Sanctuary
            NodeType.MYSTERY -> _currentScreen.value = GameUiScreen.MysteryEvent
        }
    }

    fun playCard(card: CardEntity) {
        val state = _combatState.value ?: return
        if (!state.isPlayerTurn || state.isVictory || state.isDefeat) return
        if (state.heroMana < card.cost) {
            _toastMessage.value = "Not enough Mana to play ${card.name}!"
            return
        }

        var newHeroHp = state.heroHp
        var newHeroShield = state.heroShield
        var newMana = state.heroMana - card.cost
        var monsterHp = state.monster.hp
        var monsterShield = state.monster.shield
        val hero = _currentHero.value
        val atkBonus = hero?.attackBonus ?: 0

        val logs = state.combatLogs.toMutableList()

        when (card.cardType) {
            CardType.ATTACK -> {
                val totalDamage = card.effectValue + atkBonus
                if (monsterShield > 0) {
                    if (monsterShield >= totalDamage) {
                        monsterShield -= totalDamage
                    } else {
                        val remaining = totalDamage - monsterShield
                        monsterShield = 0
                        monsterHp = (monsterHp - remaining).coerceAtLeast(0)
                    }
                } else {
                    monsterHp = (monsterHp - totalDamage).coerceAtLeast(0)
                }
                logs.add("Hero played ${card.name} for $totalDamage damage!")
            }
            CardType.DEFENSE -> {
                newHeroShield += card.effectValue
                logs.add("Hero played ${card.name} and gained ${card.effectValue} Shield!")
            }
            CardType.HEAL -> {
                newHeroHp = (newHeroHp + card.effectValue).coerceAtMost(state.heroMaxHp)
                logs.add("Hero played ${card.name} and recovered ${card.effectValue} HP!")
            }
            CardType.BUFF -> {
                newHeroShield += card.effectValue
                logs.add("Hero played ${card.name} and boosted combat stats!")
            }
            CardType.SPECIAL -> {
                val totalDamage = card.effectValue + atkBonus
                monsterHp = (monsterHp - totalDamage).coerceAtLeast(0)
                newMana = (newMana + 1).coerceAtMost(state.heroMaxMana)
                logs.add("Hero cast ${card.name} for $totalDamage special damage!")
            }
        }

        val updatedHand = state.handCards.filter { it.id != card.id }
        val updatedDiscard = state.discardPile + card

        if (monsterHp <= 0) {
            logs.add("VICTORY! ${state.monster.name} was slain!")
            handleCombatVictory(logs)
            return
        }

        _combatState.value = state.copy(
            heroHp = newHeroHp,
            heroShield = newHeroShield,
            heroMana = newMana,
            monster = state.monster.copy(hp = monsterHp, shield = monsterShield),
            handCards = updatedHand,
            discardPile = updatedDiscard,
            combatLogs = logs
        )
    }

    fun endTurn() {
        val state = _combatState.value ?: return
        if (!state.isPlayerTurn || state.isVictory || state.isDefeat) return

        val logs = state.combatLogs.toMutableList()
        logs.add("--- Monster Turn ---")

        var newHeroHp = state.heroHp
        var newHeroShield = state.heroShield
        var monsterAtk = state.monster.attackPower
        var monsterShield = state.monster.shield

        when (val intent = state.monster.currentIntent) {
            is MonsterIntent.Attack -> {
                val dmg = intent.damage
                if (newHeroShield > 0) {
                    if (newHeroShield >= dmg) {
                        newHeroShield -= dmg
                    } else {
                        val remaining = dmg - newHeroShield
                        newHeroShield = 0
                        newHeroHp = (newHeroHp - remaining).coerceAtLeast(0)
                    }
                } else {
                    newHeroHp = (newHeroHp - dmg).coerceAtLeast(0)
                }
                logs.add("${state.monster.name} attacked for $dmg damage!")
            }
            is MonsterIntent.HeavySmash -> {
                val dmg = intent.damage
                newHeroHp = (newHeroHp - dmg).coerceAtLeast(0)
                logs.add("${state.monster.name} unleashed HEAVY SMASH for $dmg damage!")
            }
            is MonsterIntent.Defend -> {
                monsterShield += intent.shieldGain
                logs.add("${state.monster.name} defended and gained ${intent.shieldGain} Shield!")
            }
            is MonsterIntent.Buff -> {
                monsterAtk += intent.attackGain
                logs.add("${state.monster.name} enraged! +${intent.attackGain} Attack Power!")
            }
        }

        if (newHeroHp <= 0) {
            logs.add("DEFEAT! You were vanquished by ${state.monster.name}...")
            _combatState.value = state.copy(
                heroHp = 0,
                isDefeat = true,
                combatLogs = logs
            )
            handleCombatDefeat()
            return
        }

        // Generate next monster intent
        val nextIntent = listOf(
            MonsterIntent.Attack(monsterAtk),
            MonsterIntent.Defend(8),
            MonsterIntent.HeavySmash(monsterAtk + 5)
        ).random()

        // Draw new 4 cards for Hero
        var drawPile = state.drawPile.toMutableList()
        var discardPile = (state.discardPile + state.handCards).toMutableList()
        if (drawPile.size < 4) {
            drawPile.addAll(discardPile.shuffled())
            discardPile.clear()
        }
        val newHand = drawPile.take(4)
        val newDraw = drawPile.drop(4)

        logs.add("--- Player Turn ${state.turnCount + 1} ---")

        _combatState.value = state.copy(
            heroHp = newHeroHp,
            heroShield = newHeroShield,
            heroMana = state.heroMaxMana,
            monster = state.monster.copy(
                attackPower = monsterAtk,
                shield = monsterShield,
                currentIntent = nextIntent
            ),
            drawPile = newDraw,
            handCards = newHand,
            discardPile = discardPile,
            turnCount = state.turnCount + 1,
            combatLogs = logs
        )
    }

    private fun handleCombatVictory(logs: List<String>) {
        val state = _combatState.value ?: return
        val hero = _currentHero.value ?: return

        val isBoss = state.monster.isBoss
        val goldReward = if (isBoss) 150 else if (state.monster.isElite) 80 else 35
        val xpReward = if (isBoss) 300 else if (state.monster.isElite) 150 else 60

        val newGold = hero.gold + goldReward
        val newXp = hero.xp + xpReward
        var newLevel = hero.level
        if (newXp >= newLevel * 100) {
            newLevel += 1
            _toastMessage.value = "LEVEL UP! Hero reached Level $newLevel!"
        }

        val newBossKills = if (isBoss) hero.bossKills + 1 else hero.bossKills
        val newHighestFloor = hero.highestFloor.coerceAtLeast(_currentFloor.value)
        val newTotalScore = hero.totalScore + (if (isBoss) 500 else 100)

        val updatedHero = hero.copy(
            gold = newGold,
            xp = newXp,
            level = newLevel,
            wins = hero.wins + 1,
            bossKills = newBossKills,
            highestFloor = newHighestFloor,
            totalScore = newTotalScore
        )

        viewModelScope.launch {
            repository.updateHero(updatedHero)
            repository.addLeaderboardRecord(
                LeaderboardEntity(
                    heroId = hero.id,
                    heroName = hero.name,
                    classType = hero.classType,
                    floorReached = newHighestFloor,
                    totalScore = newTotalScore,
                    bossKills = newBossKills,
                    victory = true,
                    isCurrentUser = true
                )
            )
        }

        _combatState.value = state.copy(
            isVictory = true,
            combatLogs = logs + "Gained +$goldReward Gold and +$xpReward XP!"
        )
    }

    private fun handleCombatDefeat() {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            repository.updateHero(hero.copy(losses = hero.losses + 1))
            repository.addLeaderboardRecord(
                LeaderboardEntity(
                    heroName = hero.name,
                    classType = hero.classType,
                    floorReached = _currentFloor.value,
                    totalScore = _currentFloor.value * 250 + hero.wins * 50,
                    victory = false
                )
            )
        }
    }

    fun completeNodeAndReturnToMap() {
        val nodes = _dungeonNodes.value.toMutableList()
        val activeIndex = nodes.indexOfFirst { !it.isCompleted }
        if (activeIndex != -1) {
            nodes[activeIndex] = nodes[activeIndex].copy(isCompleted = true)
            if (activeIndex + 1 < nodes.size) {
                nodes[activeIndex + 1] = nodes[activeIndex + 1].copy(isAvailable = true)
            }
        }
        _dungeonNodes.value = nodes

        // Check if floor completed
        if (nodes.all { it.isCompleted }) {
            _currentFloor.value += 1
            _dungeonNodes.value = DungeonMapGenerator.generateFloorNodes(_currentFloor.value)
            _toastMessage.value = "Advanced to Floor ${_currentFloor.value}!"
        }

        _currentScreen.value = GameUiScreen.DungeonMap
    }

    fun buyShopCard(cardName: String, cardType: CardType, cost: Int, price: Int) {
        val hero = _currentHero.value ?: return
        if (hero.gold < price) {
            _toastMessage.value = "Not enough Gold!"
            return
        }

        viewModelScope.launch {
            repository.updateHero(hero.copy(gold = hero.gold - price))
            repository.insertCard(
                CardEntity(
                    heroId = hero.id,
                    name = cardName,
                    cardType = cardType,
                    cost = cost,
                    effectValue = 18,
                    description = "Purchased legendary shop card.",
                    rarity = CardRarity.EPIC
                )
            )
            _toastMessage.value = "Purchased $cardName!"
        }
    }

    fun restAtSanctuary() {
        val hero = _currentHero.value ?: return
        val healAmount = (hero.maxHp * 0.35).toInt()
        val newHp = (hero.hp + healAmount).coerceAtMost(hero.maxHp)

        viewModelScope.launch {
            repository.updateHero(hero.copy(hp = newHp))
            _toastMessage.value = "Restored $healAmount HP at Sanctuary!"
            completeNodeAndReturnToMap()
        }
    }

    fun resolveMysteryEvent(choiceIndex: Int) {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            if (choiceIndex == 0) {
                // High risk choice
                val gainedGold = 80
                repository.updateHero(hero.copy(gold = hero.gold + gainedGold))
                _toastMessage.value = "Found a hidden purse of +$gainedGold Gold!"
            } else {
                // Safe choice
                val extraHp = 15
                repository.updateHero(hero.copy(hp = (hero.hp + extraHp).coerceAtMost(hero.maxHp)))
                _toastMessage.value = "Blessed by the ancient altar! +$extraHp HP."
            }
            completeNodeAndReturnToMap()
        }
    }

    fun equipGearItem(gear: GearEntity) {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            val currentEquipped = _heroGear.value.filter { it.isEquipped }
            currentEquipped.filter { it.slot == gear.slot }.forEach {
                repository.updateGear(it.copy(isEquipped = false))
            }
            repository.updateGear(gear.copy(isEquipped = true))

            var atk = hero.attackBonus
            var def = hero.defenseBonus
            when(gear.statBonusType) {
                "ATTACK" -> atk += gear.statBonusValue
                "DEFENSE" -> def += gear.statBonusValue
            }
            repository.updateHero(hero.copy(attackBonus = atk, defenseBonus = def))
            _toastMessage.value = "Equipped ${gear.name}!"
        }
    }

    fun updateAvatarIcon(icon: String) {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            repository.updateHero(hero.copy(avatarIcon = icon))
            _toastMessage.value = "Avatar Icon updated!"
        }
    }

    fun updateAvatarFrame(frame: String) {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            repository.updateHero(hero.copy(avatarFrame = frame))
            _toastMessage.value = "Avatar Frame updated to $frame!"
        }
    }

    fun updateHeroTitle(title: String) {
        val hero = _currentHero.value ?: return
        viewModelScope.launch {
            repository.updateHero(hero.copy(title = title))
            _toastMessage.value = "Title set to '$title'!"
        }
    }

    fun getAchievementsForHero(): List<com.example.data.model.AchievementItem> {
        val hero = _currentHero.value ?: return emptyList()
        val cardsCount = _heroCards.value.size
        val equippedCount = _heroGear.value.count { it.isEquipped }

        return listOf(
            com.example.data.model.AchievementItem(
                id = "ach_first_blood",
                title = "First Blood",
                description = "Win your first combat battle in the dungeon.",
                icon = "⚔️",
                isUnlocked = hero.wins >= 1,
                currentProgress = hero.wins.coerceAtMost(1),
                maxProgress = 1,
                rewardGems = 10
            ),
            com.example.data.model.AchievementItem(
                id = "ach_floor_crawler",
                title = "Floor Crawler",
                description = "Reach Floor 5 in the Infinite Dungeon.",
                icon = "🗺️",
                isUnlocked = hero.highestFloor >= 5,
                currentProgress = hero.highestFloor.coerceAtMost(5),
                maxProgress = 5,
                rewardGems = 15
            ),
            com.example.data.model.AchievementItem(
                id = "ach_floor_master",
                title = "Floor 10 Conqueror",
                description = "Reach Floor 10 in the Infinite Dungeon.",
                icon = "🏰",
                isUnlocked = hero.highestFloor >= 10,
                currentProgress = hero.highestFloor.coerceAtMost(10),
                maxProgress = 10,
                rewardGems = 25
            ),
            com.example.data.model.AchievementItem(
                id = "ach_boss_slayer",
                title = "Titan Slayer",
                description = "Vanquish 3 Dungeon Bosses.",
                icon = "🔥",
                isUnlocked = hero.bossKills >= 3,
                currentProgress = hero.bossKills.coerceAtMost(3),
                maxProgress = 3,
                rewardGems = 30
            ),
            com.example.data.model.AchievementItem(
                id = "ach_wealth",
                title = "Gold Hoarder",
                description = "Accumulate 500 Gold in your inventory.",
                icon = "💰",
                isUnlocked = hero.gold >= 500,
                currentProgress = hero.gold.coerceAtMost(500),
                maxProgress = 500,
                rewardGems = 20
            ),
            com.example.data.model.AchievementItem(
                id = "ach_deckbuilder",
                title = "Deck Specialist",
                description = "Collect 8 cards for your active deck.",
                icon = "🎴",
                isUnlocked = cardsCount >= 8,
                currentProgress = cardsCount.coerceAtMost(8),
                maxProgress = 8,
                rewardGems = 15
            ),
            com.example.data.model.AchievementItem(
                id = "ach_equipped",
                title = "Armored Legend",
                description = "Equip at least 3 items in gear slots.",
                icon = "🛡️",
                isUnlocked = equippedCount >= 3,
                currentProgress = equippedCount.coerceAtMost(3),
                maxProgress = 3,
                rewardGems = 20
            ),
            com.example.data.model.AchievementItem(
                id = "ach_champion",
                title = "High Champion",
                description = "Level up your hero to Level 5.",
                icon = "👑",
                isUnlocked = hero.level >= 5,
                currentProgress = hero.level.coerceAtMost(5),
                maxProgress = 5,
                rewardGems = 50
            )
        )
    }
}
