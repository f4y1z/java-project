package gymmanagement.model;

public class ProgressEntry {
    private final double weightKg;
    private final double bmi;
    private final int attendanceCount;
    private final int goalProgressPercent;

    public ProgressEntry(double weightKg, double bmi, int attendanceCount, int goalProgressPercent) {
        this.weightKg = weightKg;
        this.bmi = bmi;
        this.attendanceCount = attendanceCount;
        this.goalProgressPercent = goalProgressPercent;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getBmi() {
        return bmi;
    }

    public int getAttendanceCount() {
        return attendanceCount;
    }

    public int getGoalProgressPercent() {
        return goalProgressPercent;
    }
}
