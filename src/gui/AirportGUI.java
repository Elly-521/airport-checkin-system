package gui;

import app.AirportOperations;
import app.AirportOperations.FlightReport;
import app.SampleData;
import model.*;
import service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

// 負責：成員1（組長）
// 圖形介面（GUI）：主視窗 + 5 個分頁
//
// 【Swing 基本觀念】
//   JFrame       = 整個視窗
//   JTabbedPane  = 分頁（上方可以切換的標籤）
//   JPanel       = 一塊放元件的區域
//   JLabel       = 文字標籤
//   JTextField   = 單行輸入框
//   JButton      = 按鈕
//   JTextArea    = 多行文字區（用來顯示結果）
//   JTable       = 表格
//
// 【畫面結構】
//   AirportGUI（視窗）
//    └─ JTabbedPane（分頁）
//        ├─ 航班資訊 ← createFlightPanel()
//        ├─ 訂票     ← createBookingPanel()
//        ├─ 報到     ← createCheckInPanel()
//        ├─ 登機     ← createBoardingPanel()
//        └─ 統計報表 ← createReportPanel()
public class AirportGUI extends JFrame {

    // ===== 資料 =====
    private final AirportOperations airport;

    // ===== 各組員寫的功能 =====
    // 宣告成「介面」型別：按下按鈕時才決定用櫃台還是線上（多型）
    private CheckInService counterCheckIn = new CounterCheckInService();
    private CheckInService onlineCheckIn = new OnlineCheckInService();
    private BoardingService boardingService = new BoardingService();

    // ===== 畫面上需要在別的方法裡用到的元件 =====
    private DefaultTableModel flightTableModel;
    private JTextArea seatArea;
    private DefaultTableModel reportTableModel;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("MM/dd HH:mm");

    // 建構子：建立視窗
    public AirportGUI() {
        airport = SampleData.createAirportOperations();

        setTitle("✈ Airport Check-in & Boarding System Beta 0.1");
        setSize(820, 560);
        setLocationRelativeTo(null);                    // 視窗放在螢幕正中間
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 按 X 就結束程式

        // 建立分頁，每個分頁是一個 JPanel
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Flights", createFlightPanel());
        tabs.addTab("Booking", createBookingPanel());
        tabs.addTab("Check-in", createCheckInPanel());
        tabs.addTab("Boarding", createBoardingPanel());
        tabs.addTab("Report", createReportPanel());

        add(tabs);
    }

