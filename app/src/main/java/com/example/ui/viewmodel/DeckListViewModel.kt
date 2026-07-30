package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GameDatabase
import com.example.data.model.CardEntity
import com.example.data.model.CardRarity
import com.example.data.model.CardType
import com.example.data.repository.GameRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DeckListUiState(
    val heroId: String = "",
    val deckCards: List<CardEntity> = emptyList(),
    val allCollectedCards: List<CardEntity> = emptyList(),
    val filteredDeckCards: List<CardEntity> = emptyList(),
    val selectedCardTypeFilter: CardType? = null,
    val selectedRarityFilter: CardRarity? = null,
    val averageManaCost: Float = 0f,
    val deckSize: Int = 0,
    val maxDeckSize: Int = 12,
    val isDeckValid: Boolean = true,
    val isLoading: Boolean = false
)

class DeckListViewModel(application: Application) : AndroidViewModel(application) {
    private val database = GameDatabase.getDatabase(application)
    private val repository = GameRepository(
        heroDao = database.heroDao(),
        cardDao = database.cardDao(),
        gearDao = database.gearDao(),
        dungeonDao = database.dungeonDao(),
        leaderboardDao = database.leaderboardDao()
    )

    private val _currentHeroId = MutableStateFlow<String>("hero_knight")
    val currentHeroId: StateFlow<String> = _currentHeroId

    private val _cardTypeFilter = MutableStateFlow<CardType?>(null)
    private val _rarityFilter = MutableStateFlow<CardRarity?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DeckListUiState> = combine(
        _currentHeroId.flatMapLatest { heroId ->
            if (heroId.isEmpty()) flowOf(emptyList()) else repository.getCardsForHero(heroId)
        },
        _currentHeroId,
        _cardTypeFilter,
        _rarityFilter
    ) { allCards, heroId, typeFilter, rarityFilter ->
        val deckCards = allCards.filter { it.isInDeck }
        val filtered = deckCards.filter { card ->
            val matchesType = typeFilter == null || card.cardType == typeFilter
            val matchesRarity = rarityFilter == null || card.rarity == rarityFilter
            matchesType && matchesRarity
        }
        val avgMana = if (deckCards.isNotEmpty()) deckCards.map { it.cost }.average().toFloat() else 0f

        DeckListUiState(
            heroId = heroId,
            deckCards = deckCards,
            allCollectedCards = allCards,
            filteredDeckCards = filtered,
            selectedCardTypeFilter = typeFilter,
            selectedRarityFilter = rarityFilter,
            averageManaCost = avgMana,
            deckSize = deckCards.size,
            maxDeckSize = 12,
            isDeckValid = deckCards.size >= 4,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DeckListUiState(isLoading = true)
    )

    fun loadDeckForHero(heroId: String) {
        _currentHeroId.value = heroId
    }

    fun setCardTypeFilter(cardType: CardType?) {
        _cardTypeFilter.value = cardType
    }

    fun setRarityFilter(rarity: CardRarity?) {
        _rarityFilter.value = rarity
    }

    fun toggleCardInDeck(card: CardEntity) {
        viewModelScope.launch {
            repository.updateCard(card.copy(isInDeck = !card.isInDeck))
        }
    }
}
