package gymmanagement.model;

public class DietMeal {
    private final String goal;
    private final String mealType;
    private final String mealName;
    private final int calories;
    private final int protein;
    private final int carbs;
    private final int fats;
    private final String notes;

    public DietMeal(String goal, String mealType, String mealName, int calories, int protein, int carbs, int fats, String notes) {
        this.goal = goal;
        this.mealType = mealType;
        this.mealName = mealName;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
        this.notes = notes;
    }

    public String getGoal() {
        return goal;
    }

    public String getMealType() {
        return mealType;
    }

    public String getMealName() {
        return mealName;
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

    public String getNotes() {
        return notes;
    }
}
