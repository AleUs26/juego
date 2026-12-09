package conecta4.ranking;

public class PlayerScore {
    private final String name;
    private int wins;
    private int losses;
    private int draws;

    public PlayerScore(String name) { this.name = name; }

    public String getName() { return name; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getDraws() { return draws; }
    public int getPoints() { return wins * 3 + draws; }

    public void addWin() { wins++; }
    public void addLoss() { losses++; }
    public void addDraw() { draws++; }
}
