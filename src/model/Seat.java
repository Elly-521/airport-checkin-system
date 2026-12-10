package model;

// Owner: Member 4 (Seats)
// Abstract class: seats of each cabin class extend it (key polymorphism example)
public abstract class Seat {
    private String seatNo;          // e.g. "12A"
    private boolean available = true;

    public Seat(String seatNo) {
        this.seatNo = seatNo;
    }

    public String getSeatNo() { return seatNo; }
    public boolean isAvailable() { return available; }

    // Occupy the seat
    public void occupy() {
        if(available == false){
            throw new IllegalStateException("Seat "+seatNo+" is already occupied.");
        }
        available = false;
    }

    // Release the seat
    public void release(){
        if(available){
            throw new IllegalStateException("Seat "+seatNo+" is not occupied, cannot release");
        }
        available = true;
    }

    // Implemented by each subclass
    public abstract SeatClass getSeatClass();
    public abstract int getFreeBaggageKg();   // Free checked baggage allowance (kg)

    public int getBoardingPriority() { return getSeatClass().getBoardingPriority(); }
    public int getOverweightFeePerKg() { return getSeatClass().getOverweightFeePerKg(); }

    @Override
    public String toString() {
        return seatNo + "(" + getSeatClass() + (available ? "" : ", 已佔用") + ")";
    }
}
