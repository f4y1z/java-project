package gymmanagement.ui.screens;

import gymmanagement.model.EquipmentItem;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JScrollBar;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

public class EquipmentPanel extends JPanel {
    public EquipmentPanel(GymService service) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        java.util.List<EquipmentItem> items = service.getEquipmentItems();

        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Available", "Condition"}, 0);
        for (EquipmentItem item : items) {
            model.addRow(new Object[]{item.getEquipmentId(), item.getName(), item.getCategory(), item.getQuantityAvailable(), item.getConditionLabel()});
        }

        JTable table = new JTable(model);
        styleEquipmentTable(table);

        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setOpaque(true);
        tableCard.setBackground(AppColors.PANEL);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(112, 177, 220), 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(AppColors.PANEL);
        scrollPane.getViewport().setBackground(AppColors.PANEL);
        scrollPane.getViewport().setOpaque(true);
        styleScrollBar(scrollPane.getVerticalScrollBar());

        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(buildHeader(items.size()), BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel buildHeader(int totalItems) {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(true);
        header.setBackground(AppColors.PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Equipment Availability");
        title.setForeground(AppColors.TEXT);
        title.setFont(new Font("Trebuchet MS", Font.BOLD, 24));
        text.add(title);
        text.add(javax.swing.Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("Monitor the live gym inventory with a cleaner, easier-to-scan equipment table.");
        subtitle.setForeground(new Color(AppColors.MUTED.getRed(), AppColors.MUTED.getGreen(), AppColors.MUTED.getBlue(), 205));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.add(subtitle);

        JPanel status = new JPanel(new BorderLayout(12, 0));
        status.setOpaque(false);
        status.add(new EqBadge(), BorderLayout.WEST);

        JPanel statText = new JPanel();
        statText.setOpaque(false);
        statText.setLayout(new javax.swing.BoxLayout(statText, javax.swing.BoxLayout.Y_AXIS));
        JLabel live = new JLabel("Live Units");
        live.setForeground(AppColors.ORANGE);
        live.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statText.add(live);
        statText.add(javax.swing.Box.createVerticalStrut(4));
        JLabel count = new JLabel(String.valueOf(totalItems));
        count.setForeground(AppColors.TEXT);
        count.setFont(new Font("Trebuchet MS", Font.BOLD, 20));
        statText.add(count);
        status.add(statText, BorderLayout.CENTER);

        header.add(text, BorderLayout.CENTER);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private void styleEquipmentTable(JTable table) {
        table.setOpaque(true);
        table.setBackground(AppColors.PANEL_ALT);
        table.setForeground(AppColors.TEXT);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(34, 93, 148));
        table.setSelectionForeground(AppColors.TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(18, 45, 82));
        header.setForeground(AppColors.TEXT);
        header.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(0, 42));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        table.getColumnModel().getColumn(0).setCellRenderer(new EquipmentCellRenderer(SwingConstants.CENTER, false, false));
        table.getColumnModel().getColumn(1).setCellRenderer(new EquipmentCellRenderer(SwingConstants.LEFT, false, false));
        table.getColumnModel().getColumn(2).setCellRenderer(new EquipmentCellRenderer(SwingConstants.CENTER, false, false));
        table.getColumnModel().getColumn(3).setCellRenderer(new EquipmentCellRenderer(SwingConstants.CENTER, false, false));
        table.getColumnModel().getColumn(4).setCellRenderer(new EquipmentCellRenderer(SwingConstants.CENTER, true, true));
    }

    private void styleScrollBar(JScrollBar scrollBar) {
        scrollBar.setPreferredSize(new Dimension(10, Integer.MAX_VALUE));
        scrollBar.setUnitIncrement(18);
        scrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = AppColors.CYAN;
                trackColor = AppColors.PANEL_ALT;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 220));
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle trackBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(AppColors.PANEL_ALT);
                g2.fillRoundRect(trackBounds.x + 3, trackBounds.y, trackBounds.width - 6, trackBounds.height, 10, 10);
                g2.dispose();
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    private static final class EquipmentCellRenderer extends DefaultTableCellRenderer {
        private final int alignment;
        private final boolean emphasized;
        private final boolean conditionStyle;

        private EquipmentCellRenderer(int alignment, boolean emphasized, boolean conditionStyle) {
            this.alignment = alignment;
            this.emphasized = emphasized;
            this.conditionStyle = conditionStyle;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(alignment);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            setFont(new Font("Segoe UI", emphasized ? Font.BOLD : Font.PLAIN, 13));

            if (isSelected) {
                setBackground(new Color(34, 93, 148));
                setForeground(AppColors.TEXT);
                return this;
            }

            setBackground(row % 2 == 0 ? AppColors.PANEL_ALT : new Color(16, 41, 75));
            setForeground(AppColors.TEXT);

            if (conditionStyle && value != null) {
                String text = value.toString();
                if ("Excellent".equalsIgnoreCase(text)) {
                    setForeground(AppColors.GREEN);
                } else if ("Good".equalsIgnoreCase(text)) {
                    setForeground(AppColors.CYAN);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 13));
            }
            return this;
        }
    }

    private static final class EqBadge extends JPanel {
        private EqBadge() {
            setOpaque(false);
            setPreferredSize(new Dimension(72, 72));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(AppColors.ORANGE.getRed(), AppColors.ORANGE.getGreen(), AppColors.ORANGE.getBlue(), 40));
            g2.fill(new Ellipse2D.Double(2, 2, 68, 68));
            g2.setColor(new Color(AppColors.ORANGE.getRed(), AppColors.ORANGE.getGreen(), AppColors.ORANGE.getBlue(), 210));
            g2.fill(new Ellipse2D.Double(10, 10, 52, 52));
            g2.setColor(new Color(255, 223, 165, 140));
            g2.draw(new Ellipse2D.Double(10, 10, 52, 52));
            g2.setColor(new Color(4, 22, 43));
            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 18));
            String text = "EQ";
            int width = g2.getFontMetrics().stringWidth(text);
            int ascent = g2.getFontMetrics().getAscent();
            g2.drawString(text, (getWidth() - width) / 2, ((getHeight() + ascent) / 2) - 3);
            g2.dispose();
        }
    }
}
