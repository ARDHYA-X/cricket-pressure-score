import java.util.List;

public class StakesTable {

    List<StakesTier> tiers;
    double rivalryBonus;

    public double getMultiplier(int level) {

        for(StakesTier tier : tiers) {

            if (tier.level == level) {
                
                return tier.multiplier;

            }
        }
        //An unknown tier should not affect the score, so we return 1.0 as a default multiplier.
        return 1.0;

    }

    // Rivalry adds to the round's importance instead of replacing it, so it is a bonus on top of the tier.
    double getMultiplier(int level, boolean rivalry) {
        double base = getMultiplier(level);
        return rivalry ? base + rivalryBonus : base;
    }

}
