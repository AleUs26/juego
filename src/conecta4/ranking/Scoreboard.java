package conecta4.ranking;

import java.util.ArrayList;
import java.util.List;

/** Guarda estadísticas de la sesión y las ordena usando Merge Sort. */
public class Scoreboard {
    private final List<PlayerScore> players = new ArrayList<>();

    public void recordWin(String winnerName, String loserName) {
        getOrCreate(winnerName).addWin();
        getOrCreate(loserName).addLoss();
    }

    public void recordDraw(String firstName, String secondName) {
        getOrCreate(firstName).addDraw();
        getOrCreate(secondName).addDraw();
    }

    public List<PlayerScore> getSortedRanking() {
        return mergeSort(new ArrayList<>(players));
    }

    private PlayerScore getOrCreate(String name) {
        for (PlayerScore player : players) {
            if (player.getName().equalsIgnoreCase(name)) return player;
        }
        PlayerScore player = new PlayerScore(name);
        players.add(player);
        return player;
    }

    /** Merge Sort recursivo: divide la lista y luego combina las mitades ordenadas. */
    private List<PlayerScore> mergeSort(List<PlayerScore> list) {
        if (list.size() <= 1) return list;

        int middle = list.size() / 2;
        List<PlayerScore> left = mergeSort(new ArrayList<>(list.subList(0, middle)));
        List<PlayerScore> right = mergeSort(new ArrayList<>(list.subList(middle, list.size())));
        return merge(left, right);
    }

    private List<PlayerScore> merge(List<PlayerScore> left, List<PlayerScore> right) {
        List<PlayerScore> result = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            if (comesBefore(left.get(i), right.get(j))) result.add(left.get(i++));
            else result.add(right.get(j++));
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    private boolean comesBefore(PlayerScore first, PlayerScore second) {
        if (first.getPoints() != second.getPoints()) {
            return first.getPoints() > second.getPoints();
        }
        if (first.getWins() != second.getWins()) {
            return first.getWins() > second.getWins();
        }
        return first.getName().compareToIgnoreCase(second.getName()) <= 0;
    }
}
