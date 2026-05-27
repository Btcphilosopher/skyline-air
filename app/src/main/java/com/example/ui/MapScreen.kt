package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AirportMapNode
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: SkylineViewModel,
    modifier: Modifier = Modifier
) {
    val nodes = viewModel.testAirportNodes
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedNodeId by remember { mutableStateOf<String?>("N3") } // Gate B48 by default

    val displayedNodes = remember(selectedFilter) {
        if (selectedFilter == "ALL") nodes else nodes.filter { it.type == selectedFilter }
    }

    val selectedNodeDetail = remember(selectedNodeId) {
        nodes.find { it.id == selectedNodeId }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyMidnightNavy, SkyDeepBlue)
                )
            )
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Map Heading
        item {
            Column {
                Text(
                    text = "AIRPORT NAVIGATION MODE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAccentNeon,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "TERMINAL 5 INTERCONNECTED CONGESTION HEATMAP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateSilverText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Filters horizontal picker row
        item {
            val filters = listOf("ALL", "GATE", "LOUNGE", "SECURITY", "RETAIL", "FOOD")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                filters.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(if (isSelected) SkyAccentNeon else CardNavySurface)
                            .border(1.dp, if (isSelected) SkyAccentNeon else BorderSlateBlue, RoundedCornerShape(30.dp))
                            .clickable {
                                selectedFilter = filter
                                // reset selection if not in list
                                if (filter != "ALL") {
                                    val matched = nodes.find { it.type == filter }
                                    selectedNodeId = matched?.id ?: selectedNodeId
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SkyMidnightNavy else CloudWhite
                            )
                        )
                    }
                }
            }
        }

        // --- THE DYNAMIC CANVAS SCHEMATIC MAP ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SkyMidnightNavy)
                    .border(1.dp, BorderSlateBlue, RoundedCornerShape(16.dp))
            ) {
                // Interactive Radar Sweep + Plot coordinates
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("airport_navigation_canvas")
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height

                    // Draw concentric radar lines
                    drawCircle(
                        color = BorderSlateBlue.copy(alpha = 0.4f),
                        radius = canvasHeight * 0.45f,
                        center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                        style = Stroke(width = 1f)
                    )
                    drawCircle(
                        color = BorderSlateBlue.copy(alpha = 0.4f),
                        radius = canvasHeight * 0.25f,
                        center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                        style = Stroke(width = 1f)
                    )

                    // Draw center corridor lines
                    drawLine(
                        color = BorderSlateBlue.copy(alpha = 0.3f),
                        start = Offset(0f, canvasHeight * 0.5f),
                        end = Offset(canvasWidth, canvasHeight * 0.5f),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = BorderSlateBlue.copy(alpha = 0.3f),
                        start = Offset(canvasWidth * 0.5f, 0f),
                        end = Offset(canvasWidth * 0.5f, canvasHeight),
                        strokeWidth = 2f
                    )

                    // Draw hallway pathways connecting gates
                    drawLine(
                        color = SkyAccentNeon.copy(alpha = 0.25f),
                        start = Offset(canvasWidth * 0.1f, canvasHeight * 0.75f),
                        end = Offset(canvasWidth * 0.35f, canvasHeight * 0.48f),
                        strokeWidth = 4f
                    )
                    drawLine(
                        color = SkyAccentNeon.copy(alpha = 0.25f),
                        start = Offset(canvasWidth * 0.35f, canvasHeight * 0.48f),
                        end = Offset(canvasWidth * 0.85f, canvasHeight * 0.6f),
                        strokeWidth = 4f
                    )
                    drawLine(
                        color = SkyAccentNeon.copy(alpha = 0.25f),
                        start = Offset(canvasWidth * 0.85f, canvasHeight * 0.6f),
                        end = Offset(canvasWidth * 0.5f, canvasHeight * 0.15f),
                        strokeWidth = 4f
                    )
                }

                // Inject clickable points overlaying canvas coordinates dynamically
                nodes.forEach { node ->
                    val isSelectedNode = node.id == selectedNodeId
                    val isFilteredOut = selectedFilter != "ALL" && node.type != selectedFilter

                    val (color, sizeDp) = when {
                        isFilteredOut -> Pair(SlateSilverText.copy(alpha = 0.2f), 12.dp)
                        isSelectedNode -> Pair(SkyAccentNeon, 20.dp)
                        node.occupancyStatus == "CONGESTED" -> Pair(DisruptionRed, 14.dp)
                        else -> Pair(SuccessGreen, 14.dp)
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            // Align percentage to offsets (0.0 to 1.0f)
                            .offset(
                                x = (node.xOffset * 320).dp, // Scale offsets to box constraints approx
                                y = (node.yOffset * 220).dp
                            )
                            .size(sizeDp)
                            .clip(CircleShape)
                            .background(color)
                            .border(1.5.dp, CloudWhite, CircleShape)
                            .clickable {
                                if (!isFilteredOut) {
                                    selectedNodeId = node.id
                                }
                            }
                    )
                }

                // Sub title compass overlay
                Text(
                    text = "COMPASS HEADING: NORTH-EAST PIER T5",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateSilverText,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                )
            }
        }

        // --- SELECTED NODE DETAIL BOARD ---
        item {
            selectedNodeDetail?.let { node ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_target_detail_panel"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                    border = BorderStroke(1.dp, SkyAccentNeon.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val icon = when(node.type) {
                                    "GATE" -> Icons.Default.MeetingRoom
                                    "LOUNGE" -> Icons.Default.LocalBar
                                    "SECURITY" -> Icons.Default.HealthAndSafety
                                    "RETAIL" -> Icons.Default.ShoppingBag
                                    else -> Icons.Default.LocalPizza
                                }
                                Icon(icon, contentDescription = null, tint = SkyAccentNeon)
                                Text(
                                    node.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = CloudWhite
                                    )
                                )
                            }

                            // Congency text Label
                            val badgeColor = when(node.occupancyStatus) {
                                "LOW" -> SuccessGreen
                                "MEDIUM" -> AlertWarningGold
                                else -> DisruptionRed
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(badgeColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = node.occupancyStatus + " CONGESTION",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = badgeColor,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 8.sp
                                    )
                                )
                            }
                        }

                        Text(
                            text = node.locationDescription,
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                        )

                        Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

                        // Stats metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DirectionsWalk,
                                        contentDescription = null,
                                        tint = SkyAccentNeon,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${node.walkingTimeMinutesFromLobby} MINS",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CloudWhite
                                        )
                                    )
                                }
                                Text(
                                    text = "Estimated travel time from lobby",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        color = SlateSilverText
                                    )
                                )
                            }

                            if (node.waitTimeMinutes > 0) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "WAIT TIME",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            color = SlateSilverText
                                        )
                                    )
                                    Text(
                                        text = "~${node.waitTimeMinutes} mins queue",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = AlertWarningGold
                                        )
                                    )
                                }
                            }
                        }

                        // Time-to-gate operational alert
                        if (node.type == "GATE") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SkyDeepBlue)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = AlertWarningGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Time-to-Gate Alert: Please depart main terminal building 35 mins before scheduled takeoff.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SlateSilverText,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE CONNECTIONS LIST ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SEARCH BY TERMINAL POINTS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateSilverText,
                        fontWeight = FontWeight.Bold
                    )
                )

                displayedNodes.forEach { itemNode ->
                    val isTarget = itemNode.id == selectedNodeId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedNodeId = itemNode.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isTarget) SkyDeepBlue else CardNavySurface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isTarget) SkyAccentNeon.copy(alpha = 0.5f) else Color.Transparent
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = itemNode.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = CloudWhite
                                    )
                                )
                                Text(
                                    text = "Walking time: ${itemNode.walkingTimeMinutesFromLobby} mins  •  Type: ${itemNode.type}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SlateSilverText,
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = if (isTarget) SkyAccentNeon else SlateSilverText
                            )
                        }
                    }
                }
            }
        }
    }
}
