import java.io.Serializable;
public class BoardGame implements Serializable {
    private int id;
    private String name;
    private String category;
    private int minPlayers;
    private int maxPlayers;
    private String difficulty;
    private boolean available;

    public BoardGame(int id, String name, String category,
                     int minPlayers, int maxPlayers, String difficulty) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.difficulty = difficulty;
        this.available = true;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getMinPlayers() { return minPlayers; }
    public int getMaxPlayers() { return maxPlayers; }
    public String getDifficulty() { return difficulty; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public void displayInfo() {
        System.out.println("Game ID: " + id + " | Name: " + name
                + " | Category: " + category
                + " | Players: " + minPlayers + "-" + maxPlayers
                + " | Difficulty: " + difficulty
                + " | Status: " + (available ? "Available" : "Unavailable"));
    }
}
