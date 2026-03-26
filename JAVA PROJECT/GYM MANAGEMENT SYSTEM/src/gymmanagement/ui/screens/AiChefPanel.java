package gymmanagement.ui.screens;

import gymmanagement.model.KitchenItem;
import gymmanagement.model.MemberRecord;
import gymmanagement.model.RecipeSuggestion;
import gymmanagement.service.GymService;
import gymmanagement.ui.AppColors;
import gymmanagement.ui.UIFactory;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class AiChefPanel extends JPanel {
    public AiChefPanel(MemberRecord currentMember, GymService service) {
        setLayout(new BorderLayout(16, 16));
        setBackground(AppColors.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel left = UIFactory.createCard();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(340, 0));
        left.add(UIFactory.titleLabel("AI Chef"));
        left.add(UIFactory.subtitleLabel("Select a meal slot, available ingredients, and your goal for a realistic gym-friendly recipe."));

        JComboBox<String> planType = UIFactory.comboBox(new String[]{"Breakfast", "Lunch", "Snacks", "Dinner"});
        JComboBox<String> goalBox = UIFactory.comboBox(new String[]{"Weight Loss", "Muscle Gain", "Maintenance", "Strength", "Fat Loss"});
        goalBox.setSelectedItem(currentMember.getMember().getFitnessGoal());
        left.add(planType);
        left.add(goalBox);

        JPanel itemsPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        itemsPanel.setOpaque(false);
        List<JCheckBox> checkBoxes = new ArrayList<>();
        List<KitchenItem> items = service.getKitchenItems();
        for (KitchenItem item : items) {
            JCheckBox box = new JCheckBox(item.getName() + " (" + item.getCategory() + ")");
            box.setOpaque(false);
            box.setForeground(AppColors.TEXT);
            box.setBackground(AppColors.PANEL);
            box.setIconTextGap(10);
            box.setFocusPainted(false);
            box.setFont(UIManager.getFont("Label.font"));
            checkBoxes.add(box);
            itemsPanel.add(box);
        }

        javax.swing.JButton generate = UIFactory.primaryButton("Generate Recipe", AppColors.GREEN);
        javax.swing.JButton save = UIFactory.secondaryButton("Save to My Meal Plan");
        JScrollPane itemsScroll = UIFactory.wrapScroll(itemsPanel);
        itemsScroll.getViewport().setBackground(AppColors.PANEL);
        left.add(itemsScroll);
        left.add(generate);
        left.add(save);

        JPanel right = UIFactory.createCard();
        right.setLayout(new BorderLayout(0, 12));
        right.add(UIFactory.titleLabel("Recipe Output"), BorderLayout.NORTH);
        javax.swing.JTextArea output = UIFactory.textArea();
        JScrollPane outputScroll = UIFactory.wrapScroll(output);
        outputScroll.getViewport().setBackground(AppColors.PANEL_ALT);
        right.add(outputScroll, BorderLayout.CENTER);

        final RecipeSuggestion[] latest = {null};
        generate.addActionListener(e -> {
            List<KitchenItem> selected = new ArrayList<>();
            for (int i = 0; i < checkBoxes.size(); i++) {
                if (checkBoxes.get(i).isSelected()) {
                    selected.add(items.get(i));
                }
            }
            RecipeSuggestion recipe = service.generateRecipe((String) planType.getSelectedItem(), (String) goalBox.getSelectedItem(), selected);
            latest[0] = recipe;
            if (recipe == null) {
                output.setText("Select at least one kitchen item.");
                return;
            }
            output.setText("AI Chef Suggestion: " + recipe.getMealName()
                    + "\nMeal Slot: " + planType.getSelectedItem()
                    + "\nGoal: " + goalBox.getSelectedItem()
                    + "\n\nPortioned Ingredients:\n- " + String.join("\n- ", recipe.getIngredients())
                    + "\n\nEstimated Nutrition:"
                    + "\nCalories: " + recipe.getCalories()
                    + "\nProtein: " + recipe.getProtein() + "g"
                    + "\nCarbs: " + recipe.getCarbs() + "g"
                    + "\nFats: " + recipe.getFats() + "g"
                    + "\n\nCooking Steps:\n- " + String.join("\n- ", recipe.getSteps()));
        });
        save.addActionListener(e -> {
            if (latest[0] == null) {
                output.setText("Generate a recipe first, then save it.");
                return;
            }
            service.saveGeneratedMeal(currentMember.getMember().getMemberId(), latest[0]);
            output.append("\n\nSaved to My Meal Plan.");
        });

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }
}
