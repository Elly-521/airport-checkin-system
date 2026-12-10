import java.time.LocalDateTime;
import java.util.List;

import model.Baggage;
import model.BoardingPass;
import model.Booking;
import model.BusinessSeat;
import model.EconomySeat;
import model.Flight;
import model.Passenger;
import model.PremiumEconomySeat;
import model.Seat;
import model.SeatClass;
import service.BoardingService;
import service.CheckInException;
import service.CounterCheckInService;

public class CabinPolicyTest {
    public static void main(String[] args) throws CheckInException {
        Flight flight = new Flight("BR123", "TPE", "NRT", LocalDateTime.now().plusHours(2), "B5");
        CounterCheckInService counter = new CounterCheckInService();
        BoardingPass business = checkFees(counter, flight, new BusinessSeat("1A"), 32, 100);
        BoardingPass premium = checkFees(counter, flight, new PremiumEconomySeat("5A"), 28, 200);
        BoardingPass economy = checkFees(counter, flight, new EconomySeat("10A"), 23, 250);
        Booking secondEconomy = booking("ECONOMY2", flight, SeatClass.ECONOMY);
        flight.addSeat(new EconomySeat("10B"));
        BoardingPass economy2 = counter.checkIn(secondEconomy, "10B");

        BoardingService boarding = new BoardingService();
        List<BoardingPass> order = boarding.getBoardingOrder(List.of(economy2, premium, economy, business));
        check(order.equals(List.of(business, premium, economy2, economy)),
                "Boarding order must be business, premium economy, then economy with ties in input order");

        BoardingPass unassignedBusiness = new BoardingPass("BP-BUSINESS2",
                booking("BUSINESS2", flight, SeatClass.BUSINESS));
        check(boarding.getBoardingOrder(List.of(premium, unassignedBusiness))
                .equals(List.of(unassignedBusiness, premium)), "Priority must also work without an assigned seat");
        System.out.println("Cabin fees and boarding order passed for all three classes.");
    }

    private static BoardingPass checkFees(CounterCheckInService counter, Flight flight, Seat seat,
                                          int allowance, int rate) throws CheckInException {
        flight.addSeat(seat);
        String ref = seat.getSeatClass().name();
        Booking booking = booking(ref, flight, seat.getSeatClass());
        BoardingPass pass = counter.checkIn(booking, seat.getSeatNo());
        check(counter.addBaggage(booking, new Baggage(ref + "-1", allowance)) == 0,
                ref + " must have no fee at its allowance");
        check(counter.addBaggage(booking, new Baggage(ref + "-2", 0.5)) == rate,
                ref + " must charge " + rate + " for the first excess kilogram");
        check(counter.addBaggage(booking, new Baggage(ref + "-3", 0.5)) == 0,
                ref + " must not charge again within the same excess kilogram");
        check(counter.addBaggage(booking, new Baggage(ref + "-4", 1.5)) == rate * 2,
                ref + " must charge only for newly incurred excess kilograms");
        return pass;
    }

    private static Booking booking(String ref, Flight flight, SeatClass cabin) {
        return new Booking(ref, new Passenger(ref, "Test Passenger", ref), flight, cabin);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
