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
}
