package gymmanagement.model;

import java.time.LocalDate;

public class PaymentRecord {
    private final String paymentId;
    private final String memberId;
    private final String memberName;
    private final String membershipType;
    private final String trainingType;
    private final double amount;
    private final LocalDate paymentDate;
    private final String paymentMethod;
    private final String status;

    public PaymentRecord(String paymentId, String memberId, String memberName, String membershipType, String trainingType,
                         double amount, LocalDate paymentDate, String paymentMethod, String status) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.membershipType = membershipType;
        this.trainingType = trainingType;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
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

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getStatus() {
        return status;
    }
}
