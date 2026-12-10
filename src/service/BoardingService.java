package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import model.BoardingPass;
import model.Booking;
import model.Passenger;
import model.PassengerStatus;
import model.Seat;

// 負責：成員6（登機證與登機）
public class BoardingService {

    // 登機截止：起飛前幾分鐘
    public static final int BOARDING_CLOSE_MINUTES = 15;

    // 登機成功不回傳值；失敗丟出 BoardingException，訊息說明原因
    public void board(BoardingPass pass) throws BoardingException {
        if (pass == null) {
            throw new BoardingException("No boarding pass");
        }
        Booking booking = pass.getBooking();
        Passenger passenger = booking.getPassenger();

        // 1. 訂位或航班已取消，不能登機
        if (booking.isCancelled()) {
            throw new BoardingException("Booking " + booking.getBookingRef() + " is cancelled");
        }
        if (booking.getFlight().isCancelled()) {
            throw new BoardingException("Flight " + booking.getFlight().getFlightNo() + " is cancelled");
        }

        // 2. 已經登機過，不能重複登機
        if (passenger.getStatus() == PassengerStatus.BOARDED) {
            throw new BoardingException(passenger.getName() + " has already boarded");
        }

        // 3. 必須是 CHECKED_IN 才能登機
        if (passenger.getStatus() != PassengerStatus.CHECKED_IN) {
            throw new BoardingException(passenger.getName() + " has not checked in yet");
        }

        // 4. 超過登機截止時間，拒絕登機
        LocalDateTime deadline = booking.getFlight().getDepartureTime()
                .minusMinutes(BOARDING_CLOSE_MINUTES);
        if (!LocalDateTime.now().isBefore(deadline)) {
            throw new BoardingException("Boarding for " + booking.getFlight().getFlightNo() + " is closed");
        }

        // 5. 旅客狀態改成 BOARDED（由 Passenger.board() 負責）
        passenger.board();
    }

    // 登機順序：數字越小越先登機（商務 → 豪華經濟 → 經濟）
    // 順序由各種座位自己的 getBoardingPriority() 決定（多型）
    public List<BoardingPass> getBoardingOrder(List<BoardingPass> passes) {
        List<BoardingPass> sorted = new ArrayList<>(passes);
        sorted.sort(Comparator.comparingInt(BoardingService::priorityOf));
        return sorted;
    }

    private static int priorityOf(BoardingPass pass) {
        Seat seat = pass.getBooking().getSeat();
        return (seat == null) ? Integer.MAX_VALUE : seat.getBoardingPriority();
    }

    // （加強）已報到但還沒登機的旅客，用於最後登機廣播
    public List<Booking> getNotBoardedList(List<Booking> bookings) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (!b.isCancelled()
                    && b.getPassenger().getStatus() == PassengerStatus.CHECKED_IN) {
                result.add(b);
            }
        }
        return result;
    }
}