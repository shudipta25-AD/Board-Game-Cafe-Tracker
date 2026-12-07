import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Swing desktop interface for the Board Game Cafe Tracker. */
public class GameCafeGUI extends JFrame {
    private CafeManager manager;
    private final JTextArea output = new JTextArea(7, 80);
    private final DefaultTableModel gamesModel = model("ID", "Name", "Category", "Players", "Difficulty", "Status");
    private final DefaultTableModel membersModel = model("ID", "Name", "Phone", "Type");
    private final DefaultTableModel rentalsModel = model("Rental ID", "Member", "Game", "Borrowed", "Due", "Return Date", "Status", "Late Fee");
    private final DefaultTableModel paymentsModel = model("Rental ID", "Member", "Game", "Amount (Tk)", "Method", "Status");

    public GameCafeGUI() {
        super("Board Game Cafe Tracker - GUI Edition");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                dispose();
            }
        });
        login();
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void login() {
        LoginManager auth = new LoginManager();
        int attempts = 0;
        while (attempts < 3) {
            JTextField username = new JTextField();
            JPasswordField password = new JPasswordField();
            JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
            panel.add(new JLabel("Administrator username:"));
            panel.add(username);
            panel.add(new JLabel("Password:"));
            panel.add(password);
            Object[] options = {"Login", "Forgot Password", "Exit"};
            int result = JOptionPane.showOptionDialog(null, panel, "Board Game Cafe Login",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (result == 2 || result == JOptionPane.CLOSED_OPTION) {
                dispose();
                return;
            }
            if (result == 1) {
                forgotPassword(auth);
                continue;
            }
            String pass = new String(password.getPassword());
            if (auth.authenticate(username.getText(), pass)) break;
            attempts++;
            JOptionPane.showMessageDialog(null,
                    "Incorrect credentials. Password needs 8+ characters, uppercase, lowercase, number and special character.\n"
                    + "Attempts remaining: " + (3 - attempts), "Login failed", JOptionPane.WARNING_MESSAGE);
        }
        if (attempts >= 3) {
            JOptionPane.showMessageDialog(null, "Too many failed attempts. Access denied.");
            dispose();
            return;
        }
        loadData();
        buildUI();
        setVisible(true);
    }

    private void forgotPassword(LoginManager auth) {
        JTextField username = new JTextField("admin");
        JPasswordField recovery = new JPasswordField();
        JPasswordField newPassword = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Administrator username:")); panel.add(username);
        panel.add(new JLabel("Recovery code:")); panel.add(recovery);
        panel.add(new JLabel("New password (8+ chars, upper/lowercase, number, special):"));
        panel.add(newPassword);
        int result = JOptionPane.showConfirmDialog(null, panel, "Reset Administrator Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        boolean ok = auth.resetPassword(username.getText(), new String(recovery.getPassword()),
                new String(newPassword.getPassword()));
        JOptionPane.showMessageDialog(null, ok
                ? "Password reset successfully. It is saved in admin_login.txt."
                : "Reset failed. Check username, recovery code and password requirements.",
                "Forgot Password", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void loadData() {
        manager = new CafeManager();
        append("Data is loaded from and saved to board_game_cafe_data.txt.");
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        JLabel title = new JLabel("BOARD GAME CAFE TRACKER");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel sub = new JLabel("Desktop Management System  |  Payment tracking enabled");
        sub.setForeground(new Color(90, 90, 90));
        JPanel labels = new JPanel(new GridLayout(0, 1));
        labels.add(title); labels.add(sub);
        header.add(labels, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel());
        tabs.addTab("Games", tablePanel(gamesModel));
        tabs.addTab("Members", tablePanel(membersModel));
        tabs.addTab("Rentals", tablePanel(rentalsModel));
        tabs.addTab("Payments", tablePanel(paymentsModel));
        add(tabs, BorderLayout.CENTER);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        output.setLineWrap(true);
        JScrollPane logScroll = new JScrollPane(output);
        logScroll.setBorder(BorderFactory.createTitledBorder("Activity / Receipts"));
        logScroll.setPreferredSize(new Dimension(1000, 150));
        add(logScroll, BorderLayout.SOUTH);
        refreshTables();
    }

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel actions = new JPanel(new GridLayout(0, 3, 10, 10));
        addAction(actions, "Add Board Game", this::addGame);
        addAction(actions, "Register Member", this::addMember);
        addAction(actions, "Search Games", this::searchGames);
        addAction(actions, "Borrow Game", this::borrowGame);
        addAction(actions, "Return Game / Payment", this::returnGame);
        addAction(actions, "Refresh Tables", this::refreshTables);
        addAction(actions, "Show Rental History", this::showRentals);
        addAction(actions, "Show Payment History", this::showPayments);
        panel.add(actions, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Quick guide\n\n"
                + "1. Add games and register Regular or VIP members.\n"
                + "2. Borrow a game using its Game ID and the Member ID.\n"
                + "3. Return a game using its Rental ID.\n"
                + "4. If a late fee is due, select Cash, bKash, Nagad or Card.\n\n"
                + "Late fee per day: Regular = Tk 20 | VIP = Tk 10\n"
                + "Rental period: 7 days\n"
                + "Payment methods are recorded for project demonstration; no real money is transferred.");
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 14));
        info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("How to use"), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    private void addAction(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(180, 48));
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    private JPanel tablePanel(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshTables());
        panel.add(refresh, BorderLayout.SOUTH);
        return panel;
    }

    private String ask(String label) {
        String value = JOptionPane.showInputDialog(this, label);
        return value == null ? null : value.trim();
    }

    private Integer askInt(String label) {
        String value = ask(label);
        if (value == null) return null;
        try {
            int n = Integer.parseInt(value);
            if (n <= 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a positive whole number.");
            return null;
        }
    }

    private void addGame() {
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField min = new JTextField("2");
        JTextField max = new JTextField("4");
        JComboBox<String> difficulty = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        Object[] fields = {"Game name:", name, "Category:", category, "Minimum players:", min,
                "Maximum players:", max, "Difficulty:", difficulty};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Board Game",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int minP = Integer.parseInt(min.getText().trim());
            int maxP = Integer.parseInt(max.getText().trim());
            if (name.getText().isBlank() || category.getText().isBlank() || minP < 1 || maxP < minP)
                throw new IllegalArgumentException();
            runCaptured(() -> manager.addGame(name.getText().trim(), category.getText().trim(),
                    minP, maxP, (String) difficulty.getSelectedItem()));
            refreshTables();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid game details. Maximum players must be >= minimum players.");
        }
    }

    private void addMember() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"Regular", "VIP"});
        Object[] fields = {"Member name:", name, "Phone:", phone, "Membership:", type};
        if (JOptionPane.showConfirmDialog(this, fields, "Register Member",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (name.getText().isBlank() || phone.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Name and phone are required."); return;
        }
        runCaptured(() -> manager.addMember(name.getText().trim(), phone.getText().trim(),
                (String) type.getSelectedItem()));
        refreshTables();
    }

    private void searchGames() {
        JTextField category = new JTextField();
        JTextField difficulty = new JTextField();
        JTextField players = new JTextField("0");
        Object[] fields = {"Category (blank = any):", category, "Difficulty (blank = any):", difficulty,
                "Players (0 = any):", players};
        if (JOptionPane.showConfirmDialog(this, fields, "Search Games",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int count = Integer.parseInt(players.getText().trim());
            runCaptured(() -> manager.searchGames(category.getText().trim(), difficulty.getText().trim(), count));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Players must be a number."); 
        }
    }

    private void borrowGame() {
        Integer memberId = askInt("Enter Member ID:");
        if (memberId == null) return;
        Integer gameId = askInt("Enter Game ID:");
        if (gameId == null) return;
        runCaptured(() -> manager.borrowGame(memberId, gameId));
        refreshTables();
    }

    private void returnGame() {
        Integer rentalId = askInt("Enter Rental ID:");
        if (rentalId == null) return;
        if (!manager.hasActiveRental(rentalId)) {
            JOptionPane.showMessageDialog(this, "Active rental not found.");
            return;
        }
        double fee = manager.estimateLateFee(rentalId);
        String method = "N/A";
        if (fee > 0) {
            String[] methods = {"Cash", "bKash", "Nagad", "Card"};
            Object selected = JOptionPane.showInputDialog(this,
                    "Late fee due: Tk " + String.format("%.2f", fee) + "\nSelect payment method:",
                    "Late Fee Payment", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
            if (selected == null) return;
            method = selected.toString();
        }
        final String paymentMethod = method;
        runCaptured(() -> manager.returnGame(rentalId, paymentMethod));
        refreshTables();
    }

    private void showRentals() {
        runCaptured(() -> manager.showRentalHistory());
    }

    private void showPayments() {
        runCaptured(() -> manager.showPaymentHistory());
    }

    private void runCaptured(Runnable action) {
        PrintStream old = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            action.run();
        } catch (Exception ex) {
            append("Error: " + ex.getMessage());
        } finally {
            System.setOut(old);
        }
        append(bytes.toString(StandardCharsets.UTF_8));
    }

    private void append(String text) {
        if (text == null || text.isBlank()) return;
        output.append(text.stripTrailing() + "\n");
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void refreshTables() {
        gamesModel.setRowCount(0);
        for (BoardGame g : manager.getGames()) {
            gamesModel.addRow(new Object[]{g.getId(), g.getName(), g.getCategory(),
                    g.getMinPlayers() + "-" + g.getMaxPlayers(), g.getDifficulty(),
                    g.isAvailable() ? "Available" : "Borrowed"});
        }
        membersModel.setRowCount(0);
        for (Member m : manager.getMembers()) {
            membersModel.addRow(new Object[]{m.getId(), m.getName(), m.getPhone(), m.getMemberType()});
        }
        rentalsModel.setRowCount(0);
        paymentsModel.setRowCount(0);
        for (Rental r : manager.getRentals()) {
            rentalsModel.addRow(new Object[]{r.getId(), r.getMember().getName(), r.getGame().getName(),
                    r.getBorrowDate(), r.getDueDate(), r.getReturnDate() == null ? "-" : r.getReturnDate(),
                    r.isReturned() ? "Returned" : "Borrowed", String.format("Tk %.2f", r.getLateFee())});
            if (r.isReturned()) {
                paymentsModel.addRow(new Object[]{r.getId(), r.getMember().getName(), r.getGame().getName(),
                        String.format("Tk %.2f", r.getPaymentAmount()), r.getPaymentMethod(), r.getPaymentStatus()});
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameCafeGUI::new);
    }
}
