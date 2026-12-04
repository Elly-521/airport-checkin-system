package model;

// Owner: Member 4 (Seats)
public class EconomySeat extends Seat {

    public EconomySeat(String seatNo) {
        super(seatNo);
    }

    @Override
    public SeatClass getSeatClass() { return SeatClass.ECONOMY; }

    @Override
    public int getFreeBaggageKg() { return 23; }

    @Override
    public int getBoardingPriority() {return 2; }

    @Override
    public int getOverweightFeePerKg() {return 250; }
}
