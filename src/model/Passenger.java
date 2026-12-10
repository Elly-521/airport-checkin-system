package model;

// 負責：成員3（旅客與訂位）
public class Passenger {
    private String id;
    private String name;
    private String passportNo;
    private PassengerStatus status = PassengerStatus.BOOKED;

    public Passenger(String id, String name, String passportNo) {
        this.id = id;
        this.name = name;
        this.passportNo = passportNo;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassportNo() { return passportNo; }
    public PassengerStatus getStatus() { return status; }

        // 只有 BOOKED 才能改成 CHECKED_IN，否則丟出 IllegalStateException
    public void checkIn() {
        if (status != PassengerStatus.BOOKED) {
            throw new IllegalStateException("Passenger cannot check in (current status: " + status + ")");
        }
        status = PassengerStatus.CHECKED_IN;
    }

    // 只有 CHECKED_IN 才能改成 BOARDED，否則丟出 IllegalStateException
    public void board() {
        if (status != PassengerStatus.CHECKED_IN) {
            throw new IllegalStateException("Passenger cannot board (current status: " + status + ")");
        }
        status = PassengerStatus.BOARDED;
    }
}
