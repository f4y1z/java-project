package gymmanagement.ui.screens;

import gymmanagement.model.AttendanceEntry;
import gymmanagement.model.MemberListRow;
import gymmanagement.model.MemberRecord;
import gymmanagement.model.ProgressEntry;
import gymmanagement.model.RecipeSuggestion;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.util.List;

public class MembersAdminPanel extends JPanel {
    private final GymService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<MemberListRow> rows;

    public MembersAdminPanel(GymService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JButton add = UIFactory.primaryButton("Add Member", AppColors.GREEN);
        JButton edit = UIFactory.secondaryButton("Edit");
        JButton renew = UIFactory.secondaryButton("Renew");
        JButton delete = UIFactory.secondaryButton("Delete");
        JButton view = UIFactory.secondaryButton("View");
        actions.add(add);
        actions.add(edit);
        actions.add(renew);
        actions.add(delete);
        actions.add(view);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Email", "Plan", "Trainer", "Join Date", "Expiry Date", "Days Remaining", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable();
        refreshTable();

        add.addActionListener(e -> openEditDialog(null));
        edit.addActionListener(e -> {
            MemberListRow selected = selectedRow();
            if (selected != null) {
                openEditDialog(selected);
            }
        });
        renew.addActionListener(e -> {
            MemberListRow selected = selectedRow();
            if (selected != null) {
                openRenewDialog(selected);
            }
        });
        delete.addActionListener(e -> {
            MemberListRow selected = selectedRow();
            if (selected != null && JOptionPane.showConfirmDialog(this, "Delete " + selected.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.deleteMember(selected.getMemberId());
                refreshTable();
            }
        });
        view.addActionListener(e -> {
            MemberListRow selected = selectedRow();
            if (selected != null) {
                openViewDialog(selected);
            }
        });

        add(UIFactory.pageHero(
                "Front desk",
                "Members Management",
                "Actions stay near the top while the roster remains visible for fast edits and renewals.",
                "Live Members",
                String.valueOf(rows == null ? 0 : rows.size()),
                "MB",
                AppColors.GREEN
        ), BorderLayout.NORTH);
        add(actions, BorderLayout.CENTER);
        add(UIFactory.wrapScroll(table), BorderLayout.SOUTH);
    }

    private void styleTable() {
        UIFactory.styleTable(table);
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                int days = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(String.valueOf(value));
                if (days > 15) {
                    setForeground(AppColors.GREEN);
                } else if (days > 5) {
                    setForeground(AppColors.ORANGE);
                } else {
                    setForeground(AppColors.RED);
                }
            }
        });
    }

    private void refreshTable() {
        rows = service.getMemberRows();
        tableModel.setRowCount(0);
        for (MemberListRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.getMemberId(), row.getName(), row.getPhone(), row.getEmail(), row.getPlan(), row.getTrainerAssigned(),
                    row.getJoinDate(), row.getExpiryDate(), row.getDaysRemaining(), row.getStatus()
            });
        }
    }

    private MemberListRow selectedRow() {
        int index = table.getSelectedRow();
        if (index < 0 || index >= rows.size()) {
            JOptionPane.showMessageDialog(this, "Select a member first.");
            return null;
        }
        return rows.get(index);
    }

    private void openEditDialog(MemberListRow existing) {
        JTextField fullName = UIFactory.textField();
        JTextField age = UIFactory.textField();
        JTextField gender = UIFactory.textField();
        JTextField phone = UIFactory.textField();
        JTextField email = UIFactory.textField();
        JTextField address = UIFactory.textField();
        JTextField password = UIFactory.textField();
        JComboBox<String> plan = UIFactory.comboBox(new String[]{"Monthly", "Yearly"});
        JComboBox<String> training = UIFactory.comboBox(new String[]{"Common Gym", "Personal Trainer"});
        JTextField goal = UIFactory.textField();
        JComboBox<String> trainer = UIFactory.comboBox(service.getTrainerNames().toArray(new String[0]));

        if (existing != null) {
            MemberRecord record = existing.getMemberRecord();
            fullName.setText(record.getMember().getFullName());
            age.setText(String.valueOf(record.getMember().getAge()));
            gender.setText(record.getMember().getGender());
            phone.setText(record.getMember().getPhone());
            email.setText(record.getMember().getEmail());
            address.setText(record.getMember().getAddress());
            password.setText(record.getMember().getPassword());
            plan.setSelectedItem(record.getMembership().getMembershipType());
            training.setSelectedItem(record.getMembership().getTrainingType());
            goal.setText(record.getMember().getFitnessGoal());
            trainer.setSelectedItem(existing.getTrainerAssigned());
        } else {
            gender.setText("Other");
            goal.setText("Maintenance");
        }

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(field("Full Name", fullName));
        form.add(field("Age", age));
        form.add(field("Gender", gender));
        form.add(field("Phone", phone));
        form.add(field("Email", email));
        form.add(field("Address", address));
        form.add(field("Password", password));
        form.add(field("Membership Type", plan));
        form.add(field("Training Type", training));
        form.add(field("Fitness Goal", goal));
        form.add(field("Trainer Assigned", trainer));

        int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Member" : "Edit Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            service.addOrUpdateMember(existing == null ? null : existing.getMemberId(),
                    fullName.getText().trim(),
                    Integer.parseInt(age.getText().trim()),
                    gender.getText().trim(),
                    phone.getText().trim(),
                    email.getText().trim(),
                    address.getText().trim(),
                    password.getText().trim(),
                    (String) plan.getSelectedItem(),
                    (String) training.getSelectedItem(),
                    goal.getText().trim(),
                    String.valueOf(trainer.getSelectedItem()));
            refreshTable();
        }
    }

    private void openRenewDialog(MemberListRow member) {
        JComboBox<String> plan = UIFactory.comboBox(new String[]{"Monthly", "Yearly"});
        JComboBox<String> training = UIFactory.comboBox(new String[]{"Common Gym", "Personal Trainer"});
        plan.setSelectedItem(member.getMemberRecord().getMembership().getMembershipType());
        training.setSelectedItem(member.getMemberRecord().getMembership().getTrainingType());
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setOpaque(false);
        panel.add(field("Membership Type", plan));
        panel.add(field("Training Type", training));
        int result = JOptionPane.showConfirmDialog(this, panel, "Renew Membership", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            service.renewMembership(member.getMemberId(), (String) plan.getSelectedItem(), (String) training.getSelectedItem());
            refreshTable();
        }
    }

    private void openViewDialog(MemberListRow member) {
        JDialog dialog = new JDialog(JOptionPane.getFrameForComponent(this), "Member Details - " + member.getName(), true);
        dialog.setSize(900, 620);
        dialog.setLocationRelativeTo(this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Personal Info", scrollableText(personalText(member)));
        tabs.addTab("Membership", scrollableText(membershipText(member)));
        tabs.addTab("Attendance Calendar", attendanceCalendarTab(member.getMemberId()));
        tabs.addTab("Progress", scrollableText(progressText(member.getMemberId())));
        tabs.addTab("Saved AI Recipes", scrollableText(recipesText(member.getMemberId())));

        dialog.setContentPane(tabs);
        dialog.setVisible(true);
    }

    private JScrollPane scrollableText(String text) {
        JTextArea area = UIFactory.textArea();
        area.setText(text);
        return UIFactory.wrapScroll(area);
    }

    private JPanel attendanceCalendarTab(String memberId) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(AppColors.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel grid = new JPanel(new GridLayout(0, 7, 8, 8));
        grid.setOpaque(false);
        List<AttendanceEntry> entries = service.getAttendanceForMonth(memberId, YearMonth.now());
        for (AttendanceEntry entry : entries) {
            JLabel cell = UIFactory.subtitleLabel("<html><b>" + entry.getDate().getDayOfMonth() + "</b><br/>" + entry.getStatus() + "</html>");
            cell.setOpaque(true);
            cell.setHorizontalAlignment(JLabel.CENTER);
            cell.setPreferredSize(new Dimension(100, 54));
            if ("Present".equalsIgnoreCase(entry.getStatus())) {
                cell.setBackground(new java.awt.Color(18, 70, 45));
            } else if ("Late".equalsIgnoreCase(entry.getStatus())) {
                cell.setBackground(new java.awt.Color(87, 56, 15));
            } else {
                cell.setBackground(new java.awt.Color(92, 27, 32));
            }
            cell.setForeground(AppColors.TEXT);
            cell.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            grid.add(cell);
        }
        panel.add(new JLabel("Current month attendance pattern"), BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private String personalText(MemberListRow member) {
        MemberRecord record = member.getMemberRecord();
        return "Member ID: " + member.getMemberId()
                + "\nName: " + record.getMember().getFullName()
                + "\nAge: " + record.getMember().getAge()
                + "\nGender: " + record.getMember().getGender()
                + "\nPhone: " + record.getMember().getPhone()
                + "\nEmail: " + record.getMember().getEmail()
                + "\nAddress: " + record.getMember().getAddress()
                + "\nGoal: " + record.getMember().getFitnessGoal();
    }

    private String membershipText(MemberListRow member) {
        return "Plan: " + member.getPlan()
                + "\nTrainer Assigned: " + member.getTrainerAssigned()
                + "\nJoin Date: " + member.getJoinDate()
                + "\nExpiry Date: " + member.getExpiryDate()
                + "\nDays Remaining: " + member.getDaysRemaining()
                + "\nStatus: " + member.getStatus();
    }

    private String progressText(String memberId) {
        ProgressEntry progress = service.getProgress(memberId);
        return "Weight: " + progress.getWeightKg() + " kg"
                + "\nBMI: " + progress.getBmi()
                + "\nAttendance Count: " + progress.getAttendanceCount()
                + "\nGoal Progress: " + progress.getGoalProgressPercent() + "%";
    }

    private String recipesText(String memberId) {
        List<RecipeSuggestion> recipes = service.getSavedMeals(memberId);
        if (recipes.isEmpty()) {
            return "No saved AI recipes.";
        }
        StringBuilder builder = new StringBuilder();
        for (RecipeSuggestion recipe : recipes) {
            builder.append(recipe.getMealName())
                    .append(" | ")
                    .append(recipe.getCalories())
                    .append(" cal")
                    .append("\nIngredients: ")
                    .append(String.join(", ", recipe.getIngredients()))
                    .append("\n\n");
        }
        return builder.toString().trim();
    }

    private JPanel field(String label, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setOpaque(false);
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(AppColors.TEXT);
        panel.add(jLabel, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        panel.add(Box.createVerticalStrut(8), BorderLayout.SOUTH);
        return panel;
    }
}
