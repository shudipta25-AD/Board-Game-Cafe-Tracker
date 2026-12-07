import java.util.ArrayList;

public class CafeManager {
    ArrayList<BoardGame> games = new ArrayList<>();
    ArrayList<Member> members = new ArrayList<>();
    ArrayList<Rental> rentals = new ArrayList<>();
    int nextGameId = 1;
    int nextMemberId = 1;
    int nextRentalId = 1;

    public CafeManager() {
        CafeDataStore.load(this);
    }

    private void saveData() {
        CafeDataStore.save(this);
    }

    // Read-only-by-convention accessors used by the desktop GUI tables.
    public ArrayList<BoardGame> getGames() { return games; }
    public ArrayList<Member> getMembers() { return members; }
    public ArrayList<Rental> getRentals() { return rentals; }

    public void addGame(String name, String category, int minPlayers,
                        int maxPlayers, String difficulty) {
        BoardGame game = new BoardGame(nextGameId++, name, category,
                minPlayers, maxPlayers, difficulty);
        games.add(game);
        saveData();
        System.out.println("Game added. Game ID: " + game.getId());
    }

    public void addMember(String name, String phone, String type) {
        Member member;
        if (type.equalsIgnoreCase("VIP")) {
            member = new VIPMember(nextMemberId++, name, phone);
        } else {
            member = new RegularMember(nextMemberId++, name, phone);
        }
        members.add(member);
        saveData();
        System.out.println("Member registered. Member ID: " + member.getId());
    }

    private BoardGame findGame(int id) {
        for (BoardGame game : games) {
            if (game.getId() == id) return game;
        }
        return null;
    }

    private Member findMember(int id) {
        for (Member member : members) {
            if (member.getId() == id) return member;
        }
        return null;
    }

    private Rental findActiveRental(int rentalId) {
        for (Rental rental : rentals) {
            if (rental.getId() == rentalId && !rental.isReturned()) return rental;
        }
        return null;
    }

    public void listGames() {
        if (games.isEmpty()) {
            System.out.println("No games added yet.");
            return;
        }
        for (BoardGame game : games) game.displayInfo();
    }

    public void listMembers() {
        if (members.isEmpty()) {
            System.out.println("No members registered yet.");
            return;
        }
        for (Member member : members) member.displayInfo();
    }

    public void borrowGame(int memberId, int gameId) {
        Member member = findMember(memberId);
        BoardGame game = findGame(gameId);

        if (member == null) {
            System.out.println("Member ID not found.");
            return;
        }
        if (game == null) {
            System.out.println("Game ID not found.");
            return;
        }
        if (!game.isAvailable()) {
            System.out.println("This game is currently unavailable.");
            return;
        }

        Rental rental = new Rental(nextRentalId++, member, game);
        rentals.add(rental);
        member.addRental(rental);
        game.setAvailable(false);
        saveData();

        System.out.println("\n=== BORROW RECEIPT ===");
        rental.displayInfo();
        System.out.println("Please return the game by the due date.");
    }

    public double estimateLateFee(int rentalId) {
        Rental rental = findActiveRental(rentalId);
        return rental == null ? -1 : rental.estimateLateFee();
    }

    public boolean hasActiveRental(int rentalId) {
        return findActiveRental(rentalId) != null;
    }

    public void returnGame(int rentalId, String paymentMethod) {
        Rental rental = findActiveRental(rentalId);
        if (rental == null) {
            System.out.println("Active rental not found. Check the Rental ID.");
            return;
        }
        double fee = rental.returnGame();
        rental.recordPayment(paymentMethod);
        saveData();
        System.out.println("\n=== RETURN RECEIPT ===");
        rental.displayInfo();
        if (fee > 0) {
            System.out.println("Payment received successfully. Thank you!");
        } else {
            System.out.println("No late fee is due. No payment is required.");
        }
    }

    /** Backward-compatible return method; use Cash if a late fee is due. */
    public void returnGame(int rentalId) {
        returnGame(rentalId, "Cash");
    }

    public void showPaymentHistory() {
        boolean found = false;
        System.out.println("\n========== PAYMENT HISTORY ==========");
        for (Rental rental : rentals) {
            if (rental.isReturned()) {
                System.out.println("Rental ID: " + rental.getId()
                        + " | Member: " + rental.getMember().getName()
                        + " | Game: " + rental.getGame().getName()
                        + " | Amount: Tk " + String.format("%.2f", rental.getPaymentAmount())
                        + " | Method: " + rental.getPaymentMethod()
                        + " | Status: " + rental.getPaymentStatus());
                found = true;
            }
        }
        if (!found) System.out.println("No payment records yet.");
    }

    public void searchGames(String category, String difficulty, int players) {
        boolean found = false;
        for (BoardGame game : games) {
            boolean categoryMatch = category.isEmpty()
                    || game.getCategory().equalsIgnoreCase(category);
            boolean difficultyMatch = difficulty.isEmpty()
                    || game.getDifficulty().equalsIgnoreCase(difficulty);
            boolean playersMatch = players <= 0
                    || (players >= game.getMinPlayers() && players <= game.getMaxPlayers());

            if (categoryMatch && difficultyMatch && playersMatch) {
                game.displayInfo();
                found = true;
            }
        }
        if (!found) System.out.println("No matching games found.");
    }

    public void showRentalHistory() {
        if (rentals.isEmpty()) {
            System.out.println("No rental history yet.");
            return;
        }
        for (Rental rental : rentals) rental.displayInfo();
    }

    public void listAvailableGames() {
        boolean found = false;
        for (BoardGame game : games) {
            if (game.isAvailable()) {
                game.displayInfo();
                found = true;
            }
        }
        if (!found) System.out.println("No games are currently available.");
    }

    public void showMemberProfile(int memberId) {
        Member member = findMember(memberId);
        if (member == null) {
            System.out.println("Member ID not found.");
            return;
        }

        System.out.println("\n=== MEMBER PROFILE ===");
        member.displayInfo();
        boolean hasRental = false;
        for (Rental rental : member.getRentals()) {
            rental.displayInfo();
            hasRental = true;
        }
        if (!hasRental) System.out.println("This member has no rentals yet.");
    }
}
