package gymmanagement.ui.screens;

import gymmanagement.model.MemberRecord;
import gymmanagement.model.Membership;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MembershipPanel extends JPanel {
    public MembershipPanel(MemberRecord currentMember) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        Membership membership = currentMember.getMembership();
        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(detail("Member ID", currentMember.getMember().getMemberId()));
        grid.add(detail("Name", currentMember.getMember().getFullName()));
        grid.add(detail("Membership Type", membership.getMembershipType()));
        grid.add(detail("Training Type", membership.getTrainingType()));
        grid.add(detail("Amount Paid", "Rs " + (int) membership.getAmount()));
        grid.add(detail("Status", membership.getStatus()));
        grid.add(detail("Start Date", membership.getStartDate().toString()));
        grid.add(detail("Expiry Date", membership.getExpiryDate().toString()));

        add(UIFactory.titleLabel("Membership Details"), BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
    }

    private JPanel detail(String label, String value) {
        JPanel card = UIFactory.createCard();
        card.setLayout(new BorderLayout(0, 8));
        card.add(UIFactory.subtitleLabel(label), BorderLayout.NORTH);
        javax.swing.JLabel v = UIFactory.titleLabel(value);
        v.setForeground(AppColors.CYAN);
        card.add(v, BorderLayout.CENTER);
        return card;
    }
}
