package gymmanagement.ui.screens;

import gymmanagement.model.MemberRecord;
import gymmanagement.model.ProgressEntry;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Locale;

public class ProgressPanel extends JPanel {
    private final MemberRecord currentMember;
    private final GymService service;
    private final JLabel weightValueLabel;
    private final JLabel bmiValueLabel;
    private final JLabel attendanceValueLabel;
    private final JProgressBar goalBar;
    private final JLabel bmiDetailLabel;

    public ProgressPanel(MemberRecord currentMember, GymService service) {
        this.currentMember = currentMember;
        this.service = service;

        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        ProgressEntry entry = service.getProgress(currentMember.getMember().getMemberId());

        JPanel metrics = new JPanel(new GridLayout(1, 3, 16, 16));
        metrics.setOpaque(false);
        weightValueLabel = valueLabel(formatWeight(entry.getWeightKg()), AppColors.ORANGE);
        bmiValueLabel = valueLabel(formatBmi(entry.getBmi()), AppColors.CYAN);
        attendanceValueLabel = valueLabel(String.valueOf(entry.getAttendanceCount()), AppColors.GREEN);
        metrics.add(metricCard("Weight", weightValueLabel));
        metrics.add(metricCard("BMI", bmiValueLabel));
        metrics.add(metricCard("Attendance", attendanceValueLabel));

        JPanel bmiCard = UIFactory.createCard();
        bmiCard.setLayout(new BoxLayout(bmiCard, BoxLayout.Y_AXIS));
        bmiCard.add(UIFactory.titleLabel("BMI calculator"));
        bmiCard.add(Box.createVerticalStrut(6));
        bmiCard.add(UIFactory.subtitleLabel("Enter your current weight and height. BMI = weight (kg) ÷ height (m)²."));
        bmiCard.add(Box.createVerticalStrut(14));

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setOpaque(false);
        JLabel wLab = UIFactory.subtitleLabel("Weight (kg)");
        JTextField weightField = UIFactory.textField();
        JLabel hLab = UIFactory.subtitleLabel("Height (cm)");
        JTextField heightField = UIFactory.textField();
        form.add(wLab);
        form.add(weightField);
        form.add(hLab);
        form.add(heightField);
        bmiCard.add(form);
        bmiCard.add(Box.createVerticalStrut(12));

        JButton calcBtn = UIFactory.primaryButton("Calculate BMI", AppColors.CYAN);
        calcBtn.setAlignmentX(Box.LEFT_ALIGNMENT);
        bmiDetailLabel = UIFactory.subtitleLabel(" ");
        bmiDetailLabel.setForeground(AppColors.TEXT);
        bmiDetailLabel.setAlignmentX(Box.LEFT_ALIGNMENT);

        bmiCard.add(calcBtn);
        bmiCard.add(Box.createVerticalStrut(8));
        bmiCard.add(bmiDetailLabel);

        JPanel bmiSection = new JPanel(new BorderLayout(0, 0));
        bmiSection.setOpaque(false);
        bmiSection.add(bmiCard, BorderLayout.NORTH);

        calcBtn.addActionListener(e -> calculateAndPersist(weightField, heightField));

        JPanel progressCard = UIFactory.createCard();
        progressCard.setLayout(new BorderLayout(0, 10));
        progressCard.add(UIFactory.titleLabel("Goal Progress"), BorderLayout.NORTH);
        goalBar = new JProgressBar(0, 100);
        goalBar.setValue(entry.getGoalProgressPercent());
        goalBar.setStringPainted(true);
        goalBar.setForeground(AppColors.GREEN);
        goalBar.setBackground(AppColors.PANEL_ALT);
        progressCard.add(goalBar, BorderLayout.CENTER);
        progressCard.add(UIFactory.subtitleLabel("Consistency score based on workouts, attendance, and current trend."), BorderLayout.SOUTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(bmiSection);
        center.add(Box.createVerticalStrut(16));
        center.add(metrics);

        add(UIFactory.titleLabel("Progress"), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(progressCard, BorderLayout.SOUTH);

        refreshBmiDetail(entry.getBmi());
    }

    private void calculateAndPersist(JTextField weightField, JTextField heightField) {
        try {
            double w = Double.parseDouble(weightField.getText().trim());
            double h = Double.parseDouble(heightField.getText().trim());
            service.updateMemberBmi(currentMember.getMember().getMemberId(), w, h);
            ProgressEntry e = service.getProgress(currentMember.getMember().getMemberId());
            weightValueLabel.setText(formatWeight(e.getWeightKg()));
            bmiValueLabel.setText(formatBmi(e.getBmi()));
            attendanceValueLabel.setText(String.valueOf(e.getAttendanceCount()));
            goalBar.setValue(e.getGoalProgressPercent());
            refreshBmiDetail(e.getBmi());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for weight (kg) and height (cm).",
                    "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not save", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshBmiDetail(double bmi) {
        if (bmi <= 0) {
            bmiDetailLabel.setText("Enter weight and height, then tap Calculate BMI.");
            return;
        }
        bmiDetailLabel.setText(String.format(Locale.ENGLISH, "Your BMI is %.1f — %s", bmi, bmiCategory(bmi)));
    }

    private static String bmiCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        }
        if (bmi < 25) {
            return "Normal range";
        }
        if (bmi < 30) {
            return "Overweight";
        }
        return "Obesity";
    }

    private static String formatWeight(double kg) {
        if (kg <= 0) {
            return "—";
        }
        return String.format(Locale.ENGLISH, "%.1f kg", kg);
    }

    private static String formatBmi(double bmi) {
        if (bmi <= 0) {
            return "—";
        }
        return String.format(Locale.ENGLISH, "%.1f", bmi);
    }

    private static JLabel valueLabel(String text, java.awt.Color color) {
        JLabel v = UIFactory.titleLabel(text);
        v.setForeground(color);
        return v;
    }

    private static JPanel metricCard(String label, JLabel valueLabel) {
        JPanel card = UIFactory.createCard();
        card.setLayout(new BorderLayout(0, 8));
        card.add(UIFactory.subtitleLabel(label), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
}
