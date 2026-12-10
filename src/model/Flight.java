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
    private List<Seat> seats = new ArrayList<>();

    public Flight(String flightNo, String origin, String destination,
                  LocalDateTime departureTime, String gate) {
        if (flightNo == null || flightNo.isBlank()) {
            throw new IllegalArgumentException("Flight number cannot be empty");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Departure time cannot be empty");
        }
        this.flightNo = flightNo;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.gate = gate;
    }

    public String getFlightNo() { return flightNo; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public String getGate() { return gate; }
    public boolean isCancelled() { return cancelled; }
    public List<Seat> getSeats() { return seats; }

    // 新增座位，座位號碼不能重複
    public void addSeat(Seat seat) {
        if (findSeat(seat.getSeatNo()) != null) {
            throw new IllegalArgumentException("Seat" + seat.getSeatNo() + " already exists");
        }
        seats.add(seat);
    }

    // 修改登機門
    public void changeGate(String newGate) {
        checkNotCancelled();
        if (newGate == null || newGate.isBlank()) {
            throw new IllegalArgumentException("Gate cannot be empty");
        }
        this.gate = newGate.trim().toUpperCase();
    }

    // 航班延誤，起飛時間往後延 minutes 分鐘
    public void delay(int minutes) {
        checkNotCancelled();
        if (minutes <= 0) {
            throw new IllegalArgumentException("Delay minutes must be a positive number");
        }
        this.departureTime = departureTime.plusMinutes(minutes);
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
        return String.format("%s %s → %s | Departure %s | Gate %s | Available Seats %d/%d%s",
                flightNo, origin, destination,
                departureTime.format(TIME_FORMAT), gate,
                getAvailableSeatCount(), seats.size(),
                cancelled ? " | 【CANCELLED】" : "");
    }
}