package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BaggageTrack
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaggageScreen(
    viewModel: SkylineViewModel,
    modifier: Modifier = Modifier
) {
    val activeBaggage by viewModel.activeBaggageDetail.collectAsState()
    var baggageInput by remember { mutableStateOf("") }

    // Init state search
    LaunchedEffect(Unit) {
        if (viewModel.searchBaggageTagNum.isNotBlank()) {
            baggageInput = viewModel.searchBaggageTagNum
            viewModel.lookupBaggageByTag(viewModel.searchBaggageTagNum)
        }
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
        // Tracker section header
        item {
            Column {
                Text(
                    text = "BAGGAGE TELEMETRY & TRACKING",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAccentNeon,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "REAL-TIME RFID & CONVEYOR LOGISTICS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateSilverText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Search RFID Tag / Ticket Input Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSlateBlue)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "LOOKUP EXPEDITION BAG TAG",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CloudWhite
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = baggageInput,
                            onValueChange = { baggageInput = it },
                            placeholder = { Text("SK987654 or Ticket Ref") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("baggage_tag_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyAccentNeon,
                                unfocusedBorderColor = BorderSlateBlue,
                                focusedTextColor = CloudWhite,
                                unfocusedTextColor = CloudWhite,
                                focusedPlaceholderColor = SlateSilverText,
                                unfocusedPlaceholderColor = SlateSilverText
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Search
                            )
                        )

                        Button(
                            onClick = {
                                if (baggageInput.isNotBlank()) {
                                    viewModel.searchBaggageTagNum = baggageInput
                                    viewModel.lookupBaggageByTag(baggageInput)
                                }
                            },
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("baggage_lookup_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Lookup")
                        }
                    }

                    Text(
                        text = "Tip: Pre-booked baggage is initiated at check-in. Input your Booking Code or Baggage ID to preview.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SlateSilverText,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }

        // --- ACTIVE RADIOUS TRACKING TIMELINE PANEL ---
        item {
            val hasActive = activeBaggage != null
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = if (hasActive) "TRACKING LOGS: ${activeBaggage!!.tagNumber}" else "BAGGAGE TELEMETRY STATUS",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = SlateSilverText
                    )
                )

                if (activeBaggage == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardNavySurface)
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.CardTravel,
                                    contentDescription = null,
                                    tint = SlateSilverText.copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "No Luggage Actively Selected",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = CloudWhite
                                    )
                                )
                                Text(
                                    text = "Generate a boarding pass or input baggage code 'SK987654' to start live tracking feedback.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SlateSilverText,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                } else {
                    val baggage = activeBaggage!!
                    // Active Display Card
                    BaggageLiveMonitorCard(
                        baggage = baggage,
                        onSimulateScan = {
                            viewModel.advanceBaggageStateSimulated(baggage.tagNumber, baggage.status)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BaggageLiveMonitorCard(
    baggage: BaggageTrack,
    onSimulateScan: () -> Unit
) {
    val stages = listOf(
        Triple("CHECKED_IN", "CHECK-IN", "Counters & Bag Drop"),
        Triple("LOADED", "LOADED", "Aircraft Hold AV42"),
        Triple("IN_TRANSIT", "IN TRANSIT", "Airport Hub Sort"),
        Triple("ARRIVED_CAROUSEL", "CAROUSEL ARRIVAL", "Baggage Claim Hall")
    )

    val currentStageIndex = stages.indexOfFirst { it.first == baggage.status }.coerceAtLeast(0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("baggage_live_monitor_card"),
        colors = CardDefaults.cardColors(containerColor = CardNavySurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSlateBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FLIGHT CONTEXT: ${baggage.flightNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SkyAccentNeon,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "RFID SECURE ENCRYPTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SlateSilverText,
                            fontSize = 8.sp
                        )
                    )
                }

                // Simulation control trigger
                Button(
                    onClick = onSimulateScan,
                    colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue),
                    modifier = Modifier.height(32.dp),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "SIMULATE NEXT DISPATCH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

            // Timelines graphic representation
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                stages.forEachIndexed { idx, stage ->
                    val isCompleted = idx <= currentStageIndex
                    val isActive = idx == currentStageIndex

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Graphic dot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> SkyAccentNeon
                                            isCompleted -> SuccessGreen
                                            else -> BorderSlateBlue
                                        }
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = if (isActive) CloudWhite else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )

                            // vertical line separator
                            if (idx < stages.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(24.dp)
                                        .background(
                                            if (idx < currentStageIndex) SuccessGreen else BorderSlateBlue
                                        )
                                )
                            }
                        }

                        // Text tags
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stage.second,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isActive) SkyAccentNeon else if (isCompleted) CloudWhite else SlateSilverText
                                )
                            )
                            Text(
                                text = stage.third,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = SlateSilverText
                                )
                            )
                        }

                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SkyAccentNeon.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = SkyAccentNeon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

            // Carousel display indicator and remarks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SkyDeepBlue)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RF SCANNER REMARKS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = SlateSilverText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = baggage.remarks,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CloudWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.wrapContentWidth()
                ) {
                    Text(
                        text = "CAROUSEL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = SlateSilverText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = baggage.carousel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AlertWarningGold
                        ),
                        modifier = Modifier.testTag("carousel_badge")
                    )
                }
            }

            // Interactive lost baggage helper automation link
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.ContactSupport,
                        contentDescription = null,
                        tint = SlateSilverText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Luggage delayed or missing?",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                    )
                }

                Text(
                    text = "Automate Claim",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SkyAccentNeon,
                        fontWeight = FontWeight.Bold,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable {
                        // Simulate opening feedback report
                    }
                )
            }
        }
    }
}
