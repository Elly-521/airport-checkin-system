package service;

import java.time.LocalDateTime;

import model.Baggage;
import model.BoardingPass;
import model.Booking;
import model.Seat;

// 負責：成員5（報到與行李）
// 線上報到：起飛前 60 分鐘截止，不能託運行李
public class OnlineCheckInService implements CheckInService {

   @Override
public BoardingPass checkIn(Booking booking, String seatNo)
        throws CheckInException {

    // 1. 檢查訂位及航班是否取消
    if (booking.isCancelled()) {
        throw new CheckInException("Booking has been cancelled.");
    }

    if (booking.getFlight().isCancelled()) {
        throw new CheckInException("Flight has been cancelled.");
    }

    // 2. 檢查線上報到時間
    LocalDateTime deadline = booking.getFlight()
            .getDepartureTime().minusMinutes(getCloseMinutes());

    if (!LocalDateTime.now().isBefore(deadline)) {
        throw new CheckInException("Online check-in is closed.");
    }

    // 3. 檢查座位是否存在、是否空位、艙等是否符合
    Seat seat = booking.getFlight().findSeat(seatNo);

    if (seat == null) {
        throw new CheckInException("Seat not found.");
    }

    if (!seat.isAvailable()) {
        throw new CheckInException("Seat is already occupied.");
    }

    if (seat.getSeatClass() != booking.getSeatClass()) {
        throw new CheckInException("Seat class does not match the booking.");
    }

    // 4. 更新旅客狀態
    try {
        booking.getPassenger().checkIn();
    } catch (IllegalStateException e) {
        throw new CheckInException("Passenger cannot check in.");
    }

    // 5. 佔用座位並存入 booking
    seat.occupy();
    booking.setSeat(seat);

    // 6. 產生並回傳登機證
    String passNo = "BP-" + booking.getBookingRef();                                        

    return new BoardingPass(passNo, booking);
}

    @Override
    public int addBaggage(Booking booking, Baggage baggage) throws CheckInException {
        throw new CheckInException("Baggage cannot be checked online. Please go to the check-in counter.");
    }

    @Override
    public int getCloseMinutes() { return 60; }

    @Override
    public String getName() { return "Online Check-in"; }
}
