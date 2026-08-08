package models;

public class Note {

    private final int id;
    private final int userId;
    private final String title;
    private final String body;
    private final String createdAt;
    private final String updatedAt;

    // Constructors
    public Note(int id, int userId, String title, String body, String createdAt, String updatedAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.body = body;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Note(int userId, String title, String body) {
        this(-1, userId, title, body, null, null);
    }

    // Getters
    public int getId() {
        return this.id;
    }

    public int getUserId() {
        return this.userId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getBody() {
        return this.body;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }
    
    public String getUpdatedAt() {
        return this.updatedAt;
    }

}