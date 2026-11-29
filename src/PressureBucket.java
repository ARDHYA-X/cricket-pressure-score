public class PressureBucket {
    
    // Keeps 95% of the bucket each ball (about 60% after 10 balls), so pressure fades
    // slowly but a batter who settles in does recover.
    static final double DECAY = 0.95;

    // Runs ahead of pace relieve pressure at half the rate that dot balls build it,
    // so one boundary can't wipe out a bucket the batter spent overs building.
    static final double AHEAD_WEIGHT = 0.5;

    // balls a batter faces before the bucket starts moving.
    static final int GRACE_BALLS = 1; 

    double level;
    int ballsFaced;
    
    double baselineStrikeRate;

    PressureBucket(double baselineStrikeRate) {
        this.baselineStrikeRate = baselineStrikeRate;
    }

    void recordBall(int runsOnBall) {
        ballsFaced++;
        // The batter's first ball only counts toward his totals. One ball is too little to
        // judge his pace against his baseline, but waiting longer hid real early pressure.
        if (ballsFaced <= GRACE_BALLS) {
            return;
}

        double expectedRunsPerBall = baselineStrikeRate / 100;
        double gap = expectedRunsPerBall - runsOnBall;
        if (gap < 0) {
            gap = gap * AHEAD_WEIGHT;
        }

        // Decay first, then add this ball's gap; the floor of 0 means pressure never goes negative.
        level = Math.max(0, level * DECAY + gap);
    }
}