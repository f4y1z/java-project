package gymmanagement.ui.screens;

import gymmanagement.model.MemberRecord;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.MainFrame;
import gymmanagement.ui.ShowcaseCard;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class LoginPanel extends JPanel {
    public LoginPanel(GymService service, MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(60, 90, 60, 90));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(UIFactory.titleLabel("UNLOCK YOUR NEXT LEVEL"));
        left.add(Box.createVerticalStrut(12));
        left.add(UIFactory.subtitleLabel("Dark-mode gym dashboard with plans, trainers, progress, and AI meal generation."));
        left.add(Box.createVerticalStrut(22));
        ShowcaseCard heroCard = new ShowcaseCard(
                "Popular Program",
                "HIIT Cardio",
                "Fast-paced conditioning built for fat loss, stamina, and a sharper weekly routine.",
                "VIEW ALL WORKOUTS",
                "30 min",
                "400 cal",
                AppColors.ORANGE
        );
        heroCard.setAlignmentX(LEFT_ALIGNMENT);
        left.add(heroCard);
        left.add(Box.createVerticalStrut(20));

        JPanel highlights = new JPanel(new GridLayout(2, 2, 14, 14));
        highlights.setOpaque(false);
        highlights.add(featureCard("Strength Split", "Push day blocks with chest, shoulders, and triceps volume.", "4 blocks"));
        highlights.add(featureCard("Recovery", "Mobility, sleep, and hydration targets to stay ready for the next session.", "8 hrs"));
        highlights.add(featureCard("Coach Notes", "Form cues, progression reminders, and weekly accountability check-ins.", "1 session"));
        highlights.add(featureCard("Consistency", "Keep your streak alive with one logged workout and one meal check today.", "Day 12"));
        left.add(highlights);

        JPanel form = UIFactory.createCard();
        form.setPreferredSize(new Dimension(420, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        javax.swing.JLabel heading = UIFactory.titleLabel("Member Login");
        heading.setHorizontalAlignment(SwingConstants.LEFT);
        form.add(heading);
        form.add(Box.createVerticalStrut(8));
        form.add(UIFactory.subtitleLabel("Demo account: GYM-1001 / 1234"));
        form.add(Box.createVerticalStrut(18));

        javax.swing.JTextField memberIdField = UIFactory.textField();
        JPasswordField passwordField = new JPasswordField();
        UIFactory.styleInput(passwordField);
        memberIdField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        javax.swing.JLabel memberIdLabel = new javax.swing.JLabel("Member ID");
        memberIdLabel.setForeground(AppColors.TEXT);
        form.add(memberIdLabel);
        form.add(memberIdField);
        form.add(Box.createVerticalStrut(12));
        javax.swing.JLabel passwordLabel = new javax.swing.JLabel("Password");
        passwordLabel.setForeground(AppColors.TEXT);
        form.add(passwordLabel);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        javax.swing.JButton login = UIFactory.primaryButton("Login", AppColors.GREEN);
        javax.swing.JButton register = UIFactory.secondaryButton("Register");
        javax.swing.JButton exit = UIFactory.secondaryButton("Exit");
        actions.add(login);
        actions.add(register);
        actions.add(exit);
        form.add(actions);

        javax.swing.JLabel status = UIFactory.subtitleLabel("Use your member ID and password to continue.");
        form.add(Box.createVerticalStrut(12));
        form.add(status);

        login.addActionListener(e -> {
            MemberRecord member = service.login(memberIdField.getText().trim(), new String(passwordField.getPassword()));
            if (member == null) {
                status.setText("Invalid member ID or password.");
                status.setForeground(AppColors.RED);
                return;
            }
            status.setText("Login successful.");
            status.setForeground(AppColors.GREEN);
            frame.loginSuccess(member);
        });
        register.addActionListener(e -> frame.showRegister());
        exit.addActionListener(e -> System.exit(0));

        add(left, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);
    }

    private JPanel featureCard(String title, String text, String badge) {
        JPanel card = UIFactory.createCard();
        card.setLayout(new BorderLayout(0, 10));

        JLabel badgeLabel = UIFactory.subtitleLabel(badge);
        badgeLabel.setForeground(AppColors.CYAN);
        card.add(badgeLabel, BorderLayout.NORTH);

        JLabel titleLabel = UIFactory.titleLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(18f));
        card.add(titleLabel, BorderLayout.CENTER);

        JLabel body = UIFactory.subtitleLabel("<html><div style='width:180px;'>" + text + "</div></html>");
        card.add(body, BorderLayout.SOUTH);
        return card;
    }
}
