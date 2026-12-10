package model;

// Owner: Member 4 (Seats)
public enum SeatClass {
    ECONOMY(250, 2),
    PREMIUM_ECONOMY(200, 1),
    BUSINESS(100, 0);

    private final int overweightFeePerKg;
    private final int boardingPriority;

    SeatClass(int overweightFeePerKg, int boardingPriority) {
        this.overweightFeePerKg = overweightFeePerKg;
        this.boardingPriority = boardingPriority;
    }

    public int getOverweightFeePerKg() { return overweightFeePerKg; }

    // Smaller values board first.
    public int getBoardingPriority() { return boardingPriority; }
}
