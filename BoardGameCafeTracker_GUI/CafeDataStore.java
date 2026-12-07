import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Saves cafe records in a simple, human-readable text file. */
public class CafeDataStore {
    private static final Path FILE = Path.of("board_game_cafe_data.txt");

    public static void save(CafeManager manager) {
        try (BufferedWriter out = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
            out.write("# Board Game Cafe Tracker data file\n");
            for (BoardGame g : manager.games) {
                out.write(String.join("|", "GAME", String.valueOf(g.getId()), clean(g.getName()),
                        clean(g.getCategory()), String.valueOf(g.getMinPlayers()),
                        String.valueOf(g.getMaxPlayers()), clean(g.getDifficulty()),
                        String.valueOf(g.isAvailable())));
                out.newLine();
            }
            for (Member m : manager.members) {
                out.write(String.join("|", "MEMBER", String.valueOf(m.getId()),
                        clean(m.getName()), clean(m.getPhone()), clean(m.getMemberType())));
                out.newLine();
            }
            for (Rental r : manager.rentals) {
                out.write(String.join("|", "RENTAL", String.valueOf(r.getId()),
                        String.valueOf(r.getMember().getId()), String.valueOf(r.getGame().getId()),
                        r.getBorrowDate().toString(), r.getDueDate().toString(),
                        r.getReturnDate() == null ? "-" : r.getReturnDate().toString(),
                        String.valueOf(r.getLateFee()), String.valueOf(r.isReturned()),
                        String.valueOf(r.getPaymentAmount()), clean(r.getPaymentMethod()),
                        clean(r.getPaymentStatus())));
                out.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Warning: Could not save data file: " + ex.getMessage());
        }
    }

    public static void load(CafeManager manager) {
        if (!Files.exists(FILE)) return;
        Map<Integer, BoardGame> games = new HashMap<>();
        Map<Integer, Member> members = new HashMap<>();
        try (BufferedReader in = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split("\\|", -1);
                switch (p[0]) {
                    case "GAME" -> {
                        BoardGame g = new BoardGame(Integer.parseInt(p[1]), p[2], p[3],
                                Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6]);
                        g.setAvailable(Boolean.parseBoolean(p[7]));
                        manager.games.add(g); games.put(g.getId(), g);
                        manager.nextGameId = Math.max(manager.nextGameId, g.getId() + 1);
                    }
                    case "MEMBER" -> {
                        int id = Integer.parseInt(p[1]);
                        Member m = p[4].equalsIgnoreCase("VIP")
                                ? new VIPMember(id, p[2], p[3])
                                : new RegularMember(id, p[2], p[3]);
                        manager.members.add(m); members.put(id, m);
                        manager.nextMemberId = Math.max(manager.nextMemberId, id + 1);
                    }
                    case "RENTAL" -> {
                        Member m = members.get(Integer.parseInt(p[2]));
                        BoardGame g = games.get(Integer.parseInt(p[3]));
                        if (m == null || g == null) continue;
                        LocalDate returnedOn = p[6].equals("-") ? null : LocalDate.parse(p[6]);
                        Rental r = new Rental(Integer.parseInt(p[1]), m, g,
                                LocalDate.parse(p[4]), LocalDate.parse(p[5]), returnedOn,
                                Double.parseDouble(p[7]), Boolean.parseBoolean(p[8]),
                                Double.parseDouble(p[9]), p[10], p[11]);
                        manager.rentals.add(r); m.addRental(r);
                        if (!r.isReturned()) g.setAvailable(false);
                        manager.nextRentalId = Math.max(manager.nextRentalId, r.getId() + 1);
                    }
                }
            }
            System.out.println("Saved data loaded from " + FILE.toAbsolutePath());
        } catch (Exception ex) {
            System.out.println("Warning: Could not load data file: " + ex.getMessage());
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
