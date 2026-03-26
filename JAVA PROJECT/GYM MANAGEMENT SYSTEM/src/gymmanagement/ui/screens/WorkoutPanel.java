package gymmanagement.ui.screens;

import gymmanagement.model.WorkoutPlan;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public class WorkoutPanel extends JPanel {
    public WorkoutPanel(GymService service) {
        setLayout(new BorderLayout(18, 18));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        List<WorkoutPlan> plans = service.getWorkoutPlans();
        WorkoutPlan todayPlan = todayPlan(plans);

        JPanel header = buildHeader(todayPlan);

        JPanel featured = new JPanel(new GridLayout(1, 2, 18, 18));
        featured.setOpaque(false);
        featured.add(buildFeatureCard(
                "Popular Program",
                "HIIT Cardio",
                "Explosive intervals to improve conditioning without turning the schedule into long cardio sessions.",
                "VIEW SATURDAY BLOCK",
                "30 min",
                "400 cal",
                AppColors.ORANGE
        ));
        featured.add(buildFeatureCard(
                "Strength Block",
                "Upper Body Power",
                "Press, pull, and accessory work laid out as a clean split for steady weekly overload.",
                "VIEW MONDAY-TUESDAY",
                "4 x 8-12",
                "60-90 sec rest",
                AppColors.CYAN
        ));

        JPanel grid = new JPanel(new GridLayout(0, 2, 18, 18));
        grid.setOpaque(false);
        for (WorkoutPlan plan : plans) {
            JPanel card = buildDayCard(plan);
            grid.add(card);
        }

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.add(featured);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(grid);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AppColors.BG);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        styleScrollBar(scrollPane.getVerticalScrollBar());

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildHeader(WorkoutPlan todayPlan) {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(true);
        header.setBackground(AppColors.PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Weekly Workout Plan");
        title.setForeground(AppColors.TEXT);
        title.setFont(new Font("Trebuchet MS", Font.BOLD, 24));
        text.add(title);
        text.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("The page now highlights the current block first, then keeps the full week below.");
        subtitle.setForeground(new Color(AppColors.MUTED.getRed(), AppColors.MUTED.getGreen(), AppColors.MUTED.getBlue(), 205));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.add(subtitle);

        JPanel focus = new JPanel(new BorderLayout(12, 0));
        focus.setOpaque(false);

        JPanel focusText = new JPanel();
        focusText.setOpaque(false);
        focusText.setLayout(new BoxLayout(focusText, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("Today's Focus");
        label.setForeground(AppColors.CYAN);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setAlignmentX(Component.RIGHT_ALIGNMENT);
        focusText.add(label);
        focusText.add(Box.createVerticalStrut(4));
        JLabel value = new JLabel(todayPlan.getFocusArea());
        value.setForeground(AppColors.TEXT);
        value.setFont(new Font("Trebuchet MS", Font.BOLD, 18));
        value.setAlignmentX(Component.RIGHT_ALIGNMENT);
        focusText.add(value);

        focus.add(focusText, BorderLayout.CENTER);
        focus.add(new BadgePanel("WK"), BorderLayout.EAST);

        header.add(text, BorderLayout.CENTER);
        header.add(focus, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFeatureCard(String sectionLabel, String title, String description, String buttonText,
                                    String metaLeft, String metaRight, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setOpaque(true);
        card.setBackground(AppColors.PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel section = new JLabel(sectionLabel.toUpperCase());
        section.setForeground(accent);
        section.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.add(section);
        text.add(Box.createVerticalStrut(8));

        JLabel heading = new JLabel(title);
        heading.setForeground(AppColors.TEXT);
        heading.setFont(new Font("Trebuchet MS", Font.BOLD, 24));
        text.add(heading);
        text.add(Box.createVerticalStrut(10));

        JLabel body = new JLabel("<html><div style='width:300px;'>" + description + "</div></html>");
        body.setForeground(new Color(AppColors.MUTED.getRed(), AppColors.MUTED.getGreen(), AppColors.MUTED.getBlue(), 215));
        body.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.add(body);

        JPanel visual = new WorkoutVisualPanel(title.toUpperCase(), accent);
        visual.setPreferredSize(new Dimension(0, 180));
        visual.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);

        JPanel meta = new JPanel(new GridLayout(1, 2, 12, 0));
        meta.setOpaque(false);
        meta.add(metaLabel(metaLeft, SwingConstants.LEFT));
        meta.add(metaLabel(metaRight, SwingConstants.RIGHT));

        JButton button = new JButton(buttonText);
        styleActionButton(button, accent);

        footer.add(meta, BorderLayout.CENTER);
        footer.add(button, BorderLayout.EAST);

        card.add(text, BorderLayout.NORTH);
        card.add(visual, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDayCard(WorkoutPlan plan) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setOpaque(true);
        card.setBackground(AppColors.PANEL_ALT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel(plan.getDayName() + " - " + plan.getFocusArea());
        title.setForeground(AppColors.TEXT);
        title.setFont(new Font("Trebuchet MS", Font.BOLD, 18));

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(new Color(AppColors.MUTED.getRed(), AppColors.MUTED.getGreen(), AppColors.MUTED.getBlue(), 220));
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setMargin(new Insets(4, 0, 0, 0));
        area.setText("Exercises: " + plan.getExercises()
                + "\n\nSets/Reps: " + plan.getSetsReps()
                + "\n\nRest: " + plan.getRestTime());

        card.add(title, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JLabel metaLabel(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setForeground(AppColors.MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    private void styleActionButton(JButton button, Color accent) {
        Color base = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 210);
        Color hover = new Color(
                Math.min(255, accent.getRed() + 18),
                Math.min(255, accent.getGreen() + 18),
                Math.min(255, accent.getBlue() + 18),
                225
        );
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBackground(base);
        button.setForeground(new Color(4, 22, 43));
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(190, 42));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 240, 255, 130), 1, true),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setCursor(Cursor.getDefaultCursor());
                button.setBackground(base);
            }
        });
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
            protected void paintThumb(Graphics g, javax.swing.JComponent c, java.awt.Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 220));
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, javax.swing.JComponent c, java.awt.Rectangle trackBounds) {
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

    private WorkoutPlan todayPlan(List<WorkoutPlan> plans) {
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        for (WorkoutPlan plan : plans) {
            if (plan.getDayName().equalsIgnoreCase(today.name())) {
                return plan;
            }
        }
        return plans.isEmpty() ? new WorkoutPlan("Today", "Recovery", "Stretch and move lightly", "15 min", "Easy") : plans.get(0);
    }

    private static final class BadgePanel extends JPanel {
        private final String text;

        private BadgePanel(String text) {
            this.text = text;
            setOpaque(false);
            setPreferredSize(new Dimension(76, 76));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 34));
            g2.fill(new Ellipse2D.Double(3, 3, 70, 70));
            g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 210));
            g2.fill(new Ellipse2D.Double(9, 9, 58, 58));
            g2.setColor(new Color(180, 241, 255, 150));
            g2.draw(new Ellipse2D.Double(9, 9, 58, 58));
            g2.setColor(new Color(4, 22, 43));
            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 20));
            int width = g2.getFontMetrics().stringWidth(text);
            int ascent = g2.getFontMetrics().getAscent();
            g2.drawString(text, (getWidth() - width) / 2, ((getHeight() + ascent) / 2) - 3);
            g2.dispose();
        }
    }

    private static final class WorkoutVisualPanel extends JPanel {
        private final String label;
        private final Color accent;

        private WorkoutVisualPanel(String label, Color accent) {
            this.label = label;
            this.accent = accent;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(16, 39, 74, 210));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
            g2.fillOval(getWidth() / 2, 14, getWidth() / 3, getHeight() / 2);
            g2.fillOval(18, getHeight() / 2, getWidth() / 2, getHeight() / 2);

            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillRoundRect(12, 12, getWidth() - 24, getHeight() - 24, 18, 18);

            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 185));
            g2.fillRoundRect(18, getHeight() - 44, getWidth() - 36, 26, 12, 12);

            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
            int shadowX = 21;
            int shadowY = getHeight() - 24;
            g2.setColor(new Color(4, 22, 43, 180));
            g2.drawString(label, shadowX + 1, shadowY + 1);
            g2.setColor(AppColors.TEXT);
            g2.drawString(label, shadowX, shadowY);
            g2.dispose();
        }
    }
}
