package gymmanagement.model;

public class TrainerProfile {
    private final String name;
    private final String specialization;
    private final String availability;
    private final int experienceYears;
    private final String bio;

    public TrainerProfile(String name, String specialization, String availability, int experienceYears, String bio) {
        this.name = name;
        this.specialization = specialization;
        this.availability = availability;
        this.experienceYears = experienceYears;
        this.bio = bio;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getAvailability() {
        return availability;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public String getBio() {
        return bio;
    }
}
