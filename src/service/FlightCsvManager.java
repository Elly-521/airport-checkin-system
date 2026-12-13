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

    // 讀取 CSV：任何一行格式錯誤，都轉成 IOException 並指出第幾行，程式不會當掉
    public static List<Flight> load(String fileName) throws IOException {
        List<Flight> flights = new ArrayList<>();
        List<String> lines = Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);
        // 第 0 行必須是標題，沒有標題代表檔案格式不對（否則第一班航班會被當成標題跳過）
        if (lines.isEmpty() || !lines.get(0).trim().replace("\uFEFF", "").equals(HEADER)) {
            throw new IOException("Invalid CSV file: the first line must be the header");
        }
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            try {
                flights.add(parseFlight(line));
            } catch (RuntimeException e) {
                throw new IOException("Invalid CSV data at line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return flights;
    }

    // 把一行 CSV 轉成 Flight；格式不對會丟出例外
    private static Flight parseFlight(String line) {
        String[] p = line.split(",", -1);
        if (p.length != 7) {
            throw new IllegalArgumentException("expected 7 columns but found " + p.length);
        }
        Flight f = new Flight(p[0], p[1], p[2], LocalDateTime.parse(p[3]), p[4]);
        if (!p[6].isEmpty()) {
            for (String seatText : p[6].split(";")) {
                String[] sp = seatText.split(":");
                if (sp.length != 3) {
                    throw new IllegalArgumentException("invalid seat data '" + seatText + "'");
                }
                Seat seat = createSeat(sp[0], SeatClass.valueOf(sp[1]));
                f.addSeat(seat);
                if (!parseBool(sp[2])) seat.occupy();
            }
        }
        if (parseBool(p[5])) f.cancel();
        return f;
    }

    // 只接受 true / false，拼錯（例如 treu）會報錯，而不是悄悄當成 false
    private static boolean parseBool(String text) {
        String t = text.trim().toLowerCase();
        if (t.equals("true")) return true;
        if (t.equals("false")) return false;
        throw new IllegalArgumentException("invalid true/false value '" + text + "'");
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