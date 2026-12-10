import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import gui.AirportGUI;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import model.SeatClass;

public class BoardingReferenceGuiTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AirportGUI gui = new AirportGUI();
            try {
                gui.setVisible(true);
                JTabbedPane tabs = (JTabbedPane) gui.getContentPane().getComponent(0);
                expectTabOrder(tabs);
                expectSeatDisplay(tabs, "10A (ECONOMY)  available");
                expectReport(tabs, 3, 0, 0);

                checkIn(tabs, "aBc123", "10A", "24", "Counter");
                expectResult(tabs.getSelectedComponent(), "Excess baggage fee: 250 NTD", "aBc123");
                expectSeatDisplay(tabs, "10A (ECONOMY)  ✖ occupied");
                expectReport(tabs, 2, 1, 0);
                board(tabs, " ABC123 ");
                expectReport(tabs, 2, 0, 1);

                checkIn(tabs, " DEF456 ", "1A", "", "Counter");
                board(tabs, "dEf456");
                checkIn(tabs, "MnO345", "5A", "", "Online");
                board(tabs, "mno345");
                expectReport(tabs, 0, 0, 3);

                book(tabs);
                expectReport(tabs, 1, 0, 3);
                checkIn(tabs, "bk1", "5B", "", "Online");
                board(tabs, "BK1");
                expectReport(tabs, 0, 0, 4);
            } finally {
                gui.dispose();
            }
        });
        System.out.println("All five Swing tabs passed, including a new booking through boarding.");
    }

    private static void expectTabOrder(JTabbedPane tabs) {
        List<String> expected = List.of("Flights", "Booking", "Check-in", "Boarding", "Report");
        if (tabs.getTabCount() != expected.size()) throw new AssertionError("Expected five tabs");
        for (int index = 0; index < expected.size(); index++) {
            if (!expected.get(index).equals(tabs.getTitleAt(index))) {
                throw new AssertionError("Expected tab " + (index + 1) + " to be " + expected.get(index));
            }
        }
    }

    private static void book(JTabbedPane tabs) {
        tabs.setSelectedIndex(tabs.indexOfTab("Booking"));
        Component bookingPanel = tabs.getSelectedComponent();
        List<JTextField> fields = componentsOfType(bookingPanel, JTextField.class);
        List<JComboBox> choices = componentsOfType(bookingPanel, JComboBox.class);
        choices.get(0).setSelectedIndex(0);
        choices.get(1).setSelectedItem(SeatClass.PREMIUM_ECONOMY);

        click(bookingPanel, "Book flight");
        expectResult(bookingPanel, "Passenger name and passport number are required", "empty form");
        fields.get(0).setText("Beta Tester");
        fields.get(1).setText("BETATEST123");
        click(bookingPanel, "Book flight");
        expectResult(bookingPanel, "Booking reference: BK1", "new booking");
    }

    private static void expectSeatDisplay(JTabbedPane tabs, String expectedSeat) {
        tabs.setSelectedIndex(tabs.indexOfTab("Flights"));
        Component flightsPanel = tabs.getSelectedComponent();
        click(flightsPanel, "Refresh");
        JTable flights = componentsOfType(flightsPanel, JTable.class).get(0);
        if (flights.getRowCount() != 2 || !"BR123".equals(flights.getValueAt(0, 0))) {
            throw new AssertionError("Expected the two sample flights");
        }
        flights.setRowSelectionInterval(0, 0);
        expectResult(flightsPanel, expectedSeat, "BR123");
    }

    private static void checkIn(JTabbedPane tabs, String ref, String seat, String baggage, String method) {
        tabs.setSelectedIndex(tabs.indexOfTab("Check-in"));
        Component checkInPanel = tabs.getSelectedComponent();
        List<JTextField> checkInFields = componentsOfType(checkInPanel, JTextField.class);
        checkInFields.get(0).setText(ref);
        checkInFields.get(1).setText(seat);
        checkInFields.get(2).setText(baggage);
        componentsOfType(checkInPanel, JRadioButton.class).stream()
                .filter(radio -> radio.getText().startsWith(method))
                .findFirst().orElseThrow().setSelected(true);
        click(checkInPanel, "Check in");
        expectResult(checkInPanel, method + " Check-in successful!", ref);
    }

    private static void board(JTabbedPane tabs, String boardingRef) {
        tabs.setSelectedIndex(tabs.indexOfTab("Boarding"));
        Component boardingPanel = tabs.getSelectedComponent();
        componentsOfType(boardingPanel, JTextField.class).get(0).setText(boardingRef);
        click(boardingPanel, "Scan boarding pass & board");
        expectResult(boardingPanel, "Boarding successful!", boardingRef);
        expectResult(boardingPanel, "BOARDED", boardingRef);
    }

    private static void expectReport(JTabbedPane tabs, int booked, int checkedIn, int boarded) {
        tabs.setSelectedIndex(tabs.indexOfTab("Report"));
        Component reportPanel = tabs.getSelectedComponent();
        click(reportPanel, "Update report");
        JTable report = componentsOfType(reportPanel, JTable.class).get(0);
        List<Object> expected = List.of("BR123", booked + checkedIn + boarded, booked, checkedIn, boarded);
        List<Object> actual = new ArrayList<>();
        for (int column = 0; column < report.getColumnCount(); column++) {
            actual.add(report.getValueAt(0, column));
        }
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected report " + expected + ", got " + actual);
        }
    }

    private static void click(Component panel, String label) {
        componentsOfType(panel, JButton.class).stream()
                .filter(button -> label.equals(button.getText()))
                .findFirst().orElseThrow().doClick(0);
    }

    private static void expectResult(Component panel, String expected, String ref) {
        String result = componentsOfType(panel, JTextArea.class).get(0).getText();
        if (!result.contains(expected)) {
            throw new AssertionError("Expected " + expected + " for " + ref + ", got: " + result);
        }
    }

    private static <T extends Component> List<T> componentsOfType(Component root, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (type.isInstance(root)) {
            result.add(type.cast(root));
        }
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(componentsOfType(child, type));
            }
        }
        return result;
    }
}
