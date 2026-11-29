import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DeliveryLoader {

    static List<Delivery> load(String path) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(path));
        List<Delivery> deliveries = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String where = path + ", line " + (i + 1) + ": ";
            String[] parts = line.split(",", -1);
            if (parts.length != 6) {
                throw new IllegalArgumentException(where + "expected 6 columns but found " + parts.length);
            }

            Delivery d = new Delivery();
            try {
                d.number = Integer.parseInt(parts[0]);
                d.bat = Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(where + "columns 1 and 4 must be whole numbers");
            }
            if (parts[2].isEmpty()) {
                throw new IllegalArgumentException(where + "striker name is missing");
            }
            // Extras are blank or a code plus runs: wd, nb, b or lb, e.g. wd1 or b3. Anything else is an error.
            if (!parts[4].isEmpty() && !parts[4].matches("(wd|nb|b|lb)\\d+")) {
                throw new IllegalArgumentException(where + "unknown extra '" + parts[4] + "'");
            }
            if (!parts[5].isEmpty() && !parts[5].equals("W")) {
                throw new IllegalArgumentException(where + "last column must be blank or W");
            }

            d.ball = parts[1];
            d.striker = parts[2];
            d.extra = parts[4];
            d.wicket = parts[5].equals("W");
            deliveries.add(d);
        }

        if (deliveries.isEmpty()) {
            throw new IllegalArgumentException("No deliveries found in " + path);
        }
        return deliveries;
    }
}