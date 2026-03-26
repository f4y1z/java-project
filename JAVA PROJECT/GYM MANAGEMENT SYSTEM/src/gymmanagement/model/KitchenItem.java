package gymmanagement.model;

public class KitchenItem {
    private final String name;
    private final String category;
    private final int caloriesPer100g;
    private final int protein;
    private final int carbs;
    private final int fats;

    public KitchenItem(String name, String category, int caloriesPer100g, int protein, int carbs, int fats) {
        this.name = name;
        this.category = category;
        this.caloriesPer100g = caloriesPer100g;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getCaloriesPer100g() {
        return caloriesPer100g;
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
