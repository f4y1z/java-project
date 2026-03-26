package gymmanagement.ui.screens;

import gymmanagement.model.Admin;
import gymmanagement.model.AdminLoginResult;
import gymmanagement.model.MemberRecord;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.MainFrame;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public class AuthPanel extends JPanel {
    private static final Color AUTH_BG_TOP = new Color(6, 20, 46);
    private static final Color AUTH_BG_BOTTOM = new Color(20, 45, 77);
    private static final Color SHELL_SHADOW = new Color(1, 10, 24, 110);
    private static final Color HERO_PRIMARY = new Color(7, 27, 61);
    private static final Color HERO_SECONDARY = new Color(16, 71, 123);
    private static final Color SURFACE = new Color(8, 22, 47);
    private static final Color SURFACE_TEXT = new Color(232, 246, 255);
    private static final Color SURFACE_MUTED = new Color(130, 177, 207);
    private static final Color SURFACE_LINE = new Color(58, 111, 156);
    private static final Color ACCENT = new Color(63, 206, 255);
    private static final Color ACCENT_DARK = new Color(33, 144, 255);
    private static final Color ACCENT_SOFT = new Color(16, 39, 74);
    private static final Color CHECK_IDLE = new Color(89, 127, 158);
    private static final Font TITLE_FONT = new Font("Trebuchet MS", Font.BOLD, 34);
    private static final Font CARD_TITLE_FONT = new Font("Trebuchet MS", Font.BOLD, 18);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Dimension NAV_BUTTON_SIZE = new Dimension(260, 48);

    private final GymService service;
    private final MainFrame frame;
    private final CardLayout formLayout = new CardLayout();
    private final JPanel formCards = new JPanel(formLayout);
    private final JLabel adminStatusLabel = new JLabel(" ");
    private final Timer adminCountdownTimer;
    private final JLabel heroModeLabel = new JLabel(" ");
    private final JLabel heroCaptionLabel = new JLabel("MEMBER ACCESS");
    private final JLabel shellTitleLabel = new JLabel("LOGIN");
    private JTextField registerFullNameField;
    private JTextField registerPhoneField;
    private JTextField registerEmailField;
    private JTextField registerAgeField;
    private JTextField registerGoalField;
    private JPasswordField registerPasswordField;
    private JPasswordField registerConfirmPasswordField;
    private JLabel registerFeeValueLabel;
    private JLabel registerStatusLabel;
    private JLabel paymentMemberValueLabel;
    private JLabel paymentPlanValueLabel;
    private JLabel paymentAmountValueLabel;
    private JTextField paymentTransactionIdField;
    private JLabel paymentStatusLabel;
    private Runnable registerValidator = () -> { };
    private PendingRegistration pendingRegistration;
    private JButton memberButton;
    private JButton adminButton;
    private JButton registerButton;
    private String activeAdminUsername = "ADMIN";

    public AuthPanel(GymService service, MainFrame frame) {
        this.service = service;
        this.frame = frame;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(34, 50, 34, 50));

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);
        center.add(buildSplitShell());
        add(center, BorderLayout.CENTER);

        adminCountdownTimer = new Timer(1000, e -> refreshAdminCountdown());
        showCard("member");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, AUTH_BG_TOP, 0, getHeight(), AUTH_BG_BOTTOM));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setPaint(new GradientPaint(getWidth() * 0.08f, getHeight() * 0.2f, new Color(74, 208, 255, 34),
                getWidth() * 0.55f, getHeight(), new Color(74, 208, 255, 0)));
        g2.fillOval(-90, getHeight() / 3, getWidth() / 2 + 140, getHeight() / 2 + 120);
        g2.setPaint(new GradientPaint(getWidth() * 0.62f, getHeight() * 0.12f, new Color(121, 240, 255, 42),
                getWidth(), getHeight() * 0.9f, new Color(14, 76, 133, 0)));
        g2.fillOval(getWidth() / 2, 20, getWidth() / 2, getHeight() - 30);
        g2.dispose();
        super.paintComponent(graphics);
    }

    private JPanel buildSplitShell() {
        RoundedSplitShell shell = new RoundedSplitShell();
        shell.setOpaque(false);
        shell.setLayout(new BorderLayout());
        shell.setPreferredSize(new Dimension(1100, 660));

        JPanel split = new JPanel(new BorderLayout());
        split.setOpaque(false);
        split.add(buildHeroPanel(), BorderLayout.WEST);
        split.add(buildAuthShell(), BorderLayout.CENTER);
        shell.add(split, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildHeroPanel() {
        HeroPanel hero = new HeroPanel();
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(360, 660));
        hero.setLayout(new BorderLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(38, 28, 34, 20));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        JLabel brand = new JLabel("GYM MANAGEMENT");
        brand.setForeground(new Color(220, 248, 255, 225));
        brand.setFont(new Font("Segoe UI", Font.BOLD, 13));
        top.add(brand);
        hero.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(122));

        heroModeLabel.setOpaque(false);
        heroModeLabel.setForeground(new Color(4, 22, 43, 0));
        heroModeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        heroModeLabel.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
        heroModeLabel.setBorder(BorderFactory.createEmptyBorder());
        heroModeLabel.setPreferredSize(new Dimension(0, 0));
        heroModeLabel.setMaximumSize(new Dimension(0, 0));
        heroModeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        center.add(heroModeLabel);
        center.add(Box.createVerticalStrut(24));

        heroCaptionLabel.setForeground(new Color(235, 248, 255, 236));
        heroCaptionLabel.setFont(new Font("Trebuchet MS", Font.BOLD, 26));
        heroCaptionLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        center.add(heroCaptionLabel);
        center.add(Box.createVerticalStrut(10));

        JLabel note = new JLabel(" ");
        note.setForeground(new Color(214, 238, 249, 188));
        note.setFont(BODY_FONT);
        note.setAlignmentX(Component.RIGHT_ALIGNMENT);
        center.add(note);
        hero.add(center, BorderLayout.CENTER);

        JPanel nav = new JPanel(new GridLayout(3, 1, 0, 12));
        nav.setOpaque(false);
        memberButton = createNavButton("Member Login");
        adminButton = createNavButton("Admin Login");
        registerButton = createNavButton("Register");
        memberButton.addActionListener(e -> showCard("member"));
        adminButton.addActionListener(e -> showCard("admin"));
        registerButton.addActionListener(e -> showCard("register"));
        nav.add(memberButton);
        nav.add(adminButton);
        nav.add(registerButton);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.add(nav);
        south.add(Box.createVerticalStrut(18));
        JLabel credentials = new JLabel(" ");
        credentials.setForeground(new Color(213, 236, 249, 170));
        credentials.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        south.add(credentials);
        hero.add(south, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel buildAuthShell() {
        JPanel shell = new AuroraPanel();
        shell.setOpaque(false);
        shell.setLayout(new BorderLayout());
        shell.setBorder(BorderFactory.createEmptyBorder(34, 50, 28, 50));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        AvatarBadge badge = new AvatarBadge();
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(badge);
        header.add(Box.createVerticalStrut(18));

        shellTitleLabel.setFont(TITLE_FONT);
        shellTitleLabel.setForeground(ACCENT_DARK);
        shellTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(shellTitleLabel);
        header.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel(" ");
        subtitle.setForeground(SURFACE_MUTED);
        subtitle.setFont(BODY_FONT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(subtitle);

        formCards.setOpaque(false);
        formCards.add(buildMemberLoginCard(), "member");
        formCards.add(buildAdminLoginCard(), "admin");
        formCards.add(wrapScrollable(buildRegisterCard()), "register");
        formCards.add(wrapScrollable(buildPaymentCard()), "payment");

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(236, 228, 232)));
        JLabel footerLeft = new JLabel(" ");
        footerLeft.setForeground(SURFACE_MUTED);
        footerLeft.setFont(SMALL_FONT);
        footerLeft.setBorder(BorderFactory.createEmptyBorder(16, 2, 0, 0));
        footer.add(footerLeft, BorderLayout.WEST);

        JLabel footerRight = new JLabel(" ");
        footerRight.setForeground(ACCENT);
        footerRight.setFont(new Font("Segoe UI", Font.BOLD, 12));
        footerRight.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 2));
        footer.add(footerRight, BorderLayout.EAST);

        shell.add(header, BorderLayout.NORTH);
        shell.add(formCards, BorderLayout.CENTER);
        shell.add(footer, BorderLayout.SOUTH);
        return shell;
    }

    private JPanel buildMemberLoginCard() {
        JPanel form = contentPanel();
        form.add(sectionHeading("Member Login", "Sign in with your member ID and password."));
        form.add(Box.createVerticalStrut(18));

        JTextField memberIdField = UIFactory.textField();
        JPasswordField passwordField = new JPasswordField();
        UIFactory.styleInput(passwordField);
        styleAuthInput(memberIdField);
        styleAuthInput(passwordField);

        form.add(lineInputBlock("Member ID", memberIdField));
        form.add(Box.createVerticalStrut(10));
        form.add(lineInputBlock("Password", passwordField));
        form.add(Box.createVerticalStrut(22));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        JButton login = createAccentButton("Login");
        JButton exit = createSoftButton("Exit");
        actions.add(login);
        actions.add(exit);
        form.add(actions);

        JLabel status = createStatusLabel(" ");
        form.add(Box.createVerticalStrut(16));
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
        exit.addActionListener(e -> System.exit(0));
        return form;
    }

    private JPanel buildAdminLoginCard() {
        JPanel form = contentPanel();
        form.add(sectionHeading("Admin Login", "Use username, password, and 6-digit access code."));
        form.add(Box.createVerticalStrut(18));

        JTextField usernameField = UIFactory.textField();
        JPasswordField passwordField = new JPasswordField();
        JTextField accessCodeField = UIFactory.textField();
        UIFactory.styleInput(passwordField);
        styleAuthInput(usernameField);
        styleAuthInput(passwordField);
        styleAuthInput(accessCodeField);

        form.add(lineInputBlock("Username", usernameField));
        form.add(Box.createVerticalStrut(10));
        form.add(lineInputBlock("Password", passwordField));
        form.add(Box.createVerticalStrut(10));
        form.add(lineInputBlock("6-Digit Access Code", accessCodeField));
        form.add(Box.createVerticalStrut(22));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        JButton login = createAccentButton("Admin Access");
        actions.add(login);
        form.add(actions);

        adminStatusLabel.setFont(BODY_FONT);
        adminStatusLabel.setForeground(SURFACE_MUTED);
        adminStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(16));
        form.add(adminStatusLabel);

        login.addActionListener(e -> {
            activeAdminUsername = usernameField.getText().trim().isEmpty() ? "ADMIN" : usernameField.getText().trim();
            AdminLoginResult result = service.loginAdmin(activeAdminUsername, new String(passwordField.getPassword()), accessCodeField.getText().trim());
            if (!result.isSuccess()) {
                if (result.getSecondsRemaining() > 0) {
                    startAdminCountdown(activeAdminUsername);
                } else {
                    adminStatusLabel.setText(result.getMessage());
                    adminStatusLabel.setForeground(AppColors.RED);
                }
                return;
            }
            stopAdminCountdown();
            adminStatusLabel.setText(result.getMessage());
            adminStatusLabel.setForeground(AppColors.GREEN);
            Admin admin = result.getAdmin();
            frame.adminSuccess(admin, service.getDefaultMemberRecord());
        });
        return form;
    }

    private JPanel buildRegisterCard() {
        JPanel form = contentPanel();
        form.add(sectionHeading("Create Member Profile", "Complete member details, then continue to payment verification."));
        form.add(Box.createVerticalStrut(16));

        registerFullNameField = UIFactory.textField();
        registerPhoneField = UIFactory.textField();
        registerEmailField = UIFactory.textField();
        registerAgeField = UIFactory.textField();
        registerGoalField = UIFactory.textField();
        registerPasswordField = new JPasswordField();
        registerConfirmPasswordField = new JPasswordField();

        UIFactory.styleInput(registerPasswordField);
        UIFactory.styleInput(registerConfirmPasswordField);
        styleAuthInput(registerFullNameField);
        styleAuthInput(registerPhoneField);
        styleAuthInput(registerEmailField);
        styleAuthInput(registerAgeField);
        styleAuthInput(registerGoalField);
        styleAuthInput(registerPasswordField);
        styleAuthInput(registerConfirmPasswordField);

        registerAgeField.setText("25");
        registerGoalField.setText("Muscle Gain");

        JLabel nameCheck = validationMark();
        JLabel phoneCheck = validationMark();
        JLabel emailCheck = validationMark();
        JLabel passwordCheck = validationMark();
        JLabel confirmCheck = validationMark();

        JPanel grid = new JPanel(new GridLayout(0, 2, 18, 12));
        grid.setOpaque(false);
        grid.add(validatedInputBlock("Full Name", registerFullNameField, nameCheck));
        grid.add(validatedInputBlock("Phone", registerPhoneField, phoneCheck));
        grid.add(validatedInputBlock("Email", registerEmailField, emailCheck));
        grid.add(lineInputBlock("Age", registerAgeField));
        grid.add(validatedInputBlock("Password", registerPasswordField, passwordCheck));
        grid.add(validatedInputBlock("Confirm Password", registerConfirmPasswordField, confirmCheck));
        grid.add(lineInputBlock("Fitness Goal", registerGoalField));

        JPanel feeCard = new JPanel(new BorderLayout());
        feeCard.setOpaque(true);
        feeCard.setBackground(ACCENT_SOFT);
        feeCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 198, 219), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        JLabel feeLabel = new JLabel("Estimated fee");
        feeLabel.setForeground(SURFACE_MUTED);
        feeLabel.setFont(SMALL_FONT);
        registerFeeValueLabel = new JLabel("Rs 1800");
        registerFeeValueLabel.setForeground(ACCENT_DARK);
        registerFeeValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        feeCard.add(feeLabel, BorderLayout.NORTH);
        feeCard.add(registerFeeValueLabel, BorderLayout.CENTER);
        grid.add(feeCard);

        form.add(grid);
        form.add(Box.createVerticalStrut(18));

        registerStatusLabel = createStatusLabel("Complete all five checks to continue to payment verification.");
        JButton create = createAccentButton("Continue to Payment");
        create.setEnabled(false);
        styleAccentButtonState(create);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        actions.add(create);
        form.add(actions);
        form.add(Box.createVerticalStrut(10));
        form.add(registerStatusLabel);

        registerValidator = () -> {
            boolean validName = registerFullNameField.getText().trim().length() >= 3;
            boolean validPhone = registerPhoneField.getText().trim().matches("\\d{10}");
            boolean validEmail = registerEmailField.getText().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
            boolean validPassword = new String(registerPasswordField.getPassword()).length() >= 8;
            boolean validConfirm = validPassword && new String(registerPasswordField.getPassword()).equals(new String(registerConfirmPasswordField.getPassword()));
            updateValidationMark(nameCheck, validName);
            updateValidationMark(phoneCheck, validPhone);
            updateValidationMark(emailCheck, validEmail);
            updateValidationMark(passwordCheck, validPassword);
            updateValidationMark(confirmCheck, validConfirm);
            boolean ready = validName && validPhone && validEmail && validPassword && validConfirm;
            create.setEnabled(ready);
            styleAccentButtonState(create);
            registerStatusLabel.setText(ready ? "All checks passed. Continue to payment verification." : "Complete all five checks to continue to payment verification.");
            registerStatusLabel.setForeground(ready ? AppColors.GREEN : SURFACE_MUTED);
        };

        attachValidation(registerFullNameField, registerValidator);
        attachValidation(registerPhoneField, registerValidator);
        attachValidation(registerEmailField, registerValidator);
        attachValidation(registerPasswordField, registerValidator);
        attachValidation(registerConfirmPasswordField, registerValidator);
        registerValidator.run();

        create.addActionListener(e -> {
            if (!service.isDatabaseBacked()) {
                registerStatusLabel.setText(service.getDatabaseStatusMessage());
                registerStatusLabel.setForeground(AppColors.RED);
                return;
            }
            try {
                pendingRegistration = new PendingRegistration(
                        registerFullNameField.getText().trim(),
                        Integer.parseInt(registerAgeField.getText().trim()),
                        registerPhoneField.getText().trim(),
                        registerEmailField.getText().trim(),
                        new String(registerPasswordField.getPassword()),
                        registerGoalField.getText().trim().isEmpty() ? "Maintenance" : registerGoalField.getText().trim()
                );
                updatePaymentPreview();
                paymentTransactionIdField.setText("");
                paymentStatusLabel.setText("Enter the transaction ID used for the payment.");
                paymentStatusLabel.setForeground(SURFACE_MUTED);
                showCard("payment");
            } catch (NumberFormatException ex) {
                registerStatusLabel.setText("Age must be a valid number.");
                registerStatusLabel.setForeground(AppColors.RED);
            }
        });
        return form;
    }

    private JPanel buildPaymentCard() {
        JPanel form = contentPanel();
        form.add(sectionHeading("Payment Verification", "Verify the payment and enter the transaction ID before creating the member account."));
        form.add(Box.createVerticalStrut(18));

        JPanel summary = new JPanel(new GridLayout(0, 2, 18, 12));
        summary.setOpaque(true);
        summary.setBackground(ACCENT_SOFT);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 198, 219), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        paymentMemberValueLabel = summaryValueLabel("--");
        paymentPlanValueLabel = summaryValueLabel("Monthly | Common Gym");
        paymentAmountValueLabel = summaryValueLabel("Rs 1800");
        summary.add(summaryTitleLabel("Member"));
        summary.add(paymentMemberValueLabel);
        summary.add(summaryTitleLabel("Plan"));
        summary.add(paymentPlanValueLabel);
        summary.add(summaryTitleLabel("Amount"));
        summary.add(paymentAmountValueLabel);
        form.add(summary);

        form.add(Box.createVerticalStrut(18));
        paymentTransactionIdField = UIFactory.textField();
        styleAuthInput(paymentTransactionIdField);
        form.add(lineInputBlock("Transaction ID", paymentTransactionIdField));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        JButton back = createSoftButton("Back");
        JButton verify = createAccentButton("Verify Payment");
        actions.add(back);
        actions.add(verify);
        form.add(Box.createVerticalStrut(18));
        form.add(actions);

        paymentStatusLabel = createStatusLabel("Enter the transaction ID used for the payment.");
        form.add(Box.createVerticalStrut(10));
        form.add(paymentStatusLabel);

        back.addActionListener(e -> showCard("register"));
        verify.addActionListener(e -> submitPaymentVerification());
        return form;
    }

    private JScrollPane wrapScrollable(JPanel content) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(SURFACE);
        scrollPane.setOpaque(false);
        scrollPane.setBackground(SURFACE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JPanel sectionHeading(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(SURFACE_TEXT);
        titleLabel.setFont(CARD_TITLE_FONT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        JLabel subtitleLabel = new JLabel("<html><div style='width:460px;'>" + subtitle + "</div></html>");
        subtitleLabel.setForeground(SURFACE_MUTED);
        subtitleLabel.setFont(BODY_FONT);
        panel.add(subtitleLabel);
        return panel;
    }

    private JPanel contentPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 0, 18, 0));
        return panel;
    }

    private JPanel lineInputBlock(String label, JComponent field) {
        JPanel item = new JPanel(new BorderLayout(10, 6));
        item.setOpaque(false);
        JLabel textLabel = new JLabel(label.toUpperCase());
        textLabel.setForeground(SURFACE_MUTED);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        item.add(textLabel, BorderLayout.NORTH);
        field.setPreferredSize(new Dimension(0, 42));
        item.add(field, BorderLayout.CENTER);
        return item;
    }

    private JPanel validatedInputBlock(String label, JComponent field, JLabel check) {
        JPanel wrapper = new JPanel(new BorderLayout(8, 0));
        wrapper.setOpaque(false);
        wrapper.add(lineInputBlock(label, field), BorderLayout.CENTER);
        wrapper.add(check, BorderLayout.EAST);
        return wrapper;
    }

    private void styleAuthInput(JComponent component) {
        component.setBackground(new Color(10, 30, 58, 228));
        component.setForeground(SURFACE_TEXT);
        component.setFont(BODY_FONT);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(88, 157, 201, 110), 1, true),
                        BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT)
                ),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        component.setOpaque(true);
        if (component instanceof JTextField) {
            ((JTextField) component).setCaretColor(ACCENT_DARK);
        }
        if (component instanceof JPasswordField) {
            ((JPasswordField) component).setCaretColor(ACCENT_DARK);
        }
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setVerticalAlignment(SwingConstants.CENTER);
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 15));
        button.putClientProperty("nav.active", Boolean.FALSE);
        button.setPreferredSize(NAV_BUTTON_SIZE);
        button.setMinimumSize(NAV_BUTTON_SIZE);
        button.setMaximumSize(NAV_BUTTON_SIZE);
        installNavButtonHover(button);
        applyNavButtonStyle(button, false);
        return button;
    }

    private void installNavButtonHover(JButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                if (!Boolean.TRUE.equals(button.getClientProperty("nav.active"))) {
                    button.setBackground(new Color(21, 61, 103, 196));
                    button.setForeground(new Color(211, 239, 252, 220));
                    button.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(95, 163, 207, 120), 1, true),
                            BorderFactory.createEmptyBorder(12, 16, 12, 16)
                    ));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setCursor(Cursor.getDefaultCursor());
                applyNavButtonStyle(button, Boolean.TRUE.equals(button.getClientProperty("nav.active")));
            }
        });
    }

    private JButton createAccentButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFocusPainted(false);
        button.setForeground(new Color(7, 28, 51));
        button.setBackground(ACCENT);
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(166, 239, 255, 120), 1, true),
                BorderFactory.createEmptyBorder(12, 26, 12, 26)
        ));
        button.setOpaque(true);
        return button;
    }

    private JButton createSoftButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFocusPainted(false);
        button.setForeground(new Color(218, 242, 255));
        button.setBackground(new Color(14, 37, 70));
        button.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(92, 159, 201, 108), 1, true),
                BorderFactory.createEmptyBorder(11, 22, 11, 22)
        ));
        button.setOpaque(true);
        return button;
    }

    private void styleAccentButtonState(JButton button) {
        if (button.isEnabled()) {
            button.setBackground(ACCENT);
            button.setForeground(new Color(7, 28, 51));
        } else {
            button.setBackground(new Color(31, 60, 92));
            button.setForeground(new Color(110, 153, 184));
        }
    }

    private JLabel createStatusLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(SURFACE_MUTED);
        label.setFont(BODY_FONT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel validationMark() {
        JLabel label = new JLabel("\u2713");
        label.setForeground(CHECK_IDLE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setPreferredSize(new Dimension(22, 42));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.BOTTOM);
        return label;
    }

    private void updateValidationMark(JLabel label, boolean valid) {
        label.setForeground(valid ? AppColors.GREEN : CHECK_IDLE);
    }

    private void showSuccessDialog(String memberId, String transactionId) {
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", SURFACE);
        JOptionPane optionPane = new JOptionPane("Registration successful.\nMember ID: " + memberId + "\nTransaction ID: " + transactionId, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(this, "Member Created");
        dialog.setModal(false);
        dialog.setVisible(true);
        Timer closeTimer = new Timer(1700, e -> dialog.dispose());
        closeTimer.setRepeats(false);
        closeTimer.start();
    }

    private void showCard(String cardName) {
        formLayout.show(formCards, cardName);
        updateThemeState(cardName);
        if (!"admin".equals(cardName)) {
            stopAdminCountdown();
        } else {
            refreshAdminCountdown();
        }
    }

    private void updateThemeState(String cardName) {
        updateNavButton(memberButton, "member".equals(cardName));
        updateNavButton(adminButton, "admin".equals(cardName));
        updateNavButton(registerButton, "register".equals(cardName) || "payment".equals(cardName));
        if ("admin".equals(cardName)) {
            heroModeLabel.setText(" ");
            heroCaptionLabel.setText("SECURE ACCESS");
            shellTitleLabel.setText("ADMIN LOGIN");
        } else if ("payment".equals(cardName)) {
            heroModeLabel.setText(" ");
            heroCaptionLabel.setText("VERIFY TRANSACTION");
            shellTitleLabel.setText("PAYMENT VERIFICATION");
        } else if ("register".equals(cardName)) {
            heroModeLabel.setText(" ");
            heroCaptionLabel.setText("CREATE PROFILE");
            shellTitleLabel.setText("REGISTER");
        } else {
            heroModeLabel.setText(" ");
            heroCaptionLabel.setText("MEMBER ACCESS");
            shellTitleLabel.setText("LOGIN");
        }
        repaint();
    }

    private void updateNavButton(JButton button, boolean active) {
        if (button == null) {
            return;
        }
        button.putClientProperty("nav.active", active);
        applyNavButtonStyle(button, active);
    }

    private void applyNavButtonStyle(JButton button, boolean active) {
        if (active) {
            button.setBackground(new Color(63, 206, 255, 220));
            button.setForeground(new Color(5, 26, 48));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(195, 246, 255, 136), 1, true),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
        } else {
            button.setBackground(new Color(10, 33, 63, 88));
            button.setForeground(new Color(211, 239, 252, 220));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(95, 163, 207, 72), 1, true),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
        }
    }

    private void startAdminCountdown(String username) {
        activeAdminUsername = username;
        refreshAdminCountdown();
        if (!adminCountdownTimer.isRunning()) {
            adminCountdownTimer.start();
        }
    }

    private void stopAdminCountdown() {
        if (adminCountdownTimer.isRunning()) {
            adminCountdownTimer.stop();
        }
    }

    private void refreshAdminCountdown() {
        long secondsRemaining = service.getAdminLockSecondsRemaining(activeAdminUsername);
        if (secondsRemaining <= 0) {
            if (adminCountdownTimer.isRunning()) {
                adminCountdownTimer.stop();
            }
            adminStatusLabel.setText("Admin access uses password hash, access code, and lockout protection.");
            adminStatusLabel.setForeground(SURFACE_MUTED);
            return;
        }
        adminStatusLabel.setText("Too many wrong attempts. Try again in " + secondsRemaining + "s.");
        adminStatusLabel.setForeground(AppColors.RED);
    }

    private void attachValidation(JTextField field, Runnable validator) {
        field.getDocument().addDocumentListener(documentListener(validator));
    }

    private void attachValidation(JPasswordField field, Runnable validator) {
        field.getDocument().addDocumentListener(documentListener(validator));
    }

    private DocumentListener documentListener(Runnable validator) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validator.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validator.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validator.run();
            }
        };
    }

    private void updatePaymentPreview() {
        if (pendingRegistration == null) {
            paymentMemberValueLabel.setText("--");
            paymentPlanValueLabel.setText("Monthly | Common Gym");
            paymentAmountValueLabel.setText("Rs 1800");
            return;
        }
        paymentMemberValueLabel.setText(pendingRegistration.fullName);
        paymentPlanValueLabel.setText("Monthly | Common Gym");
        paymentAmountValueLabel.setText(String.format("Rs %.0f", service.calculateAmount("Monthly", "Common Gym")));
    }

    private void submitPaymentVerification() {
        if (pendingRegistration == null) {
            paymentStatusLabel.setText("Return to registration and enter member details first.");
            paymentStatusLabel.setForeground(AppColors.RED);
            showCard("register");
            return;
        }

        String transactionId = paymentTransactionIdField.getText().trim();
        if (transactionId.isEmpty()) {
            paymentStatusLabel.setText("Transaction ID is required for payment verification.");
            paymentStatusLabel.setForeground(AppColors.RED);
            return;
        }

        try {
            MemberRecord record = service.registerMember(
                    pendingRegistration.fullName,
                    pendingRegistration.age,
                    "Other",
                    pendingRegistration.phone,
                    pendingRegistration.email,
                    "Not Provided",
                    pendingRegistration.password,
                    "Monthly",
                    "Common Gym",
                    pendingRegistration.goal
            );
            paymentStatusLabel.setText("Payment verified. Registration completed.");
            paymentStatusLabel.setForeground(AppColors.GREEN);
            showSuccessDialog(record.getMember().getMemberId(), transactionId);
            clearRegisterFlow();
            showCard("member");
        } catch (IllegalStateException ex) {
            paymentStatusLabel.setText(ex.getMessage());
            paymentStatusLabel.setForeground(AppColors.RED);
        }
    }

    private void clearRegisterFlow() {
        pendingRegistration = null;
        registerFullNameField.setText("");
        registerPhoneField.setText("");
        registerEmailField.setText("");
        registerPasswordField.setText("");
        registerConfirmPasswordField.setText("");
        registerAgeField.setText("25");
        registerGoalField.setText("Muscle Gain");
        paymentTransactionIdField.setText("");
        registerValidator.run();
        updatePaymentPreview();
        paymentStatusLabel.setText("Enter the transaction ID used for the payment.");
        paymentStatusLabel.setForeground(SURFACE_MUTED);
    }

    private JLabel summaryTitleLabel(String text) {
        JLabel label = new JLabel(text.toUpperCase());
        label.setForeground(SURFACE_MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return label;
    }

    private JLabel summaryValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(SURFACE_TEXT);
        label.setFont(BODY_FONT);
        return label;
    }

    private static final class PendingRegistration {
        private final String fullName;
        private final int age;
        private final String phone;
        private final String email;
        private final String password;
        private final String goal;

        private PendingRegistration(String fullName, int age, String phone, String email, String password, String goal) {
            this.fullName = fullName;
            this.age = age;
            this.phone = phone;
            this.email = email;
            this.password = password;
            this.goal = goal;
        }
    }

    private final class RoundedSplitShell extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 34;
            RoundRectangle2D base = new RoundRectangle2D.Double(10, 8, getWidth() - 20, getHeight() - 16, arc, arc);
            g2.setColor(SHELL_SHADOW);
            g2.fillRoundRect(20, 20, getWidth() - 20, getHeight() - 16, arc, arc);
            g2.setPaint(new GradientPaint(10, 8, new Color(8, 21, 45), getWidth() - 20, getHeight() - 16, new Color(12, 31, 61)));
            g2.fill(base);

            Shape leftShape = new RoundRectangle2D.Double(10, 8, 360, getHeight() - 16, arc, arc);
            Area leftArea = new Area(leftShape);
            leftArea.intersect(new Area(base));
            g2.setPaint(new GradientPaint(10, 8, HERO_PRIMARY, 330, getHeight() - 8, HERO_SECONDARY));
            g2.fill(leftArea);

            Area rightArea = new Area(base);
            rightArea.subtract(leftArea);
            Graphics2D waves = (Graphics2D) g2.create();
            waves.setClip(rightArea);
            Path2D waveOne = new Path2D.Double();
            waveOne.moveTo(getWidth() * 0.63, getHeight() * 0.12);
            waveOne.curveTo(getWidth() * 0.48, getHeight() * 0.22, getWidth() * 0.56, getHeight() * 0.56, getWidth() * 0.96, getHeight() * 0.66);
            waveOne.lineTo(getWidth(), getHeight());
            waveOne.lineTo(getWidth(), 0);
            waveOne.closePath();
            waves.setPaint(new GradientPaint((float) (getWidth() * 0.55), 0, new Color(27, 103, 182, 92),
                    getWidth(), getHeight(), new Color(97, 233, 255, 110)));
            waves.fill(waveOne);

            Path2D waveTwo = new Path2D.Double();
            waveTwo.moveTo(getWidth() * 0.69, getHeight() * 0.22);
            waveTwo.curveTo(getWidth() * 0.58, getHeight() * 0.33, getWidth() * 0.67, getHeight() * 0.63, getWidth() * 0.95, getHeight() * 0.72);
            waveTwo.lineTo(getWidth(), getHeight());
            waveTwo.lineTo(getWidth(), getHeight() * 0.1);
            waveTwo.closePath();
            waves.setPaint(new GradientPaint((float) (getWidth() * 0.7), (float) (getHeight() * 0.2), new Color(111, 245, 255, 80),
                    getWidth(), getHeight(), new Color(18, 95, 175, 44)));
            waves.fill(waveTwo);
            waves.dispose();

            for (int i = 0; i < 9; i++) {
                int x = (int) (getWidth() * 0.56);
                int y = 126 + (i * 46);
                int size = i % 2 == 0 ? 5 : 3;
                g2.setColor(new Color(89, 228, 255, 190 - (i * 14)));
                g2.fillOval(x + (i % 2 == 0 ? 0 : 14), y, size, size);
            }

            g2.setColor(new Color(205, 242, 255, 92));
            g2.draw(base);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private final class HeroPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(18, 86, new Color(91, 234, 255, 30), getWidth() - 24, getHeight() - 32, new Color(8, 30, 59, 0)));
            g2.fillOval(26, 94, 330, 330);

            Path2D bandOne = new Path2D.Double();
            bandOne.moveTo(-18, getHeight() * 0.24);
            bandOne.curveTo(92, 52, 208, 42, 302, 116);
            bandOne.lineTo(252, 176);
            bandOne.curveTo(166, 126, 98, 138, 12, 246);
            bandOne.closePath();
            g2.setColor(new Color(116, 236, 255, 34));
            g2.fill(bandOne);

            Path2D bandTwo = new Path2D.Double();
            bandTwo.moveTo(-24, getHeight() * 0.56);
            bandTwo.curveTo(82, getHeight() * 0.4, 190, getHeight() * 0.38, 330, getHeight() - 86);
            bandTwo.lineTo(238, getHeight() - 26);
            bandTwo.curveTo(124, getHeight() - 126, 66, getHeight() - 78, -14, getHeight() - 18);
            bandTwo.closePath();
            g2.setColor(new Color(10, 55, 108, 98));
            g2.fill(bandTwo);

            Path2D bandThree = new Path2D.Double();
            bandThree.moveTo(0, getHeight() * 0.68);
            bandThree.curveTo(88, getHeight() * 0.54, 206, getHeight() * 0.58, getWidth() - 16, getHeight() - 60);
            bandThree.lineTo(getWidth() - 90, getHeight() - 8);
            bandThree.curveTo(194, getHeight() - 56, 90, getHeight() - 42, 0, getHeight());
            bandThree.closePath();
            g2.setColor(new Color(114, 241, 255, 24));
            g2.fill(bandThree);

            g2.setPaint(new GradientPaint(132, 122, new Color(255, 255, 255, 62), 286, 312, new Color(255, 255, 255, 0)));
            g2.fillOval(112, 124, 208, 208);
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(new Color(212, 245, 255, 42));
            g2.drawLine(38, getHeight() - 74, getWidth() - 24, getHeight() - 74);
            g2.dispose();
        }
    }

    private static final class AvatarBadge extends JPanel {
        private AvatarBadge() {
            setOpaque(false);
            setPreferredSize(new Dimension(88, 88));
            setMaximumSize(new Dimension(88, 88));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(80, 214, 255, 34));
            g2.fillOval(8, 10, 72, 72);
            g2.setPaint(new GradientPaint(20, 12, new Color(95, 224, 255), 68, 78, new Color(15, 104, 233)));
            g2.fillOval(12, 8, 64, 64);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(34, 20, 18, 18);
            g2.drawArc(24, 37, 38, 28, 0, 180);
            g2.dispose();
        }
    }

    private final class AuroraPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Path2D wave = new Path2D.Double();
            wave.moveTo(getWidth() * 0.38, 0);
            wave.curveTo(getWidth() * 0.56, getHeight() * 0.08, getWidth() * 0.64, getHeight() * 0.22, getWidth() * 0.44, getHeight() * 0.44);
            wave.curveTo(getWidth() * 0.28, getHeight() * 0.62, getWidth() * 0.44, getHeight() * 0.82, getWidth(), getHeight() * 0.88);
            wave.lineTo(getWidth(), 0);
            wave.closePath();
            g2.setPaint(new GradientPaint((float) (getWidth() * 0.44), 0, new Color(18, 82, 142, 58),
                    getWidth(), getHeight(), new Color(80, 223, 255, 40)));
            g2.fill(wave);

            Path2D glow = new Path2D.Double();
            glow.moveTo(getWidth() * 0.62, getHeight() * 0.1);
            glow.curveTo(getWidth() * 0.5, getHeight() * 0.18, getWidth() * 0.58, getHeight() * 0.5, getWidth(), getHeight() * 0.66);
            glow.lineTo(getWidth(), getHeight());
            glow.lineTo(getWidth() * 0.8, getHeight());
            glow.curveTo(getWidth() * 0.62, getHeight() * 0.84, getWidth() * 0.54, getHeight() * 0.52, getWidth() * 0.66, getHeight() * 0.16);
            glow.closePath();
            g2.setPaint(new GradientPaint((float) (getWidth() * 0.58), (float) (getHeight() * 0.2), new Color(114, 240, 255, 36),
                    getWidth(), getHeight(), new Color(114, 240, 255, 0)));
            g2.fill(glow);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}
