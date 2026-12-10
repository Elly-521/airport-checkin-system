package service;

import java.time.LocalDateTime;

import model.BoardingPass;
import model.Booking;
import model.Seat;

// 負責：成員5（報到與行李）
// 抽象父類別：櫃台報到和線上報到「共同」的報到流程寫在這裡，避免重複程式碼。
// 子類別只需要提供不同的部分：截止時間（getCloseMinutes）、名稱（getName）、能不能託運行李（addBaggage）。
// 設計模式：Template Method（樣板方法）— checkIn() 定好步驟順序，細節交給子類別。
public abstract class AbstractCheckInService implements CheckInService {

    @Override
    public final BoardingPass checkIn(Booking booking, String seatNo) throws CheckInException {

        // 1. 檢查訂位、航班是否取消
        if (booking == null || booking.isCancelled()) {
            throw new CheckInException("Booking does not exist or has been cancelled");
        }
        if (booking.getFlight().isCancelled()) {
            throw new CheckInException("Flight has been cancelled");
        }

        // 2. 檢查報到時間（截止時間由子類別決定：櫃台 45 分、線上 60 分）
        LocalDateTime deadline = booking.getFlight()
                .getDepartureTime().minusMinutes(getCloseMinutes());
        if (!LocalDateTime.now().isBefore(deadline)) {
            throw new CheckInException(getName() + " is closed (deadline has passed)");
        }

        // 3. 找到座位，檢查是否存在、是否空位、艙等是否符合
        Seat seat = booking.getFlight().findSeat(seatNo);
        if (seat == null) {
            throw new CheckInException("Seat not found");
        }
        if (!seat.isAvailable()) {
            throw new CheckInException("Seat " + seat.getSeatNo() + " is already occupied");
        }
        if (seat.getSeatClass() != booking.getSeatClass()) {
            throw new CheckInException("Seat class does not match the booking ("
                    + booking.getSeatClass() + ")");
        }

        // 4. 旅客狀態改成 CHECKED_IN（先檢查狀態，失敗就不會佔到座位）
        try {
            booking.getPassenger().checkIn();
        } catch (IllegalStateException e) {
            throw new CheckInException("Passenger has already checked in or cannot check in");
        }

        // 5. 佔用座位，存到 booking
        seat.occupy();
        booking.setSeat(seat);

        // 6. 產生並回傳登機證
        return new BoardingPass("BP-" + booking.getBookingRef(), booking);
    }
}