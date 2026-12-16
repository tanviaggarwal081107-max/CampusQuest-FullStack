package CampusQuestBackend.model;

public class Quest {
    private final int id;
    private final String title;
    private final String description;
    private final String category;
    private final int xpReward;
    private final int karmaReward;
    private final String status;

    public Quest(int id, String title, String description, String category,
            int xpReward, int karmaReward, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.xpReward = xpReward;
        this.karmaReward = karmaReward;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public int getXpReward() {
        return xpReward;
    }

    public int getKarmaReward() {
        return karmaReward;
    }

    public String getStatus() {
        return status;
    }
}
