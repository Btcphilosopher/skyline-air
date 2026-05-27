package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SkylineViewModel,
    onNavigateToWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val flights by viewModel.allFlights.collectAsState()
    val bookings by viewModel.allBookings.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    var showBookingDialog by remember { mutableStateOf(false) }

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
        // --- Core Header ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SKYLINE AIR",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = SkyAccentNeon
                        ),
                        modifier = Modifier.testTag("app_brand_logo")
                    )
                    Text(
                        text = "GLOBAL OPERATIONAL CARRIER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SlateSilverText,
                            letterSpacing = 1.sp
                        )
                    )
                }

                // Status Badge Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E3E5C))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = SuccessGreen
                        ) {}
                        Text(
                            text = "LIVE FEED ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CloudWhite
                            )
                        )
                    }
                }
            }
        }

        // --- 1. ⭐ LOYALTY CARD ---
        profile?.let { user ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("loyalty_card"),
                    colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(CardNavySurface, Color(0xFF1E355E))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Member tier line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = user.name.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = CloudWhite
                                        )
                                    )
                                    Text(
                                        text = "SKYLINE EXECUTIVE CLUB #084-219",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SlateSilverText,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }

                                // Elite Tier Label
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color(0xFFD8B4FE), Color(0xFF818CF8))
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = user.tier,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SkyMidnightNavy
                                        )
                                    )
                                }
                            }

                            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

                            // Stats section
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "AVAILABLE MILES",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                                    )
                                    Text(
                                        text = String.format("%,d", user.miles),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = SkyAccentNeon
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "STATUS STREAK",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.LocalActivity,
                                            contentDescription = "Streak",
                                            tint = AlertWarningGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${user.statusStreakWeeks} weeks",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = CloudWhite
                                            )
                                        )
                                    }
                                }
                            }

                            // Progress to maintain tier
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Tier Retention Program",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                                    )
                                    Text(
                                        text = "${(user.tierProgress * 100).toInt()}% Retained",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SkyAccentNeon,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { user.tierProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = SkyAccentNeon,
                                    trackColor = BorderSlateBlue
                                )
                            }

                            // Badges & Analytics Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "FLOWN",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SlateSilverText,
                                            fontSize = 9.sp
                                        )
                                    )
                                    Text(
                                        text = "${user.flightsFlown} flights",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CloudWhite
                                        )
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "VISITED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SlateSilverText,
                                            fontSize = 9.sp
                                        )
                                    )
                                    Text(
                                        text = "${user.countriesVisited} countries",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CloudWhite
                                        )
                                    )
                                }
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text(
                                        text = "TOTAL SPEND",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SlateSilverText,
                                            fontSize = 9.sp
                                        )
                                    )
                                    Text(
                                        text = "$${String.format("%,.0f", user.spendAnalyticsUsd)}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = CloudWhite
                                        )
                                    )
                                }
                            }

                            // Continent Badges Sub-list
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "CONTINENT EXPLORER BADGES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SlateSilverText,
                                        fontSize = 10.sp
                                    )
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    user.continentBadges.split(",").forEach { badgeName ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(30.dp))
                                                .background(Color(0xFF203253))
                                                .border(
                                                    1.dp,
                                                    BorderSlateBlue,
                                                    RoundedCornerShape(30.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Verified,
                                                    contentDescription = null,
                                                    tint = SkyAccentNeon,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = badgeName,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = CloudWhite,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold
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
        }

        // --- 2. ✈️ FLIGHT BOOKING ENGINE ENGINE ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flight_booking_engine"),
                colors = CardDefaults.cardColors(containerColor = CardNavySurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSlateBlue)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "FLIGHT BOOKING ENGINE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = CloudWhite,
                            letterSpacing = 0.5.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Origin
                        OutlinedTextField(
                            value = viewModel.searchOrigin,
                            onValueChange = { viewModel.searchOrigin = it },
                            label = { Text("ORIGIN (3-Letter)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("origin_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyAccentNeon,
                                unfocusedBorderColor = BorderSlateBlue,
                                focusedTextColor = CloudWhite,
                                unfocusedTextColor = CloudWhite,
                                focusedLabelColor = SkyAccentNeon,
                                unfocusedLabelColor = SlateSilverText
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Next
                            )
                        )

                        // Interchange button
                        IconButton(
                            onClick = {
                                val temp = viewModel.searchOrigin
                                viewModel.searchOrigin = viewModel.searchDestination
                                viewModel.searchDestination = temp
                            },
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.SwapHoriz,
                                contentDescription = "Swap",
                                tint = SkyAccentNeon
                            )
                        }

                        // Destination
                        OutlinedTextField(
                            value = viewModel.searchDestination,
                            onValueChange = { viewModel.searchDestination = it },
                            label = { Text("DESTINATION") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("destination_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyAccentNeon,
                                unfocusedBorderColor = BorderSlateBlue,
                                focusedTextColor = CloudWhite,
                                unfocusedTextColor = CloudWhite,
                                focusedLabelColor = SkyAccentNeon,
                                unfocusedLabelColor = SlateSilverText
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Search
                            )
                        )
                    }

                    Button(
                        onClick = { viewModel.executeFlightSearch() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("search_flights_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (viewModel.isSearching) {
                            CircularProgressIndicator(
                                color = CloudWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                                Text(
                                    "SEARCH DIRECT FLIGHTS",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                )
                            }
                        }
                    }

                    // Flexible Date Pricing quick banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SkyDeepBlue)
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = SkyAccentNeon,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Flexible Date Pricing active: -15% saver fare on Wed departures.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SlateSilverText,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- 3. SEARCH RESULTS LIST OR ALL SCHEDULES ---
        item {
            val hasSearched = searchResults.isNotEmpty()
            val listHeader = if (hasSearched) "MATCHING DIRECT SELECTIONS" else "GLOBAL MAIN DEPARTURES"
            val displayList = if (hasSearched) searchResults else flights

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = listHeader,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateSilverText,
                        letterSpacing = 1.sp
                    )
                )

                if (displayList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardNavySurface)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.AirplanemodeInactive,
                                contentDescription = null,
                                tint = SlateSilverText,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "No Scheduled Flights Found",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CloudWhite
                                )
                            )
                            Text(
                                text = "Try modifying search origin or destination parameters.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SlateSilverText,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                } else {
                    displayList.forEach { flight ->
                        FlightCardRow(
                            flight = flight,
                            onBookClick = {
                                viewModel.initiateBookingFlow(flight)
                                showBookingDialog = true
                            }
                        )
                    }
                }
            }
        }

        // --- 4. EXSITING RESERVATIONS LIST ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ACTIVE ITINERARIES",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = SlateSilverText,
                        letterSpacing = 1.sp
                    )
                )

                if (bookings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardNavySurface)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active bookings. Use flight engine above to schedule.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SlateSilverText,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                } else {
                    bookings.forEach { booking ->
                        val matchingFlight = flights.find { it.flightNumber == booking.flightNumber } ?: Flight(
                            flightNumber = booking.flightNumber,
                            departureAirportCode = "LHR",
                            departureAirportName = "London Heathrow",
                            arrivalAirportCode = "DXB",
                            arrivalAirportName = "Dubai Intl",
                            departureTime = System.currentTimeMillis() + 4 * 3600 * 1000,
                            arrivalTime = System.currentTimeMillis() + 11 * 3600 * 1000,
                            basePriceEconomy = 500.0,
                            basePricePremium = 800.0,
                            basePriceBusiness = 1200.0
                        )

                        BookingItineraryCard(
                            booking = booking,
                            flight = matchingFlight,
                            onCheckInClick = { viewModel.performCheckIn(booking, matchingFlight) },
                            onCancelClick = { viewModel.deleteBooking(booking.bookingReference) },
                            onManageServices = { onNavigateToWallet() }
                        )
                    }
                }
            }
        }
    }

    // --- SEAT + CABIN CHOOSE BOOKING MODAL ---
    if (showBookingDialog && viewModel.selectedFlightForBooking != null) {
        val flight = viewModel.selectedFlightForBooking!!
        AlertDialog(
            onDismissRequest = { showBookingDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.EventSeat, contentDescription = null, tint = SkyAccentNeon)
                    Text(
                        text = "Cabin Experience Configuration",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = CloudWhite
                        )
                    )
                }
            },
            containerColor = CardNavySurface,
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Flight Route Display
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SkyMidnightNavy)
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = flight.flightNumber,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SkyAccentNeon
                                    )
                                )
                                Text(
                                    text = flight.aircraftModel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    flight.departureAirportCode,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = CloudWhite
                                    )
                                )
                                Icon(
                                    Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = SlateSilverText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    flight.arrivalAirportCode,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = CloudWhite
                                    )
                                )
                            }
                        }
                    }

                    // 1. --- Fare Class Comparison ---
                    Text(
                        text = "1. FARE CLASS COMPARISON",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SlateSilverText
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ECONOMY", "PREMIUM", "BUSINESS").forEach { fareClass ->
                            val isSelected = viewModel.selectedFareClass == fareClass
                            val price = when(fareClass) {
                                "BUSINESS" -> flight.basePriceBusiness
                                "PREMIUM" -> flight.basePricePremium
                                else -> flight.basePriceEconomy
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) SkyRoyalBlue else SkyDeepBlue)
                                    .border(
                                        1.dp,
                                        if (isSelected) SkyAccentNeon else BorderSlateBlue,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        viewModel.selectFareClassAndRefreshSeats(fareClass)
                                    }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = fareClass,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) CloudWhite else SlateSilverText
                                        )
                                    )
                                    Text(
                                        text = "$${price.toInt()}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = if (isSelected) SkyAccentNeon else CloudWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Upgrade summary details
                    val perks = when(viewModel.selectedFareClass) {
                        "BUSINESS" -> "Incl. Lay-flat suite, 2x 32kg bags, Concorde Lounge access, Premium Dining."
                        "PREMIUM" -> "Incl. Extra 6\" legroom, 2x 23kg bags, priority boarding, upgraded meals."
                        else -> "Incl. Standard cabin seat, 1x 23kg bag, dynamic digital entertainment."
                    }
                    Text(
                        text = perks,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SlateSilverText,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // 2. --- Choose Seat / Recommendation ---
                    Text(
                        text = "2. CABIN SEAT ENGINE & REC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SlateSilverText
                        )
                    )

                    // List of seat choices
                    val seatsList = viewModel.seatRecommendations[viewModel.selectedFareClass] ?: emptyList()
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(seatsList) { seat ->
                            val isSelectedSeat = viewModel.selectedSeatCode == seat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelectedSeat) SkyAccentNeon else SkyDeepBlue)
                                    .clickable {
                                        viewModel.selectedSeatCode = seat
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = seat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelectedSeat) SkyMidnightNavy else CloudWhite
                                    )
                                )
                            }
                        }
                    }

                    // 3. --- Pre-Order Meals ---
                    Text(
                        text = "3. PLATINUM MEAL PRE-ORDER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SlateSilverText
                        )
                    )

                    OutlinedTextField(
                        value = viewModel.mealPreferenceInput,
                        onValueChange = { viewModel.mealPreferenceInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("meal_choice_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyAccentNeon,
                            unfocusedBorderColor = BorderSlateBlue,
                            focusedTextColor = CloudWhite,
                            unfocusedTextColor = CloudWhite
                        ),
                        placeholder = { Text("e.g. Vegetarian, Seared Sea Bass") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmFlightBooking {
                            showBookingDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_booking_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("CONFIRM BOOKING")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBookingDialog = false }) {
                    Text("DISCARD", color = SlateSilverText)
                }
            }
        )
    }

    // --- Dynamic confirmation dialog helper ---
    if (viewModel.activeBookingRefForModal != null) {
        val ref = viewModel.activeBookingRefForModal!!
        AlertDialog(
            onDismissRequest = { viewModel.activeBookingRefForModal = null },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) },
            title = { Text("Operational Reservation Secured", color = CloudWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "BOOKING REFERENCE CODE",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText, letterSpacing = 1.sp)
                    )
                    Text(
                        text = ref,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = SkyAccentNeon
                        )
                    )
                    Text(
                        text = "Your booking is registered in the GDS system. Check-in is now unlocked under active itineraries.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium.copy(color = CloudWhite)
                    )
                }
            },
            containerColor = CardNavySurface,
            confirmButton = {
                Button(
                    onClick = { viewModel.activeBookingRefForModal = null },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue)
                ) {
                    Text("DONE")
                }
            }
        )
    }
}

