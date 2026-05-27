package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Flight
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisruptionScreen(
    viewModel: SkylineViewModel,
    modifier: Modifier = Modifier
) {
    val flights by viewModel.allFlights.collectAsState()
    val bookings by viewModel.allBookings.collectAsState()

    // Filter cancelled or high disruption risk score flights
    val disruptedFlights = remember(flights) {
        flights.filter { it.status == "CANCELLED" || it.status == "DELAYED" || it.disruptionRiskScore > 40 }
    }

    LaunchedEffect(disruptedFlights) {
        if (viewModel.selectedDisruptedFlight == null && disruptedFlights.isNotEmpty()) {
            viewModel.selectedDisruptedFlight = disruptedFlights.find { it.status == "CANCELLED" } ?: disruptedFlights.first()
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
        // Heading Disruption Hub banner
        item {
            Column {
                Text(
                    text = "DISRUPTION & RECOVERY ENGINE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAccentNeon,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "AUTOMATED RE-ROUTING & PASSENGER WELFARE MODULE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateSilverText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Quick Overview metrics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardNavySurface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AIRSPACE RISK INDEX",
                            style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(modifier = Modifier.size(8.dp), color = AlertWarningGold, shape = RoundedCornerShape(2.dp)) {}
                            Text(
                                text = "MODERATE SEA-TAC FOG",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CloudWhite
                                )
                            )
                        }
                    }

                    VerticalDivider(modifier = Modifier.height(32.dp), color = BorderSlateBlue)

                    Column {
                        Text(
                            text = "AFFECTED ROUTINGS",
                            style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                        )
                        Text(
                            text = "${disruptedFlights.size} active legs",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DisruptionRed
                            )
                        )
                    }
                }
            }
        }

        if (disruptedFlights.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardNavySurface)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudQueue, contentDescription = null, tint = SuccessGreen)
                        Text(
                            text = "Clear Airspace - No Disrupted Flows",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = CloudWhite)
                        )
                        Text(
                            text = "All carrier schedules running smoothly under 12 minute latency targets.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText, textAlign = TextAlign.Center)
                        )
                    }
                }
            }
        } else {
            // Interactive Disruption Selector Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SELECT ACTIVE AIRLINE CANCEL/DELAY ALERT:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SlateSilverText,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    disruptedFlights.forEach { flight ->
                        val isSelected = viewModel.selectedDisruptedFlight?.flightNumber == flight.flightNumber
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectedDisruptedFlight = flight },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) SkyDeepBlue else CardNavySurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) DisruptionRed else BorderSlateBlue
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = flight.flightNumber,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CloudWhite
                                            )
                                        )
                                        Text(
                                            text = "${flight.departureAirportCode} → ${flight.arrivalAirportCode}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                                        )
                                    }

                                    Text(
                                        text = "Risk Factor Index: ${flight.disruptionRiskScore}%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (flight.disruptionRiskScore > 75) DisruptionRed else AlertWarningGold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }

                                // Status Badge
                                val badgeColor = if (flight.status == "CANCELLED") DisruptionRed else AlertWarningGold
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(badgeColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = flight.status,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = badgeColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 8.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- RECOVERY ASSISTANCE PANEL ---
            val selectedFlight = viewModel.selectedDisruptedFlight
            if (selectedFlight != null) {
                // Check if user has an active booking registered for this flight
                val userMatchedBooking = bookings.find { it.flightNumber == selectedFlight.flightNumber }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("disruption_recovery_detail_panel"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                        border = BorderStroke(1.dp, DisruptionRed.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = DisruptionRed
                                )
                                Text(
                                    text = "PASSENGER RESCUE PROTOCOL CODES",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CloudWhite,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }

                            // Description of issue
                            Text(
                                text = selectedFlight.delayRiskDescription,
                                style = MaterialTheme.typography.bodySmall.copy(color = CloudWhite)
                            )

                            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

                            // 1. COMPLIMENTARY REBOOKING SECTION
                            Text(
                                text = "1. SUGGESTED COMPLIMENTARY LEG OPTION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SlateSilverText,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SkyDeepBlue)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "SKYLINE ALTERNATIVE FLIGHT",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SkyAccentNeon,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = selectedFlight.suggestedAlternativeFlight,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = CloudWhite
                                            )
                                        )
                                        Text(
                                            text = "Same day, luxury service cabins automatically re-guaranteed.",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = SlateSilverText,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = SkyAccentNeon
                                    )
                                }
                            }

                            // 2. STATED COMPENSATION AND WELFARE
                            Text(
                                text = "2. AUTOMATED PASSENGER COMPENSATORY ELIGIBILITY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SlateSilverText,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            // Compensation logs checklist
                            val compensationList = if (selectedFlight.status == "CANCELLED") {
                                listOf(
                                    Pair("Complimentary Luxury Layover Hotel Voucher", "Full compensation active (Radisson Blue/Sofitel)"),
                                    Pair("Gourmet Dining terminal credit", "Automatic voucher registered to Exec card value: $65"),
                                    Pair("EU261 / DOT Statutory cash eligibility", "Automatic claim initiated for $600 reimbursement credit")
                                )
                            } else {
                                listOf(
                                    Pair("Terminal 5 executive lounge pass upgrade", "Immediate fast-track bypass active"),
                                    Pair("Gourmet meal terminal credit Voucher", "Exec card meal voucher value: $30 unlocked")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                compensationList.forEach { comp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = comp.first,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = CloudWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Text(
                                                text = comp.second,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = SlateSilverText,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

                            // Action: Rebook Complimentary
                            if (userMatchedBooking != null) {
                                Button(
                                    onClick = {
                                        viewModel.applyAlternativeFlightRebook(selectedFlight)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("complimentary_rebook_cta")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.FlightTakeoff, contentDescription = null)
                                        Text(
                                            "EXECUTE COMPLIMENTARY REBOOK ASSISTANT",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SkyDeepBlue)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "To test complimentary rebooking and compensation vouchers automatically, book this flight SK101 or search matching delayed routings inside the primary dashboard.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SlateSilverText,
                                            textAlign = TextAlign.Center
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
