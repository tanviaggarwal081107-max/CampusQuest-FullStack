package CampusQuestBackend.model;

public class TimetableEntry {
    private final String day;
    private final String subjectName;
    private final String teacherName;
    private final String startTime;
    private final String endTime;
    private final String room;

    public TimetableEntry(String day, String subjectName, String teacherName,
            String startTime, String endTime, String room) {
        this.day = day;
        this.subjectName = subjectName;
        this.teacherName = teacherName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
    }

    public String getDay() {
        return day;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getRoom() {
        return room;
    }
}
