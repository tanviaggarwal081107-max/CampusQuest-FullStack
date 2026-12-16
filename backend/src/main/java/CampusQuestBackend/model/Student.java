package CampusQuestBackend.model;

public class Student {
    private final String department;
    private final int yearOfStudy;
    private final int semester;
    private final String skills;

    public Student(String department, int yearOfStudy, int semester,
            String skills) {
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.skills = skills;
    }

    public String getDepartment() {
        return department;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public int getSemester() {
        return semester;
    }

    public String getSkills() {
        return skills;
    }
}
