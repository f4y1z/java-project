package gymmanagement.ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel {
    private final String sessionLabel;
    private final String[] items;
    private final List<JButton> navButtons = new ArrayList<>();
    private int activeIndex;

    public SidebarPanel(String sessionLabel, String[] items) {
        this.sessionLabel = sessionLabel;
        this.items = items;
        setBackground(AppColors.SIDEBAR);
        setPreferredSize(new Dimension(230, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 16, 22, 16));
    }

    public void bind(CardLayout contentLayout, JPanel content, MainFrame frame) {
        removeAll();
        navButtons.clear();

        add(buildBrandHeader());
        add(Box.createVerticalStrut(24));

        int index = 0;
        for (String item : items) {
            JButton button = createNavButton(item);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            int currentIndex = index;
            button.addActionListener(e -> {
                contentLayout.show(content, item);
                activateButton(currentIndex);
            });
            installHoverState(button, currentIndex);
            navButtons.add(button);
            add(button);
            add(Box.createVerticalStrut(10));
            index++;
        }

        add(Box.createVerticalGlue());
        JButton logout = createLogoutButton();
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(e -> frame.logout());
        add(logout);
        activateButton(0);
    }

    private JPanel buildBrandHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("GYM CATALOG");
        brand.setForeground(AppColors.SIDEBAR_TEXT);
        brand.setFont(new Font("Trebuchet MS", Font.BOLD, 18));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(brand);
        header.add(Box.createVerticalStrut(6));

        JLabel session = new JLabel(sessionLabel);
        session.setForeground(AppColors.MUTED);
        session.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        session.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(session);
        return header;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBackground(AppColors.SIDEBAR);
        button.setForeground(AppColors.SIDEBAR_TEXT);
        button.setFont(new Font("Trebuchet MS", Font.PLAIN, 14));
        button.setHorizontalAlignment(JButton.LEFT);
        button.setIconTextGap(10);
        button.setIcon(new SidebarBadgeIcon(iconText(text)));
        button.setMargin(new Insets(12, 14, 12, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return button;
    }

    private JButton createLogoutButton() {
        JButton button = new JButton("Logout");
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBackground(AppColors.RED);
        button.setForeground(AppColors.TEXT);
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        button.setHorizontalAlignment(JButton.LEFT);
        button.setIcon(new SidebarBadgeIcon("LG"));
        button.setIconTextGap(10);
        button.setMargin(new Insets(12, 14, 12, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(255, 170, 190), 1, true),
                javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return button;
    }

    private void activateButton(int activeIndex) {
        this.activeIndex = activeIndex;
        for (int i = 0; i < navButtons.size(); i++) {
            JButton button = navButtons.get(i);
            boolean active = i == activeIndex;
            styleNavButton(button, active, false);
        }
    }

    private void installHoverState(JButton button, int index) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                styleNavButton(button, index == activeIndex, true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setCursor(Cursor.getDefaultCursor());
                styleNavButton(button, index == activeIndex, false);
            }
        });
    }

    private void styleNavButton(JButton button, boolean active, boolean hovered) {
        if (active) {
            button.setBackground(AppColors.SIDEBAR_HIGHLIGHT);
            button.setForeground(AppColors.TEXT);
            button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
            button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new Color(142, 214, 255), 1, true),
                    javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)
            ));
            return;
        }

        button.setBackground(hovered ? AppColors.PANEL_ALT : AppColors.SIDEBAR);
        button.setForeground(AppColors.SIDEBAR_TEXT);
        button.setFont(new Font("Trebuchet MS", Font.PLAIN, 14));
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(hovered ? new Color(92, 159, 201, 132) : AppColors.BORDER, 1, true),
                javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
    }

    private String iconText(String item) {
        if ("Dashboard".equalsIgnoreCase(item)) {
            return "DB";
        }
        if ("Diet Plan".equalsIgnoreCase(item)) {
            return "DT";
        }
        if ("Workout Plan".equalsIgnoreCase(item)) {
            return "WK";
        }
        if ("Equipment".equalsIgnoreCase(item)) {
            return "EQ";
        }
        if ("Membership".equalsIgnoreCase(item)) {
            return "MS";
        }
        if ("Trainers".equalsIgnoreCase(item)) {
            return "TR";
        }
        if ("Progress".equalsIgnoreCase(item)) {
            return "PG";
        }
        if ("AI Chef".equalsIgnoreCase(item)) {
            return "AI";
        }
        if ("Profile".equalsIgnoreCase(item)) {
            return "PF";
        }
        if ("Members".equalsIgnoreCase(item)) {
            return "MB";
        }
        if ("Attendance".equalsIgnoreCase(item)) {
            return "AT";
        }
        if ("Revenue".equalsIgnoreCase(item)) {
            return "RV";
        }
        if ("Reports".equalsIgnoreCase(item)) {
            return "RP";
        }
        return item.length() >= 2 ? item.substring(0, 2).toUpperCase() : item.toUpperCase();
    }

    private static final class SidebarBadgeIcon implements Icon {
        private final String text;

        private SidebarBadgeIcon(String text) {
            this.text = text;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 70));
            g2.fillRoundRect(x, y, getIconWidth(), getIconHeight(), 10, 10);
            g2.setColor(new Color(150, 228, 255, 150));
            g2.drawRoundRect(x, y, getIconWidth() - 1, getIconHeight() - 1, 10, 10);
            g2.setColor(AppColors.SIDEBAR_TEXT);
            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 11));
            int width = g2.getFontMetrics().stringWidth(text);
            int ascent = g2.getFontMetrics().getAscent();
            g2.drawString(text, x + (getIconWidth() - width) / 2, y + ((getIconHeight() + ascent) / 2) - 2);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 26;
        }

        @Override
        public int getIconHeight() {
            return 26;
        }
    }
}
