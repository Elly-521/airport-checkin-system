import java.time.LocalDateTime;
import java.util.List;

import model.BoardingPass;
import model.Booking;
import model.BusinessSeat;
import model.EconomySeat;
import model.Flight;
import model.Passenger;
import model.PassengerStatus;
import model.Seat;
import model.SeatClass;
import service.CheckInException;
import service.CounterCheckInService;

public class CounterCheckInServiceTest {
    private static final CounterCheckInService SERVICE = new CounterCheckInService();

    public static void main(String[] args) throws CheckInException {
        repeatedCheckInKeepsOriginalAssignment();
        rejectedCheckInKeepsUnassignedBooking();
        System.out.println("Counter check-in tests passed.");
    }

    private static void repeatedCheckInKeepsOriginalAssignment() throws CheckInException {
        Flight flight = flightDepartingIn(120);
        Booking booking = bookingFor("ABC123", flight);

        BoardingPass pass = SERVICE.checkIn(booking, "10A");
        check(pass.getBooking() == booking, "Boarding pass must refer to the original booking");
        check(booking.getSeat() == flight.findSeat("10A"), "First check-in must assign 10A");
        check(!booking.getSeat().isAvailable(), "Assigned seat must be occupied");
        check(booking.getPassenger().getStatus() == PassengerStatus.CHECKED_IN,
                "First check-in must update passenger status");

        checkRejectedWithoutChanges(booking, "10B");
        checkRejectedWithoutChanges(booking, "10A");
        booking.getPassenger().board();
        checkRejectedWithoutChanges(booking, "10B");

        Booking otherBooking = bookingFor("DEF456", flight);
        SERVICE.checkIn(otherBooking, "10B");
        check(otherBooking.getSeat() == flight.findSeat("10B"),
                "The rejected check-ins must leave 10B available to another passenger");
    }

    private static void rejectedCheckInKeepsUnassignedBooking() {
        Flight flight = flightDepartingIn(120);
        Booking booking = bookingFor("ABC123", flight);
        checkRejectedWithoutChanges(booking, "99A");
        checkRejectedWithoutChanges(booking, "1A");

        flight.findSeat("10A").occupy();
        checkRejectedWithoutChanges(booking, "10A");

        booking.cancel();
        checkRejectedWithoutChanges(booking, "10B");
        flight.cancel();
        checkRejectedWithoutChanges(bookingFor("DEF456", flight), "10B");
        checkRejectedWithoutChanges(bookingFor("GHI789", flightDepartingIn(30)), "10B");
    }

    private static void checkRejectedWithoutChanges(Booking booking, String requestedSeat) {
        Seat assignedSeat = booking.getSeat();
        PassengerStatus status = booking.getPassenger().getStatus();
        List<Boolean> availableSeats = seatAvailability(booking.getFlight());

        try {
            SERVICE.checkIn(booking, requestedSeat);
            throw new AssertionError("Check-in should have been rejected for " + requestedSeat);
        } catch (CheckInException expected) {
            check(availableSeats.equals(seatAvailability(booking.getFlight())),
                    "Rejected check-in changed seat availability for " + requestedSeat);
            check(booking.getSeat() == assignedSeat, "Rejected check-in changed the booking's seat");
            check(booking.getPassenger().getStatus() == status,
                    "Rejected check-in changed the passenger's status");
        }
    }

    private static List<Boolean> seatAvailability(Flight flight) {
        return flight.getSeats().stream().map(Seat::isAvailable).toList();
    }

    private static Flight flightDepartingIn(int minutes) {
        Flight flight = new Flight("BR123", "TPE", "NRT", LocalDateTime.now().plusMinutes(minutes), "B5");
        flight.addSeat(new EconomySeat("10A"));
        flight.addSeat(new EconomySeat("10B"));
        flight.addSeat(new BusinessSeat("1A"));
        return flight;
    }

    private static Booking bookingFor(String ref, Flight flight) {
        return new Booking(ref, new Passenger(ref, "Test Passenger", ref), flight, SeatClass.ECONOMY);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
