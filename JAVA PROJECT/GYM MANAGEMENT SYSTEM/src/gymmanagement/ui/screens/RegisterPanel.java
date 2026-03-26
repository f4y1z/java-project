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
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

public class RegisterPanel extends JPanel {
    public RegisterPanel(GymService service, MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JPanel layout = new JPanel(new BorderLayout(24, 0));
        layout.setOpaque(false);

        JPanel marketing = new JPanel();
        marketing.setOpaque(false);
        marketing.setLayout(new BoxLayout(marketing, BoxLayout.Y_AXIS));
        marketing.add(UIFactory.titleLabel("START STRONG"));
        marketing.add(Box.createVerticalStrut(10));
        marketing.add(UIFactory.subtitleLabel("Set your plan, lock your goal, and enter the app with a cleaner onboarding flow."));
        marketing.add(Box.createVerticalStrut(18));
        marketing.add(new ShowcaseCard(
                "New Member Flow",
                "Strength Foundations",
                "A guided first month with split workouts, trainer visibility, nutrition support, and progress tracking.",
                "BUILD YOUR PROFILE",
                "4 days / week",
                "Coach ready",
                AppColors.RED
        ));

        JPanel container = UIFactory.createCard();
        container.setLayout(new BorderLayout(20, 20));
        container.add(UIFactory.titleLabel("Create Member Profile"), BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridLayout(0, 2, 16, 14));
        formGrid.setOpaque(false);

        javax.swing.JTextField fullName = UIFactory.textField();
        javax.swing.JTextField age = UIFactory.textField();
        JComboBox<String> gender = UIFactory.comboBox(new String[]{"Male", "Female", "Other"});
        javax.swing.JTextField phone = UIFactory.textField();
        javax.swing.JTextField email = UIFactory.textField();
        javax.swing.JTextField address = UIFactory.textField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();
        UIFactory.styleInput(password);
        UIFactory.styleInput(confirmPassword);
        JComboBox<String> membershipType = UIFactory.comboBox(new String[]{"Monthly", "Yearly"});
        JComboBox<String> trainingType = UIFactory.comboBox(new String[]{"Common Gym", "Personal Trainer"});
        JComboBox<String> goal = UIFactory.comboBox(new String[]{"Weight Loss", "Muscle Gain", "Maintenance", "Strength", "Fat Loss"});

        addField(formGrid, "Full Name", fullName);
        addField(formGrid, "Age", age);
        addField(formGrid, "Gender", gender);
        addField(formGrid, "Phone", phone);
        addField(formGrid, "Email", email);
        addField(formGrid, "Address", address);
        addField(formGrid, "Password", password);
        addField(formGrid, "Confirm Password", confirmPassword);
        addField(formGrid, "Membership Type", membershipType);
        addField(formGrid, "Training Type", trainingType);
        addField(formGrid, "Fitness Goal", goal);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        javax.swing.JLabel fee = UIFactory.subtitleLabel("Estimated fee: Rs 1800");
        javax.swing.JLabel status = UIFactory.subtitleLabel("Fill the details to create a new account.");
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        javax.swing.JButton create = UIFactory.primaryButton("Create Account", AppColors.ORANGE);
        javax.swing.JButton back = UIFactory.secondaryButton("Back to Login");
        buttons.add(create);
        buttons.add(back);
        footer.add(fee);
        footer.add(Box.createVerticalStrut(8));
        footer.add(buttons);
        footer.add(Box.createVerticalStrut(8));
        footer.add(status);

        Runnable recalc = () -> fee.setText(String.format("Estimated fee: Rs %.0f",
                service.calculateAmount((String) membershipType.getSelectedItem(), (String) trainingType.getSelectedItem())));
        membershipType.addActionListener(e -> recalc.run());
        trainingType.addActionListener(e -> recalc.run());
        recalc.run();

        create.addActionListener(e -> {
            if (!service.isDatabaseBacked()) {
                status.setText(service.getDatabaseStatusMessage());
                status.setForeground(AppColors.RED);
                return;
            }
            if (fullName.getText().trim().isEmpty() || age.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
                status.setText("Name, age, and email are required.");
                status.setForeground(AppColors.RED);
                return;
            }
            if (!new String(password.getPassword()).equals(new String(confirmPassword.getPassword()))) {
                status.setText("Passwords do not match.");
                status.setForeground(AppColors.RED);
                return;
            }
            try {
                MemberRecord record = service.registerMember(
                        fullName.getText().trim(),
                        Integer.parseInt(age.getText().trim()),
                        (String) gender.getSelectedItem(),
                        phone.getText().trim(),
                        email.getText().trim(),
                        address.getText().trim(),
                        new String(password.getPassword()),
                        (String) membershipType.getSelectedItem(),
                        (String) trainingType.getSelectedItem(),
                        (String) goal.getSelectedItem()
                );
                status.setText("Registration successful. Member ID: " + record.getMember().getMemberId());
                status.setForeground(AppColors.GREEN);
            } catch (NumberFormatException ex) {
                status.setText("Age must be a number.");
                status.setForeground(AppColors.RED);
            } catch (IllegalStateException ex) {
                status.setText(ex.getMessage());
                status.setForeground(AppColors.RED);
            }
        });

        back.addActionListener(e -> frame.showLogin());

        container.add(formGrid, BorderLayout.CENTER);
        container.add(footer, BorderLayout.SOUTH);
        layout.add(marketing, BorderLayout.WEST);
        layout.add(container, BorderLayout.CENTER);
        add(layout, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String label, java.awt.Component component) {
        javax.swing.JPanel item = new javax.swing.JPanel(new BorderLayout(6, 6));
        item.setOpaque(false);
        javax.swing.JLabel jLabel = new javax.swing.JLabel(label);
        jLabel.setForeground(AppColors.TEXT);
        item.add(jLabel, BorderLayout.NORTH);
        component.setPreferredSize(new Dimension(0, 38));
        item.add(component, BorderLayout.CENTER);
        panel.add(item);
    }
}
