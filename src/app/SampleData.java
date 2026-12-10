package app;

import java.time.LocalDateTime;
import java.util.List;

import model.Booking;
import model.BusinessSeat;
import model.EconomySeat;
import model.Flight;
import model.Passenger;
import model.PremiumEconomySeat;
import model.SeatClass;

public final class SampleData {
    public static final String CHECK_IN_HINT =
            "Test bookings:  ABC123 (Economy, 10A/10B/10C)  DEF456 (Business, 1A/1B)  "
            + "MNO345 (Premium Economy, 5A/5B)  GHI789 / JKL012 (flight CI456)";

    private SampleData() {}

    public static AirportOperations createAirportOperations() {
        LocalDateTime now = LocalDateTime.now();
        Flight br123 = new Flight("BR123", "TPE", "NRT", now.plusHours(2), "B5");
        br123.addSeat(new BusinessSeat("1A"));
        br123.addSeat(new BusinessSeat("1B"));
        br123.addSeat(new PremiumEconomySeat("5A"));
        br123.addSeat(new PremiumEconomySeat("5B"));
        br123.addSeat(new EconomySeat("10A"));
        br123.addSeat(new EconomySeat("10B"));
        br123.addSeat(new EconomySeat("10C"));

        Flight ci456 = new Flight("CI456", "TPE", "HKG", now.plusMinutes(50), "A3");
        ci456.addSeat(new BusinessSeat("2A"));
        ci456.addSeat(new EconomySeat("20A"));
        ci456.addSeat(new EconomySeat("20B"));

        List<Booking> bookings = List.of(
                new Booking("ABC123", new Passenger("P001", "Alice Wang", "312345678"), br123, SeatClass.ECONOMY),
                new Booking("DEF456", new Passenger("P002", "Bob Chen", "323456789"), br123, SeatClass.BUSINESS),
                new Booking("MNO345", new Passenger("P005", "Emma Wu", "356789012"), br123, SeatClass.PREMIUM_ECONOMY),
                new Booking("GHI789", new Passenger("P003", "Cathy Lin", "334567890"), ci456, SeatClass.ECONOMY),
                new Booking("JKL012", new Passenger("P004", "David Lee", "345678901"), ci456, SeatClass.BUSINESS)
        );
        return new AirportOperations(List.of(br123, ci456), bookings);
    }
}
