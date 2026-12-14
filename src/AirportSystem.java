import model.*;
import service.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

// 負責：成員1（組長／系統整合）Elly
// 文字版主選單：功能跟 GUI 一樣，GUI 無法使用時當作備案
public class AirportSystem {
    private static final String CSV_FILE = "flights.csv";

    private final AirportData data = new AirportData();
    // 介面型別：執行時決定用哪一種報到方式（多型）
    private final CheckInService counterCheckIn = new CounterCheckInService();
    private final CheckInService onlineCheckIn = new OnlineCheckInService();
    private final BoardingService boardingService = new BoardingService();
    private final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        AirportSystem system = new AirportSystem();
        system.data.loadSampleData();
        system.run();
    }

    private void run() {
        try {
            menuLoop();
        } catch (java.util.NoSuchElementException e) {
            // 輸入被關閉（例如按了 Ctrl+Z / Ctrl+D），沒有東西可以讀了，正常結束
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    private void menuLoop() {
        while (true) {
            System.out.println("\n===== Airport Check-in & Boarding System =====");
            System.out.println("1. View flights");
            System.out.println("2. Counter check-in");
            System.out.println("3. Online check-in");
            System.out.println("4. Boarding");
            System.out.println("5. Check-in report");
            System.out.println("6. Save flights to CSV");
            System.out.println("7. Load flights from CSV (preview)");
            System.out.println("8. Flight management");
            System.out.println("9. Add baggage at counter");
            System.out.println("0. Exit");
            System.out.print("Please choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": showFlights(); break;
                case "2": doCheckIn(counterCheckIn); break;
                case "3": doCheckIn(onlineCheckIn); break;
                case "4": doBoarding(); break;
                case "5": showReport(); break;
                case "6": saveFlights(); break;
                case "7": previewFlights(); break;
                case "8": manageFlights(); break;
                case "9": addBaggageAtCounter(); break;        
                case "0":
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                default:  System.out.println("Please enter 0-9");
            }
        }
    }

    private void showFlights() {
        for (Flight f : data.getFlights()) {
            System.out.println(f + "\n   Seats: " + f.getSeats());
        }
    }

    // 同一個方法可以處理兩種報到方式：傳進來的是哪個物件，就用哪個的規則（多型）
    private void doCheckIn(CheckInService service) {
        System.out.println("[" + service.getName() + "] Closes "
                + service.getCloseMinutes() + " minutes before departure");
        System.out.print("Booking reference: ");
        Booking booking = data.findBooking(sc.nextLine());
        if (booking == null) {
            System.out.println("Booking reference not found");
            return;
        }
        System.out.print("Seat number: ");
        String seatNo = sc.nextLine().trim();

        try {
            BoardingPass pass = service.checkIn(booking, seatNo);
            data.saveBoardingPass(pass);
            System.out.println(service.getName() + " successful!");
            pass.print();                                   // Printable 介面

            System.out.print("Baggage weight in kg (press Enter to skip): ");
            String weightText = sc.nextLine().trim();
            if (!weightText.isEmpty()) {
                try {
                    Baggage baggage = new Baggage("TAG-" + booking.getBookingRef(), Double.parseDouble(weightText));
                    int fee = service.addBaggage(booking, baggage);
                    baggage.print();                        // Printable 介面
                    System.out.println("Excess baggage fee: " + fee + " NTD");
                } catch (NumberFormatException e) {
                    System.out.println("Baggage weight must be a number");
                } catch (CheckInException e) {
                    System.out.println("Baggage not accepted: " + e.getMessage());
                }
            }
        } catch (CheckInException e) {
            System.out.println("Check-in failed: " + e.getMessage());
        }
    }
    // 櫃台補託運行李：報到後再託運（例如重量輸入錯誤，或線上報到後到櫃台託運）
    private void addBaggageAtCounter() {
        System.out.print("Booking reference: ");
        Booking booking = data.findBooking(sc.nextLine());
        if (booking == null) {
            System.out.println("Booking reference not found");
            return;
        }
        System.out.print("Baggage weight in kg: ");
        try {
            Baggage baggage = new Baggage("TAG-" + booking.getBookingRef() + "-"
                    + (booking.getBaggages().size() + 1), Double.parseDouble(sc.nextLine().trim()));
            int fee = counterCheckIn.addBaggage(booking, baggage);   // 託運一律在櫃台辦理
            baggage.print();                                         // Printable 介面
            System.out.println("Excess baggage fee: " + fee + " NTD");
        } catch (NumberFormatException e) {
            System.out.println("Baggage weight must be a number");
        } catch (CheckInException e) {
            System.out.println("Baggage not accepted: " + e.getMessage());
        }
    }
    private void doBoarding() {
        System.out.print("Booking reference: ");
        String ref = sc.nextLine().trim();
        BoardingPass pass = data.findBoardingPass(ref);
        if (pass == null) {
            System.out.println("Boarding failed: " + ref + " has no boarding pass (not checked in)");
            return;
        }
        try {
            boardingService.board(pass);
            System.out.println("Boarding successful: " + pass.getBooking().getPassenger().getName());
        } catch (BoardingException e) {
            System.out.println("Boarding failed: " + e.getMessage());
        }
    }

    // （加強）航班報到統計報表
    private void showReport() {
        System.out.printf("%-8s %6s %8s %11s %8s%n", "Flight", "Total", "Booked", "Checked-in", "Boarded");
        for (Flight f : data.getFlights()) {
            int[] c = data.countByStatus(f);
            System.out.printf("%-8s %6d %8d %11d %8d%n", f.getFlightNo(), c[0], c[1], c[2], c[3]);
        }

        List<Booking> notBoarded = boardingService.getNotBoardedList(data.getBookings());
        System.out.println("\nChecked in but not boarded yet:");
        if (notBoarded.isEmpty()) System.out.println("  (none)");
        for (Booking b : notBoarded) {
            System.out.println("  " + b.getBookingRef() + "  " + b.getPassenger().getName()
                    + "  (" + b.getFlight().getFlightNo() + ")");
        }

        System.out.println("\nBoarding order (waiting to board):");
        List<BoardingPass> order = boardingService.getBoardingOrder(data.getBoardingPasses());
        if (order.isEmpty()) System.out.println("  (none)");
        for (BoardingPass p : order) {
            Booking b = p.getBooking();
            System.out.println("  " + b.getFlight().getFlightNo() + "  " + b.getSeat().getSeatClass()
                    + "  " + b.getPassenger().getName());
        }
    }

    private void saveFlights() {
        try {
            FlightCsvManager.save(data.getFlights(), CSV_FILE);
            System.out.println("Flights saved to " + CSV_FILE);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void previewFlights() {
        try {
            for (Flight f : FlightCsvManager.load(CSV_FILE)) {
                System.out.println(f);
            }
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage() + " (save the flights first)");
        }
    }

    // =====================================================
    // 負責：成員2（航班管理）：新增航班、改登機門、延誤、取消航班
    // =====================================================
    private void manageFlights() {
        System.out.println("\n--- Flight management ---");
        System.out.println("1. Add flight");
        System.out.println("2. Change gate");
        System.out.println("3. Delay flight");
        System.out.println("4. Cancel flight");
        System.out.println("0. Back");
        System.out.print("Please choose: ");
        String choice = sc.nextLine().trim();
        if (choice.equals("0")) return;
        if (choice.equals("1")) {
            addFlight();
            return;
        }
        if (!choice.equals("2") && !choice.equals("3") && !choice.equals("4")) {
            System.out.println("Please enter 0-4");
            return;
        }

        System.out.print("Flight number: ");
        Flight flight = data.findFlight(sc.nextLine());
        if (flight == null) {
            System.out.println("Flight not found");
            return;
        }

        // Flight 的方法遇到錯誤會丟出例外，這裡統一接住並顯示訊息
        try {
            switch (choice) {
                case "2":
                    System.out.print("New gate: ");
                    flight.changeGate(sc.nextLine());
                    System.out.println("Gate changed: " + flight);
                    break;
                case "3":
                    System.out.print("Delay minutes: ");
                    flight.delay(Integer.parseInt(sc.nextLine().trim()));
                    System.out.println("Flight delayed: " + flight);
                    break;
                case "4":
                    System.out.print("Cancel " + flight.getFlightNo() + "? (y/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                        flight.cancel();
                        System.out.println("Flight cancelled: " + flight);
                    }
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    private void addFlight() {
        try {
            System.out.print("Flight number (e.g. JL802): ");
            String flightNo = sc.nextLine().trim().toUpperCase();
            System.out.print("From (e.g. TPE): ");
            String origin = sc.nextLine().trim().toUpperCase();
            System.out.print("To (e.g. KIX): ");
            String destination = sc.nextLine().trim().toUpperCase();
            System.out.print("Departure time (yyyy-MM-dd HH:mm): ");
            LocalDateTime time = LocalDateTime.parse(sc.nextLine().trim(),
                        DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT));
            System.out.print("Gate: ");
            String gate = sc.nextLine().trim().toUpperCase();

            Flight flight = new Flight(flightNo, origin, destination, time, gate);
            System.out.print("Number of business seats: ");
            flight.addSeats(SeatClass.BUSINESS, Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Number of premium economy seats: ");
            flight.addSeats(SeatClass.PREMIUM_ECONOMY, Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Number of economy seats: ");
            flight.addSeats(SeatClass.ECONOMY, Integer.parseInt(sc.nextLine().trim()));

            data.addFlight(flight);
            System.out.println("Flight added: " + flight);
            System.out.println("   Seats: " + flight.getSeats());
        } catch (DateTimeParseException e) {
            System.out.println("Failed: time format must be yyyy-MM-dd HH:mm");
        } catch (NumberFormatException e) {
            System.out.println("Failed: seat count must be a whole number");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }
}
