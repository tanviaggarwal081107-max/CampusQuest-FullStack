package CampusQuestBackend.model;

public class Subject {
    private final int id;
    private final String name;
    private final String code;
    private final int semester;

    public Subject(int id, String name, String code, int semester) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.semester = semester;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getSemester() {
        return semester;
    }
}
