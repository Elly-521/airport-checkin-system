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
        System.out.println("Airport operations passed, including cancellation exclusion and zero-total flight.");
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
