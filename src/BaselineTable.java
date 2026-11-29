import java.util.List;

public class BaselineTable {
    double defaultStrikeRate;
    
    List<PlayerBaseline> players;

    double getStrikeRate(String name) {
        
        for (PlayerBaseline player : players) {
            
            if (player.name.equalsIgnoreCase(name)) {
             
                return player.strikeRate;

            }
            
            // New or unknown batters get a typical T20 rate instead of crashing; Main reports who used it.
            return defaultStrikeRate;

        }
        
        return defaultStrikeRate;

    }

    boolean knows(String name) {
    for (PlayerBaseline player : players) {
        if (player.name.equalsIgnoreCase(name)) {
            return true;
        }
    }
    return false;
}
}