import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/** Handles administrator login and password recovery using a local text file. */
public class LoginManager {
    private static final String ADMIN_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "Cafe@Admin123";
    // Demo recovery code. Change this value before distributing the project.
    private static final String RECOVERY_CODE = "CAFE-RESET-2026";
    private static final Path LOGIN_FILE = Path.of("admin_login.txt");
    private static final int MAX_ATTEMPTS = 3;

    private String currentPassword() {
        if (Files.exists(LOGIN_FILE)) {
            try {
                for (String line : Files.readAllLines(LOGIN_FILE, StandardCharsets.UTF_8)) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2 && p[0].equals(ADMIN_USERNAME)) return p[1];
                }
            } catch (IOException ex) {
                System.out.println("Could not read login file: " + ex.getMessage());
            }
        }
        return DEFAULT_PASSWORD;
    }

    private boolean savePassword(String password) {
        try {
            Files.writeString(LOGIN_FILE, ADMIN_USERNAME + "|" + password + System.lineSeparator(),
                    StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            System.out.println("Could not save new password: " + ex.getMessage());
            return false;
        }
    }

    private boolean isStrongPassword(String password) {
        return password != null && password.length() >= 8
                && password.matches(".*[A-Z].*") && password.matches(".*[a-z].*")
                && password.matches(".*[0-9].*") && password.matches(".*[^A-Za-z0-9].*");
    }

    public boolean authenticate(String username, String password) {
        return username != null && password != null && isStrongPassword(password)
                && ADMIN_USERNAME.equals(username.trim()) && currentPassword().equals(password);
    }

    public boolean meetsPasswordPolicy(String password) { return isStrongPassword(password); }

    public boolean resetPassword(String username, String recoveryCode, String newPassword) {
        if (!ADMIN_USERNAME.equals(username == null ? "" : username.trim())) return false;
        if (!RECOVERY_CODE.equals(recoveryCode)) return false;
        if (!isStrongPassword(newPassword)) return false;
        return savePassword(newPassword);
    }

    public boolean login(Scanner sc) {
        System.out.println("\n==================================");
        System.out.println("       BOARD GAME CAFE LOGIN");
        System.out.println("==================================");
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.print("\nUsername (or type F to reset password): ");
            String username = sc.nextLine().trim();
            if (username.equalsIgnoreCase("F")) {
                forgotPassword(sc);
                attempt--;
                continue;
            }
            System.out.print("Password: ");
            String password = sc.nextLine();
            if (authenticate(username, password)) {
                System.out.println("\nLogin successful! Welcome, " + username + ".");
                return true;
            }
            System.out.println("Incorrect username or password.");
            if (attempt < MAX_ATTEMPTS) System.out.println("Attempts remaining: " + (MAX_ATTEMPTS - attempt));
        }
        System.out.println("\nToo many failed login attempts. Access denied.");
        return false;
    }

    private void forgotPassword(Scanner sc) {
        System.out.println("\n--- FORGOT PASSWORD ---");
        System.out.print("Admin username: ");
        String username = sc.nextLine().trim();
        System.out.print("Recovery code: ");
        String code = sc.nextLine();
        System.out.print("New password: ");
        String password = sc.nextLine();
        if (resetPassword(username, code, password)) {
            System.out.println("Password reset successful. Your new password is saved in admin_login.txt.");
        } else {
            System.out.println("Password reset failed. Check username/recovery code and password policy.");
            System.out.println("Password needs 8+ characters, uppercase, lowercase, number and special character.");
        }
    }
}
