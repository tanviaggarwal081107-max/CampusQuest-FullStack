package CampusQuestBackend.model;

public class AttendanceSummary {
    private final String subjectName;
    private final int totalClasses;
    private final int present;
    private final int absent;
    private final double percentage;

    public AttendanceSummary(String subjectName, int totalClasses,
            int present, int absent, double percentage) {
        this.subjectName = subjectName;
        this.totalClasses = totalClasses;
        this.present = present;
        this.absent = absent;
        this.percentage = percentage;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getPresent() {
        return present;
    }

    public int getAbsent() {
        return absent;
    }

    public double getPercentage() {
        return percentage;
    }
}
