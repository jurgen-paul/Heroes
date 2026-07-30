package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NodeType
import com.example.game.DungeonMapNode
import com.example.ui.theme.ArcaneSecondary
import com.example.ui.theme.DarkAbyssBackground
import com.example.ui.theme.DarkAbyssSurface
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HeroHealthGreen
import com.example.ui.theme.RubyTertiary
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

@Composable
fun DungeonMapScreen(viewModel: GameViewModel) {
    val floor by viewModel.currentFloor.collectAsState()
    val nodes by viewModel.dungeonNodes.collectAsState()
    val hero by viewModel.currentHero.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkAbyssBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameUiScreen.Dashboard) },
                    modifier = Modifier.testTag("map_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to Dashboard",
                        tint = GoldPrimary
                    )
                }

                Text(
                    text = "DUNGEON FLOOR $floor",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldPrimary
                    )
                )

                hero?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "❤️ ${it.hp}/${it.maxHp}", style = MaterialTheme.typography.bodySmall.copy(color = HeroHealthGreen))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "💰 ${it.gold}", style = MaterialTheme.typography.bodySmall.copy(color = GoldPrimary))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "FLOOR ENCOUNTER PATH",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Node List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(nodes) { index, node ->
                    DungeonNodeCardItem(
                        node = node,
                        onNodeClick = {
                            if (node.isAvailable && !node.isCompleted) {
                                viewModel.enterMapNode(node)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DungeonNodeCardItem(
    node: DungeonMapNode,
    onNodeClick: () -> Unit
) {
    val (nodeColor, nodeIcon) = when (node.nodeType) {
        NodeType.BATTLE -> Pair(RubyTertiary, Icons.Default.SportsKabaddi)
        NodeType.ELITE_BATTLE -> Pair(GoldPrimary, Icons.Default.MilitaryTech)
        NodeType.MERCHANT -> Pair(ArcaneSecondary, Icons.Default.ShoppingBag)
        NodeType.SANCTUARY -> Pair(HeroHealthGreen, Icons.Default.LocalHospital)
        NodeType.MYSTERY -> Pair(Color.Magenta, Icons.Default.HelpOutline)
        NodeType.BOSS -> Pair(RubyTertiary, Icons.Default.AutoAwesome)
    }

    val cardAlpha = if (node.isCompleted) 0.5f else if (node.isAvailable) 1.0f else 0.4f
    val borderColor = if (node.isAvailable && !node.isCompleted) GoldPrimary else Color.Gray.copy(alpha = 0.3f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (node.isAvailable && !node.isCompleted) 2.dp else 1.dp,
                borderColor,
                RoundedCornerShape(16.dp)
            )
            .clickable(enabled = node.isAvailable && !node.isCompleted) { onNodeClick() }
            .testTag("dungeon_node_${node.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkAbyssSurface.copy(alpha = cardAlpha)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(nodeColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = nodeIcon,
                    contentDescription = null,
                    tint = nodeColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = node.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                node.isCompleted -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = HeroHealthGreen
                    )
                }
                node.isAvailable -> {
                    Text(
                        text = "ENTER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.Gray
                    )
                }
            }
        }
    }
}
