package app;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.BoardingPass;
import model.Booking;
import model.Flight;
import model.Passenger;
import model.Seat;
import model.SeatClass;
import service.CounterCheckInService;

public final class AirportOperations {
    private final List<Flight> flights;
    private final List<Booking> bookings;
    private final Map<String, BoardingPass> boardingPasses = new HashMap<>();
    private int nextBookingNumber = 1;

    public AirportOperations(List<Flight> flights, List<Booking> bookings) {
        this.flights = List.copyOf(flights);
        this.bookings = new ArrayList<>(bookings);
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public Booking createBooking(String flightNo, SeatClass cabin, String name, String passportNo) {
        if (name == null || name.isBlank() || passportNo == null || passportNo.isBlank()) {
            throw new IllegalArgumentException("Passenger name and passport number are required.");
        }
        if (cabin == null) {
            throw new IllegalArgumentException("Choose a cabin.");
        }

        Flight flight = findFlight(flightNo);
        if (flight == null || flight.isCancelled()) {
            throw new IllegalArgumentException("Flight is unavailable.");
        }
        LocalDateTime deadline = flight.getDepartureTime().minusMinutes(CounterCheckInService.CLOSE_MINUTES);
        if (!LocalDateTime.now().isBefore(deadline)) {
            throw new IllegalArgumentException("Booking is closed for this flight.");
        }

        int seatsLeft = 0;
        for (Seat seat : flight.getSeats()) {
            if (seat.getSeatClass() == cabin && seat.isAvailable()) seatsLeft++;
        }

        String passport = passportNo.strip();
        for (Booking booking : bookings) {
            if (booking.getFlight() != flight || booking.isCancelled()) continue;
            if (passport.equalsIgnoreCase(booking.getPassenger().getPassportNo())) {
                throw new IllegalArgumentException("This passenger already has a booking on this flight.");
            }
            // 已報到的座位已不算空位，只需扣掉還沒選位的有效訂位。
            if (booking.getSeatClass() == cabin && booking.getSeat() == null) seatsLeft--;
        }
        if (seatsLeft <= 0) {
            throw new IllegalArgumentException("This cabin is sold out.");
        }

        String ref;
        do {
            ref = "BK" + nextBookingNumber++;
        } while (findBooking(ref) != null);
        Passenger passenger = new Passenger("P-" + ref, name.strip(), passport);
        Booking booking = new Booking(ref, passenger, flight, cabin);
        bookings.add(booking);
        return booking;
    }

    private Flight findFlight(String flightNo) {
        if (flightNo == null) return null;
        for (Flight flight : flights) {
            if (flight.getFlightNo().equalsIgnoreCase(flightNo.strip())) return flight;
        }
        return null;
    }

    public Booking findBooking(String ref) {
        for (Booking booking : bookings) {
            if (booking.getBookingRef().equalsIgnoreCase(ref)) {
                return booking;
            }
        }
        return null;
    }

    public void saveBoardingPass(BoardingPass pass) {
        boardingPasses.put(pass.getBooking().getBookingRef(), pass);
    }

    public BoardingPass findBoardingPass(String ref) {
        Booking booking = findBooking(ref);
        return booking == null ? null : boardingPasses.get(booking.getBookingRef());
    }

    public List<FlightReport> getFlightReports() {
        List<FlightReport> reports = new ArrayList<>();
        for (Flight flight : flights) {
            int booked = 0;
            int checkedIn = 0;
            int boarded = 0;

            for (Booking booking : bookings) {
                if (booking.getFlight() != flight || booking.isCancelled()) {
                    continue;
                }

                switch (booking.getPassenger().getStatus()) {
                    case BOOKED -> booked++;
                    case CHECKED_IN -> checkedIn++;
                    case BOARDED -> boarded++;
                }
            }

            reports.add(new FlightReport(flight.getFlightNo(), booked, checkedIn, boarded));
        }
        return reports;
    }

    public record FlightReport(String flightNo, int booked, int checkedIn, int boarded) {
        public int total() {
            return booked + checkedIn + boarded;
        }
    }
}
