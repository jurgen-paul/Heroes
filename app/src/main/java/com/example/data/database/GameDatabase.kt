package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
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

class Converters {
    @TypeConverter
    fun fromHeroClass(value: HeroClassType): String = value.name

    @TypeConverter
    fun toHeroClass(value: String): HeroClassType = enumValueOf(value)

    @TypeConverter
    fun fromCardType(value: CardType): String = value.name

    @TypeConverter
    fun toCardType(value: String): CardType = enumValueOf(value)

    @TypeConverter
    fun fromCardRarity(value: CardRarity): String = value.name

    @TypeConverter
    fun toCardRarity(value: String): CardRarity = enumValueOf(value)

    @TypeConverter
    fun fromGearSlot(value: GearSlot): String = value.name

    @TypeConverter
    fun toGearSlot(value: String): GearSlot = enumValueOf(value)
}

@Database(
    entities = [
        HeroEntity::class,
        CardEntity::class,
        GearEntity::class,
        DungeonRunEntity::class,
        LeaderboardEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    abstract fun heroDao(): HeroDao
    abstract fun cardDao(): CardDao
    abstract fun gearDao(): GearDao
    abstract fun dungeonDao(): DungeonDao
    abstract fun leaderboardDao(): LeaderboardDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "infinite_heroes_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
