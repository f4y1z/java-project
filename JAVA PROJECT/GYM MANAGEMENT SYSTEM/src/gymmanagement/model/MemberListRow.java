package gymmanagement.model;

import java.time.LocalDate;

public class MemberListRow {
    private final MemberRecord memberRecord;
    private final String trainerAssigned;
    private final long daysRemaining;

    public MemberListRow(MemberRecord memberRecord, String trainerAssigned, long daysRemaining) {
        this.memberRecord = memberRecord;
        this.trainerAssigned = trainerAssigned;
        this.daysRemaining = daysRemaining;
    }

    public MemberRecord getMemberRecord() {
        return memberRecord;
    }

    public String getTrainerAssigned() {
        return trainerAssigned;
    }

    public long getDaysRemaining() {
        return daysRemaining;
    }

    public String getMemberId() {
        return memberRecord.getMember().getMemberId();
    }

    public String getName() {
        return memberRecord.getMember().getFullName();
    }

    public String getPhone() {
        return memberRecord.getMember().getPhone();
    }

    public String getEmail() {
        return memberRecord.getMember().getEmail();
    }

    public String getPlan() {
        return memberRecord.getMembership().getMembershipType() + " / " + memberRecord.getMembership().getTrainingType();
    }

    public LocalDate getJoinDate() {
        return memberRecord.getMembership().getStartDate();
    }

    public LocalDate getExpiryDate() {
        return memberRecord.getMembership().getExpiryDate();
    }

    public String getStatus() {
        return memberRecord.getMembership().getStatus();
    }
}
