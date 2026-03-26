package gymmanagement.model;

public class RevenueMonth {
    private final String monthLabel;
    private final double amount;

    public RevenueMonth(String monthLabel, double amount) {
        this.monthLabel = monthLabel;
        this.amount = amount;
    }

    public String getMonthLabel() {
        return monthLabel;
    }

    public double getAmount() {
        return amount;
    }
}
