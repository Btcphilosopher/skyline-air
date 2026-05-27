package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class SkylineRepository(private val db: SkylineDatabase) {

    private val dao = db.skylineDao()

    // Streams
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val allFlights: Flow<List<Flight>> = dao.getAllFlights()
    val allBookings: Flow<List<Booking>> = dao.getAllBookings()
    val allBoardingPasses: Flow<List<BoardingPass>> = dao.getAllBoardingPasses()
    val allBaggage: Flow<List<BaggageTrack>> = dao.getAllBaggageTracks()

    // Helper Searches
    fun searchFlights(dep: String, arr: String): Flow<List<Flight>> {
        return dao.searchFlights(dep.uppercase().trim(), arr.uppercase().trim())
    }

    fun getBaggageByFlight(flightNum: String): Flow<BaggageTrack?> = dao.getBaggageByFlight(flightNum)
    fun getBaggageByTag(tagNum: String): Flow<BaggageTrack?> = dao.getBaggageByTag(tagNum)
    fun getBoardingPassByBooking(ref: String): Flow<BoardingPass?> = dao.getBoardingPassByBooking(ref)

    // Mutations (Room safe suspend methods)
    suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        dao.insertUserProfile(profile)
    }

    suspend fun saveFlight(flight: Flight) = withContext(Dispatchers.IO) {
        dao.insertFlights(listOf(flight))
    }

    suspend fun updateFlight(flight: Flight) = withContext(Dispatchers.IO) {
        dao.updateFlight(flight)
    }

    suspend fun updateBooking(booking: Booking) = withContext(Dispatchers.IO) {
        dao.updateBooking(booking)
    }

    // Book a Flight
    suspend fun bookFlight(
        flight: Flight,
        fareClass: String,
        seat: String,
        mealPreference: String = "Standard"
    ): String = withContext(Dispatchers.IO) {
        val ref = (0..5).map { ('A'..'Z').random() }.joinToString("")
        val price = when (fareClass.uppercase()) {
            "BUSINESS" -> flight.basePriceBusiness
            "PREMIUM" -> flight.basePricePremium
            else -> flight.basePriceEconomy
        }
        val booking = Booking(
            bookingReference = ref,
            flightNumber = flight.flightNumber,
            seat = seat,
            fareClass = fareClass.uppercase(),
            pricePaid = price,
            isCheckedIn = false,
            mealPreference = mealPreference
        )
        dao.insertBooking(booking)
        return@withContext ref
    }

    // Cancel Booking
    suspend fun cancelBooking(ref: String) = withContext(Dispatchers.IO) {
        dao.deleteBookingByRef(ref)
        dao.deleteBoardingPassByRef(ref)
    }

    // Check In & Generate Boarding Pass
    suspend fun checkInForFlight(
        ref: String,
        flight: Flight,
        booking: Booking
    ): BoardingPass = withContext(Dispatchers.IO) {
        // Upgrade check-in mark
        val updatedBooking = booking.copy(isCheckedIn = true)
        dao.insertBooking(updatedBooking)

        // Create baggage
        val bagTag = "SK" + (100000..999999).random()
        val baggage = BaggageTrack(
            tagNumber = bagTag,
            flightNumber = flight.flightNumber,
            status = "CHECKED_IN",
            carousel = "Carousel " + (1..12).random(),
            remarks = "Luggage registered at Terminal Check-in Counter"
        )
        dao.insertBaggageTrack(baggage)

        // Generate Boarding Pass
        val ticketNo = "074-" + (1000000000..9999999999).random().toString()
        val boardingPass = BoardingPass(
            ticketNumber = ticketNo,
            bookingReference = ref,
            flightNumber = flight.flightNumber,
            seat = booking.seat,
            fareClass = booking.fareClass,
            departureAirportCode = flight.departureAirportCode,
            arrivalAirportCode = flight.arrivalAirportCode,
            departureAirportName = flight.departureAirportName,
            arrivalAirportName = flight.arrivalAirportName,
            departureTime = flight.departureTime,
            arrivalTime = flight.arrivalTime,
            gate = flight.gate,
            boardingGroup = when(booking.fareClass) {
                "BUSINESS" -> "Group 1"
                "PREMIUM" -> "Group 2"
                else -> "Group 3"
            },
            securityFastTrack = booking.fareClass != "ECONOMY",
            loungeAccess = when(booking.fareClass) {
                "BUSINESS" -> "Skyline Concorde Lounge (Terminal 5)"
                "PREMIUM" -> "Skyline Club Lounge (Terminal 3)"
                else -> "No Lounge Included"
            },
            qrCodePayload = "SKYLINE:${ticketNo}:${flight.departureAirportCode}:${flight.arrivalAirportCode}:${booking.seat}:${booking.fareClass}"
        )
        dao.insertBoardingPass(boardingPass)

        // Update Loyalty Accumulation (e.g. award 1,500 miles on check-in)
        updateMilesOnCheckIn()

        return@withContext boardingPass
    }

    private suspend fun updateMilesOnCheckIn() {
        val currentProfile = dao.getUserProfile().firstOrNull() ?: UserProfile()
        val updated = currentProfile.copy(
            miles = currentProfile.miles + 1200,
            flightsFlown = currentProfile.flightsFlown + 1
        )
        dao.insertUserProfile(updated)
    }

    // Advance Baggage Status (Demo feature for Baggage tracking simulation)
    suspend fun advanceBaggageStatus(tag: String, currentStatus: String) = withContext(Dispatchers.IO) {
        val detail = dao.getBaggageByTag(tag).firstOrNull() ?: return@withContext
        val nextStatus = when (currentStatus) {
            "CHECKED_IN" -> "LOADED"
            "LOADED" -> "IN_TRANSIT"
            "IN_TRANSIT" -> "ARRIVED_CAROUSEL"
            else -> "ARRIVED_CAROUSEL"
        }
        val nextRemarks = when (nextStatus) {
            "LOADED" -> "Secured in cargo hold. Container AV42."
            "IN_TRANSIT" -> "Loaded off container; currently in processing at baggage handling hub."
            "ARRIVED_CAROUSEL" -> "Discharged from baggage vehicle. Ready for pickup at ${detail.carousel}."
            else -> "Processing complete."
        }
        val updated = detail.copy(status = nextStatus, remarks = nextRemarks, lastUpdated = System.currentTimeMillis())
        dao.insertBaggageTrack(updated)
    }

    suspend fun insertBaggageTrack(baggage: BaggageTrack) = withContext(Dispatchers.IO) {
        dao.insertBaggageTrack(baggage)
    }

    // Pre-seed items if database is blank
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val profiles = dao.getUserProfile().firstOrNull()
        if (profiles == null) {
            // Add Profile
            dao.insertUserProfile(UserProfile())

            // Add basic flight routes (Departures/Arrivals)
            val baseTime = System.currentTimeMillis()
            val hour = 3600 * 1000L

            val flightsSeed = listOf(
                Flight(
                    flightNumber = "SK101",
                    departureAirportCode = "LHR",
                    departureAirportName = "London Heathrow",
                    arrivalAirportCode = "DXB",
                    arrivalAirportName = "Dubai International",
                    departureTime = baseTime + 2 * hour, // Departs in 2 hours
                    arrivalTime = baseTime + 9 * hour,
                    basePriceEconomy = 490.0,
                    basePricePremium = 890.0,
                    basePriceBusiness = 1950.0,
                    aircraftModel = "Boeing 777X",
                    status = "BOARDING",
                    gate = "A14",
                    terminal = "Terminal 5",
                    disruptionRiskScore = 5,
                    delayRiskDescription = "Standard weather. Highly likely to arrive on schedule."
                ),
                Flight(
                    flightNumber = "SK204",
                    departureAirportCode = "JFK",
                    departureAirportName = "New York JFK",
                    arrivalAirportCode = "FRA",
                    arrivalAirportName = "Frankfurt International",
                    departureTime = baseTime + 6 * hour,
                    arrivalTime = baseTime + 14 * hour,
                    basePriceEconomy = 580.0,
                    basePricePremium = 980.0,
                    basePriceBusiness = 2400.0,
                    aircraftModel = "Airbus A350-1000",
                    status = "ON TIME",
                    gate = "B18",
                    terminal = "Terminal 4",
                    disruptionRiskScore = 12,
                    delayRiskDescription = "Minor weather congestion over the North Atlantic, under active navigation management."
                ),
                Flight(
                    flightNumber = "SK310",
                    departureAirportCode = "SIN",
                    departureAirportName = "Singapore Changi",
                    arrivalAirportCode = "HND",
                    arrivalAirportName = "Tokyo Haneda",
                    departureTime = baseTime + 18 * hour,
                    arrivalTime = baseTime + 25 * hour,
                    basePriceEconomy = 410.0,
                    basePricePremium = 780.0,
                    basePriceBusiness = 1850.0,
                    aircraftModel = "Boeing 787-10 Dreamliner",
                    status = "DELAYED",
                    delayDurationMinutes = 45,
                    gate = "C23",
                    terminal = "Terminal 3",
                    disruptionRiskScore = 55,
                    delayRiskDescription = "Late incoming aircraft arriving from Tokyo due to ground weather routing. Delays expected."
                ),
                Flight(
                    flightNumber = "SK440",
                    departureAirportCode = "CDG",
                    departureAirportName = "Paris Charles de Gaulle",
                    arrivalAirportCode = "LHR",
                    arrivalAirportName = "London Heathrow",
                    departureTime = baseTime + 12 * hour,
                    arrivalTime = baseTime + 13 * hour,
                    basePriceEconomy = 140.0,
                    basePricePremium = 280.0,
                    basePriceBusiness = 490.0,
                    aircraftModel = "Airbus A320neo",
                    status = "ON TIME",
                    gate = "A4",
                    terminal = "Terminal 2E",
                    disruptionRiskScore = 4
                ),
                Flight(
                    flightNumber = "SK502",
                    departureAirportCode = "LHR",
                    departureAirportName = "London Heathrow",
                    arrivalAirportCode = "SIN",
                    arrivalAirportName = "Singapore Changi",
                    departureTime = baseTime + 36 * hour,
                    arrivalTime = baseTime + 49 * hour,
                    basePriceEconomy = 690.0,
                    basePricePremium = 1290.0,
                    basePriceBusiness = 3200.0,
                    aircraftModel = "Airbus A380-800",
                    status = "ON TIME",
                    gate = "A15",
                    terminal = "Terminal 5",
                    disruptionRiskScore = 9,
                    delayRiskDescription = "Favorable reports. No issues anticipated as aircraft is already on stand."
                ),
                Flight(
                    flightNumber = "SK902",
                    departureAirportCode = "HND",
                    departureAirportName = "Tokyo Haneda",
                    arrivalAirportCode = "LAX",
                    arrivalAirportName = "Los Angeles International",
                    departureTime = baseTime + 1 * hour,
                    arrivalTime = baseTime + 11 * hour,
                    basePriceEconomy = 750.0,
                    basePricePremium = 1350.0,
                    basePriceBusiness = 3500.0,
                    aircraftModel = "Boeing 777-300ER",
                    status = "CANCELLED",
                    gate = "A11",
                    terminal = "Terminal I",
                    disruptionRiskScore = 100,
                    isDisrupted = true,
                    delayRiskDescription = "Cancelled due to severe typhoon weather disruption affecting landing routes in LAX. Airspace restrictions in place.",
                    suggestedAlternativeFlight = "SK906 - Departs tomorrow 09:00 UTC (Rebooked on Premium A350)"
                )
            )

            dao.insertFlights(flightsSeed)

            // Seed an active upcoming flight booking already registered to Vance
            val myUpcomingFlight = flightsSeed[0] // SK101 departs in 2h
            val booking = Booking(
                bookingReference = "SK9X4A",
                flightNumber = myUpcomingFlight.flightNumber,
                passengerName = "Alexander Vance",
                seat = "4D",
                fareClass = "BUSINESS",
                pricePaid = 1950.0,
                isCheckedIn = false,
                mealPreference = "Exquisite Steak with Truffle Herb Glaze",
                wifiActivated = false,
                bookingDate = baseTime - 4 * hour
            )
            dao.insertBooking(booking)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: SkylineRepository? = null

        fun getInstance(context: Context): SkylineRepository {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    SkylineDatabase::class.java,
                    "skyline_carrier.db"
                ).build()
                val repo = SkylineRepository(db)
                INSTANCE = repo
                repo
            }
        }
    }
}
