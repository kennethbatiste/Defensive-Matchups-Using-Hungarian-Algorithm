Author: Kenneth Batiste

This program uses the Hungarian algorithm to calculate the best defensive matchups between two teams. The defensive rating of a player one team A against another player on team B is a value given by the roster file. The smaller a value the better the player on team A is at defending the player on team B. The best matchup is the one that minimizes total defensive rating even if a player is not on their best matchup.

How to run the program:

First the program must have a .csv file in the same folder named "roster". Then, while in the same folder as the BestDefensiveMatchups.java class run:

"java BestDefensiveMatchups.java"

This will then prompt the user to choose between using the best lineup (highest average rating) or to choose the players using their roster number. They will then select the lineup size with a minimum of 5, and finally select the players to be compared. The data only contains defensive ratings for the players on team A for defending each player on team B. 

This will return the lineup that has the lowest net defensive rating.

The project contains two test rosters, one with only 5 players on each team, and one with 10 players on each team. The code can be changed to use either file, but it is easy to verify the program chose the best matchups with the default "roster.csv". In the file "big_roster.csv" the player jersey numbers are not ordered like the default so it will be harder to see if the matchup is correct.

With larger roster sizes this will be more efficient than brute force O(n^3).

Note: There is no error catching so if you choose a lineup size larger than five for the default roster file, or larger than the team size in either file it will cause the program to crash.
