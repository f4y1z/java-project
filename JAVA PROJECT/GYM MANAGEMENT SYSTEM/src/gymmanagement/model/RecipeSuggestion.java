package gymmanagement.model;

import java.util.List;

public class RecipeSuggestion {
    private final String mealName;
    private final List<String> ingredients;
    private final List<String> steps;
    private final int calories;
    private final int protein;
    private final int carbs;
    private final int fats;

    public RecipeSuggestion(String mealName, List<String> ingredients, List<String> steps, int calories, int protein, int carbs, int fats) {
        this.mealName = mealName;
        this.ingredients = ingredients;
        this.steps = steps;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }

    public String getMealName() {
        return mealName;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }

    public int getCalories() {
        return calories;
    }

    public int getProtein() {
        return protein;
    }

    public int getCarbs() {
        return carbs;
    }

    public int getFats() {
        return fats;
    }
}
