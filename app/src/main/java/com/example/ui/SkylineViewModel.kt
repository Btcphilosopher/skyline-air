package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SkylineViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SkylineRepository.getInstance(application)

    // Streams from Repository
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allFlights: StateFlow<List<Flight>> = repository.allFlights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBoardingPasses: StateFlow<List<BoardingPass>> = repository.allBoardingPasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBaggage: StateFlow<List<BaggageTrack>> = repository.allBaggage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search State ---
    var searchOrigin by mutableStateOf("LHR")
    var searchDestination by mutableStateOf("DXB")
    var isSearching by mutableStateOf(false)

    private val _searchResults = MutableStateFlow<List<Flight>>(emptyList())
    val searchResults: StateFlow<List<Flight>> = _searchResults.asStateFlow()

    // --- Selected Item States ---
    var selectedFlightForBooking by mutableStateOf<Flight?>(null)
    var selectedFareClass by mutableStateOf("ECONOMY") // ECONOMY, PREMIUM, BUSINESS
    var selectedSeatCode by mutableStateOf("12D")
    var bookingInProgress by mutableStateOf(false)
    var activeBookingRefForModal by mutableStateOf<String?>(null)

    // Interactive cabin choices
    val seatRecommendations = mapOf(
        "ECONOMY" to listOf("15A (Extra Legroom)", "15F (Extra Legroom)", "16C", "17D", "18A"),
        "PREMIUM" to listOf("8A (Legroom Seat)", "8B (Quiet Zone)", "9C", "10D", "11F"),
        "BUSINESS" to listOf("1A (Suite)", "2E", "3K (Suite)", "4D (Solo Console)", "4E")
    )

    // --- Baggage Active Tracking State ---
    var searchBaggageTagNum by mutableStateOf("SK9X4A") // seeded tag starts empty or matching pre-loaded booking
    val activeBaggageDetail = MutableStateFlow<BaggageTrack?>(null)

    // --- Disruption Handling State ---
    var selectedDisruptedFlight by mutableStateOf<Flight?>(null)
    var disruptionMessage by mutableStateOf<String?>(null)

    // --- Meal pre-ordering selection ---
    var mealPreferenceInput by mutableStateOf("Premium Steak with Herb Butter")

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            // Set default baggage tag from a booking if one exists after seeding
            repository.allBookings.firstOrNull()?.find { !it.isCheckedIn }?.let {
                // Keep default or set
            }
        }
    }

    // --- Actions ---

    fun executeFlightSearch() {
        if (searchOrigin.isBlank() || searchDestination.isBlank()) return
        isSearching = true
        viewModelScope.launch {
            repository.searchFlights(searchOrigin, searchDestination).collect { flightsList ->
                _searchResults.value = flightsList
                isSearching = false
            }
        }
    }

    fun initiateBookingFlow(flight: Flight) {
        selectedFlightForBooking = flight
        selectedFareClass = "ECONOMY"
        selectedSeatCode = seatRecommendations["ECONOMY"]?.first() ?: "12A"
    }

    fun selectFareClassAndRefreshSeats(fare: String) {
        selectedFareClass = fare
        selectedSeatCode = seatRecommendations[fare]?.first() ?: "12A"
    }

    fun confirmFlightBooking(onComplete: () -> Unit = {}) {
        val flight = selectedFlightForBooking ?: return
        bookingInProgress = true
        viewModelScope.launch {
            val bookingRef = repository.bookFlight(
                flight = flight,
                fareClass = selectedFareClass,
                seat = selectedSeatCode,
                mealPreference = mealPreferenceInput
            )
            activeBookingRefForModal = bookingRef
            selectedFlightForBooking = null // exit flow
            bookingInProgress = false
            onComplete()
        }
    }

    fun performCheckIn(booking: Booking, correspondingFlight: Flight) {
        viewModelScope.launch {
            val pass = repository.checkInForFlight(booking.bookingReference, correspondingFlight, booking)
            searchBaggageTagNum = pass.bookingReference // Set baggage trace reference to boarding pass reference
        }
    }

    fun selectDisruptedFlightForRecovery(flight: Flight) {
        selectedDisruptedFlight = flight
    }

    fun applyAlternativeFlightRebook(flight: Flight) {
        viewModelScope.launch {
            // Rebook flight
            val profile = repository.userProfile.firstOrNull() ?: UserProfile()
            // Update flight status to "REBOOKED" as an indicator
            val rebookedFlight = flight.copy(status = "REBOOKED", isDisrupted = false)
            repository.updateFlight(rebookedFlight)

            // Look up existing booking reference to transfer
            val bookings = repository.allBookings.firstOrNull() ?: emptyList()
            val disruptedRef = bookings.find { it.flightNumber == flight.flightNumber }?.bookingReference
            if (disruptedRef != null) {
                // Cancel disrupted booking and create complimentary booking
                repository.cancelBooking(disruptedRef)
                // Rebook on alternative flight
                val alternatives = flight.suggestedAlternativeFlight.split(" - ")
                val altFlightNum = altFlightNumExtraction(flight.suggestedAlternativeFlight)
                
                // Create a simulated rebooked Flight
                val customAlternative = Flight(
                    flightNumber = altFlightNum,
                    departureAirportCode = flight.departureAirportCode,
                    departureAirportName = flight.departureAirportName,
                    arrivalAirportCode = flight.arrivalAirportCode,
                    arrivalAirportName = flight.arrivalAirportName,
                    departureTime = flight.departureTime + 3 * 3600 * 1000, // departs 3 hrs later
                    arrivalTime = flight.arrivalTime + 3 * 3600 * 1000,
                    basePriceEconomy = flight.basePriceEconomy,
                    basePricePremium = flight.basePricePremium,
                    basePriceBusiness = flight.basePriceBusiness,
                    aircraftModel = "Airbus A350-1000 Premium",
                    status = "ON TIME",
                    gate = "A15 (Rebooked)",
                    terminal = flight.terminal
                )
                repository.saveFlight(customAlternative)
                repository.bookFlight(customAlternative, "BUSINESS", "4C", "Gourmet Seared Salmon")
            }

            selectedDisruptedFlight = null
        }
    }

    private fun altFlightNumExtraction(description: String): String {
        return try {
            description.split(" - ").first().trim()
        } catch(e: Exception) {
            "SK905"
        }
    }

    fun deleteBooking(ref: String) {
        viewModelScope.launch {
            repository.cancelBooking(ref)
        }
    }

    fun lookupBaggageByTag(tagOrRef: String) {
        viewModelScope.launch {
            // Can lookup by Bag Tag (e.g. SK987654) or check matching booking reference
            repository.allBaggage.firstOrNull()?.let { list ->
                val match = list.find { it.tagNumber.equals(tagOrRef, true) || it.flightNumber.equals(tagOrRef, true) }
                if (match != null) {
                    activeBaggageDetail.value = match
                } else {
                    // Try looking up booking, if checked in, grab its baggage
                    val bookings = repository.allBookings.firstOrNull() ?: emptyList()
                    val matchedBooking = bookings.find { it.bookingReference.equals(tagOrRef, true) }
                    if (matchedBooking != null && matchedBooking.isCheckedIn) {
                        val innerMatch = list.find { it.flightNumber == matchedBooking.flightNumber }
                        activeBaggageDetail.value = innerMatch
                    } else {
                        // Create a simulated tracking item if not found to demonstrate interface
                        val dummy = BaggageTrack(
                            tagNumber = tagOrRef.uppercase(),
                            flightNumber = "SK101",
                            status = "LOADED",
                            carousel = "Carousel 8",
                            remarks = "En-route. Baggage scanned at LHR sorting conveyor belt."
                        )
                        repository.insertBaggageTrack(dummy)
                        activeBaggageDetail.value = dummy
                    }
                }
            }
        }
    }

    fun advanceBaggageStateSimulated(tag: String, status: String) {
        viewModelScope.launch {
            repository.advanceBaggageStatus(tag, status)
            // Refresh detailed detail state
            repository.allBaggage.firstOrNull()?.find { it.tagNumber == tag }?.let {
                activeBaggageDetail.value = it
            }
        }
    }

    fun updateMealAndWifiForBooking(booking: Booking, meal: String, wifi: Boolean) {
        viewModelScope.launch {
            val updated = booking.copy(mealPreference = meal, wifiActivated = wifi)
            repository.updateBooking(updated)
        }
    }

    // --- Airport Map pre-loaded list ---
    val testAirportNodes = listOf(
        AirportMapNode("N1", "Concorde First Lounge", "LOUNGE", "Terminal 5, South Pavilion", "LOW", 0, 4, 0.25f, 0.35f),
        AirportMapNode("N2", "Gate A14 Lounge Area", "GATE", "Terminal 5, Pier A", "MEDIUM", 0, 8, 0.5f, 0.15f),
        AirportMapNode("N3", "Gate B48", "GATE", "Terminal 5, Pier B (Elevator Access)", "LOW", 0, 12, 0.85f, 0.6f),
        AirportMapNode("N4", "Main Security FastTrack", "SECURITY", "Terminal 5 Departure Hall", "CONGESTED", 15, 2, 0.1f, 0.75f),
        AirportMapNode("N5", "World Duty Free Shop", "RETAIL", "Terminal 5 central duty free area", "MEDIUM", 0, 6, 0.45f, 0.55f),
        AirportMapNode("N6", "Gordon Ramsay Plane Food", "FOOD", "Terminal 5, Gate A Level 3", "LOW", 5, 5, 0.35f, 0.48f)
    )

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SkylineViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return SkylineViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
