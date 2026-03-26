package gymmanagement.model;

public class Member {
    private final String memberId;
    private final String fullName;
    private final int age;
    private final String gender;
    private final String phone;
    private final String email;
    private final String address;
    private final String password;
    private final String fitnessGoal;

    public Member(String memberId, String fullName, int age, String gender, String phone, String email, String address, String password, String fitnessGoal) {
        this.memberId = memberId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.password = password;
        this.fitnessGoal = fitnessGoal;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getPassword() {
        return password;
    }

    public String getFitnessGoal() {
        return fitnessGoal;
    }
}
