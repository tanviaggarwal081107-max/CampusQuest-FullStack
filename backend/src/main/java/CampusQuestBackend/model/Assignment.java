package CampusQuestBackend.model;

public class Assignment {
    private final int id;
    private final String title;
    private final String subjectName;
    private final String description;
    private final String dueDate;

    public Assignment(int id, String title, String subjectName,
            String description, String dueDate) {
        this.id = id;
        this.title = title;
        this.subjectName = subjectName;
        this.description = description;
        this.dueDate = dueDate;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getDescription() {
        return description;
    }

    public String getDueDate() {
        return dueDate;
    }
}
