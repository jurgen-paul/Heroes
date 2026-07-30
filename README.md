# Infinite Heroes 🛡️✨

**Infinite Heroes** is an offline-first roguelike deckbuilding RPG for Android, built with Kotlin, Jetpack Compose, and Room Database. Players pick legendary hero classes, customize their avatar identity, build powerful battle decks, slay dungeon bosses, and compete on the global leaderboards.

---

## 🚀 Key Features

### 👤 User Profile & Customization
- **Career Statistics**: Track total score, win rate, highest floor reached, boss kills, play time, and completed dungeons.
- **Avatar Customization**: Personalize hero avatar icons, frame borders (e.g., Gold Honor, Arcane Glow), and title epithets (e.g., *The Eternal Vanguard*).
- **Achievements System**: Dynamic achievement progression tracking accomplishments like *Titan Slayer*, *Floor Crawler*, and *Gold Hoarder*.

### 🏆 Global Leaderboard System
- **Metric Filtering**: View top player rankings by **Total Score**, **Highest Floor**, or **Boss Kills**.
- **Player Highlighting**: Standout row indicators displaying your current rank and placement among all heroes.

### ⚔️ Tactical Deckbuilding & Combat
- **Hero Classes**: Choose from unique classes including Knight, Mage, Archer, Necromancer, and Shadow Assassin.
- **Turn-Based Card Battles**: Strategy mechanics featuring Mana management, Shields, Attack cards, Spell casts, and Status effects.
- **Dynamic Dungeon Map**: Procedurally navigated nodes including combat encounters, elite monsters, boss battles, merchant shops, mystery events, and healing sanctuaries.
- **Gear & Inventory**: Equip weapons, armor, and magical relics to boost combat attributes.

---

## 🏗️ Architecture & Stack

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design system.
- **State Management**: MVVM architecture utilizing `ViewModel`, `StateFlow`, and Kotlin Coroutines.
- **Local Persistence**: [Room Database](https://developer.android.com/training/data-storage/room) for heroes, inventory, cards, and leaderboard records.
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`).

---

## 🛠️ Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34+

### Building the Project
```bash
./gradlew assembleDebug
```

### Running Tests
```bash
./gradlew testDebugUnitTest
```
