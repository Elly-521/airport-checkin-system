package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// 負責：成員2（航班）
// Flight 和 Seat 是組合關係：座位隨航班建立
public class Flight {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String flightNo;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private String gate;
    private boolean cancelled = false;
    private int delayMinutes = 0;
    public static final int MAX_DELAY_MINUTES = 1440;     // 一次最多延誤 24 小時
    public static final int MAX_SEATS_PER_CLASS = 100;    // 每種艙等一次最多新增 100 個座位           // 累計延誤分鐘數
    private List<Seat> seats = new ArrayList<>();

    public Flight(String flightNo, String origin, String destination,
                  LocalDateTime departureTime, String gate) {
        // 只允許英文字母和數字，也避免 CSV 存檔時遇到逗號
        if (flightNo == null || !flightNo.trim().matches("[A-Za-z0-9]{2,8}")) {
            throw new IllegalArgumentException("Flight number must be 2-8 letters or digits");
        }
        checkPlace(origin, "Origin");
        checkPlace(destination, "Destination");
        if (origin.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException("Origin and destination cannot be the same");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be empty");
        }
        checkGate(gate);
        this.flightNo = flightNo.trim();
        this.origin = origin.trim();
        this.destination = destination.trim();
        this.departureTime = departureTime;
        this.gate = gate.trim();
    }

    // 出發地、目的地：2~30 個英文字母（可以有空格）
    private static void checkPlace(String place, String name) {
        if (place == null || !place.trim().matches("[A-Za-z ]{2,30}")) {
            throw new IllegalArgumentException(name + " must be 2-30 letters");
        }
    }

    // 登機門：1~5 個英文字母或數字
    private static void checkGate(String gate) {
        if (gate == null || !gate.trim().matches("[A-Za-z0-9]{1,5}")) {
            throw new IllegalArgumentException("Gate must be 1-5 letters or digits");
        }
    }

    public String getFlightNo() { return flightNo; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public String getGate() { return gate; }
    public boolean isCancelled() { return cancelled; }
    public int getDelayMinutes() { return delayMinutes; }
    public List<Seat> getSeats() { return seats; }

    // 新增座位，座位號碼不能重複
    public void addSeat(Seat seat) {
        if (findSeat(seat.getSeatNo()) != null) {
            throw new IllegalArgumentException("Seat " + seat.getSeatNo() + " already exists");
        }
        seats.add(seat);
    }

    // 修改登機門
    public void changeGate(String newGate) {
        checkNotCancelled();
        checkGate(newGate);
        this.gate = newGate.trim().toUpperCase();
    }

    // 航班延誤，起飛時間往後延 minutes 分鐘
    public void delay(int minutes) {
        checkNotCancelled();
        if (minutes <= 0) {
            throw new IllegalArgumentException("Delay minutes must be a positive number");
        }
        if (minutes > MAX_DELAY_MINUTES) {
            throw new IllegalArgumentException("Delay cannot be more than " + MAX_DELAY_MINUTES + " minutes (24 hours)");
        }
        this.departureTime = departureTime.plusMinutes(minutes);
        this.delayMinutes += minutes;
    }

    // （加強）取消航班：取消後不能再報到、改登機門或延誤
    public void cancel() {
        checkNotCancelled();
        this.cancelled = true;
    }

    // 用座位號碼找座位（不分大小寫），找不到回傳 null
    public Seat findSeat(String seatNo) {
        if (seatNo == null) return null;
        for (Seat seat : seats) {
            if (seat.getSeatNo().equalsIgnoreCase(seatNo.trim())) {
                return seat;
            }
        }
        return null;
    }

    // 一次新增多個同艙等的座位，座位號碼自動產生（每排 A~D 四個位子）
    // 每種艙等從新的一排開始，例如商務艙 1A~1B，接著豪華經濟艙從 2A 開始
    public void addSeats(SeatClass seatClass, int count) {
        if (count < 0 || count > MAX_SEATS_PER_CLASS) {
            throw new IllegalArgumentException("Seat count must be 0-" + MAX_SEATS_PER_CLASS);
        }
        int row = getLastRow() + 1;             // 從下一個空的排數開始
        for (int i = 0; i < count; i++) {
            String seatNo = (row + i / 4) + String.valueOf("ABCD".charAt(i % 4));
            addSeat(createSeat(seatClass, seatNo));
        }
    }

    // 目前最後一排的排數（座位號碼前面的數字，例如 10A → 10），沒有座位回傳 0
    private int getLastRow() {
        int last = 0;
        for (Seat seat : seats) {
            String digits = seat.getSeatNo().replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) last = Math.max(last, Integer.parseInt(digits));
        }
        return last;
    }

    // 依艙等建立對應的座位子類別（回傳型別是父類別 Seat：多型）
    private Seat createSeat(SeatClass seatClass, String seatNo) {
        switch (seatClass) {
            case BUSINESS:        return new BusinessSeat(seatNo);
            case PREMIUM_ECONOMY: return new PremiumEconomySeat(seatNo);
            default:              return new EconomySeat(seatNo);
        }
    }

    // 航班狀態文字：Cancelled / Delayed +N min / On time
    public String getStatusText() {
        if (cancelled) return "Cancelled";
        if (delayMinutes > 0) return "Delayed +" + delayMinutes + " min";
        return "On time";
    }

    // 剩餘空位數
    public int getAvailableSeatCount() {
        int count = 0;
        for (Seat seat : seats) {
            if (seat.isAvailable()) count++;
        }
        return count;
    }

    private void checkNotCancelled() {
        if (cancelled) {
            throw new IllegalStateException("Flight " + flightNo + " has been cancelled");
        }
    }

    // 印出航班資訊
    @Override
    public String toString() {
        return String.format("%s %s → %s | Departure %s | Gate %s | Available Seats %d/%d | %s",
                flightNo, origin, destination,
                departureTime.format(TIME_FORMAT), gate,
                getAvailableSeatCount(), seats.size(),
                getStatusText());
    }
}