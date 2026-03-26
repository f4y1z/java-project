package gymmanagement.model;

public class EquipmentItem {
    private final String equipmentId;
    private final String name;
    private final String category;
    private final int quantityAvailable;
    private final String conditionLabel;

    public EquipmentItem(String equipmentId, String name, String category, int quantityAvailable, String conditionLabel) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.quantityAvailable = quantityAvailable;
        this.conditionLabel = conditionLabel;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public String getConditionLabel() {
        return conditionLabel;
    }
}
