package CampusQuestBackend.model;

public class LeaderboardEntry {
    private final int studentId;
    private final String studentName;
    private final int totalXp;
    private final int totalKarma;

    public LeaderboardEntry(int studentId, String studentName,
            int totalXp, int totalKarma) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.totalXp = totalXp;
        this.totalKarma = totalKarma;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getTotalXp() {
        return totalXp;
    }

    public int getTotalKarma() {
        return totalKarma;
    }
}
