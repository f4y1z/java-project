package gymmanagement.ui.screens;

import gymmanagement.model.PaymentRecord;
import gymmanagement.model.RevenueMonth;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.ExportUtils;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class RevenuePanel extends JPanel {
    private final GymService service;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> filter;

    public RevenuePanel(GymService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        filter = UIFactory.comboBox(new String[]{"All", "Monthly", "Yearly"});
        JButton export = UIFactory.primaryButton("Export CSV", AppColors.GREEN);
        top.add(UIFactory.titleLabel("Revenue Analytics"), BorderLayout.WEST);
        top.add(filter, BorderLayout.CENTER);
        top.add(export, BorderLayout.EAST);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 16));
        charts.setOpaque(false);
        charts.add(new BarChartPanel(service));
        charts.add(new DonutChartPanel(service));

        tableModel = new DefaultTableModel(new String[]{"Payment ID", "Date", "Member", "Plan", "Training", "Amount", "Method", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        UIFactory.styleTable(table);

        filter.addActionListener(e -> refreshTable());
        export.addActionListener(e -> ExportUtils.exportCsv(this, "payment_history",
                Arrays.asList("Payment ID", "Date", "Member", "Plan", "Training", "Amount", "Method", "Status"),
                currentRows()));

        refreshTable();

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(UIFactory.pageHero(
                "Revenue pulse",
                "Revenue Analytics",
                "Small charts and a payment table keep the business side compact and readable.",
                "Current Filter",
                String.valueOf(filter.getSelectedItem()),
                "RV",
                AppColors.GREEN
        ), BorderLayout.NORTH);
        north.add(top, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
        add(UIFactory.wrapScroll(table), BorderLayout.SOUTH);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (PaymentRecord record : service.getPaymentRecords(String.valueOf(filter.getSelectedItem()))) {
            tableModel.addRow(new Object[]{
                    record.getPaymentId(),
                    record.getPaymentDate(),
                    record.getMemberName(),
                    record.getMembershipType(),
                    record.getTrainingType(),
                    String.format("Rs %.0f", record.getAmount()),
                    record.getPaymentMethod(),
                    record.getStatus()
            });
        }
    }

    private List<List<String>> currentRows() {
        List<List<String>> rows = new ArrayList<>();
        for (PaymentRecord record : service.getPaymentRecords(String.valueOf(filter.getSelectedItem()))) {
            rows.add(Arrays.asList(
                    record.getPaymentId(),
                    record.getPaymentDate().toString(),
                    record.getMemberName(),
                    record.getMembershipType(),
                    record.getTrainingType(),
                    String.format("%.0f", record.getAmount()),
                    record.getPaymentMethod(),
                    record.getStatus()
            ));
        }
        return rows;
    }

    private static final class BarChartPanel extends JPanel {
        private final GymService service;

        private BarChartPanel(GymService service) {
            this.service = service;
            setOpaque(false);
            setBorder(UIFactory.compoundBorder());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<RevenueMonth> months = service.getMonthlyRevenue();
            double max = months.stream().mapToDouble(RevenueMonth::getAmount).max().orElse(1);
            int width = getWidth();
            int height = getHeight();
            int left = 55;
            int bottom = height - 40;
            int chartHeight = height - 90;
            int barWidth = Math.max(28, (width - 100) / Math.max(1, months.size() * 2));

            g2.setColor(AppColors.TEXT);
            g2.drawString("Monthly Revenue", 20, 24);
            g2.setColor(AppColors.MUTED);
            g2.drawLine(left, bottom, width - 20, bottom);

            int x = left + 10;
            for (RevenueMonth month : months) {
                int barHeight = (int) ((month.getAmount() / max) * chartHeight);
                g2.setColor(AppColors.ORANGE);
                g2.fillRoundRect(x, bottom - barHeight, barWidth, barHeight, 14, 14);
                g2.setColor(AppColors.TEXT);
                g2.drawString(month.getMonthLabel(), x, bottom + 18);
                g2.drawString(String.valueOf((int) month.getAmount()), x - 2, bottom - barHeight - 8);
                x += barWidth + 34;
            }
            g2.dispose();
        }
    }

    private static final class DonutChartPanel extends JPanel {
        private final GymService service;

        private DonutChartPanel(GymService service) {
            this.service = service;
            setOpaque(false);
            setBorder(UIFactory.compoundBorder());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Map<String, Double> totals = service.getRevenueByPlanType();
            double sum = totals.values().stream().mapToDouble(Double::doubleValue).sum();
            int size = Math.min(getWidth(), getHeight()) - 110;
            int x = (getWidth() - size) / 2;
            int y = 40;
            Color[] colors = {AppColors.CYAN, AppColors.ORANGE, AppColors.GREEN, AppColors.RED};
            int start = 0;
            int index = 0;
            for (Map.Entry<String, Double> entry : totals.entrySet()) {
                int angle = sum == 0 ? 0 : (int) Math.round((entry.getValue() / sum) * 360);
                g2.setColor(colors[index % colors.length]);
                g2.setStroke(new BasicStroke(26f));
                g2.drawArc(x, y, size, size, start, angle);
                start += angle;
                index++;
            }

            g2.setColor(AppColors.TEXT);
            g2.drawString("Plan Mix", 20, 24);
            int legendY = y + size + 24;
            index = 0;
            for (Map.Entry<String, Double> entry : totals.entrySet()) {
                g2.setColor(colors[index % colors.length]);
                g2.fillRect(24, legendY - 10, 12, 12);
                g2.setColor(AppColors.TEXT);
                g2.drawString(entry.getKey() + "  Rs " + (int) Math.round(entry.getValue()), 44, legendY);
                legendY += 20;
                index++;
            }
            g2.dispose();
        }
    }
}
