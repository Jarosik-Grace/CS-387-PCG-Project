package levelGenerators.LGAS;

import engine.core.MarioGame;
import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class LGASGenerateLevel {
    private static final int LEVEL_WIDTH = 150;
    private static final int LEVEL_HEIGHT = 16;
    private static final int LEVELS = 20;
    private static final Path OUTPUT_DIR = Paths.get("./levels/LGAS/");

    public static void printResults(MarioResult result) {
        System.out.println("****************************************************************");
        System.out.println("Game Status: " + result.getGameStatus().toString() +
                " Percentage Completion: " + result.getCompletionPercentage());
        System.out.println("Lives: " + result.getCurrentLives() + " Coins: " + result.getCurrentCoins() +
                " Remaining Time: " + (int) Math.ceil(result.getRemainingTime() / 1000f));
        System.out.println("Mario State: " + result.getMarioMode() +
                " (Mushrooms: " + result.getNumCollectedMushrooms() + " Fire Flowers: " + result.getNumCollectedFireflower() + ")");
        System.out.println("Total Kills: " + result.getKillsTotal() + " (Stomps: " + result.getKillsByStomp() +
                " Fireballs: " + result.getKillsByFire() + " Shells: " + result.getKillsByShell() +
                " Falls: " + result.getKillsByFall() + ")");
        System.out.println("Bricks: " + result.getNumDestroyedBricks() + " Jumps: " + result.getNumJumps() +
                " Max X Jump: " + result.getMaxXJump() + " Max Air Time: " + result.getMaxJumpAirTime());
        System.out.println("****************************************************************");
    }

    public static void generateLevels(MarioLevelGenerator generator, int count, int width, int height, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);
        MarioLevelModel model = new MarioLevelModel(width, height);

        for (int i = 1; i <= count; i++) {
            String levelString = generator.getGeneratedLevel(model, new MarioTimer(5 * 60 * 60 * 1000));
            String formattedLevel = normalizeToRows(levelString, width, height);

            String fileName = String.format("level_%02d.txt", i);
            Path outFile = outputDir.resolve(fileName);
            Files.writeString(outFile, formattedLevel, StandardCharsets.UTF_8);
        }
    }

    private static String normalizeToRows(String levelString, int width, int height) {
        String cleaned = levelString.replace("\r", "");
        StringBuilder sb = new StringBuilder(width * height + height);

        if (cleaned.contains("\n")) {
            String[] lines = cleaned.split("\n", -1);
            for (int y = 0; y < height; y++) {
                String row = y < lines.length ? lines[y] : "";
                for (int x = 0; x < width; x++) {
                    sb.append(x < row.length() ? row.charAt(x) : MarkovModel.EMPTY_TILE);
                }
                sb.append('\n');
            }
        } else {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int idx = y * width + x;
                    sb.append(idx < cleaned.length() ? cleaned.charAt(idx) : MarkovModel.EMPTY_TILE);
                }
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    public static String loadLevelFromFile(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < LEVEL_HEIGHT; y++) {
            String line = y < lines.size() ? lines.get(y).replace("\r", "") : "";
            sb.append(line);
            if (y < LEVEL_HEIGHT - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }


    public static void main(String[] args) throws IOException {
        MarioLevelGenerator generator = new levelGenerators.LGAS.LevelGenerator();
//        String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(5 * 60 * 60 * 1000));
//        MarioGame game = new MarioGame();
//        printResults(game.runGame(new agents.robinBaumgarten.Agent(), level, 20, 0, true));
//        MarioLevelGenerator generator = new LevelGenerator();

        generateLevels(generator, LEVELS, LEVEL_WIDTH, LEVEL_HEIGHT, OUTPUT_DIR);
        System.out.println("Saved " + LEVELS + " levels to " + OUTPUT_DIR.toAbsolutePath());

        Path firstLevel = OUTPUT_DIR.resolve("level_01.txt");
        String loadedLevel = loadLevelFromFile(firstLevel);

        MarioGame game = new MarioGame();
        printResults(game.runGame(new agents.robinBaumgarten.Agent(), loadedLevel, 20, 0, true));
    }
}