    // =====================================================
    // 分頁 1：航班資訊
    // =====================================================
    private JPanel createFlightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 上方：航班表格
        String[] columns = {"Flight", "From", "To", "Departure", "Gate", "Status"};
        flightTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; } // 表格不能直接修改
        };
        JTable table = new JTable(flightTableModel);
        table.setRowHeight(26);

        // 點選某一班航班時，下面顯示它的座位
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) showSeats(airport.getFlights().get(row));
        });

        // 下方：座位清單
        seatArea = new JTextArea(6, 40);
        seatArea.setEditable(false);
        seatArea.setText("Select a flight above to see its seats");

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshFlightTable());

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JLabel("Seats:"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(seatArea), BorderLayout.CENTER);
        bottom.add(refreshButton, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refreshFlightTable();
        return panel;
    }

    // 把 flights 清單的資料放進表格
    private void refreshFlightTable() {
        flightTableModel.setRowCount(0); // 先清空
        for (Flight f : airport.getFlights()) {
            flightTableModel.addRow(new Object[]{
                    f.getFlightNo(),
                    f.getOrigin(),
                    f.getDestination(),
                    f.getDepartureTime().format(TIME_FMT),
                    f.getGate(),
                    f.isCancelled() ? "Cancelled" : "On time"
            });
        }
    }

    // 顯示某班航班的座位
    private void showSeats(Flight flight) {
        StringBuilder sb = new StringBuilder();
        sb.append(flight.getFlightNo()).append(" seats:\n");
        for (Seat s : flight.getSeats()) {
            sb.append(s.getSeatNo())
              .append(" (").append(s.getSeatClass()).append(")")
              .append(s.isAvailable() ? "  available" : "  ✖ occupied")
              .append("\n");
        }
        seatArea.setText(sb.toString());
    }

    // =====================================================
    // 分頁 3：報到
    // =====================================================
    private JPanel createCheckInPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- 上方：輸入表單 ----
        JTextField refField = new JTextField(12);
        JTextField seatField = new JTextField(12);
        JTextField baggageField = new JTextField(12);

        // 報到方式：兩個選項只能選一個，所以放進同一個 ButtonGroup
        JRadioButton counterRadio = new JRadioButton("Counter (closes 45 min before, baggage OK)", true);
        JRadioButton onlineRadio = new JRadioButton("Online (closes 60 min before, no baggage)");
        ButtonGroup group = new ButtonGroup();
        group.add(counterRadio);
        group.add(onlineRadio);

        JButton checkInButton = new JButton("Check in");

        // GridLayout(列數, 欄數)：排成整齊的表格狀
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Booking reference:"));
        form.add(refField);
        form.add(new JLabel("Seat number (e.g. 10A):"));
        form.add(seatField);
        form.add(new JLabel("Baggage weight in kg (optional):"));
        form.add(baggageField);
        form.add(new JLabel("Check-in type:"));
        form.add(counterRadio);
        form.add(new JLabel(""));
        form.add(onlineRadio);
        form.add(new JLabel(""));
        form.add(checkInButton);

        // ---- 下方：結果 ----
        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setText(SampleData.CHECK_IN_HINT);

        // ---- 按下「報到」按鈕要做的事 ----
        checkInButton.addActionListener(e -> {
            String ref = refField.getText().trim();
            String seatNo = seatField.getText().trim().toUpperCase();

            Booking booking = airport.findBooking(ref);
            if (booking == null) {
                resultArea.setText("❌ Booking reference not found: " + ref);
                return;
            }

            // ★ 多型：依照選項決定用哪一個物件，但下面呼叫的方法完全一樣
            CheckInService service = counterRadio.isSelected() ? counterCheckIn : onlineCheckIn;

            try {
                BoardingPass pass = service.checkIn(booking, seatNo);

                if (pass == null) {
                    resultArea.setText("⚠ Check-in is not implemented yet (checkIn() returned null)");
                    return;
                }
                airport.saveBoardingPass(pass);

                String msg = "✅ " + service.getName() + " successful!\n\n" + boardingPassText(pass);

                // 有填行李重量才託運
                String weightText = baggageField.getText().trim();
                if (!weightText.isEmpty()) {
                    // 行李另外處理：行李被拒收時，報到本身還是成功的
                    try {
                        double weight = Double.parseDouble(weightText);
                        Baggage baggage = new Baggage("TAG-" + ref, weight);
                        int fee = service.addBaggage(booking, baggage);
                        msg += "\n\n🧳 Baggage " + weight + " kg checked in. Excess baggage fee: " + fee + " NTD";
                    } catch (CheckInException ex) {
                        msg += "\n\n⚠ Baggage not accepted: " + ex.getMessage();
                    } catch (NumberFormatException ex) {
                        msg += "\n\n⚠ Baggage weight must be a number";
                    }
                }
                resultArea.setText(msg);
                refreshFlightTable();

            } catch (CheckInException ex) {
                // 報到失敗：顯示成員5 丟出的錯誤訊息
                resultArea.setText("❌ Check-in failed: " + ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================
    // 分頁 4：登機
    // =====================================================
    private JPanel createBoardingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField refField = new JTextField(12);
        JButton boardButton = new JButton("Scan boarding pass & board");

        // FlowLayout：元件由左到右排成一排
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.add(new JLabel("Booking reference:"));
        form.add(refField);
        form.add(boardButton);

        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setText("Passengers must check in before boarding");

        boardButton.addActionListener(e -> {
            String ref = refField.getText().trim();
            BoardingPass pass = airport.findBoardingPass(ref);

            if (pass == null) {
                resultArea.setText("❌ " + ref + " has not checked in yet (no boarding pass), cannot board");
                return;
            }

            boolean ok = boardingService.board(pass);
            if (ok) {
                resultArea.setText("✅ Boarding successful!\n\n" + boardingPassText(pass));
            } else {
                resultArea.setText("❌ Boarding failed (already boarded or boarding is closed)");
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================
    // 分頁 5：統計報表（成員1 的加強功能）
    // =====================================================
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Flight", "Total", "Booked", "Checked-in", "Boarded"};
        reportTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(reportTableModel);
        table.setRowHeight(26);

        JButton refreshButton = new JButton("Update report");
        refreshButton.addActionListener(e -> refreshReport());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);

        refreshReport();
        return panel;
    }

    private void refreshReport() {
        reportTableModel.setRowCount(0);
        for (FlightReport report : airport.getFlightReports()) {
            reportTableModel.addRow(new Object[]{
                    report.flightNo(), report.total(), report.booked(), report.checkedIn(), report.boarded()
            });
        }
    }

    // 分頁 2：選擇航班與艙等，建立一筆訂位。
    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<Flight> flightBox = new JComboBox<>(airport.getFlights().toArray(new Flight[0]));
        JComboBox<SeatClass> cabinBox = new JComboBox<>(SeatClass.values());
        JTextField nameField = new JTextField(15);
        JTextField passportField = new JTextField(15);
        JButton bookButton = new JButton("Book flight");
        JTextArea resultArea = new JTextArea("Select a flight and cabin, then enter the passenger details.");
        resultArea.setEditable(false);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Flight:"));
        form.add(flightBox);
        form.add(new JLabel("Cabin:"));
        form.add(cabinBox);
        form.add(new JLabel("Passenger name:"));
        form.add(nameField);
        form.add(new JLabel("Passport number:"));
        form.add(passportField);
        form.add(new JLabel(""));
        form.add(bookButton);

        bookButton.addActionListener(e -> {
            Flight flight = (Flight) flightBox.getSelectedItem();
            if (flight == null) {
                resultArea.setText("Choose a flight.");
                return;
            }
            SeatClass cabin = (SeatClass) cabinBox.getSelectedItem();

            try {
                Booking booking = airport.createBooking(flight.getFlightNo(), cabin,
                        nameField.getText(), passportField.getText());
                resultArea.setText("Booking successful!\nBooking reference: " + booking.getBookingRef()
                        + "\nFlight: " + flight.getFlightNo() + "\nCabin: " + cabin
                        + "\nPassenger: " + booking.getPassenger().getName()
                        + "\nUse this reference in Check-in to choose a seat.");
                nameField.setText("");
                passportField.setText("");
                refreshReport();
            } catch (IllegalArgumentException ex) {
                resultArea.setText("Booking failed: " + ex.getMessage());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================
    // 小工具
    // =====================================================

    // 把登機證整理成要顯示的文字
    private String boardingPassText(BoardingPass pass) {
        Booking b = pass.getBooking();
        Flight f = b.getFlight();
        String seat = (b.getSeat() == null) ? "Not assigned" : b.getSeat().getSeatNo();
        return "━━━━━━━ BOARDING PASS ━━━━━━━\n"
             + "Passenger : " + b.getPassenger().getName() + "\n"
             + "Flight    : " + f.getFlightNo() + "  " + f.getOrigin() + " → " + f.getDestination() + "\n"
             + "Seat      : " + seat + "\n"
             + "Gate      : " + f.getGate() + "\n"
             + "Boarding  : " + pass.getBoardingTime().format(TIME_FMT) + "\n"
             + "Status    : " + b.getPassenger().getStatus();
    }

    // 程式進入點
    public static void main(String[] args) {
        // 用作業系統原本的外觀（Windows 上看起來就像一般 Windows 程式）
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        // Swing 規定：畫面要在 Event Dispatch Thread 上建立
        SwingUtilities.invokeLater(() -> new AirportGUI().setVisible(true));
    }
}