@Composable
fun FlightCardRow(
    flight: Flight,
    onBookClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flight_row_${flight.flightNumber}"),
        colors = CardDefaults.cardColors(containerColor = CardNavySurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row status & aircraft
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.AirplanemodeActive,
                        contentDescription = null,
                        tint = SkyAccentNeon,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = flight.flightNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CloudWhite
                        )
                    )
                    Text(
                        text = "•  ${flight.aircraftModel}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                    )
                }

                // Flight Status Badge
                val (statusColor, statusBg) = when(flight.status) {
                    "DELAYED" -> Pair(AlertWarningGold, Color(0xFF332915))
                    "BOARDING" -> Pair(SkyAccentNeon, Color(0xFF0F313D))
                    "CANCELLED" -> Pair(DisruptionRed, Color(0xFF3A1C1C))
                    else -> Pair(SuccessGreen, Color(0xFF102D21))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (flight.delayDurationMinutes > 0) "DELAYED +${flight.delayDurationMinutes}M" else flight.status,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // Middle Route Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Origin
                Column {
                    Text(
                        text = flight.departureAirportCode,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = CloudWhite
                        )
                    )
                    Text(
                        text = "DEP ${formatTime(flight.departureTime)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                    )
                }

                // Plane travel indicator line
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Direct Flight",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = SlateSilverText
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = BorderSlateBlue
                        )
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = SkyAccentNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = BorderSlateBlue
                        )
                    }
                    Text(
                        text = flight.terminal + " • Gate " + flight.gate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = SlateSilverText
                        )
                    )
                }

                // Destination
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = flight.arrivalAirportCode,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = CloudWhite
                        )
                    )
                    Text(
                        text = "ARR ${formatTime(flight.arrivalTime)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                    )
                }
            }

            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

            // Bottom Fare pricing bar & book
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(text = "ECONOMY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = SlateSilverText))
                        Text(text = "$${flight.basePriceEconomy.toInt()}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = CloudWhite))
                    }
                    Column {
                        Text(text = "BUSINESS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = SlateSilverText))
                        Text(text = "$${flight.basePriceBusiness.toInt()}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SkyAccentNeon))
                    }
                }

                if (flight.status != "CANCELLED") {
                    Button(
                        onClick = onBookClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "CONFIGURE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Text(
                        text = "FLIGHT HALTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DisruptionRed
                        ),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BookingItineraryCard(
    booking: Booking,
    flight: Flight,
    onCheckInClick: () -> Unit,
    onCancelClick: () -> Unit,
    onManageServices: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("itinerary_${booking.bookingReference}"),
        colors = CardDefaults.cardColors(containerColor = CardNavySurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (booking.isCheckedIn) SuccessGreen.copy(alpha = 0.4f) else BorderSlateBlue)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Booking ref plus status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PRE-RESERVAL REF",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText)
                    )
                    Text(
                        text = booking.bookingReference,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyAccentNeon,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (booking.isCheckedIn) Color(0xFF102D21) else Color(0xFF332915))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(6.dp),
                            shape = CircleShape,
                            color = if (booking.isCheckedIn) SuccessGreen else AlertWarningGold
                        ) {}
                        Text(
                            text = if (booking.isCheckedIn) "READY TO BOARD" else "CHECK-IN UNLOCKED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (booking.isCheckedIn) SuccessGreen else AlertWarningGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            // Flight details in row summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = flight.departureAirportCode,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = CloudWhite)
                        )
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = SlateSilverText, modifier = Modifier.size(12.dp))
                        Text(
                            text = flight.arrivalAirportCode,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = CloudWhite)
                        )
                    }
                    Text(
                        text = flight.flightNumber + " • Class: " + booking.fareClass + " • Seat " + booking.seat,
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateSilverText)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "DEP DATE",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateSilverText, fontSize = 8.sp)
                    )
                    Text(
                        text = formatFullDate(flight.departureTime),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = CloudWhite)
                    )
                }
            }

            // Inflight Custom Selections Box (Preordered Meal + Wifi status)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SkyDeepBlue)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = SkyAccentNeon, modifier = Modifier.size(12.dp))
                            Text(
                                text = "Preordered Meal Select:",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = SlateSilverText)
                            )
                        }
                        Text(
                            text = booking.mealPreference,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = CloudWhite, fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Wifi, contentDescription = null, tint = if (booking.wifiActivated) SuccessGreen else SlateSilverText, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (booking.wifiActivated) "Onboard Wi-Fi Active" else "Wi-Fi Option Open",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = if (booking.wifiActivated) SuccessGreen else SlateSilverText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Divider(color = BorderSlateBlue.copy(alpha = 0.5f))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCancelClick,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("CANCEL TRIP", color = DisruptionRed.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (!booking.isCheckedIn) {
                    Button(
                        onClick = onCheckInClick,
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("check_in_btn_${booking.bookingReference}"),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "AUTO CHECK-IN & ACTIVATE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                } else {
                    Button(
                        onClick = onManageServices,
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyRoyalBlue),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.CardTravel, contentDescription = null, modifier = Modifier.size(12.dp))
                            Text(
                                "SHOW BOARDING WALLET",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper formats
fun formatTime(epoch: Long): String {
    return try {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.format(Date(epoch))
    } catch (e: Exception) {
        "14:00"
    }
}

fun formatFullDate(epoch: Long): String {
    return try {
        val sdf = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        sdf.format(Date(epoch))
    } catch (e: Exception) {
        "Wed, 28 May"
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Suppress("UnusedReceiverParameter")
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}

@Composable
fun rememberScrollState(): androidx.compose.foundation.ScrollState {
    return androidx.compose.foundation.rememberScrollState()
}
