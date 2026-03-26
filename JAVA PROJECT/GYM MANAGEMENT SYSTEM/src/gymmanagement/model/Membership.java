package gymmanagement.model;

import java.time.LocalDate;

public class Membership {
    private final String membershipType;
    private final String trainingType;
    private final double amount;
    private final LocalDate startDate;
    private final LocalDate expiryDate;
    private final String status;

    public Membership(String membershipType, String trainingType, double amount, LocalDate startDate, LocalDate expiryDate, String status) {
        this.membershipType = membershipType;
        this.trainingType = trainingType;
        this.amount = amount;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public String getMembershipType() {
        return membershipType;
    }

    public String getTrainingType() {
        return trainingType;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public String getStatus() {
        return status;
    }
}
