package service;

import model.Baggage;
import model.Booking;

// 負責：成員5（報到與行李）
// 線上報到：起飛前 60 分鐘截止，不能託運行李
// 共同的報到流程繼承自 AbstractCheckInService
public class OnlineCheckInService extends AbstractCheckInService {

    @Override
    public int addBaggage(Booking booking, Baggage baggage) throws CheckInException {
        throw new CheckInException("Baggage cannot be checked online. Please go to the check-in counter.");
    }

    @Override
    public int getCloseMinutes() { return 60; }

    @Override
    public String getName() { return "Online Check-in"; }
}
