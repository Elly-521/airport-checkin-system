import java.time.LocalDateTime;
import java.util.List;

import app.AirportOperations;
import app.AirportOperations.FlightReport;
import model.BoardingPass;
import model.Booking;
import model.EconomySeat;
import model.Flight;
import model.Passenger;
import model.SeatClass;
import service.BoardingService;
import service.CheckInException;
import service.CounterCheckInService;

public class AirportOperationsTest {
    public static void main(String[] args) throws CheckInException {
        Flight firstFlight = flight("BR123");
        Flight secondFlight = flight("CI456");
        Booking active = booking("ACTIVE", firstFlight);
        Booking cancelled = booking("CANCELLED", firstFlight);
        Booking anotherCancelled = booking("CANCELLED2", secondFlight);
        cancelled.cancel();
        anotherCancelled.cancel();

        AirportOperations airport = new AirportOperations(List.of(firstFlight, secondFlight),
                List.of(active, cancelled, anotherCancelled));
        expectReports(airport, new FlightReport("BR123", 1, 0, 0));
        check(airport.findBooking("aCtIvE") == active, "Case-insensitive booking lookup failed");
        check(airport.findBoardingPass("ACTIVE") == null, "A pass appeared before check-in");
        check(airport.findBoardingPass("UNKNOWN") == null, "An unknown booking had a pass");

        BoardingPass pass = new CounterCheckInService().checkIn(active, "10A");
        airport.saveBoardingPass(pass);
        check(airport.findBoardingPass("AcTiVe") == pass, "Mixed-case pass lookup failed");
        expectReports(airport, new FlightReport("BR123", 0, 1, 0));

        check(new BoardingService().board(pass), "Boarding failed");
        expectReports(airport, new FlightReport("BR123", 0, 0, 1));
        verifyNewBookings();
        System.out.println("Airport operations passed, including booking limits and cancellation exclusion.");
    }

    private static void verifyNewBookings() throws CheckInException {
        Flight flight = flight("BR789");
        flight.addSeat(new EconomySeat("10B"));
        Flight closed = new Flight("CI001", "TPE", "HKG", LocalDateTime.now().plusMinutes(30), "A3");
        Flight cancelled = flight("CI002");
        cancelled.cancel();
        Booking existing = booking("BK1", flight);
        AirportOperations airport = new AirportOperations(List.of(flight, closed, cancelled), List.of(existing));

        Booking booked = airport.createBooking("br789", SeatClass.ECONOMY, " Beta Tester ", " TEST123 ");
        check("BK2".equals(booked.getBookingRef()), "New reference must skip an existing booking");
        check(booked.getSeat() == null && flight.findSeat("10A").isAvailable(),
                "Booking must leave seat selection to check-in");
        check(airport.findBooking("bk2") == booked, "New booking must be immediately available for check-in");

        expectBookingRejected(airport, "BR789", "", "TEST456", "required");
        expectBookingRejected(airport, "BR789", "Same Passenger", "test123", "already has a booking");
        expectBookingRejected(airport, "BR789", "Another Passenger", "TEST456", "sold out");
        expectBookingRejected(airport, "CI001", "Late Passenger", "TEST456", "closed");
        expectBookingRejected(airport, "CI002", "Test Passenger", "TEST456", "unavailable");
        check(airport.getFlightReports().get(0).booked() == 2, "Rejected bookings must not change the report");

        existing.cancel();
        new CounterCheckInService().checkIn(booked, "10A");
        Booking replacement = airport.createBooking("BR789", SeatClass.ECONOMY, "Another Passenger", "TEST456");
        check("BK3".equals(replacement.getBookingRef()), "Rejected bookings must not consume references");
        expectBookingRejected(airport, "BR789", "Third Passenger", "TEST789", "sold out");
    }

    private static void expectBookingRejected(AirportOperations airport, String flightNo, String name,
                                              String passportNo, String expected) {
        try {
            airport.createBooking(flightNo, SeatClass.ECONOMY, name, passportNo);
            throw new AssertionError("Expected booking to be rejected: " + expected);
        } catch (IllegalArgumentException e) {
            check(e.getMessage().contains(expected), "Booking was rejected for the wrong reason: " + e.getMessage());
        }
    }

    private static void expectReports(AirportOperations airport, FlightReport firstFlight) {
        List<FlightReport> reports = airport.getFlightReports();
        check(reports.equals(List.of(firstFlight, new FlightReport("CI456", 0, 0, 0))),
                "Report counted a cancelled booking or misplaced a passenger: " + reports);
        check(reports.get(0).total() == 1 && reports.get(1).total() == 0,
                "Cancelled bookings must be excluded from totals");
    }

    private static Flight flight(String number) {
        Flight flight = new Flight(number, "TPE", "NRT", LocalDateTime.now().plusHours(2), "B5");
        flight.addSeat(new EconomySeat("10A"));
        return flight;
    }

    private static Booking booking(String ref, Flight flight) {
        return new Booking(ref, new Passenger(ref, "Test Passenger", ref), flight, SeatClass.ECONOMY);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
