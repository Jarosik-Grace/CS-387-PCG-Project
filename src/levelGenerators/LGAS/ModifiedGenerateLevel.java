package levelGenerators.LGAS;

import engine.core.MarioGame;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;
import engine.helper.GameStatus;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * ModifiedGenerateLevel (Person 4): testing and evaluation script.
 *
 * Generates 100 levels with our generator (MarkovModel + LevelGenerator + LevelSanitizer),
 * lets Robin Baumgarten's A* agent play each one, and logs:
 *   - completion rate:  % of the 100 levels the agent finished
 *   - average jumps:    how many times Mario jumped per level
 *   - enemy density:    enemies per column of the level, averaged over the 100 levels
 *
 * Run from the main project folder:
 *   javac -d build $(find src -name "*.java")
 *   java -cp build levelGenerators.LGAS.ModifiedGenerateLevel
 *
 * The results are printed and also saved to results/eval_log.txt
 */
public class ModifiedGenerateLevel {

    static final int NUM_LEVELS = 100;
    static final int LEVEL_WIDTH = 150;   // same as the framework's GenerateLevel.java
    static final int TIMER_SECONDS = 20;  // same as the framework's GenerateLevel.java
    static final long FIRST_SEED = 387;   // fixed seeds, so every run tests the same 100 levels

    // Enemy symbols from levels/README.md, plus 'R' (winged red koopa) which the original levels also use
    static final String ENEMY_TILES = "yYEgGkKrR";

    public static void main(String[] args) throws IOException {
        int completed = 0;
        int totalJumps = 0;
        double totalEnemyDensity = 0;
        List<String> log = new ArrayList<>();

        for (int i = 1; i <= NUM_LEVELS; i++) {
            // 1. Generate a level (Person 1 + Person 2), then clean it (Person 3)
            LevelGenerator generator = new LevelGenerator(FIRST_SEED + i);
            String level = generator.getGeneratedLevel(new MarioLevelModel(LEVEL_WIDTH, 16), new MarioTimer(5 * 60 * 60 * 1000));
            level = LevelSanitizer.sanitize(level);

            // 2. Let the A* agent play it (0 = start as small Mario, false = no game window)
            MarioGame game = new MarioGame();
            MarioResult result = game.runGame(new agents.robinBaumgarten.Agent(), level, TIMER_SECONDS, 0, false);

            // 3. Record the three numbers
            boolean finished = result.getGameStatus() == GameStatus.WIN;
            int jumps = result.getNumJumps();
            double enemyDensity = (double) countEnemies(level) / LEVEL_WIDTH;

            if (finished) {
                completed++;
            }
            totalJumps += jumps;
            totalEnemyDensity += enemyDensity;

            String line = "Level " + i + ": " + result.getGameStatus()
                    + ", jumps = " + jumps
                    + ", enemy density = " + String.format("%.3f", enemyDensity);
            System.out.println(line);
            log.add(line);
        }

        // Averages over all 100 levels
        log.add("");
        log.add("Completion rate: " + completed + "/" + NUM_LEVELS + " = "
                + String.format("%.1f", 100.0 * completed / NUM_LEVELS) + "%");
        log.add("Average jumps per level: " + String.format("%.1f", (double) totalJumps / NUM_LEVELS));
        log.add("Average enemy density: " + String.format("%.3f", totalEnemyDensity / NUM_LEVELS)
                + " enemies per column");

        System.out.println();
        for (int i = log.size() - 3; i < log.size(); i++) {
            System.out.println(log.get(i));
        }

        new File("results").mkdirs();
        Files.write(Paths.get("results/eval_log.txt"), log);
        System.out.println("Saved to results/eval_log.txt");

        System.exit(0); // make sure the game engine fully closes
    }

    /** Counts the enemy symbols in the level text. */
    static int countEnemies(String level) {
        int count = 0;
        for (char tile : level.toCharArray()) {
            if (ENEMY_TILES.indexOf(tile) >= 0) {
                count++;
            }
        }
        return count;
    }
}
