public class PressureScore {
    
    // The scale is 1-10, but the formula only uses 2 to 9: 1 and 10 stay reserved for
    // situations too extreme to have happened yet.
    static final double FLOOR = 2.0;
    static final double CEILING = 9.0;

    // Points straight from the match state, so a batter with an empty bucket (a new man
    // walking in at 16 off 6) still shows pressure. 6.2 puts Kohli at 18.5 near 8.
    static final double SITUATION_WEIGHT = 6.2;

    // Small on purpose: the bucket is a modest contribution, so mid-innings scores
    // stay well below the finish (5.65 at 9.1 against 8.01 at 18.5).    
    static final double POINTS_PER_UNIT = 0.05;

    public static double compute(double bucketLevel, double situationMultiplier, double stakesMultiplier) {
        

        // Stakes scales only the points above the floor, so a comfortable chase stays at 2 whatever the occasion.
        double pointAboveFloor = (bucketLevel * situationMultiplier * POINTS_PER_UNIT
        + SITUATION_WEIGHT * (situationMultiplier - SituationMultiplier.MIN_MULTIPLIER)) * stakesMultiplier;

        return Math.min(CEILING, FLOOR + pointAboveFloor);

    }

}
