package service;

import model.BoardingPass;
import model.Booking;
import model.Passenger;
import model.PassengerStatus;
import model.SeatClass;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Comparator;


// 負責：成員6（登機證與登機）
public class BoardingService {

    // 登機截止：起飛前幾分鐘
    public static final int BOARDING_CLOSE_MINUTES = 15;

    // 登機成功回傳 true
    public boolean board(BoardingPass pass) {
        if (pass == null) {
            System.out.println("Boarding failed: no boarding pass.");
            return false;
        }
        Booking booking = pass.getBooking();
        Passenger passenger = pass.getBooking().getPassenger();

        // 訂位或航班已取消，不能登機
        if (booking.isCancelled()) {
            System.out.println("Boarding failed: booking " + booking.getBookingRef()
                    + " is cancelled.");
            return false;
        }
        if (booking.getFlight().isCancelled()) {
            System.out.println("Boarding failed: flight "
                    + booking.getFlight().getFlightNo() + " is cancelled.");
            return false;
        }

        // 必須是 CHECKED_IN 才能登機
        if (passenger.getStatus() != PassengerStatus.CHECKED_IN) {
            System.out.println("Boarding failed: " + passenger.getName()
                    + " is " + passenger.getStatus() + ", please check in first.");
            return false;
        }
        //（加強）超過登機截止時間，拒絕登機
        LocalDateTime deadline = booking.getFlight().getDepartureTime()
                .minusMinutes(BOARDING_CLOSE_MINUTES);
        if (!LocalDateTime.now().isBefore(deadline)) {
            System.out.println("Boarding failed: boarding for "
                    + booking.getFlight().getFlightNo() + " is closed.");
            return false;
        }

        // 2. 旅客狀態改成 BOARDED（由成員3的 Passenger.board() 負責）
        passenger.board();
        System.out.println("Boarding successful: " + passenger.getName());
        return true;
    }

    // TODO: 依登機順序排序（例如商務艙優先）
    // 登機順序：商務艙優先，同艙等維持原本順序
    public List<BoardingPass> getBoardingOrder(List<BoardingPass> passes) {
        List<BoardingPass> sorted = new ArrayList<>(passes);
        sorted.sort(Comparator.comparingInt(
                (BoardingPass p) -> boardingPriority(p.getBooking().getSeatClass())));
        return sorted;
    }

    // TODO（加強）：列出已報到但還沒登機的旅客
    // （加強）已報到但還沒登機的旅客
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

    // 數字越小越先登機。用名稱比對，這樣成員4還沒加 PREMIUM_ECONOMY 時也能編譯
    private int boardingPriority(SeatClass seatClass) {
        switch (seatClass.name()) {
            case "BUSINESS":        return 0;
            case "PREMIUM_ECONOMY": return 1;
            default:                return 2;
        }
    }
}
