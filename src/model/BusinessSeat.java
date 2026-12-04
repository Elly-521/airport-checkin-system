package model;

// Owner: Member 4 (Seats)
public class BusinessSeat extends Seat {

    public BusinessSeat(String seatNo) {
        super(seatNo);
    }

    @Override
    public SeatClass getSeatClass() { return SeatClass.BUSINESS; }

    @Override
    public int getFreeBaggageKg() { return 32; }

    @Override
    public int getBoardingPriority() {return 0; }

    @Override
    public int getOverweightFeePerKg() {return 100; }
}
