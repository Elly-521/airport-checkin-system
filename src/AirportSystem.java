import app.AirportOperations;
import app.AirportOperations.FlightReport;
import model.*;
import service.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// 負責：成員1（組長／系統整合）Elly
// 主程式：主選單整合各模組
public class AirportSystem {
    private AirportOperations airport;
    // 介面型別：執行時決定用哪一種報到方式（多型）
    private CheckInService counterCheckIn = new CounterCheckInService();
    private CheckInService onlineCheckIn = new OnlineCheckInService();
    private BoardingService boardingService = new BoardingService();

    public static void main(String[] args) {
        AirportSystem system = new AirportSystem();
        system.loadSampleData();
        system.run();
    }

    // 建立測試資料
    private void loadSampleData() {
        Flight flight = new Flight("BR123", "TPE", "NRT",
                LocalDateTime.now().plusHours(2), "B5");
        flight.addSeat(new BusinessSeat("1A"));
        flight.addSeat(new BusinessSeat("1B"));
        flight.addSeat(new PremiumEconomySeat("5A"));
        flight.addSeat(new EconomySeat("10A"));
        flight.addSeat(new EconomySeat("10B"));
        Passenger alice = new Passenger("P001", "Alice Wang", "312345678");
        Booking booking = new Booking("ABC123", alice, flight, SeatClass.ECONOMY);
        airport = new AirportOperations(List.of(flight), List.of(booking));
    }

    private void run() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Sample booking: ABC123 (Economy: 10A or 10B)");
        while (true) {
            System.out.println("\n===== Airport Check-in & Boarding System Beta 0.1 =====");
            System.out.println("1. View flights");
            System.out.println("2. Counter check-in");
            System.out.println("3. Online check-in");
            System.out.println("4. Boarding");
            System.out.println("5. Check-in report");
            System.out.println("6. New booking");
            System.out.println("0. Exit");
            String choice = readInput(sc, "Please choose: ");
            if (choice == null) return;

            switch (choice) {
                case "1": showFlights(); break;
                case "2": doCheckIn(sc, counterCheckIn); break;
                case "3": doCheckIn(sc, onlineCheckIn); break;
                case "4": doBoarding(sc); break;
                case "5": showReport(); break;
                case "6": doBooking(sc); break;
                case "0": System.out.println("Goodbye!"); return;
                default:  System.out.println("Please enter 0-6");
            }
        }
    }

    private void showFlights() {
        for (Flight f : airport.getFlights()) {
            System.out.println(f + "\n   Seats: " + f.getSeats());
        }
    }

    private void doBooking(Scanner sc) {
        showFlights();
        String flightNo = readInput(sc, "Flight number: ");
        if (flightNo == null) return;
        String cabinText = readInput(sc, "Cabin (ECONOMY, PREMIUM_ECONOMY, BUSINESS): ");
        if (cabinText == null) return;

        SeatClass cabin;
        try {
            cabin = SeatClass.valueOf(cabinText.toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            System.out.println("Booking failed: choose a listed cabin.");
            return;
        }

        String name = readInput(sc, "Passenger name: ");
        if (name == null) return;
        String passportNo = readInput(sc, "Passport number: ");
        if (passportNo == null) return;

        try {
            Booking booking = airport.createBooking(flightNo, cabin, name, passportNo);
            System.out.println("Booking successful!");
            System.out.println("Booking reference: " + booking.getBookingRef());
            System.out.println("Flight: " + booking.getFlight().getFlightNo() + " | Cabin: " + booking.getSeatClass());
            System.out.println("Use the booking reference to check in and choose a seat.");
        } catch (IllegalArgumentException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    // 同一個方法可以處理兩種報到方式：傳進來的是哪個物件，就用哪個的規則
    private void doCheckIn(Scanner sc, CheckInService service) {
        System.out.println("[" + service.getName() + "] Closes "
                + service.getCloseMinutes() + " minutes before departure");
        String ref = readInput(sc, "Booking reference: ");
        if (ref == null) return;

        Booking booking = airport.findBooking(ref);
        if (booking == null) {
            System.out.println("Booking reference not found: " + ref);
            return;
        }

        String seatNo = readInput(sc, "Seat number: ");
        if (seatNo == null) return;

        try {
            BoardingPass pass = service.checkIn(booking, seatNo);
            airport.saveBoardingPass(pass);
            System.out.println("Check-in successful.");
            pass.print();
        } catch (CheckInException e) {
            System.out.println("Check-in failed: " + e.getMessage());
            return;
        }

        if (service == counterCheckIn) {
            addCounterBaggage(sc, booking);
        }
    }

    private void addCounterBaggage(Scanner sc, Booking booking) {
        String input = readInput(sc, "Baggage weight in kg (Enter to skip): ");
        if (input == null || input.isEmpty()) return;

        // 行李另外處理，行李被拒收時仍保留已完成的報到。
        try {
            double weight = Double.parseDouble(input);
            Baggage baggage = new Baggage("TAG-" + booking.getBookingRef(), weight);
            int fee = counterCheckIn.addBaggage(booking, baggage);
            System.out.println("Baggage accepted. Excess baggage fee: " + fee + " NTD");
        } catch (NumberFormatException e) {
            System.out.println("Baggage weight must be a number.");
        } catch (CheckInException e) {
            System.out.println("Baggage not accepted: " + e.getMessage());
        }
    }

    private void doBoarding(Scanner sc) {
        String ref = readInput(sc, "Booking reference: ");
        if (ref == null) return;

        BoardingPass pass = airport.findBoardingPass(ref);
        boardingService.board(pass);
    }

    private void showReport() {
        System.out.println("\n===== Check-in report =====");
        for (FlightReport report : airport.getFlightReports()) {
            System.out.println(report.flightNo() + " | Total: " + report.total()
                    + " | Booked: " + report.booked() + " | Checked-in: " + report.checkedIn()
                    + " | Boarded: " + report.boarded());
        }
    }

    private String readInput(Scanner sc, String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) return null;
        return sc.nextLine().trim();
    }
}
