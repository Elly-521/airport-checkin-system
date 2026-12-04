// Owner: Member 4 (Seats)
package model;

public class PremiumEconomySeat extends Seat {
    public PremiumEconomySeat(String seatNo) {
        super(seatNo);
    }

    @Override
    public SeatClass getSeatClass() { return SeatClass.PREMIUM_ECONOMY; }

    @Override
    public int getFreeBaggageKg() { return 28; }

    @Override
    public int getBoardingPriority() { return 1; }

    @Override
    public int getOverweightFeePerKg() {return 200; }
}