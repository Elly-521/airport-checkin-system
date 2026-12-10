package app;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.BoardingPass;
import model.Booking;
import model.Flight;

public final class AirportOperations {
    private final List<Flight> flights;
    private final List<Booking> bookings;
    private final Map<String, BoardingPass> boardingPasses = new HashMap<>();

    public AirportOperations(List<Flight> flights, List<Booking> bookings) {
        this.flights = List.copyOf(flights);
        this.bookings = List.copyOf(bookings);
    }

    public List<Flight> getFlights() {
        return flights;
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
