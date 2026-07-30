package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CardEntity
import com.example.data.model.DungeonRunEntity
import com.example.data.model.GearEntity
import com.example.data.model.HeroEntity
import com.example.data.model.LeaderboardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HeroDao {
    @Query("SELECT * FROM heroes")
    fun getAllHeroes(): Flow<List<HeroEntity>>

    @Query("SELECT * FROM heroes WHERE id = :heroId LIMIT 1")
    fun getHeroById(heroId: String): Flow<HeroEntity?>

    @Query("SELECT * FROM heroes WHERE id = :heroId LIMIT 1")
    suspend fun getHeroByIdDirect(heroId: String): HeroEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHero(hero: HeroEntity)

    @Update
    suspend fun updateHero(hero: HeroEntity)
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE heroId = :heroId")
    fun getCardsForHero(heroId: String): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE heroId = :heroId AND isInDeck = 1")
    fun getDeckCardsForHero(heroId: String): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE heroId = :heroId AND isInDeck = 1")
    suspend fun getDeckCardsForHeroDirect(heroId: String): List<CardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Query("DELETE FROM cards WHERE id = :cardId")
    suspend fun deleteCard(cardId: Long)
}

@Dao
interface GearDao {
    @Query("SELECT * FROM gears WHERE heroId = :heroId")
    fun getGearForHero(heroId: String): Flow<List<GearEntity>>

    @Query("SELECT * FROM gears WHERE heroId = :heroId AND isEquipped = 1")
    fun getEquippedGearForHero(heroId: String): Flow<List<GearEntity>>

    @Query("SELECT * FROM gears WHERE heroId = :heroId AND isEquipped = 1")
    suspend fun getEquippedGearForHeroDirect(heroId: String): List<GearEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGear(gear: GearEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGears(gears: List<GearEntity>)

    @Update
    suspend fun updateGear(gear: GearEntity)

    @Query("DELETE FROM gears WHERE id = :gearId")
    suspend fun deleteGear(gearId: Long)
}

@Dao
interface DungeonDao {
    @Query("SELECT * FROM dungeon_runs WHERE heroId = :heroId AND runStatus = 'ACTIVE' LIMIT 1")
    fun getActiveRun(heroId: String): Flow<DungeonRunEntity?>

    @Query("SELECT * FROM dungeon_runs WHERE heroId = :heroId AND runStatus = 'ACTIVE' LIMIT 1")
    suspend fun getActiveRunDirect(heroId: String): DungeonRunEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRun(run: DungeonRunEntity)

    @Update
    suspend fun updateRun(run: DungeonRunEntity)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY totalScore DESC LIMIT 50")
    fun getTopScores(): Flow<List<LeaderboardEntity>>

    @Query("SELECT * FROM leaderboard ORDER BY floorReached DESC LIMIT 50")
    fun getTopScoresByFloor(): Flow<List<LeaderboardEntity>>

    @Query("SELECT * FROM leaderboard ORDER BY bossKills DESC LIMIT 50")
    fun getTopScoresByBossKills(): Flow<List<LeaderboardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: LeaderboardEntity)
}
