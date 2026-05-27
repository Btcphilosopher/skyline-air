package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: String = "me",
    val name: String = "Alexander Vance",
    val tier: String = "PLATINUM", // SILVER, GOLD, PLATINUM
    val miles: Int = 142800,
    val tierProgress: Float = 0.85f, // percentage to maintain/upgrade
    val flightsFlown: Int = 48,
    val countriesVisited: Int = 19,
    val continentBadges: String = "Europe Explorer,Asia Hub,Transatlantic Ace,Pacific Cruiser", // Split by comma
    val statusStreakWeeks: Int = 12,
    val spendAnalyticsUsd: Double = 18450.0,
    val cheapestRoute: String = "LHR to CDG ($149)",
    val mostVisitedHub: String = "Dubai International (DXB)"
)

@Entity(tableName = "flights")
data class Flight(
    @PrimaryKey val flightNumber: String, // e.g. "SK901"
    val departureAirportCode: String,
    val departureAirportName: String,
    val arrivalAirportCode: String,
    val arrivalAirportName: String,
    val departureTime: Long, // Epoch timestamp (ms)
    val arrivalTime: Long, // Epoch timestamp (ms)
    val basePriceEconomy: Double,
    val basePricePremium: Double,
    val basePriceBusiness: Double,
    val aircraftModel: String = "Airbus A350-1000",
    val status: String = "ON TIME", // ON TIME, DELAYED, CANCELLED, BOARDING, DEPARTED
    val delayDurationMinutes: Int = 0,
    val gate: String = "B48",
    val terminal: String = "T5",
    val disruptionRiskScore: Int = 8, // 0 to 100 percentage
    val delayRiskDescription: String = "Excellent outlook. Clear skies at departure and destination.",
    val isDisrupted: Boolean = false,
    val suggestedAlternativeFlight: String = "SK905 - Departs 2h later (Complimentary Rebook)"
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val bookingReference: String, // e.g. "FX78QP"
    val flightNumber: String,
    val passengerName: String = "Alexander Vance",
    val seat: String,
    val fareClass: String, // ECONOMY, PREMIUM, BUSINESS
    val pricePaid: Double,
    val isCheckedIn: Boolean = false,
    val mealPreference: String = "Standard", // Vegetarian, Standard, Halal, etc.
    val wifiActivated: Boolean = false,
    val onboardingSuggestedMeals: String = "Seared Salmon with Herb Glaze, Truffle Gnocchi",
    val bookingDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "boarding_passes")
data class BoardingPass(
    @PrimaryKey val ticketNumber: String, // e.g. "074-1234567890"
    val bookingReference: String,
    val flightNumber: String,
    val passengerName: String = "Alexander Vance",
    val seat: String = "12A",
    val fareClass: String, // ECONOMY, PREMIUM, BUSINESS
    val departureAirportCode: String,
    val arrivalAirportCode: String,
    val departureAirportName: String,
    val arrivalAirportName: String,
    val departureTime: Long,
    val arrivalTime: Long,
    val gate: String = "B48",
    val boardingGroup: String = "Group 1",
    val securityFastTrack: Boolean = true,
    val loungeAccess: String = "Skyline Concorde Lounge (Terminal 5)",
    val qrCodePayload: String = "SKYLINE:074-1234567890:LHR:DXB:12A:PLATINUM",
    val isOfflineAvailable: Boolean = true
)

@Entity(tableName = "baggage")
data class BaggageTrack(
    @PrimaryKey val tagNumber: String, // e.g. "SK987654"
    val flightNumber: String,
    val status: String, // CHECKED_IN, LOADED, IN_TRANSIT, ARRIVED_CAROUSEL
    val carousel: String = "Carousel 4",
    val lastUpdated: Long = System.currentTimeMillis(),
    val remarks: String = "Loaded onto aircraft container AK6"
)

// Helper class for airport navigation node
data class AirportMapNode(
    val id: String,
    val name: String,
    val type: String, // GATE, LOUNGE, SECURITY, RETAIL, FOOD
    val locationDescription: String,
    val occupancyStatus: String, // LOW, MEDIUM, CONGESTED
    val waitTimeMinutes: Int = 0,
    val walkingTimeMinutesFromLobby: Int = 5,
    val xOffset: Float = 0.5f, // Position on virtual map from 0.0 to 1.0f
    val yOffset: Float = 0.5f
)
