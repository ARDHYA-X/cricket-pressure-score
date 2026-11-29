public class SituationMultiplier {

    static final double MIN_MULTIPLIER = 1.0;
    static final double MAX_MULTIPLIER = 2.0;

    // The rate gap counts most because it is what the batter can actually feel; wickets
    // lost and balls left add to it. Constant values tuned on a real match.
    static final double RATE_WEIGHT = 0.5;
    static final double WICKET_WEIGHT = 0.3;
    static final double END_WEIGHT = 0.2;

    // A typical T20 scoring rate. Comparing the required rate against at least this stops
    // a team that has faced only a few balls being treated as hopelessly behind.
    static final double PAR_RATE = 9.0;



    // Cricket overs are written as overs.balls, so 19.2 is 19 overs and 2 balls (116 balls), not a decimal.
    static int oversToBalls(double overs) {

        int wholeOvers = (int) overs;
        int extraBalls = (int) Math.round((overs - wholeOvers) * 10);
        return wholeOvers * 6 + extraBalls;

    }
    static double compute(int runsScored, int wicketsLost, double overs, int target) {

        int ballsBowled = oversToBalls(overs);
        int ballsLeft = 120 - ballsBowled;
        int runsNeeded = target - runsScored;

        // Order matters: a won chase returns first, so the later guards only see chases still in progress.
        if (runsNeeded <= 0) {
            return MIN_MULTIPLIER;
        }

        if (ballsLeft <= 0) {
            return MAX_MULTIPLIER;
        }
        if (wicketsLost >= 10) {
            return MAX_MULTIPLIER;
        }

        if (ballsBowled == 0) {
            return MIN_MULTIPLIER;
        }

        double requiredRate = runsNeeded * 6.0 / ballsLeft;
        double currentRate = runsScored * 6.0 / ballsBowled;

        // 36 an over needs a six off every ball, so the chase is practically lost; extras
        // are the only way back, which is why this is "practically" and not "mathematically".
        if (requiredRate >= 36) {
            return MAX_MULTIPLIER;
        }

        // Pressure starts only once the required rate is above both the side's current rate and par;
        // a gap of 6 runs an over above that counts as the maximum.
        double rateTerm = Math.max(0, Math.min(1, (requiredRate - Math.max(currentRate, PAR_RATE)) / 6.0));
        double wicketTerm = wicketsLost / 10.0;
        double endTerm = 1 - ballsLeft / 120.0;

        
        double weightedSum = (RATE_WEIGHT * rateTerm) + (WICKET_WEIGHT * wicketTerm) + (END_WEIGHT * endTerm);

        return MIN_MULTIPLIER + (MAX_MULTIPLIER - MIN_MULTIPLIER) * weightedSum;

    }
}