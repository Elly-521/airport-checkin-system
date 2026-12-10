import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class AirportSystemCliTest {
    public static void main(String[] args) {
        String counter = run("1\n5\n2\nUNKNOWN\n2\nABC123\n1A\n2\naBc123\n10A\n24\n"
                + "5\n2\nABC123\n10B\n4\n ABC123 \n5\n4\nabc123\n0\n");
        expectInOrder(counter, "BR123 TPE", "Booked: 1 | Checked-in: 0 | Boarded: 0",
                "Booking reference not found: UNKNOWN", "Seat class does not match",
                "Check-in successful", "BP-ABC123", "Excess baggage fee: 250 NTD",
                "Booked: 0 | Checked-in: 1 | Boarded: 0", "Passenger has already checked in",
                "Boarding successful: Alice Wang", "Booked: 0 | Checked-in: 0 | Boarded: 1",
                "please check in first", "Goodbye!");

        String online = run("4\nABC123\n3\nABC123\n10B\n4\naBc123\n5\n0\n");
        expectInOrder(online, "no boarding pass", "Online Check-in", "Check-in successful",
                "BP-ABC123", "Boarding successful: Alice Wang", "Booked: 0 | Checked-in: 0 | Boarded: 1");

        String booking = run("6\nBR123\nPREMIUM_ECONOMY\nBeta Tester\nTEST123\n5\n"
                + "3\nbk1\n5A\n4\nBK1\n5\n0\n");
        expectInOrder(booking, "Booking successful!", "Booking reference: BK1",
                "Booked: 2 | Checked-in: 0 | Boarded: 0", "Check-in successful", "BP-BK1",
                "Boarding successful: Beta Tester", "Booked: 1 | Checked-in: 0 | Boarded: 1");

        run("2\nABC123\n"); // 中途結束輸入時，程式應能正常退出。
        System.out.println("CLI booking, check-in, boarding and report passed.");
    }

    private static String run(String input) {
        InputStream oldInput = System.in;
        PrintStream oldOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream console = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(console);
            AirportSystem.main(new String[0]);
        } finally {
            System.setIn(oldInput);
            System.setOut(oldOutput);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private static void expectInOrder(String output, String... messages) {
        int start = 0;
        for (String message : messages) {
            int found = output.indexOf(message, start);
            if (found < 0) {
                throw new AssertionError("Missing console message: " + message + "\n" + output);
            }
            start = found + message.length();
        }
    }
}
