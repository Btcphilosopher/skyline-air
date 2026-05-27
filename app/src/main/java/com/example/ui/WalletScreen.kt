package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import kotlin.random.Random
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BoardingPass
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: SkylineViewModel,
    modifier: Modifier = Modifier
) {
    val passes by viewModel.allBoardingPasses.collectAsState()
    val bookings by viewModel.allBookings.collectAsState()

    var activePassIndex by remember { mutableIntStateOf(0) }
    var selectedMealForUpgrade by remember { mutableStateOf("") }
    var wifiCheckedState by remember { mutableStateOf(false) }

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
        // --- Header ---
        item {
            Column {
                Text(
                    text = "DIGITAL BOARDING PASSES",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyAccentNeon,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "OFFLINE TRAVEL CONTINUITY READY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = SlateSilverText
                    )
                )
            }
        }

        if (passes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardNavySurface)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = SlateSilverText,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "No Boarding Passes Generated",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CloudWhite
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "To generate offline digital wallets, please complete check-in on an active reservation in the dashboard.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SlateSilverText,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        } else {
            // Multi-pass index pagination row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECT CARRIER TICKET:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SlateSilverText,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(end = 4.dp)
                    )

                    passes.forEachIndexed { idx, pass ->
                        val isSelected = activePassIndex == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) SkyAccentNeon else CardNavySurface)
                                .clickable {
                                    activePassIndex = idx
                                    // Load current values
                                    val matchB = bookings.find { it.bookingReference == pass.bookingReference }
                                    selectedMealForUpgrade = matchB?.mealPreference ?: "Standard"
                                    wifiCheckedState = matchB?.wifiActivated ?: false
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = pass.flightNumber,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) SkyMidnightNavy else CloudWhite
                                )
                            )
                        }
                    }
                }
            }

            // --- The Boarding Pass Ticket Layout ---
            val pass = passes.getOrNull(activePassIndex) ?: passes.first()
            val associatedBooking = bookings.find { it.bookingReference == pass.bookingReference }

            item {
                WalletBoardingPassCard(pass = pass)
            }

            // --- SERVICES UPGRADE BOARD ---
            associatedBooking?.let { b ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("in_flight_services_panel"),
                        colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderSlateBlue)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = SkyAccentNeon,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "IN-FLIGHT CABIN SERVICES PLATFORM",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CloudWhite,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }

                            Text(
                                text = "Personalize your journey. Upgrade dining, configure onboard high-speed satellite Wi-Fi, or update dietary requirements.",
                                style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                            )

                            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

                            // Custom Meal Upgrade
                            Text(
                                text = "UPGRADE MEAL PREFERENCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SlateSilverText
                                )
                            )

                            // Preloaded Meal Suggestions
                            val meals = listOf(
                                "Premium Steak with Herb Butter",
                                "Blackened Sea Bass in Dill Emulsion",
                                "Gnocchi & Truffle Mushroom (Vegan)",
                                "Halal Seared Salmon with Asparagus"
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                meals.forEach { meal ->
                                    val isMealSel = selectedMealForUpgrade == meal
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(30.dp))
                                            .background(if (isMealSel) SkyAccentNeon else SkyDeepBlue)
                                            .clickable {
                                                selectedMealForUpgrade = meal
                                                viewModel.updateMealAndWifiForBooking(b, meal, wifiCheckedState)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = meal.split(" ").getOrNull(1) ?: meal,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isMealSel) SkyMidnightNavy else CloudWhite
                                            )
                                        )
                                    }
                                }
                            }

                            // Custom Text Meal
                            OutlinedTextField(
                                value = selectedMealForUpgrade,
                                onValueChange = {
                                    selectedMealForUpgrade = it
                                    viewModel.updateMealAndWifiForBooking(b, it, wifiCheckedState)
                                },
                                label = { Text("Special Dietary Tag") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SkyAccentNeon,
                                    unfocusedBorderColor = BorderSlateBlue,
                                    focusedTextColor = CloudWhite,
                                    unfocusedTextColor = CloudWhite,
                                    focusedLabelColor = SkyAccentNeon,
                                    unfocusedLabelColor = SlateSilverText
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Highspeed Wi-Fi Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SkyDeepBlue)
                                    .clickable {
                                        val ns = !wifiCheckedState
                                        wifiCheckedState = ns
                                        viewModel.updateMealAndWifiForBooking(
                                            b,
                                            selectedMealForUpgrade,
                                            ns
                                        )
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Wifi,
                                        contentDescription = null,
                                        tint = if (wifiCheckedState) SuccessGreen else SlateSilverText
                                    )
                                    Column {
                                        Text(
                                            text = "Satellite High-Speed Wi-Fi",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = CloudWhite
                                            )
                                        )
                                        Text(
                                            text = "Streaming Tier complimentary for Elite Members",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = SlateSilverText,
                                                fontSize = 9.sp
                                            )
                                        )
                                    }
                                }

                                Switch(
                                    checked = wifiCheckedState,
                                    onCheckedChange = {
                                        wifiCheckedState = it
                                        viewModel.updateMealAndWifiForBooking(
                                            b,
                                            selectedMealForUpgrade,
                                            it
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = SuccessGreen,
                                        checkedTrackColor = SuccessGreen.copy(alpha = 0.5f)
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

@Composable
fun WalletBoardingPassCard(
    pass: BoardingPass
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_boarding_ticket_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CloudWhite)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Sky Gradient banner in Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF0F1E36), Color(0xFF1E3A8A))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SKYLINE SUP-PASS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SkyAccentNeon,
                                letterSpacing = 2.sp
                            )
                        )
                        Text(
                            text = pass.flightNumber,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = CloudWhite
                            )
                        )
                    }

                    // Elite status note
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFB300))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PLATiNUM ELITE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            // Ticket main center body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Airport codes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = pass.departureAirportCode,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = SkyMidnightNavy
                            )
                        )
                        Text(
                            text = pass.departureAirportName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF475569),
                                fontSize = 10.sp
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AirplanemodeActive,
                            contentDescription = null,
                            tint = SkyRoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "A350-1000",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF475569),
                                fontSize = 8.sp
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = pass.arrivalAirportCode,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = SkyMidnightNavy
                            )
                        )
                        Text(
                            text = pass.arrivalAirportName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF475569),
                                fontSize = 10.sp,
                                textAlign = TextAlign.End
                            )
                        )
                    }
                }

                // Security / Lounge Indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pass.securityFastTrack) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE2F0EA))
                                .padding(8.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.FlashOn,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "FAST TRACK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF104A35),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                                Text(
                                    text = "PRIORITY SECURITY OK",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 10.sp,
                                        color = Color(0xFF155E43)
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEFF6FF))
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalBar,
                                    contentDescription = null,
                                    tint = SkyRoyalBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "LOUNGE ACCESS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFF1E3A8A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                )
                            }
                            Text(
                                text = pass.loungeAccess,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    color = Color(0xFF1E40AF)
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Flight specifics line: Seat, gate, group, duration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "SEAT",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
                        )
                        Text(
                            text = pass.seat,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SkyMidnightNavy
                            )
                        )
                    }

                    Column {
                        Text(
                            text = "GATE",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
                        )
                        Text(
                            text = pass.gate,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SkyMidnightNavy
                            )
                        )
                    }

                    Column {
                        Text(
                            text = "GROUP",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
                        )
                        Text(
                            text = pass.boardingGroup,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SkyMidnightNavy
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "BOARD TIMING",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
                        )
                        Text(
                            text = formatTime(pass.departureTime - 45 * 60 * 1000L), // Boarding departs minus 45 mins
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        )
                    }
                }

                // Dotted break line
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(vertical = 4.dp)
                ) {
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        pathEffect = pathEffect,
                        strokeWidth = 2f
                    )
                }

                // Barcode scanner simulator block
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Draw a detailed mockup of a clean airline optical barcode ticket
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(64.dp)
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0))
                            .padding(4.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draw realistic vertical barcode lines with variable spacing
                            val count = 65
                            val widthUnit = size.width / count
                            val random = Random(42) // Consistent generation
                            for (i in 0 until count) {
                                val isWhite = random.nextBoolean() || i == 0 || i == count - 1
                                if (!isWhite) {
                                    val strokeW = if (random.nextBoolean()) widthUnit * 1.5f else widthUnit * 0.7f
                                    drawLine(
                                        color = Color.Black,
                                        start = Offset(i * widthUnit, 0f),
                                        end = Offset(i * widthUnit, size.height),
                                        strokeWidth = strokeW
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "IATA ENCODED: " + pass.ticketNumber,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF64748B),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.LockClock,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "Continuous security active. Refreshed < 10s ago.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 8.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                }
            }
        }
    }
}
