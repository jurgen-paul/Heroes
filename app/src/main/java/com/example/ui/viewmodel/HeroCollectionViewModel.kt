package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GameDatabase
import com.example.data.model.HeroClassType
import com.example.data.model.HeroEntity
import com.example.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HeroCollectionUiState(
    val heroes: List<HeroEntity> = emptyList(),
    val filteredHeroes: List<HeroEntity> = emptyList(),
    val selectedHero: HeroEntity? = null,
    val selectedClassFilter: HeroClassType? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val totalUnlocked: Int = 0,
    val maxHeroLevel: Int = 1
)

class HeroCollectionViewModel(application: Application) : AndroidViewModel(application) {
    private val database = GameDatabase.getDatabase(application)
    private val repository = GameRepository(
        heroDao = database.heroDao(),
        cardDao = database.cardDao(),
        gearDao = database.gearDao(),
        dungeonDao = database.dungeonDao(),
        leaderboardDao = database.leaderboardDao()
    )

    private val _selectedHeroId = MutableStateFlow<String>("hero_knight")
    val selectedHeroId: StateFlow<String> = _selectedHeroId

    private val _classFilter = MutableStateFlow<HeroClassType?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HeroCollectionUiState> = combine(
        repository.allHeroes,
        _selectedHeroId,
        _classFilter,
        _searchQuery
    ) { heroesList, selectedId, classFilter, query ->
        val selected = heroesList.find { it.id == selectedId } ?: heroesList.firstOrNull()
        val filtered = heroesList.filter { hero ->
            val matchesClass = classFilter == null || hero.classType == classFilter
            val matchesQuery = query.isEmpty() ||
                hero.name.contains(query, ignoreCase = true) ||
                hero.classType.name.contains(query, ignoreCase = true)
            matchesClass && matchesQuery
        }
        val totalUnlocked = heroesList.size
        val maxLevel = heroesList.maxOfOrNull { it.level } ?: 1

        HeroCollectionUiState(
            heroes = heroesList,
            filteredHeroes = filtered,
            selectedHero = selected,
            selectedClassFilter = classFilter,
            searchQuery = query,
            isLoading = false,
            totalUnlocked = totalUnlocked,
            maxHeroLevel = maxLevel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HeroCollectionUiState(isLoading = true)
    )

    fun selectHero(heroId: String) {
        _selectedHeroId.value = heroId
    }

    fun setClassFilter(classType: HeroClassType?) {
        _classFilter.value = classType
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
