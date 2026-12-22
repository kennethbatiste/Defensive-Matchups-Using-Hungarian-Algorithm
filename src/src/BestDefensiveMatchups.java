import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static java.lang.IO.print;

public class BestDefensiveMatchups {

    // Class for player to hold jersey and net rating values.
    record Player(String jersey, double netRating) {}

    // Ratings = defensive rating of teamA player vs teamB player.
    record Roster(List<Player> teamA, List<Player> teamB, double[][] ratings) {}

    static Roster readRoster(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        String[] jerseys = lines.get(0).split(","); // Uses csv.
        String[] netRatings = lines.get(1).split(","); // All net ratings for teamB on line 1.

        // Adding to teamB players, starts on index 2 because jersey numbers start on the third value.
        List<Player> teamB = new ArrayList<>();
        for (int y = 2; y < jerseys.length; y++) {
            teamB.add(new Player(jerseys[y], Double.parseDouble(netRatings[y])));
        }

        // Team A.
        List<Player> teamA = new ArrayList<>();
        double[][] ratings = new double[lines.size() - 2][teamB.size()];
        for (int r = 2; r < lines.size(); r++) {
            String[] cells = lines.get(r).split(",");
            teamA.add(new Player(cells[0], Double.parseDouble(cells[1])));
            for (int c = 2; c < cells.length; c++) {
                ratings[r - 2][c - 2] = Double.parseDouble(cells[c]);
            }
        }
        return new Roster(teamA, teamB, ratings);
    }
    void main() {
        print("hi");
    }
}