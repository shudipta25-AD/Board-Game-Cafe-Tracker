import java.util.Scanner;

/** Terminal-only entry point for the Board Game Cafe Tracker. */
public class GameCafeApp {
    private static final Scanner SC = new Scanner(System.in);
    private static CafeManager manager;

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("        BOARD GAME CAFE TRACKER");
        System.out.println("             TERMINAL EDITION");
        System.out.println("============================================");

        if (!new LoginManager().login(SC)) {
            SC.close();
            return;
        }

        manager = new CafeManager();
        System.out.println("Data is saved automatically in board_game_cafe_data.txt.");

        runMenu();
        SC.close();
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addGame();
                case 2 -> registerMember();
                case 3 -> manager.listGames();
                case 4 -> manager.listAvailableGames();
                case 5 -> searchGames();
                case 6 -> borrowGame();
                case 7 -> returnGame();
                case 8 -> manager.listMembers();
                case 9 -> manager.showMemberProfile(readInt("Enter Member ID: "));
                case 10 -> manager.showRentalHistory();
                case 11 -> manager.showPaymentHistory();
                case 0 -> {
                    running = false;
                    System.out.println("Thank you for using Board Game Cafe Tracker. Goodbye!");
                }
                default -> System.out.println("Invalid option. Please choose from the menu.");
            }
            if (running) pause();
        }
    }

    private static void printMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1.  Add Board Game");
        System.out.println("2.  Register Member");
        System.out.println("3.  List All Games");
        System.out.println("4.  List Available Games");
        System.out.println("5.  Search Games");
        System.out.println("6.  Borrow Game");
        System.out.println("7.  Return Game / Pay Late Fee");
        System.out.println("8.  List Members");
        System.out.println("9.  View Member Profile");
        System.out.println("10. Rental History");
        System.out.println("11. Payment History");
        System.out.println("0.  Exit");
        System.out.println("------------------------------------------");
    }

    private static void addGame() {
        System.out.println("\n--- ADD BOARD GAME ---");
        String name = readRequired("Game name: ");
        String category = readRequired("Category (Strategy/Family/Party/etc.): ");
        int min = readPositiveInt("Minimum players: ");
        int max;
        do {
            max = readPositiveInt("Maximum players: ");
            if (max < min) System.out.println("Maximum players cannot be less than minimum players.");
        } while (max < min);
        String difficulty = readRequired("Difficulty (Easy/Medium/Hard): ");
        manager.addGame(name, category, min, max, difficulty);
    }

    private static void registerMember() {
        System.out.println("\n--- REGISTER MEMBER ---");
        String name = readRequired("Member name: ");
        String phone = readRequired("Phone number: ");
        String type;
        do {
            type = readRequired("Membership type (Regular/VIP): ");
            if (!type.equalsIgnoreCase("Regular") && !type.equalsIgnoreCase("VIP")) {
                System.out.println("Please enter Regular or VIP.");
            }
        } while (!type.equalsIgnoreCase("Regular") && !type.equalsIgnoreCase("VIP"));
        manager.addMember(name, phone, type);
    }

    private static void searchGames() {
        System.out.println("Leave a text field blank or enter 0 players to ignore that filter.");
        String category = readLine("Category: ").trim();
        String difficulty = readLine("Difficulty: ").trim();
        int players = readNonNegativeInt("Number of players (0 = any): ");
        manager.searchGames(category, difficulty, players);
    }

    private static void borrowGame() {
        System.out.println("\n--- BORROW GAME ---");
        int memberId = readPositiveInt("Member ID: ");
        int gameId = readPositiveInt("Game ID: ");
        manager.borrowGame(memberId, gameId);
    }

    private static void returnGame() {
        System.out.println("\n--- RETURN GAME ---");
        int rentalId = readPositiveInt("Rental ID: ");
        if (!manager.hasActiveRental(rentalId)) {
            System.out.println("Active rental not found. Check the Rental ID.");
            return;
        }
        double estimatedFee = manager.estimateLateFee(rentalId);
        if (estimatedFee > 0) {
            System.out.println("Late fee due: Tk " + String.format("%.2f", estimatedFee));
            System.out.println("Choose payment method:");
            System.out.println("1. Cash");
            System.out.println("2. bKash");
            System.out.println("3. Nagad");
            System.out.println("4. Card");
            int option;
            do {
                option = readInt("Payment option: ");
                if (option < 1 || option > 4) System.out.println("Select a method from 1 to 4.");
            } while (option < 1 || option > 4);
            String[] methods = {"Cash", "bKash", "Nagad", "Card"};
            manager.returnGame(rentalId, methods[option - 1]);
        } else {
            manager.returnGame(rentalId, "N/A");
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine();
    }

    private static String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException ex) { System.out.println("Please enter a valid whole number."); }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) return value;
            System.out.println("Please enter zero or a positive number.");
        }
    }

    private static void pause() {
        System.out.println("\nPress Enter to continue...");
        SC.nextLine();
    }
}
