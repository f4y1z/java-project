package gymmanagement.ui.screens;

import gymmanagement.model.AttendanceEntry;
import gymmanagement.model.MemberRecord;
import gymmanagement.model.ProgressEntry;
import gymmanagement.model.RecipeSuggestion;
import gymmanagement.model.WorkoutPlan;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.ShowcaseCard;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DashboardPanel extends JPanel {
    private static final int SECTION_GAP = 18;
    private static final int CARD_RADIUS_PADDING = 18;
    private static final Dimension LARGE_SESSION_SIZE = new Dimension(0, 340);
    private static final Dimension STAT_CARD_SIZE = new Dimension(0, 138);
    private static final Dimension FOCUS_COLUMN_SIZE = new Dimension(280, 0);

    public DashboardPanel(MemberRecord currentMember, GymService service) {
        String memberId = currentMember.getMember().getMemberId();
        ProgressEntry progress = service.getProgress(memberId);
        List<AttendanceEntry> monthAttendance = service.getAttendanceForMonth(memberId, YearMonth.now());
        List<RecipeSuggestion> savedMeals = service.getSavedMeals(memberId);
        List<WorkoutPlan> workoutPlans = service.getWorkoutPlans();

        long daysRemaining = Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), currentMember.getMembership().getExpiryDate()));
        int attendanceRate = calculateAttendanceRate(monthAttendance);
        WorkoutPlan upcomingPlan = findUpcomingPlan(workoutPlans);
        String trainerName = service.getAssignedTrainer(memberId);

        setLayout(new BorderLayout(SECTION_GAP, SECTION_GAP));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(buildHeader(currentMember, trainerName, savedMeals.size()), BorderLayout.NORTH);
        add(buildBody(currentMember, progress, monthAttendance, savedMeals, upcomingPlan, trainerName, daysRemaining, attendanceRate), BorderLayout.CENTER);
    }

    private JPanel buildHeader(MemberRecord currentMember, String trainerName, int savedMealCount) {
        JPanel header = UIFactory.createCard();
        header.setLayout(new BorderLayout(16, 0));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(UIFactory.titleLabel("Welcome back, " + currentMember.getMember().getFullName()));
        titleBlock.add(Box.createVerticalStrut(6));
        titleBlock.add(UIFactory.subtitleLabel(
                "Plan: " + currentMember.getMembership().getMembershipType()
                        + " | Training: " + currentMember.getMembership().getTrainingType()
                        + " | Goal: " + currentMember.getMember().getFitnessGoal()
        ));

        JPanel status = new JPanel(new BorderLayout());
        status.setOpaque(true);
        status.setBackground(AppColors.PANEL_ALT);
        status.setBorder(paddedBorder(12, 16));
        status.add(UIFactory.subtitleLabel("Trainer: " + trainerName + " | Saved meals: " + savedMealCount), BorderLayout.CENTER);
        status.setPreferredSize(new Dimension(320, 0));

        header.add(titleBlock, BorderLayout.CENTER);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody(MemberRecord currentMember, ProgressEntry progress, List<AttendanceEntry> monthAttendance,
                             List<RecipeSuggestion> savedMeals, WorkoutPlan upcomingPlan, String trainerName,
                             long daysRemaining, int attendanceRate) {
        JPanel body = new JPanel(new BorderLayout(18, 18));
        body.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(SECTION_GAP, 0));
        top.setOpaque(false);
        top.add(buildOverviewCard(currentMember, progress, trainerName, daysRemaining), BorderLayout.WEST);
        top.add(buildAnalyticsCard(monthAttendance, upcomingPlan), BorderLayout.CENTER);
        top.add(buildFocusColumn(currentMember, progress, savedMeals, attendanceRate), BorderLayout.EAST);

        JPanel bottom = new JPanel(new GridLayout(1, 4, SECTION_GAP, 0));
        bottom.setOpaque(false);
        bottom.add(metricCard("Goal Progress", progress.getGoalProgressPercent() + "%", AppColors.GREEN));
        bottom.add(metricCard("Attendance Rate", attendanceRate + "%", AppColors.CYAN));
        bottom.add(metricCard("Current Weight", progress.getWeightKg() + " kg", AppColors.ORANGE));
        bottom.add(metricCard("Saved Meals", String.valueOf(savedMeals.size()), AppColors.RED));

        body.add(top, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildOverviewCard(MemberRecord currentMember, ProgressEntry progress, String trainerName, long daysRemaining) {
        JPanel panel = UIFactory.createCard();
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setLayout(new BorderLayout(0, CARD_RADIUS_PADDING));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = UIFactory.titleLabel("Membership overview");
        title.setForeground(AppColors.CYAN);
        text.add(title);
        text.add(Box.createVerticalStrut(8));

        JLabel big = new JLabel(String.valueOf(progress.getGoalProgressPercent()));
        big.setForeground(AppColors.GREEN);
        big.setFont(new Font("Segoe UI", Font.BOLD, 42));
        text.add(big);
        text.add(UIFactory.subtitleLabel("Live goal completion percentage"));
        text.add(Box.createVerticalStrut(16));
        text.add(UIFactory.subtitleLabel("Trainer: " + trainerName));
        text.add(Box.createVerticalStrut(4));
        text.add(UIFactory.subtitleLabel("Goal: " + currentMember.getMember().getFitnessGoal()));
        text.add(Box.createVerticalStrut(4));
        text.add(UIFactory.subtitleLabel("Fee: Rs " + (int) currentMember.getMembership().getAmount()));

        JPanel miniStats = new JPanel(new GridLayout(3, 1, 0, 12));
        miniStats.setOpaque(false);
        miniStats.add(summaryStrip("Days Remaining", String.valueOf(daysRemaining)));
        miniStats.add(summaryStrip("Current Weight", progress.getWeightKg() + " kg"));
        miniStats.add(summaryStrip("Membership", currentMember.getMembership().getStatus()));

        panel.add(text, BorderLayout.NORTH);
        panel.add(miniStats, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAnalyticsCard(List<AttendanceEntry> monthAttendance, WorkoutPlan upcomingPlan) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout(0, CARD_RADIUS_PADDING));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(UIFactory.titleLabel("Attendance analytics"), BorderLayout.WEST);
        heading.add(UIFactory.subtitleLabel(YearMonth.now().getMonth().name()), BorderLayout.EAST);

        AttendanceChartPanel chart = new AttendanceChartPanel(monthAttendance);
        chart.setPreferredSize(new Dimension(0, 230));

        ShowcaseCard spotlight = new ShowcaseCard(
                "Upcoming Session",
                upcomingPlan.getDayName() + " - " + upcomingPlan.getFocusArea(),
                upcomingPlan.getExercises(),
                "OPEN WORKOUT PLAN",
                upcomingPlan.getSetsReps(),
                upcomingPlan.getRestTime(),
                AppColors.CYAN
        );
        spotlight.setPreferredSize(LARGE_SESSION_SIZE);

        JPanel center = new JPanel(new BorderLayout(0, CARD_RADIUS_PADDING));
        center.setOpaque(false);
        center.add(chart, BorderLayout.NORTH);
        center.add(spotlight, BorderLayout.CENTER);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFocusColumn(MemberRecord currentMember, ProgressEntry progress, List<RecipeSuggestion> savedMeals, int attendanceRate) {
        JPanel column = new JPanel(new GridLayout(3, 1, 0, SECTION_GAP));
        column.setOpaque(false);
        column.setPreferredSize(FOCUS_COLUMN_SIZE);
        column.add(progressRing("Goal Progress", progress.getGoalProgressPercent(), AppColors.CYAN));
        column.add(progressRing("Attendance", attendanceRate, AppColors.ORANGE));
        column.add(memberInsightCard(currentMember, savedMeals));
        return column;
    }

    private JPanel memberInsightCard(MemberRecord currentMember, List<RecipeSuggestion> savedMeals) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout(0, 10));
        panel.add(UIFactory.titleLabel("Dynamic insight"), BorderLayout.NORTH);

        JTextArea area = UIFactory.textArea();
        String mealText = savedMeals.isEmpty() ? "No saved AI meals yet." : "Latest meal: " + savedMeals.get(savedMeals.size() - 1).getMealName();
        area.setText(
                "Goal: " + currentMember.getMember().getFitnessGoal() + "\n"
                        + "Training: " + currentMember.getMembership().getTrainingType() + "\n"
                        + mealText
        );
        panel.add(area, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryStrip(String label, String value) {
        JPanel strip = new JPanel(new BorderLayout());
        strip.setOpaque(true);
        strip.setBackground(AppColors.PANEL_ALT);
        strip.setBorder(paddedBorder(12, 12));
        strip.add(UIFactory.subtitleLabel(label), BorderLayout.NORTH);
        JLabel text = UIFactory.titleLabel(value);
        text.setFont(text.getFont().deriveFont(Font.BOLD, 20f));
        strip.add(text, BorderLayout.CENTER);
        return strip;
    }

    private JPanel metricCard(String heading, String value, Color accent) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout(0, 10));
        panel.setPreferredSize(STAT_CARD_SIZE);
        JLabel h = UIFactory.subtitleLabel(heading);
        JLabel v = UIFactory.titleLabel(value);
        v.setForeground(accent);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 26f));
        panel.add(h, BorderLayout.NORTH);
        panel.add(v, BorderLayout.CENTER);
        return panel;
    }

    private JPanel progressRing(String title, int percent, Color accent) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        panel.add(UIFactory.titleLabel(title), BorderLayout.NORTH);
        panel.add(new RingPanel(percent, accent), BorderLayout.CENTER);
        return panel;
    }

    private javax.swing.border.Border paddedBorder(int vertical, int horizontal) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal)
        );
    }

    private int calculateAttendanceRate(List<AttendanceEntry> monthAttendance) {
        if (monthAttendance.isEmpty()) {
            return 0;
        }
        long presentCount = monthAttendance.stream()
                .filter(entry -> "Present".equalsIgnoreCase(entry.getStatus()) || "Late".equalsIgnoreCase(entry.getStatus()))
                .count();
        return (int) Math.round((presentCount * 100.0) / monthAttendance.size());
    }

    private WorkoutPlan findUpcomingPlan(List<WorkoutPlan> workoutPlans) {
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        for (WorkoutPlan plan : workoutPlans) {
            if (toDayOfWeek(plan.getDayName()).getValue() >= today.getValue()) {
                return plan;
            }
        }
        return workoutPlans.isEmpty() ? new WorkoutPlan("Monday", "Recovery", "Light stretching and mobility work", "20 min", "As needed") : workoutPlans.get(0);
    }

    private DayOfWeek toDayOfWeek(String dayName) {
        try {
            return DayOfWeek.valueOf(dayName.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return DayOfWeek.MONDAY;
        }
    }

    private static final class AttendanceChartPanel extends JPanel {
        private final int[] weeklyBars;

        private AttendanceChartPanel(List<AttendanceEntry> monthAttendance) {
            setOpaque(false);
            weeklyBars = new int[5];
            for (AttendanceEntry entry : monthAttendance) {
                int index = Math.min(4, (entry.getDate().getDayOfMonth() - 1) / 7);
                if ("Present".equalsIgnoreCase(entry.getStatus()) || "Late".equalsIgnoreCase(entry.getStatus())) {
                    weeklyBars[index]++;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int maxValue = 1;
            for (int bar : weeklyBars) {
                maxValue = Math.max(maxValue, bar);
            }

            g2.setColor(new Color(227, 237, 237));
            for (int i = 0; i < 5; i++) {
                int y = 22 + i * ((height - 46) / 5);
                g2.drawLine(28, y, width - 24, y);
            }

            int barWidth = Math.max(34, (width - 120) / weeklyBars.length);
            int x = 48;
            for (int i = 0; i < weeklyBars.length; i++) {
                int barHeight = (height - 84) * weeklyBars[i] / maxValue;
                int y = height - 46 - barHeight;
                g2.setColor(i % 2 == 0 ? AppColors.CYAN : new Color(172, 217, 210));
                g2.fillRoundRect(x, y, barWidth, barHeight, 12, 12);
                g2.setColor(AppColors.MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("W" + (i + 1), x + (barWidth / 2) - 8, height - 20);
                x += barWidth + 18;
            }
            g2.dispose();
        }
    }

    private static final class RingPanel extends JPanel {
        private final int percent;
        private final Color accent;

        private RingPanel(int percent, Color accent) {
            this.percent = Math.max(0, Math.min(100, percent));
            this.accent = accent;
            setOpaque(false);
            setPreferredSize(new Dimension(180, 130));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 26;
            int x = (getWidth() - size) / 2;
            int y = 12;
            g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(229, 236, 236));
            g2.drawArc(x, y, size, size, 0, 360);
            g2.setColor(accent);
            g2.drawArc(x, y, size, size, 90, -Math.max(10, percent * 360 / 100));

            String value = percent + "%";
            Font font = new Font("Segoe UI", Font.BOLD, 22);
            int textWidth = g2.getFontMetrics(font).stringWidth(value);
            g2.setColor(AppColors.TEXT);
            g2.setFont(font);
            g2.drawString(value, (getWidth() - textWidth) / 2, y + size / 2 + 8);
            g2.dispose();
        }
    }
}
