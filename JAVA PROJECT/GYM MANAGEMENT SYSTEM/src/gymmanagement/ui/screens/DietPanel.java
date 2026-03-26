package gymmanagement.ui.screens;

import gymmanagement.model.DietMeal;
import gymmanagement.model.MemberRecord;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class DietPanel extends JPanel {
    private final JPanel mealsPanel = new JPanel(new GridLayout(0, 2, 16, 16));
    private final GymService service;

    public DietPanel(MemberRecord currentMember, GymService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        mealsPanel.setOpaque(false);

        JPanel header = UIFactory.createCard();
        header.setLayout(new BorderLayout(16, 0));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = UIFactory.titleLabel("Diet Plan");
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(6));
        JLabel goalValue = UIFactory.subtitleLabel(currentMember.getMember().getFitnessGoal());
        goalValue.setForeground(AppColors.GREEN);
        goalValue.setFont(new Font("Trebuchet MS", Font.BOLD, 14));
        titleBlock.add(goalValue);

        JComboBox<String> goals = UIFactory.comboBox(service.getGoals().toArray(new String[0]));
        goals.setSelectedItem(currentMember.getMember().getFitnessGoal());
        goals.setPreferredSize(new Dimension(220, 38));

        JPanel selectorWrap = new JPanel(new BorderLayout());
        selectorWrap.setOpaque(false);
        selectorWrap.add(goals, BorderLayout.NORTH);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(selectorWrap, BorderLayout.EAST);

        goals.addActionListener(e -> refresh((String) goals.getSelectedItem()));
        refresh((String) goals.getSelectedItem());

        add(header, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(mealsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AppColors.BG);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void refresh(String goal) {
        mealsPanel.removeAll();
        List<DietMeal> meals = service.getDietMealsForGoal(goal);
        for (DietMeal meal : meals) {
            JPanel card = UIFactory.createCard();
            card.setLayout(new BorderLayout(0, 12));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
            ));
            card.setPreferredSize(new Dimension(0, 220));

            JPanel top = new JPanel();
            top.setOpaque(false);
            top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
            JLabel mealType = UIFactory.subtitleLabel(meal.getMealType().toUpperCase());
            mealType.setForeground(AppColors.GREEN);
            top.add(mealType);
            top.add(Box.createVerticalStrut(4));
            top.add(UIFactory.titleLabel(meal.getMealName()));

            JPanel nutrition = new JPanel(new GridLayout(2, 2, 10, 10));
            nutrition.setOpaque(false);
            nutrition.add(nutritionCell("Calories", String.valueOf(meal.getCalories())));
            nutrition.add(nutritionCell("Protein", meal.getProtein() + "g"));
            nutrition.add(nutritionCell("Carbs", meal.getCarbs() + "g"));
            nutrition.add(nutritionCell("Fats", meal.getFats() + "g"));

            JTextArea notes = UIFactory.textArea();
            notes.setText(meal.getNotes());
            notes.setRows(2);
            notes.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));

            JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
            actions.setOpaque(false);
            JButton viewRecipe = UIFactory.secondaryButton("View Recipe");
            JButton addToPlan = UIFactory.primaryButton("Add to Plan", AppColors.GREEN);
            actions.add(viewRecipe);
            actions.add(addToPlan);

            JPanel center = new JPanel(new BorderLayout(0, 10));
            center.setOpaque(false);
            center.add(nutrition, BorderLayout.NORTH);
            center.add(notes, BorderLayout.CENTER);

            card.add(top, BorderLayout.NORTH);
            card.add(center, BorderLayout.CENTER);
            card.add(actions, BorderLayout.SOUTH);
            mealsPanel.add(card);
        }
        mealsPanel.revalidate();
        mealsPanel.repaint();
    }

    private JPanel nutritionCell(String label, String value) {
        JPanel cell = new JPanel(new BorderLayout(0, 4));
        cell.setOpaque(true);
        cell.setBackground(AppColors.PANEL_ALT);
        cell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel heading = UIFactory.subtitleLabel(label);
        JLabel text = UIFactory.titleLabel(value);
        text.setFont(text.getFont().deriveFont(Font.BOLD, 18f));
        cell.add(heading, BorderLayout.NORTH);
        cell.add(text, BorderLayout.CENTER);
        return cell;
    }
}
