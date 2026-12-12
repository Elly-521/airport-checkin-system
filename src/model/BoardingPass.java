package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 負責：成員6（登機證與登機）
public class BoardingPass implements Printable {
    private String passNo;
    private Booking booking;

    public BoardingPass(String passNo, Booking booking) {
        this.passNo = passNo;
        this.booking = booking;
    }

    public String getPassNo() { return passNo; }
    public Booking getBooking() { return booking; }
    public LocalDateTime getBoardingTime() { 
        return booking.getFlight().getDepartureTime().minusMinutes(30);
    }

    @Override
    public void print() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        Flight flight = booking.getFlight();
        Seat seat = booking.getSeat();

        System.out.println("========== Boarding Pass ==========");
        System.out.println("Pass No.       ：" + passNo);
        System.out.println("Name           ：" + booking.getPassenger().getName());
        System.out.println("Flight         ：" + flight.getFlightNo()
            + "  " + flight.getOrigin() + " → " + flight.getDestination());
        System.out.println("Seat           ：" + (seat == null ? "Not assigned" : seat.getSeatNo()));
        System.out.println("Gate           ：" + flight.getGate());
        System.out.println("Boarding Time  ：" + getBoardingTime().format(fmt));
        System.out.println("===================================");
    }
}
