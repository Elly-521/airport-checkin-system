package service;

import java.time.LocalDateTime;

import model.Baggage;
import model.BoardingPass;
import model.Booking;
import model.PassengerStatus;
import model.Seat;


// 負責：成員5（報到與行李）
// 櫃台報到：起飛前 45 分鐘截止，可以託運行李
public class CounterCheckInService implements CheckInService {
    public static final int CLOSE_MINUTES = 45;

    @Override
    public BoardingPass checkIn(Booking booking, String seatNo)
        throws CheckInException {

    // 1. 檢查訂位是否取消、航班是否取消
    if (booking == null || booking.isCancelled()) {
        throw new CheckInException("Booking does not exist or has been cancelled");
    }

    if (booking.getFlight().isCancelled()) {
        throw new CheckInException("Flight has been cancelled");
    }

    // 2. 檢查報到時間
    LocalDateTime deadline = booking.getFlight()
            .getDepartureTime().minusMinutes(getCloseMinutes());

    if (!LocalDateTime.now().isBefore(deadline)) {
        throw new CheckInException("Check-in is closed (deadline has passed)");
    }

    // 3. 找到座位，檢查是否存在、是否空位、艙等是否符合
    Seat seat = booking.getFlight().findSeat(seatNo);

    if (seat == null) {
        throw new CheckInException("Seat not found");
    }

    if (!seat.isAvailable()) {
        throw new CheckInException("Seat is already occupied");
    }

    if (seat.getSeatClass() != booking.getSeatClass()) {
        throw new CheckInException("Seat class does not match the booking");
    }

    // 4. 先更新旅客狀態，避免重複報到時改動座位或訂位
    try {
        booking.getPassenger().checkIn();
    } catch (IllegalStateException e) {
        throw new CheckInException("Passenger has already checked in or cannot check in");
    }

    // 5. 佔用座位，存到 booking
    seat.occupy();
    booking.setSeat(seat);

    // 6. 產生並回傳登機證
    String passNo = "BP-" + booking.getBookingRef();

    return new BoardingPass(passNo, booking);
}

   @Override
public int addBaggage(Booking booking, Baggage baggage)
        throws CheckInException {

    // 1. 必須先報到完成才能託運
    if (booking.getPassenger().getStatus() != PassengerStatus.CHECKED_IN) {
        throw new CheckInException("Passenger must check in first.");
    }

    // 2. 單件超過 32kg 拒收
    if (baggage.getWeightKg() > 32) {
        throw new CheckInException("Baggage exceeds the 32 kg limit.");
    }

    // 檢查行李重量是否有效
    if (!Double.isFinite(baggage.getWeightKg()) || baggage.getWeightKg() <= 0) {
        throw new CheckInException("Invalid baggage weight.");
    }

    // 3. 取得座位的免費行李額度
    Seat seat = booking.getSeat();

    if (seat == null) {
        throw new CheckInException("No seat assigned.");
    }

    int freeKg = seat.getFreeBaggageKg();

    // 計算原本的行李總重量
    double totalWeight = 0;

    for (Baggage b : booking.getBaggages()) {
        totalWeight += b.getWeightKg();
    }

    // 計算新增行李所產生的超重費
    int oldOverweight = (int) Math.ceil(Math.max(0, totalWeight - freeKg));

    totalWeight += baggage.getWeightKg();

    int newOverweight = (int) Math.ceil(Math.max(0, totalWeight - freeKg));

    int fee = (newOverweight - oldOverweight) * seat.getOverweightFeePerKg();

    // 將行李加入訂位資料
    booking.addBaggage(baggage);

    return fee;
}

    @Override
    public int getCloseMinutes() { return CLOSE_MINUTES; }

    @Override
    public String getName() { return "Counter Check-in"; }
}
