import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {

    static BaselineTable baselines;

    // Batters with no saved baseline; reported once at the end instead of on every ball.
    static Set<String> defaulted = new LinkedHashSet<>();

    public static void main(String[] args) {
        
        String csvPath = "data/match_kohli_pak_2022.csv";
        int target = 160;
        int stakesLevel = 4;
        boolean rivalry = false;

        // With no arguments the demo match runs, so a fresh clone works without any setup beyond the Gson jar.
        if (args.length == 0) {
            System.out.println("No arguments: replaying Kohli vs Pakistan, 2022 (target 160, stakes level 4).");
        } else if (args.length == 3 || args.length == 4) {
            csvPath = args[0];
            try {
                target = Integer.parseInt(args[1]);
                stakesLevel = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                System.out.println("Target and stakes level must be whole numbers.");
                printUsage();
                return;
            }
            if (args.length == 4) {
                
                if (!args[3].equals("rivalry")) {
                    
                    printUsage();
                    return;
            }
                
            rivalry = true;
}
        } else {
            printUsage();
            return;
        }

        try {
            replay(csvPath, target, stakesLevel, rivalry);

        } catch (IOException e) {
            System.out.println("Could not read a data file: " + e.getMessage());
        } catch (IllegalArgumentException | JsonParseException e) {
            System.out.println("Problem in the data: " + e.getMessage());
        }
    }

    static void printUsage() {
        System.out.println("Usage: java -cp out:lib/gson-2.11.0.jar Main [<deliveries.csv> <target> <stakesLevel> [rivalry]]");
        System.out.println("With no arguments, replays Kohli vs Pakistan (2022).");
    }

    static void replay(String csvPath, int target, int stakesLevel, boolean rivalry) throws IOException {
        Gson gson = new Gson();
        StakesTable stakesTable = gson.fromJson(Files.readString(Path.of("data/stakes.json")), StakesTable.class);
        baselines = gson.fromJson(Files.readString(Path.of("data/baselines.json")), BaselineTable.class);
        List<Delivery> deliveries = DeliveryLoader.load(csvPath);

        if (stakesLevel < 1 || stakesLevel > stakesTable.tiers.size()) {
            throw new IllegalArgumentException("Stakes level must be between 1 and " + stakesTable.tiers.size());
        }
        if (target < 1) {
            throw new IllegalArgumentException("Target must be at least 1");
        }

        double stakes = stakesTable.getMultiplier(stakesLevel, rivalry);
        Map<String, PressureBucket> buckets = new HashMap<>();

        int teamRuns = 0;
        int wickets = 0;
        int legalBalls = 0;

        for (int i = 0; i < deliveries.size(); i++) {
            Delivery d = deliveries.get(i);

            teamRuns += d.bat + d.extraRuns();
            if (d.wicket) {
                wickets++;
            }
            if (d.isLegal()) {
                legalBalls++;
            }

            // Only the batter who faced the ball has his bucket updated; his partner's holds still.
            if (d.strikerFaced()) {
                bucketFor(buckets, d.striker).recordBall(d.bat);
            }

            // Legal balls to the overs format the situation multiplier expects (55 balls -> 9.1).
            double overs = legalBalls / 6 + (legalBalls % 6) / 10.0;
            double situation = SituationMultiplier.compute(teamRuns, wickets, overs, target);

            // The score shown belongs to whoever faces the next ball.
            String nextStriker = (i + 1 < deliveries.size()) ? deliveries.get(i + 1).striker : d.striker;
            double score = PressureScore.compute(bucketFor(buckets, nextStriker).level, situation, stakes);

            System.out.printf("%-5s %-11s %.2f%n", d.ball, nextStriker, score);
        }

        if (!defaulted.isEmpty()) {
            System.out.println("Used the default strike rate for: " + String.join(", ", defaulted));
        }
    }

    static PressureBucket bucketFor(Map<String, PressureBucket> buckets, String name) {
        PressureBucket bucket = buckets.get(name);
        if (bucket == null) {
            if (!baselines.knows(name)) {
                defaulted.add(name);
            }
            bucket = new PressureBucket(baselines.getStrikeRate(name));
            buckets.put(name, bucket);
        }
        return bucket;
    }
}