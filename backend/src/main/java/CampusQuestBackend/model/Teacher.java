package CampusQuestBackend.model;

import java.util.List;

public class Teacher {
    private final String department;
    private final String designation;
    private final List<Integer> subjectIds;

    public Teacher(String department, String designation, List<Integer> subjectIds) {
        this.department = department;
        this.designation = designation;
        this.subjectIds = List.copyOf(subjectIds);
    }

    public String getDepartment() {
        return department;
    }

    public String getDesignation() {
        return designation;
    }

    public List<Integer> getSubjectIds() {
        return subjectIds;
    }
}
