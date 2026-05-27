package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SkylineDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 'me' LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // --- Flights ---
    @Query("SELECT * FROM flights ORDER BY departureTime ASC")
    fun getAllFlights(): Flow<List<Flight>>

    @Query("SELECT * FROM flights WHERE departureAirportCode = :dep AND arrivalAirportCode = :arr")
    fun searchFlights(dep: String, arr: String): Flow<List<Flight>>

    @Query("SELECT * FROM flights WHERE flightNumber = :flightNum LIMIT 1")
    fun getFlightByNumber(flightNum: String): Flow<Flight?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlights(flights: List<Flight>)

    @Update
    suspend fun updateFlight(flight: Flight)

    // --- Bookings ---
    @Query("SELECT * FROM bookings ORDER BY bookingDate DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE bookingReference = :ref LIMIT 1")
    suspend fun getBookingByRef(ref: String): Booking?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Update
    suspend fun updateBooking(booking: Booking)

    @Query("DELETE FROM bookings WHERE bookingReference = :ref")
    suspend fun deleteBookingByRef(ref: String)

    // --- Boarding Passes ---
    @Query("SELECT * FROM boarding_passes")
    fun getAllBoardingPasses(): Flow<List<BoardingPass>>

    @Query("SELECT * FROM boarding_passes WHERE bookingReference = :ref LIMIT 1")
    fun getBoardingPassByBooking(ref: String): Flow<BoardingPass?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBoardingPass(pass: BoardingPass)

    @Query("DELETE FROM boarding_passes WHERE bookingReference = :ref")
    suspend fun deleteBoardingPassByRef(ref: String)

    // --- Baggage ---
    @Query("SELECT * FROM baggage")
    fun getAllBaggageTracks(): Flow<List<BaggageTrack>>

    @Query("SELECT * FROM baggage WHERE flightNumber = :flightNum LIMIT 1")
    fun getBaggageByFlight(flightNum: String): Flow<BaggageTrack?>

    @Query("SELECT * FROM baggage WHERE tagNumber = :tagNum LIMIT 1")
    fun getBaggageByTag(tagNum: String): Flow<BaggageTrack?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaggageTrack(baggage: BaggageTrack)
}
