# Infinite Heroes 🛡️✨

**Infinite Heroes** is a feature-rich, offline-first roguelike deckbuilding RPG for Android, developed using Kotlin, Jetpack Compose, state-of-the-art MVVM ViewModels, and Room Database persistence. 

![Cartoon Hero Asset](app/src/main/res/drawable/img_cartoon_hero_1785400564420.jpg)

---

## 🎨 Cartoon Hero & Visual Customization

Infinite Heroes features a vibrant 2D cartoon fantasy aesthetic featuring custom-generated hero assets, dynamic dynamic framing, avatar icons, and earned titles.

### 🧙 Hero Classes & Avatars
- **Knight (Aethelgard)** 🛡️: High armor, heavy shield bashing, and holy strike abilities.
- **Mage (Valeria Arcana)** 🔮: Spellweaver with devastating area-of-effect elemental bursts.
- **Archer (Sylvas Swiftshot)** 🏹: Precision marksman utilizing multi-shot arrows and agile evasions.
- **Necromancer (Mortis)** 💀: Dark siphon spells, minion summoning, and soul drain.
- **Shadow Assassin (Kael)** 🗡️: Lethal stealth crits and poison blade combinations.

---

## 📖 Player Instruction & Gameplay Guide

### 1. 🏰 Starting a Dungeon Crawl
1. Select your preferred **Hero Class** from the Hero Selection carousel.
2. Tap **"START DUNGEON CRAWL"** on the Dashboard Hub.
3. Traverse procedural nodes on the **Dungeon Map**:
   - ⚔️ **Combat**: Fight rogue monsters and gain gold & XP.
   - 💀 **Elite / Boss**: Defeat powerful foes to collect rare relics & cards.
   - 🛒 **Merchant Shop**: Purchase high-tier gear, weapons, and spell cards.
   - ❓ **Mystery Event**: Risk high rewards through random tactical encounters.
   - ⛲ **Sanctuary**: Rest to heal HP or upgrade existing deck cards.

### 2. 🎴 Deck Management & Combat Rules
- Every turn yields **3 Mana** points to spend on active cards in hand.
- Strategic card types include **Attack** (damage foes), **Defense** (gain shield block), and **Power / Utility** (draw cards, gain temporary buffs).
- Build deck synergies and maintain a minimum active deck of 4-12 cards via the **Card Deckbuilder**.

### 3. 👤 Profile & Avatar Customization
- Access the **User Profile** to inspect total play time, boss kills, completed dungeons, and achievement badges.
- Customize your **Avatar Icon** (🛡️, 🧙‍♂️, 🏹, 💀, 🗡️, 👑, 🔥, ⚡), **Border Frame** (*Gold Honor*, *Arcane Glow*, *Obsidian Shield*, *Dragon Flame*), and **Title Epithet**.

### 4. 🏆 Hall of Heroes & Global Leaderboard
- Compare your ranking against top dungeon conquerors.
- Filter leaderboards dynamically by **Total Score (PTS)**, **Highest Floor**, or **Boss Kills Slain**.
- Track your relative standing with highlighted **"YOU"** badge indicators.

---

## 🏗️ Architecture & ViewModel Design

The application enforces strict separation of concerns following clean MVVM architecture:

```
com.example
 ├── data
 │    ├── dao (GameDaos.kt: HeroDao, CardDao, GearDao, DungeonDao, LeaderboardDao)
 │    ├── database (GameDatabase.kt: Room Database Config)
 │    ├── model (GameEntities.kt: HeroEntity, CardEntity, GearEntity, LeaderboardEntity)
 │    └── repository (GameRepository.kt: Unified Data Source)
 ├── ui
 │    ├── screens (Dashboard, Profile, Leaderboard, HeroSelect, Deckbuilder, Combat, Map, Shop)
 │    ├── theme (Color.kt, Theme.kt, Type.kt)
 │    └── viewmodel
 │         ├── GameViewModel.kt (Core Game Loop & Navigation)
 │         ├── HeroCollectionViewModel.kt (Hero Selection & Filter State)
 │         └── DeckListViewModel.kt (Deck Building & Mana Metrics)
 └── MainActivity.kt
```

### ViewModels Overview
- **`GameViewModel`**: Orchestrates active dungeon runs, battle resolution, inventory equipment, profile edits, and screen routing.
- **`HeroCollectionViewModel`**: Manages hero unlock states, filtering by `HeroClassType`, and hero search queries.
- **`DeckListViewModel`**: Exposes `DeckListUiState` tracking active cards, deck size validity, average mana cost calculations, and rarity filters.

---

## 🛠️ Build & Development Instructions

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK**: 17
- **Target SDK**: 34
- **Min SDK**: 24

### Compiling & Verification
Run compilation checks using Gradle:
```bash
./gradlew assembleDebug
```

Run unit test suites:
```bash
./gradlew testDebugUnitTest
```

