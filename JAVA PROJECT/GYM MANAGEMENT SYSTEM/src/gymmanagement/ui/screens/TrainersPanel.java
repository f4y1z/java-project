package gymmanagement.ui.screens;

import gymmanagement.model.MemberRecord;
import gymmanagement.model.TrainerProfile;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class TrainersPanel extends JPanel {
    public TrainersPanel(MemberRecord currentMember, GymService service) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        String coachMode = "Personal Trainer".equalsIgnoreCase(currentMember.getMembership().getTrainingType())
                ? "Personal coach access"
                : "Shared trainer support";

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        for (TrainerProfile trainer : service.getTrainers()) {
            JPanel card = UIFactory.createCard();
            card.setLayout(new BorderLayout(0, 10));
            card.add(UIFactory.titleLabel(trainer.getName()), BorderLayout.NORTH);
            javax.swing.JTextArea area = UIFactory.textArea();
            area.setText("Specialization: " + trainer.getSpecialization()
                    + "\nAvailability: " + trainer.getAvailability()
                    + "\nExperience: " + trainer.getExperienceYears() + " years"
                    + "\n\n" + trainer.getBio());
            card.add(area, BorderLayout.CENTER);
            if ("Personal Trainer".equalsIgnoreCase(currentMember.getMembership().getTrainingType())) {
                card.add(UIFactory.subtitleLabel("Eligible for personal trainer assignment"), BorderLayout.SOUTH);
            }
            grid.add(card);
        }

        add(UIFactory.pageHero(
                "Coach deck",
                "Trainer Profiles",
                "Simple trainer cards with specialization and availability kept easy to scan.",
                "Mode",
                coachMode,
                "TR",
                AppColors.CYAN
        ), BorderLayout.NORTH);
        add(UIFactory.wrapScroll(grid), BorderLayout.CENTER);
    }
}
