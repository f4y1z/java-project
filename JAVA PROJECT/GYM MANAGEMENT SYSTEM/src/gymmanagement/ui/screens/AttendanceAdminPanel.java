package gymmanagement.ui.screens;

import gymmanagement.model.AttendanceEntry;
import gymmanagement.model.AttendanceSummary;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AttendanceAdminPanel extends JPanel {
    private final GymService service;
    private final JComboBox<String> memberSelector;
    private final JComboBox<String> statusSelector;
    private final JTextField dateField;
    private final JTextField checkInField;
    private final JTextField checkOutField;
    private final JPanel calendarGrid = new JPanel(new GridLayout(0, 7, 8, 8));
    private final DefaultTableModel summaryModel;

    public AttendanceAdminPanel(GymService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        memberSelector = UIFactory.comboBox(service.getMemberRows().stream()
                .map(row -> row.getMemberId() + " - " + row.getName())
                .toArray(String[]::new));
        statusSelector = UIFactory.comboBox(new String[]{"Present", "Late", "Absent"});
        dateField = UIFactory.textField();
        dateField.setText(LocalDate.now().toString());
        checkInField = UIFactory.textField();
        checkInField.setText("07:45");
        checkOutField = UIFactory.textField();
        checkOutField.setText("09:00");

        JPanel form = buildForm();
        calendarGrid.setOpaque(false);
        JPanel calendarCard = UIFactory.createCard();
        calendarCard.setLayout(new BorderLayout(0, 10));
        calendarCard.add(UIFactory.titleLabel("Monthly Calendar"), BorderLayout.NORTH);
        calendarCard.add(calendarGrid, BorderLayout.CENTER);

        summaryModel = new DefaultTableModel(new String[]{"ID", "Member", "Total Days", "Present", "Absent", "Attendance Rate"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable summaryTable = new JTable(summaryModel);
        styleTable(summaryTable);
        refreshSummaryTable();

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 16));
        body.setOpaque(false);
        body.add(calendarCard);
        body.add(UIFactory.wrapScroll(summaryTable));

        add(UIFactory.pageHero(
                "Check-in board",
                "Attendance Tracking",
                "Calendar marks and the summary table stay visible together for quick desk work.",
                "Today",
                LocalDate.now().getDayOfWeek().name(),
                "AT",
                AppColors.ORANGE
        ), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(body, BorderLayout.SOUTH);

        memberSelector.addActionListener(e -> refreshCalendar());
        refreshCalendar();
    }

    private JPanel buildForm() {
        JPanel shell = UIFactory.createCard();
        shell.setLayout(new BorderLayout(0, 10));
        JPanel fields = new JPanel(new GridLayout(2, 3, 12, 12));
        fields.setOpaque(false);
        fields.add(field("Member", memberSelector));
        fields.add(field("Date", dateField));
        fields.add(field("Status", statusSelector));
        fields.add(field("Check-In", checkInField));
        fields.add(field("Check-Out", checkOutField));

        JButton mark = UIFactory.primaryButton("Mark Attendance", AppColors.ORANGE);
        mark.addActionListener(e -> {
            String memberId = selectedMemberId();
            String status = String.valueOf(statusSelector.getSelectedItem());
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime checkIn = "Absent".equals(status) ? null : LocalTime.parse(checkInField.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalTime checkOut = "Absent".equals(status) ? null : LocalTime.parse(checkOutField.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
            service.markAttendance(memberId, date, status, checkIn, checkOut);
            refreshCalendar();
            refreshSummaryTable();
        });

        shell.add(fields, BorderLayout.CENTER);
        shell.add(mark, BorderLayout.EAST);
        return shell;
    }

    private void refreshCalendar() {
        calendarGrid.removeAll();
        String memberId = selectedMemberId();
        YearMonth month = YearMonth.now();
        Map<Integer, AttendanceEntry> byDay = new HashMap<>();
        for (AttendanceEntry entry : service.getAttendanceForMonth(memberId, month)) {
            byDay.put(entry.getDate().getDayOfMonth(), entry);
        }
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            AttendanceEntry entry = byDay.get(day);
            JLabel cell = UIFactory.subtitleLabel("<html><div style='text-align:center;'><b>" + day + "</b><br/>" + attendanceLabel(entry) + "</div></html>");
            cell.setOpaque(true);
            cell.setHorizontalAlignment(JLabel.CENTER);
            cell.setPreferredSize(new Dimension(72, 58));
            cell.setBackground(background(entry));
            cell.setForeground(AppColors.TEXT);
            cell.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            calendarGrid.add(cell);
        }
        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private void refreshSummaryTable() {
        summaryModel.setRowCount(0);
        for (AttendanceSummary summary : service.getAttendanceSummaries()) {
            summaryModel.addRow(new Object[]{
                    summary.getMemberId(),
                    summary.getMemberName(),
                    summary.getTotalDays(),
                    summary.getPresentCount(),
                    summary.getAbsentCount(),
                    String.format("%.1f%%", summary.getAttendanceRate())
            });
        }
    }

    private void styleTable(JTable table) {
        UIFactory.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                String text = String.valueOf(value).replace("%", "");
                double rate = Double.parseDouble(text);
                if (rate < 50) {
                    setForeground(AppColors.RED);
                } else if (rate < 80) {
                    setForeground(AppColors.ORANGE);
                } else {
                    setForeground(AppColors.GREEN);
                }
            }
        });
    }

    private JPanel field(String label, java.awt.Component component) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(AppColors.TEXT);
        panel.add(jLabel);
        panel.add(component);
        return panel;
    }

    private String selectedMemberId() {
        String value = String.valueOf(memberSelector.getSelectedItem());
        return value.split(" - ")[0];
    }

    private java.awt.Color background(AttendanceEntry entry) {
        if (entry == null) {
            return AppColors.PANEL_ALT;
        }
        if ("Present".equalsIgnoreCase(entry.getStatus())) {
            return new java.awt.Color(16, 70, 45);
        }
        if ("Late".equalsIgnoreCase(entry.getStatus())) {
            return new java.awt.Color(87, 56, 15);
        }
        return new java.awt.Color(92, 27, 32);
    }

    private String attendanceLabel(AttendanceEntry entry) {
        if (entry == null) {
            return "No mark";
        }
        if ("Present".equalsIgnoreCase(entry.getStatus())) {
            return "Present";
        }
        if ("Late".equalsIgnoreCase(entry.getStatus())) {
            return "Late";
        }
        return "Absent";
    }
}
