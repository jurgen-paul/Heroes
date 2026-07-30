package com.example.game

import com.example.data.model.NodeType

data class DungeonMapNode(
    val id: Int,
    val floor: Int,
    val title: String,
    val nodeType: NodeType,
    val isCompleted: Boolean = false,
    val isAvailable: Boolean = false,
    val description: String
)

object DungeonMapGenerator {
    fun generateFloorNodes(floor: Int): List<DungeonMapNode> {
        val nodes = mutableListOf<DungeonMapNode>()
        val isBossFloor = floor % 5 == 0

        // Floor entrance battle
        nodes.add(
            DungeonMapNode(
                id = 0,
                floor = floor,
                title = "Entrance Encounter",
                nodeType = NodeType.BATTLE,
                isCompleted = false,
                isAvailable = true,
                description = "Clear the frontline monsters guarding Floor $floor."
            )
        )

        // Mid Branch 1
        nodes.add(
            DungeonMapNode(
                id = 1,
                floor = floor,
                title = "Mystic Merchant",
                nodeType = NodeType.MERCHANT,
                isCompleted = false,
                isAvailable = false,
                description = "Trade gold for powerful spell cards and potions."
            )
        )
        nodes.add(
            DungeonMapNode(
                id = 2,
                floor = floor,
                title = "Rest Sanctuary",
                nodeType = NodeType.SANCTUARY,
                isCompleted = false,
                isAvailable = false,
                description = "Restore 30% Max HP or upgrade a card."
            )
        )

        // Mid Branch 2
        nodes.add(
            DungeonMapNode(
                id = 3,
                floor = floor,
                title = "Elite Champion Chamber",
                nodeType = NodeType.ELITE_BATTLE,
                isCompleted = false,
                isAvailable = false,
                description = "Defeat the Elite enemy for legendary gear drops!"
            )
        )
        nodes.add(
            DungeonMapNode(
                id = 4,
                floor = floor,
                title = "Ancient Rune Mystery",
                nodeType = NodeType.MYSTERY,
                isCompleted = false,
                isAvailable = false,
                description = "Interact with an ancient altar with unknown magical rewards."
            )
        )

        // Boss Node
        nodes.add(
            DungeonMapNode(
                id = 5,
                floor = floor,
                title = if (isBossFloor) "Dragon Boss Lair" else "Floor Floor Gatekeeper",
                nodeType = if (isBossFloor) NodeType.BOSS else NodeType.ELITE_BATTLE,
                isCompleted = false,
                isAvailable = false,
                description = if (isBossFloor) "Slay the ancient boss to conquer the floor!" else "Defeat the gatekeeper to advance to the next floor."
            )
        )

        return nodes
    }
}
