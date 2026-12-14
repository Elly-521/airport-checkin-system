package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.*;

// 負責：成員1（組長／系統整合）
// 系統資料：航班、訂位、已發出的登機證。
// GUI 和文字版選單共用這個類別，測試資料只寫一次，避免重複程式碼。
public class AirportData {
    private final List<Flight> flights = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    // 報到成功後，用訂位代號記住對應的登機證，登機時要用
    private final Map<String, BoardingPass> boardingPasses = new HashMap<>();

    public List<Flight> getFlights() { return flights; }
    public List<Booking> getBookings() { return bookings; }

    public void saveBoardingPass(BoardingPass pass) {
        boardingPasses.put(pass.getBooking().getBookingRef().toUpperCase(), pass);
    }

    public BoardingPass findBoardingPass(String bookingRef) {
        return bookingRef == null ? null : boardingPasses.get(bookingRef.trim().toUpperCase());
    }

    public List<BoardingPass> getBoardingPasses() {
        return new ArrayList<>(boardingPasses.values());
    }

    // （成員2）用航班編號找航班（不分大小寫），找不到回傳 null
    public Flight findFlight(String flightNo) {
        if (flightNo == null) return null;
        for (Flight f : flights) {
            if (f.getFlightNo().equalsIgnoreCase(flightNo.trim())) return f;
        }
        return null;
    }

    // （成員2）新增航班，航班編號不能重複
    public void addFlight(Flight flight) {
        if (!flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Departure time must be in the future");
        }
        if (flight.getSeats().isEmpty()) {
            throw new IllegalArgumentException("A flight must have at least one seat");
        }
        if (findFlight(flight.getFlightNo()) != null) {
            throw new IllegalArgumentException("Flight " + flight.getFlightNo() + " already exists");
        }
        flights.add(flight);
    }
    // 用訂位代號找訂位（不分大小寫），找不到回傳 null
    public Booking findBooking(String bookingRef) {
        if (bookingRef == null) return null;
        for (Booking b : bookings) {
            if (b.getBookingRef().equalsIgnoreCase(bookingRef.trim())) return b;
        }
        return null;
    }

    // 統計某班航班各狀態的人數：[總數, 未報到, 已報到, 已登機]
    public int[] countByStatus(Flight flight) {
        int total = 0, booked = 0, checkedIn = 0, boarded = 0;
        for (Booking b : bookings) {
            if (b.getFlight() != flight || b.isCancelled()) continue;
            total++;
            PassengerStatus status = b.getPassenger().getStatus();
            if (status == PassengerStatus.BOOKED) booked++;
            else if (status == PassengerStatus.CHECKED_IN) checkedIn++;
            else if (status == PassengerStatus.BOARDED) boarded++;
        }
        return new int[]{total, booked, checkedIn, boarded};
    }

    // 測試資料：起飛時間以「現在」為基準，所以每次打開程式都能操作
    public void loadSampleData() {
        Flight br123 = new Flight("BR123", "TPE", "NRT", LocalDateTime.now().plusHours(2), "B5");
        br123.addSeat(new BusinessSeat("1A"));
        br123.addSeat(new BusinessSeat("1B"));
        br123.addSeat(new PremiumEconomySeat("5A"));
        br123.addSeat(new PremiumEconomySeat("5B"));
        br123.addSeat(new EconomySeat("10A"));
        br123.addSeat(new EconomySeat("10B"));
        br123.addSeat(new EconomySeat("10C"));

        // CI456 在 50 分鐘後起飛：櫃台報到（45 分截止）還可以，線上報到（60 分截止）已經關閉
        Flight ci456 = new Flight("CI456", "TPE", "HKG", LocalDateTime.now().plusMinutes(50), "A3");
        ci456.addSeat(new BusinessSeat("2A"));
        ci456.addSeat(new EconomySeat("20A"));
        ci456.addSeat(new EconomySeat("20B"));

        flights.add(br123);
        flights.add(ci456);

        bookings.add(new Booking("ABC123", new Passenger("P001", "Alice Wang", "312345678"), br123, SeatClass.ECONOMY));
        bookings.add(new Booking("DEF456", new Passenger("P002", "Bob Chen", "323456789"), br123, SeatClass.BUSINESS));
        bookings.add(new Booking("MNO345", new Passenger("P005", "Emma Wu", "356789012"), br123, SeatClass.PREMIUM_ECONOMY));
        bookings.add(new Booking("GHI789", new Passenger("P003", "Cathy Lin", "334567890"), ci456, SeatClass.ECONOMY));
        bookings.add(new Booking("JKL012", new Passenger("P004", "David Lee", "345678901"), ci456, SeatClass.BUSINESS));
    }
}