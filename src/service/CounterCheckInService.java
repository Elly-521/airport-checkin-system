package service;

import model.Baggage;
import model.Booking;
import model.PassengerStatus;
import model.Seat;

// 負責：成員5（報到與行李）
// 櫃台報到：起飛前 45 分鐘截止，可以託運行李
// 共同的報到流程繼承自 AbstractCheckInService
public class CounterCheckInService extends AbstractCheckInService {

    // 單件行李上限
    public static final double MAX_BAGGAGE_KG = 32;

    @Override
    public int addBaggage(Booking booking, Baggage baggage) throws CheckInException {

        // 0. 訂位或航班已取消，不能託運
        if (booking.isCancelled()) {
            throw new CheckInException("Booking has been cancelled");
        }
        if (booking.getFlight().isCancelled()) {
            throw new CheckInException("Flight has been cancelled");
        }
        // 1. 必須先報到完成才能託運
        if (booking.getPassenger().getStatus() != PassengerStatus.CHECKED_IN) {
            throw new CheckInException("Passenger must check in first");
        }

        // 2. 檢查行李重量是否有效
        if (!Double.isFinite(baggage.getWeightKg()) || baggage.getWeightKg() <= 0) {
            throw new CheckInException("Invalid baggage weight");
        }

        // 3. 單件超過 32kg 拒收
        if (baggage.getWeightKg() > MAX_BAGGAGE_KG) {
            throw new CheckInException("Baggage exceeds the " + (int) MAX_BAGGAGE_KG + " kg limit");
        }

        // 4. 取得座位：免費額度和每公斤超重費都由座位決定（多型）
        Seat seat = booking.getSeat();
        if (seat == null) {
            throw new CheckInException("No seat assigned");
        }
        int freeKg = seat.getFreeBaggageKg();

        // 5. 計算加入這件行李後，新增的超重公斤數
        //    重量先換成「公克」的整數再加總，避免小數相加的誤差（例如 8.3 + 16.6 + 0.1 變成 25.000000000000004）
        long totalGrams = 0;
        for (Baggage b : booking.getBaggages()) {
            totalGrams += Math.round(b.getWeightKg() * 1000);
        }
        int oldOverweight = overweightKg(totalGrams, freeKg);
        totalGrams += Math.round(baggage.getWeightKg() * 1000);
        int newOverweight = overweightKg(totalGrams, freeKg);

        int fee = (newOverweight - oldOverweight) * seat.getOverweightFeePerKg();

        // 6. 將行李加入訂位資料
        booking.addBaggage(baggage);
        return fee;
    }

    // 超過免費額度的公斤數，不足 1 公斤以 1 公斤計算
    private static int overweightKg(long totalGrams, int freeKg) {
        long overGrams = Math.max(0, totalGrams - freeKg * 1000L);
        return (int) ((overGrams + 999) / 1000);
    }

    @Override
    public int getCloseMinutes() { return 45; }

    @Override
    public String getName() { return "Counter Check-in"; }
}