package gymmanagement.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public final class UIFactory {
    private static final Font TITLE_FONT = new Font("Trebuchet MS", Font.BOLD, 22);
    private static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private UIFactory() {
    }

    public static JPanel createCard() {
        JPanel panel = new ThemedCardPanel();
        panel.setOpaque(false);
        panel.setBorder(compoundBorder());
        return panel;
    }

    public static Border compoundBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    public static JLabel titleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(AppColors.TEXT);
        label.setFont(TITLE_FONT);
        return label;
    }

    public static JLabel subtitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(AppColors.MUTED);
        label.setFont(SUBTITLE_FONT);
        return label;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleInput(field);
        return field;
    }

    public static void styleInput(JComponent component) {
        component.setBackground(AppColors.PANEL_ALT);
        component.setForeground(AppColors.TEXT);
        component.setOpaque(true);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        component.setFont(INPUT_FONT);
    }

    public static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        styleInput(area);
        return area;
    }

    public static JButton primaryButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(new Color(6, 23, 45));
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1, true),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(AppColors.PANEL_SOFT);
        button.setForeground(AppColors.TEXT);
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        return button;
    }

    public static <T> JComboBox<T> comboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        styleInput(box);
        box.setPreferredSize(new Dimension(180, 36));
        return box;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setBackground(AppColors.PANEL_ALT);
        table.setForeground(AppColors.TEXT);
        table.setGridColor(AppColors.BORDER);
        table.setSelectionBackground(AppColors.SIDEBAR_HIGHLIGHT);
        table.setSelectionForeground(AppColors.TEXT);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(AppColors.PANEL_SOFT);
        table.getTableHeader().setForeground(AppColors.TEXT);
        table.getTableHeader().setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
    }

    public static JScrollPane wrapScroll(JComponent component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        scrollPane.getViewport().setBackground(AppColors.BG);
        scrollPane.setBackground(AppColors.BG);
        return scrollPane;
    }

    public static JPanel pageHero(String eyebrow, String title, String summary,
                                  String focusLabel, String focusValue, String symbolText, Color accent) {
        JPanel hero = createCard();
        hero.setLayout(new BorderLayout(18, 0));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new GridLayout(3, 1, 0, 6));
        JLabel eyebrowLabel = subtitleLabel(eyebrow.toUpperCase());
        eyebrowLabel.setForeground(accent);
        text.add(eyebrowLabel);
        text.add(titleLabel(title));
        text.add(subtitleLabel(summary));

        JPanel focus = new JPanel(new BorderLayout(0, 6));
        focus.setOpaque(false);
        JLabel label = subtitleLabel(focusLabel.toUpperCase());
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        focus.add(label, BorderLayout.NORTH);
        JLabel value = titleLabel(focusValue);
        value.setForeground(accent);
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        focus.add(value, BorderLayout.CENTER);

        JPanel badgeWrap = new JPanel(new BorderLayout(10, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(text, BorderLayout.CENTER);
        badgeWrap.add(new SymbolBadge(symbolText, accent), BorderLayout.EAST);

        hero.add(badgeWrap, BorderLayout.CENTER);
        hero.add(focus, BorderLayout.EAST);
        return hero;
    }

    private static final class ThemedCardPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, AppColors.PANEL, getWidth(), getHeight(), AppColors.PANEL_SOFT));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
            g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 28));
            g2.fillOval(getWidth() / 2, 0, Math.max(90, getWidth() / 2), Math.max(90, getHeight() / 2));
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class SymbolBadge extends JPanel {
        private final String symbolText;
        private final Color accent;

        private SymbolBadge(String symbolText, Color accent) {
            this.symbolText = symbolText;
            this.accent = accent;
            setOpaque(false);
            setPreferredSize(new Dimension(84, 84));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 210),
                    getWidth(), getHeight(), new Color(14, 37, 70)));
            g2.fillOval(6, 6, getWidth() - 12, getHeight() - 12);
            g2.setColor(new Color(220, 248, 255, 80));
            g2.drawOval(6, 6, getWidth() - 13, getHeight() - 13);
            g2.setColor(new Color(4, 22, 43));
            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 24));
            int width = g2.getFontMetrics().stringWidth(symbolText);
            g2.drawString(symbolText, (getWidth() - width) / 2, getHeight() / 2 + 9);
            g2.dispose();
        }
    }
}
