package gymmanagement.ui.screens;

import gymmanagement.model.MemberRecord;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class ProfilePanel extends JPanel {
    public ProfilePanel(MemberRecord currentMember) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(tile("Full Name", currentMember.getMember().getFullName()));
        grid.add(tile("Email", currentMember.getMember().getEmail()));
        grid.add(tile("Phone", currentMember.getMember().getPhone()));
        grid.add(tile("Address", currentMember.getMember().getAddress()));
        grid.add(tile("Gender", currentMember.getMember().getGender()));
        grid.add(tile("Goal", currentMember.getMember().getFitnessGoal()));

        add(UIFactory.pageHero(
                "Identity board",
                "Member Profile",
                "Profile data now reads like short dashboard tiles instead of a flat detail list.",
                "Goal",
                currentMember.getMember().getFitnessGoal(),
                "ID",
                AppColors.ORANGE
        ), BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
    }

    private JPanel tile(String label, String value) {
        JPanel panel = UIFactory.createCard();
        panel.setLayout(new BorderLayout(0, 8));
        panel.add(UIFactory.subtitleLabel(label), BorderLayout.NORTH);
        javax.swing.JLabel v = UIFactory.titleLabel(value);
        v.setForeground(AppColors.ORANGE);
        panel.add(v, BorderLayout.CENTER);
        return panel;
    }
}
