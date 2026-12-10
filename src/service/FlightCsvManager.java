package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import model.*;

// 負責：成員2（航班）
// （加強）把航班和座位存成 CSV 檔，或從 CSV 檔讀回來
// 格式：flightNo,origin,destination,departureTime,gate,cancelled,seats
// seats 格式：座位號碼:艙等:是否空位，用分號分隔，例如 1A:BUSINESS:true;10A:ECONOMY:false
public class FlightCsvManager {
    private static final String HEADER = "flightNo,origin,destination,departureTime,gate,cancelled,seats";

    public static void save(List<Flight> flights, String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Flight f : flights) {
            List<String> seatParts = new ArrayList<>();
            for (Seat s : f.getSeats()) {
                seatParts.add(s.getSeatNo() + ":" + s.getSeatClass() + ":" + s.isAvailable());
            }
            lines.add(String.join(",", f.getFlightNo(), f.getOrigin(), f.getDestination(),
                    f.getDepartureTime().truncatedTo(ChronoUnit.MINUTES).toString(), f.getGate(),
                    String.valueOf(f.isCancelled()), String.join(";", seatParts)));
        }
        Files.write(Path.of(fileName), lines, StandardCharsets.UTF_8);
    }

    public static List<Flight> load(String fileName) throws IOException {
        List<Flight> flights = new ArrayList<>();
        List<String> lines = Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {            // 第 0 行是標題，跳過
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length < 7) {
                throw new IOException("Invalid CSV format at line " + (i + 1));
            }
            Flight f = new Flight(p[0], p[1], p[2], LocalDateTime.parse(p[3]), p[4]);
            if (!p[6].isEmpty()) {
                for (String seatText : p[6].split(";")) {
                    String[] sp = seatText.split(":");
                    Seat seat = createSeat(sp[0], SeatClass.valueOf(sp[1]));
                    f.addSeat(seat);
                    if (!Boolean.parseBoolean(sp[2])) seat.occupy();
                }
            }
            if (Boolean.parseBoolean(p[5])) f.cancel();
            flights.add(f);
        }
        return flights;
    }

    // 依艙等建立對應的座位子類別
    private static Seat createSeat(String seatNo, SeatClass seatClass) {
        switch (seatClass) {
            case BUSINESS:        return new BusinessSeat(seatNo);
            case PREMIUM_ECONOMY: return new PremiumEconomySeat(seatNo);
            default:              return new EconomySeat(seatNo);
        }
    }
}