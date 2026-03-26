package gymmanagement.ui.screens;

import gymmanagement.model.AttendanceSummary;
import gymmanagement.model.MemberListRow;
import gymmanagement.model.RevenueMonth;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class AdminDashboardPanel extends JPanel {
    public AdminDashboardPanel(GymService service) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        List<MemberListRow> members = service.getMemberRows();
        List<AttendanceSummary> attendance = service.getAttendanceSummaries();
        List<RevenueMonth> revenue = service.getMonthlyRevenue();

        double latestRevenue = revenue.isEmpty() ? 0 : revenue.get(revenue.size() - 1).getAmount();
        long expiringSoon = members.stream().filter(row -> row.getDaysRemaining() >= 0 && row.getDaysRemaining() <= 7).count();
        long lowAttendance = attendance.stream().filter(row -> row.getAttendanceRate() < 50).count();

        JPanel top = new JPanel(new GridLayout(1, 4, 16, 16));
        top.setOpaque(false);
        top.add(metricCard("Recent Members", String.valueOf(members.size()), AppColors.ORANGE));
        top.add(metricCard("Revenue This Month", "Rs " + (int) latestRevenue, AppColors.GREEN));
        top.add(metricCard("Expiring Soon", String.valueOf(expiringSoon), AppColors.CYAN));
        top.add(metricCard("Below 50% Attendance", String.valueOf(lowAttendance), AppColors.RED));

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 16));
        lower.setOpaque(false);
        lower.add(summaryTableCard("Membership Hot List",
                members.stream().limit(5).map(row -> row.getName() + "  |  " + row.getPlan() + "  |  " + row.getDaysRemaining() + " days").toArray(String[]::new)));
        lower.add(summaryTableCard("Attendance Watchlist",
                attendance.stream().limit(5).map(row -> row.getMemberName() + "  |  " + String.format("%.1f%%", row.getAttendanceRate())).toArray(String[]::new)));

        add(UIFactory.pageHero(
                "Ops pulse",
                "Admin Overview",
                "The admin home now opens with a compact action strip before the metrics grid.",
                "Action Today",
                expiringSoon + " renewals",
                "AD",
                AppColors.CYAN
        ), BorderLayout.NORTH);
        add(top, BorderLayout.CENTER);
        add(lower, BorderLayout.SOUTH);
    }

    private JPanel metricCard(String heading, String value, java.awt.Color accent) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout());
        JLabel h = UIFactory.subtitleLabel(heading);
        JLabel v = UIFactory.titleLabel(value);
        v.setForeground(accent);
        panel.add(h, BorderLayout.NORTH);
        panel.add(v, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryTableCard(String heading, String[] lines) {
        JPanel card = UIFactory.createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UIFactory.titleLabel(heading), BorderLayout.NORTH);
        javax.swing.JTextArea area = UIFactory.textArea();
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            builder.append(line).append('\n');
        }
        area.setText(builder.toString().trim());
        card.add(area, BorderLayout.CENTER);
        return card;
    }
}
