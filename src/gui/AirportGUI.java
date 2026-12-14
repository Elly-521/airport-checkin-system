package gui;

import model.*;
import service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

// 負責：成員1（組長）
// 圖形介面（GUI）：主視窗 + 4 個分頁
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
//        ├─ 報到     ← createCheckInPanel()
//        ├─ 登機     ← createBoardingPanel()
//        └─ 統計報表 ← createReportPanel()
public class AirportGUI extends JFrame {

    // ===== 資料：航班、訂位、登機證（跟文字版選單共用 AirportData）=====
    private final AirportData data = new AirportData();

    // ===== 各組員寫的功能 =====
    // 宣告成「介面」型別：按下按鈕時才決定用櫃台還是線上（多型）
    private CheckInService counterCheckIn = new CounterCheckInService();
    private CheckInService onlineCheckIn = new OnlineCheckInService();
    private BoardingService boardingService = new BoardingService();

    // ===== 畫面上需要在別的方法裡用到的元件 =====
    private DefaultTableModel flightTableModel;
    private JTable flightTable;
    private JTextArea seatArea;
    private DefaultTableModel reportTableModel;
    private JTextArea finalCallArea;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("MM/dd HH:mm");

    // 建構子：建立視窗
    public AirportGUI() {
        data.loadSampleData();

        setTitle("✈ Airport Check-in & Boarding System");
        setSize(820, 560);
        setLocationRelativeTo(null);                    // 視窗放在螢幕正中間
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 按 X 就結束程式

        // 建立分頁，每個分頁是一個 JPanel
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Flights", createFlightPanel());
        tabs.addTab("Check-in", createCheckInPanel());
        tabs.addTab("Boarding", createBoardingPanel());
        tabs.addTab("Report", createReportPanel());
        // 切換到 Report 分頁時自動更新，報到、登機後不用再按 Update report
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 3) refreshReport();
        });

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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightTable = table;

        // 點選某一班航班時，下面顯示它的座位
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) showSeats(data.getFlights().get(row));
        });

        // 下方：座位清單
        seatArea = new JTextArea(6, 40);
        seatArea.setEditable(false);
        seatArea.setText("Select a flight above to see its seats");

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshFlightTable());

        // （成員2）航班管理按鈕：先在表格選一班航班，再按按鈕
        JButton addButton = new JButton("Add flight");
        JButton gateButton = new JButton("Change gate");
        JButton delayButton = new JButton("Delay");
        JButton cancelButton = new JButton("Cancel flight");
        addButton.addActionListener(e -> addFlightDialog());
        gateButton.addActionListener(e -> changeGateDialog());
        delayButton.addActionListener(e -> delayDialog());
        cancelButton.addActionListener(e -> cancelFlightDialog());

        // FlowLayout：按鈕由左到右排成一排
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(refreshButton);
        buttons.add(addButton);
        buttons.add(gateButton);
        buttons.add(delayButton);
        buttons.add(cancelButton);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JLabel("Seats:"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(seatArea), BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refreshFlightTable();
        return panel;
    }

    // 把 flights 清單的資料放進表格
    private void refreshFlightTable() {
        flightTableModel.setRowCount(0); // 先清空
        for (Flight f : data.getFlights()) {
            flightTableModel.addRow(new Object[]{
                    f.getFlightNo(),
                    f.getOrigin(),
                    f.getDestination(),
                    f.getDepartureTime().format(TIME_FMT),
                    f.getGate(),
                    f.getStatusText()
            });
        }
    }

    // =====================================================
    // 負責：成員2（航班管理）：用 JOptionPane 跳出小視窗輸入資料
    // =====================================================

    // 取得表格中選取的航班；沒選的話提醒使用者，回傳 null
    private Flight getSelectedFlight() {
        int row = flightTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a flight in the table first");
            return null;
        }
        return data.getFlights().get(row);
    }

    private void changeGateDialog() {
        Flight flight = getSelectedFlight();
        if (flight == null) return;
        String gate = JOptionPane.showInputDialog(this,
                "New gate for " + flight.getFlightNo() + " (now " + flight.getGate() + "):");
        if (gate == null) return;                       // 按了取消
        try {
            flight.changeGate(gate);
            afterFlightChanged(flight, "Gate changed to " + flight.getGate());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void delayDialog() {
        Flight flight = getSelectedFlight();
        if (flight == null) return;
        String text = JOptionPane.showInputDialog(this,
                "Delay " + flight.getFlightNo() + " by how many minutes?");
        if (text == null) return;
        try {
            flight.delay(Integer.parseInt(text.trim()));
            afterFlightChanged(flight, "New departure time: "
                    + flight.getDepartureTime().format(TIME_FMT));
        } catch (NumberFormatException ex) {
            showError("Please enter a whole number");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void cancelFlightDialog() {
        Flight flight = getSelectedFlight();
        if (flight == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel flight " + flight.getFlightNo() + "?\nPassengers will no longer be able to check in or board.",
                "Cancel flight", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            flight.cancel();
            afterFlightChanged(flight, "Flight " + flight.getFlightNo() + " cancelled");
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void addFlightDialog() {
        JTextField noField = new JTextField();
        JTextField fromField = new JTextField("TPE");
        JTextField toField = new JTextField();
        JTextField timeField = new JTextField(java.time.LocalDateTime.now().plusHours(3)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        JTextField gateField = new JTextField();
        JTextField businessField = new JTextField("2");
        JTextField premiumField = new JTextField("2");
        JTextField economyField = new JTextField("4");

        JPanel form = new JPanel(new GridLayout(8, 2, 6, 6));
        form.add(new JLabel("Flight number:"));               form.add(noField);
        form.add(new JLabel("From:"));                        form.add(fromField);
        form.add(new JLabel("To:"));                          form.add(toField);
        form.add(new JLabel("Departure (yyyy-MM-dd HH:mm):")); form.add(timeField);
        form.add(new JLabel("Gate:"));                        form.add(gateField);
        form.add(new JLabel("Business seats:"));              form.add(businessField);
        form.add(new JLabel("Premium economy seats:"));       form.add(premiumField);
        form.add(new JLabel("Economy seats:"));               form.add(economyField);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add flight",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            Flight flight = new Flight(
                    noField.getText().trim().toUpperCase(),
                    fromField.getText().trim().toUpperCase(),
                    toField.getText().trim().toUpperCase(),
                    java.time.LocalDateTime.parse(timeField.getText().trim(),
                            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                            .withResolverStyle(java.time.format.ResolverStyle.STRICT)),
                    gateField.getText().trim().toUpperCase());
            flight.addSeats(SeatClass.BUSINESS, Integer.parseInt(businessField.getText().trim()));
            flight.addSeats(SeatClass.PREMIUM_ECONOMY, Integer.parseInt(premiumField.getText().trim()));
            flight.addSeats(SeatClass.ECONOMY, Integer.parseInt(economyField.getText().trim()));
            data.addFlight(flight);
            afterFlightChanged(flight, "Flight " + flight.getFlightNo() + " added");
        } catch (java.time.format.DateTimeParseException ex) {
            showError("Departure time must be in the format yyyy-MM-dd HH:mm");
        } catch (NumberFormatException ex) {
            showError("Seat counts must be whole numbers");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // 航班資料改變後：更新表格、報表，並顯示座位
    private void afterFlightChanged(Flight flight, String message) {
        refreshFlightTable();
        if (reportTableModel != null) refreshReport();
        int row = data.getFlights().indexOf(flight);
        if (row >= 0) flightTable.setRowSelectionInterval(row, row);
        showSeats(flight);
        JOptionPane.showMessageDialog(this, "✅ " + message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, "❌ " + message, "Error", JOptionPane.ERROR_MESSAGE);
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
    // 分頁 2：報到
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
        JRadioButton onlineRadio = new JRadioButton("Online (closes 60 min before, bags at counter)");
        ButtonGroup group = new ButtonGroup();
        group.add(counterRadio);
        group.add(onlineRadio);

        JButton checkInButton = new JButton("Check in");
        JButton seatsButton = new JButton("Show available seats");
        JButton baggageButton = new JButton("Add baggage at counter");
        // GridLayout(列數, 欄數)：排成整齊的表格狀
        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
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
        form.add(seatsButton);
        form.add(new JLabel(""));
        form.add(checkInButton);
        form.add(new JLabel(""));
        form.add(baggageButton);
        // ---- 下方：結果 ----
        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setText("Test bookings:  ABC123 (Economy, 10A/10B/10C)  DEF456 (Business, 1A/1B)  MNO345 (Premium Economy, 5A/5B)  GHI789 / JKL012 (flight CI456)");

        // ---- 按下「顯示空位」：列出這筆訂位的航班中，艙等相符的空位 ----
        seatsButton.addActionListener(e -> {
            Booking booking = data.findBooking(refField.getText().trim());
            if (booking == null) {
                resultArea.setText("❌ Please enter a valid booking reference first");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Available ").append(booking.getSeatClass())
              .append(" seats on ").append(booking.getFlight().getFlightNo()).append(":\n");
            int count = 0;
            for (Seat s : booking.getFlight().getSeats()) {
                if (s.isAvailable() && s.getSeatClass() == booking.getSeatClass()) {
                    sb.append("  ").append(s.getSeatNo()).append("\n");
                    count++;
                }
            }
            if (count == 0) sb.append("  (no seats available)");
            resultArea.setText(sb.toString());
        });
        // ---- 按下「櫃台補託運」：報到後再託運行李 ----
        // 例如第一次輸入的重量被拒收，或線上報到後到櫃台託運（Bag Drop）
        baggageButton.addActionListener(e -> {
            Booking booking = data.findBooking(refField.getText().trim());
            if (booking == null) {
                resultArea.setText("❌ Please enter a valid booking reference first");
                return;
            }
            try {
                double weight = Double.parseDouble(baggageField.getText().trim());
                Baggage baggage = new Baggage("TAG-" + booking.getBookingRef() + "-"
                        + (booking.getBaggages().size() + 1), weight);
                // 託運一律在櫃台辦理，所以用櫃台報到的服務
                int fee = counterCheckIn.addBaggage(booking, baggage);
                resultArea.setText("🧳 Baggage " + weight + " kg checked in for "
                        + booking.getPassenger().getName() + ". Excess baggage fee: " + fee + " NTD"
                        + "\nTotal bags: " + booking.getBaggages().size());
                        baggageField.setText("");
            } catch (NumberFormatException ex) {
                resultArea.setText("❌ Please enter the baggage weight as a number");
            } catch (CheckInException ex) {
                resultArea.setText("❌ Baggage not accepted: " + ex.getMessage());
            }
        });
        // ---- 按下「報到」按鈕要做的事 ----
        checkInButton.addActionListener(e -> {
            String ref = refField.getText().trim();
            String seatNo = seatField.getText().trim().toUpperCase();

            Booking booking = data.findBooking(ref);
            if (booking == null) {
                resultArea.setText("❌ Booking reference not found: " + ref);
                return;
            }

            // ★ 多型：依照選項決定用哪一個物件，但下面呼叫的方法完全一樣
            CheckInService service = counterRadio.isSelected() ? counterCheckIn : onlineCheckIn;

            try {
                BoardingPass pass = service.checkIn(booking, seatNo);
                data.saveBoardingPass(pass);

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
                refField.setText("");
                seatField.setText("");
                baggageField.setText("");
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
    // 分頁 3：登機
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
            BoardingPass pass = data.findBoardingPass(ref);

            if (pass == null) {
                resultArea.setText("❌ " + ref + " has not checked in yet (no boarding pass), cannot board");
                return;
            }

            try {
                boardingService.board(pass);
                resultArea.setText("✅ Boarding successful!\n\n" + boardingPassText(pass));
            } catch (BoardingException ex) {
                // 登機失敗：顯示成員6 丟出的原因
                resultArea.setText("❌ Boarding failed: " + ex.getMessage());
            }
        });

        JButton viewButton = new JButton("View boarding pass");
        form.add(viewButton);
        viewButton.addActionListener(e -> {
            String ref = refField.getText().trim();
            BoardingPass pass = data.findBoardingPass(ref);
            if (pass == null) {
                resultArea.setText("❌ " + ref + " has not checked in yet (no boarding pass)");
                return;
            }
            resultArea.setText(boardingPassText(pass));
        });
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================
    // 分頁 4：統計報表（成員1 的加強功能）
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

        // （成員6 加強功能）最後登機廣播名單：已報到但還沒登機的旅客
        finalCallArea = new JTextArea(7, 40);
        finalCallArea.setEditable(false);
        finalCallArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JLabel("Final call (checked in but not boarded yet):"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(finalCallArea), BorderLayout.CENTER);
        JButton callButton = new JButton("Final call list");
        callButton.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            for (Booking b : boardingService.getNotBoardedList(data.getBookings())) {
                sb.append(b.getBookingRef()).append("  ")
                  .append(b.getPassenger().getName()).append("  (")
                    .append(b.getFlight().getFlightNo()).append(")\n");
            }
            JOptionPane.showMessageDialog(this,
                    sb.length() == 0 ? "No passengers waiting to board" : sb.toString(),
                    "Final call list", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(callButton);
        bottom.add(buttons, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refreshReport();
        return panel;
    }

    // （成員1 加強功能）每班航班的人數統計，計算邏輯在 AirportData.countByStatus()
    private void refreshReport() {
        reportTableModel.setRowCount(0);
        for (Flight f : data.getFlights()) {
            int[] c = data.countByStatus(f);   // [總數, 未報到, 已報到, 已登機]
            reportTableModel.addRow(new Object[]{f.getFlightNo(), c[0], c[1], c[2], c[3]});
        }

        // 最後登機廣播名單（由 BoardingService.getNotBoardedList() 篩選，已取消的航班不列入）
        StringBuilder sb = new StringBuilder();
        for (Booking b : boardingService.getNotBoardedList(data.getBookings())) {
            sb.append(String.format("%-7s Gate %-5s %-8s %-16s Seat %s%n",
                    b.getFlight().getFlightNo(), b.getFlight().getGate(), b.getBookingRef(),
                    b.getPassenger().getName(), b.getSeat() == null ? "-" : b.getSeat().getSeatNo()));
        }
        finalCallArea.setText(sb.length() == 0 ? "(none)" : sb.toString());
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