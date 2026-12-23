import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static java.lang.IO.print;

public class BestDefensiveMatchups {

    // Class for player to hold jersey and net rating values.
    record Player(String jersey, double netRating) {}

    // Ratings = defensive rating of teamA player vs teamB player.
    record Roster(List<Player> teamA, List<Player> teamB, double[][] ratings) {}

    public static void main(String[] args) throws IOException {
        Roster roster = readRoster(Path.of("roster.csv"));
        List<Player> teamA = roster.teamA();
        List<Player> teamB = roster.teamB();
        Scanner in = new Scanner(System.in);

        System.out.println("1. Use the best lineups");
        System.out.println("2. Create your own lineup");
        System.out.print("Option: ");
        int option = in.nextInt();
        System.out.print("Enter team size (at least 5): ");
        int teamSize = in.nextInt();

        int[] a, b;  // positions of the selected players in each team's list
        if (option == 1) {
            a = bestLineup(teamA, teamSize);
            b = bestLineup(teamB, teamSize);
        } else {
            a = choosePlayers(in, "Team A (defending)", teamA, teamSize);
            b = choosePlayers(in, "Team B (being defended)", teamB, teamSize);
        }

        // Build the edges between only the selected players,
        // uses the integers for the indexes of players in a and b to get the
        // value from the whole ratings matrix.
        double[][] defensiveRating = new double[teamSize][teamSize];
        for (int i = 0; i < teamSize; i++) {
            for (int j = 0; j < teamSize; j++) {
                defensiveRating[i][j] = roster.ratings()[a[i]][b[j]];
            }
        }
        // contains the index of the players on teamB that the selected
        // players should defend.
        int[] matchUps = hungarian(defensiveRating);

        System.out.println("\nBest defensive matchup");
        double total = 0;
        for (int i = 0; i < teamSize; i++) {
            double rating = defensiveRating[i][matchUps[i]];
            total += rating;
            System.out.printf("  %s defends %s: %.1f%n",
                    teamA.get(a[i]).jersey(), teamB.get(b[matchUps[i]]).jersey(), rating);
        }
    }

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

    /*
    Methods to choose players.
     */

    static int[] bestLineup(List<Player> team, int lineupSize) {
        List<Player> sorted = new ArrayList<>(team);
        sorted.sort((p, q) -> Double.compare(q.netRating(), p.netRating()));  // highest to lowest

        int[] lineup = new int[lineupSize];
        for (int i = 0; i < lineupSize; i++) lineup[i] = team.indexOf(sorted.get(i));
        return lineup;
    }

    static int[] choosePlayers(Scanner input, String message, List<Player> team, int lineupSize) {
        System.out.println("\n" + message);
        for (int i = 0; i < team.size(); i++) {
            System.out.printf("  %d. %s ",
                    i + 1, team.get(i).jersey());
        }
        System.out.print("Choose " + lineupSize + " roster numbers (not the jersey number) separated by spaces: ");
        int[] lineup = new int[lineupSize];
        for (int i = 0; i < lineupSize; i++) lineup[i] = input.nextInt() - 1;
        return lineup;
    }
    static int[] hungarian(double[][] defensiveEdges) {
        int n = defensiveEdges.length;
        // use 0 as a place holder index
        double[] rowPotential = new double[n + 1];
        double[] colPotential = new double[n + 1];
        int[] rowOf = new int[n + 1];  // which row each column is matched to

        for (int i = 1; i <= n; i++) {  // add one defender at a time
            double[] slack = new double[n + 1];
            Arrays.fill(slack, Double.POSITIVE_INFINITY);
            int[] previous = new int[n + 1];
            boolean[] visited = new boolean[n + 1];
            rowOf[0] = i;
            int col = 0;

            // find smallest rating for unmatched offenseive platers
            while (rowOf[col] != 0) {
                visited[col] = true;
                int row = rowOf[col];
                int next = 0;
                double delta = Double.POSITIVE_INFINITY; //needs to start bigger than any rating
                for (int j = 1; j <= n; j++) { //check what unassigned matchup is the smallest
                    if (visited[j]) continue;
                    double reduced = defensiveEdges[row - 1][j - 1] - rowPotential[row] - colPotential[j];
                    if (reduced < slack[j]) {
                        slack[j] = reduced;
                        previous[j] = col; //previous keeps the path of the samllest slack
                    }
                    if (slack[j] < delta) {
                        delta = slack[j];
                        next = j;
                    }
                }

                // update slack and potentials for each col
                for (int j = 0; j <= n; j++) {
                    if (visited[j]) {
                        rowPotential[rowOf[j]] += delta;
                        colPotential[j] -= delta;
                    } else {
                        slack[j] -= delta;
                    }
                }
                col = next;
            }

            // switch out defenders based on previous, once we added the last defender it will move from column 0 so
            // the loop will end at that point.
            while (col != 0) {
                rowOf[col] = rowOf[previous[col]];
                col = previous[col];
            }
        }
        int[] bestMatchUps = new int[n];
        for (int j = 1; j <= n; j++) bestMatchUps[rowOf[j] - 1] = j - 1;
        return bestMatchUps;
    }

}
