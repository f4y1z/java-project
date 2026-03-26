package gymmanagement.ui.screens;

import gymmanagement.model.MemberListRow;
import gymmanagement.model.ReportPreview;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.ExportUtils;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ReportsPanel extends JPanel {
    private final GymService service;
    private final JComboBox<String> reportType;
    private final JComboBox<String> memberSelector;

    public ReportsPanel(GymService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        reportType = UIFactory.comboBox(new String[]{"Members", "Attendance", "Revenue", "Equipment"});
        memberSelector = UIFactory.comboBox(service.getMemberRows().stream()
                .map(row -> row.getMemberId() + " - " + row.getName())
                .toArray(String[]::new));

        JPanel controls = UIFactory.createCard();
        controls.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        JButton preview = UIFactory.primaryButton("Generate Preview", AppColors.ORANGE);
        JButton performancePdf = UIFactory.primaryButton("Performance PDF", AppColors.GREEN);
        controls.add(UIFactory.titleLabel("Reports"));
        controls.add(reportType);
        controls.add(preview);
        controls.add(memberSelector);
        controls.add(performancePdf);

        preview.addActionListener(e -> openPreview(service.buildReport(String.valueOf(reportType.getSelectedItem()))));
        performancePdf.addActionListener(e -> {
            String memberId = String.valueOf(memberSelector.getSelectedItem()).split(" - ")[0];
            ReportPreview performanceReport = service.buildPerformanceReport(memberId);
            openPreview(performanceReport);
            ExportUtils.exportPdf(this, "member_performance_" + memberId, performanceReport);
        });

        JPanel quick = UIFactory.createCard();
        quick.setLayout(new BorderLayout(0, 10));
        quick.add(UIFactory.titleLabel("One-click outputs"), BorderLayout.NORTH);
        javax.swing.JTextArea area = UIFactory.textArea();
        area.setText("Generate any of the 4 admin reports in a preview dialog.\n\n"
                + "Use Print for a hard copy or Save as PDF printer.\n"
                + "Use Export CSV for spreadsheet-friendly data.\n"
                + "Use Performance PDF for a member-specific progress handout.");
        quick.add(area, BorderLayout.CENTER);

        add(controls, BorderLayout.NORTH);
        add(quick, BorderLayout.CENTER);
    }

    private void openPreview(ReportPreview report) {
        JDialog dialog = new JDialog(javax.swing.JOptionPane.getFrameForComponent(this), report.getTitle(), true);
        dialog.setSize(860, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        DefaultTableModel model = new DefaultTableModel(report.getColumns().toArray(new String[0]), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (List<String> row : report.getRows()) {
            model.addRow(row.toArray(new String[0]));
        }
        JTable table = new JTable(model);
        table.setBackground(AppColors.PANEL);
        table.setForeground(AppColors.TEXT);
        table.setGridColor(AppColors.PANEL_ALT);
        table.getTableHeader().setBackground(AppColors.PANEL_ALT);
        table.getTableHeader().setForeground(AppColors.TEXT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setOpaque(false);
        JButton print = UIFactory.secondaryButton("Print");
        JButton exportCsv = UIFactory.primaryButton("Export CSV", AppColors.GREEN);
        buttons.add(print);
        buttons.add(exportCsv);

        print.addActionListener(e -> ExportUtils.printComponent(table));
        exportCsv.addActionListener(e -> ExportUtils.exportCsv(dialog, report.getTitle().replace(' ', '_').toLowerCase(), report.getColumns(), report.getRows()));

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
