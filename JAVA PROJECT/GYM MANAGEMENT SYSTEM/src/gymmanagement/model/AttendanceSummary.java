package gymmanagement.model;

public class AttendanceSummary {
    private final String memberId;
    private final String memberName;
    private final int totalDays;
    private final int presentCount;
    private final int absentCount;
    private final double attendanceRate;

    public AttendanceSummary(String memberId, String memberName, int totalDays, int presentCount, int absentCount, double attendanceRate) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.totalDays = totalDays;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.attendanceRate = attendanceRate;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public int getPresentCount() {
        return presentCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public double getAttendanceRate() {
        return attendanceRate;
    }
}
