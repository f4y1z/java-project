package gymmanagement.model;

public class WorkoutPlan {
    private final String dayName;
    private final String focusArea;
    private final String exercises;
    private final String setsReps;
    private final String restTime;

    public WorkoutPlan(String dayName, String focusArea, String exercises, String setsReps, String restTime) {
        this.dayName = dayName;
        this.focusArea = focusArea;
        this.exercises = exercises;
        this.setsReps = setsReps;
        this.restTime = restTime;
    }

    public String getDayName() {
        return dayName;
    }

    public String getFocusArea() {
        return focusArea;
    }

    public String getExercises() {
        return exercises;
    }

    public String getSetsReps() {
        return setsReps;
    }

    public String getRestTime() {
        return restTime;
    }
}
