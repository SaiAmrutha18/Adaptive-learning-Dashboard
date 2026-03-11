import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.io.*;
import java.net.*;

public class AdaptiveLearningDashboardFinal extends JFrame {

    // ===================== GLOBAL DATA =====================
    static class UserData {
        String username, password, studentId;
        int xp = 0, quizzesTaken = 0, correct = 0, wrong = 0;
        long timeSpent = 0;

        UserData(String u, String p, String id) {
            username = u; password = p; studentId = id;
        }
    }

    HashMap<String, UserData> users = new HashMap<>();
    UserData currentUser = null;

    File dbFile = new File("users_db.txt");

    CardLayout mainCL = new CardLayout();
    JPanel mainPanel = new JPanel(mainCL);

    // ===================== CONSTRUCTOR =====================
    public AdaptiveLearningDashboardFinal() {
        setTitle("Adaptive Learning Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadUsers();

        mainPanel.add(buildLoginPanel(), "login");
        mainPanel.add(buildRegisterPanel(), "register");

        add(mainPanel);
        mainCL.show(mainPanel, "login");
    }

    // ===================== THEME COLORS =====================
    Color bg = new Color(25, 25, 25);
    Color card = new Color(40, 40, 40);
    Color btn = new Color(60, 60, 60);
    Color hover = new Color(80, 80, 80);
    Color text = Color.WHITE;

    // =======================================================
    // LOGIN PANEL (DARK THEME + Animation)
    // =======================================================
    private JPanel buildLoginPanel() {

        JPanel p = new JPanel(null) {
            float alpha = 0f;

            {
                new Timer(15, e -> {
                    alpha += 0.02f;
                    if (alpha >= 1) ((Timer)e.getSource()).stop();
                    repaint();
                }).start();
            }

            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0,
                        new Color(40, 40, 40), 0, getHeight(),
                        new Color(15, 15, 15)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
            }
        };

        JPanel box = new JPanel();
        box.setBackground(card);
        box.setBorder(new EmptyBorder(20, 20, 20, 20));
        box.setBounds(330, 150, 350, 280);
        box.setLayout(new GridLayout(6, 1, 10, 10));

        JLabel title = new JLabel("LOGIN", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JTextField userField = new JTextField();
        userField.setBackground(btn); userField.setForeground(text);
        userField.setCaretColor(Color.WHITE);

        JPasswordField passField = new JPasswordField();
        passField.setBackground(btn); passField.setForeground(text);
        passField.setCaretColor(Color.WHITE);

        JButton loginBtn = styledButton("Login");
        JButton regBtn = styledButton("Create Account");

        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());

            if (users.containsKey(u) && users.get(u).password.equals(p)) {
                currentUser = users.get(u);
                JOptionPane.showMessageDialog(this, "Welcome " + u);
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        });

        regBtn.addActionListener(e -> mainCL.show(mainPanel, "register"));

        box.add(title); box.add(userField); box.add(passField);
        box.add(loginBtn); box.add(regBtn);

        p.add(box);

        return p;
    }

    // ===================== STYLED BUTTON =====================
    private JButton styledButton(String t) {
        JButton b = new JButton(t);
        b.setBackground(btn);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 14));

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited(MouseEvent e) { b.setBackground(btn); }
        });

        return b;
    }

    // =======================================================
    // REGISTRATION PANEL
    // =======================================================
    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(null);
        p.setBackground(bg);

        JLabel title = new JLabel("CREATE ACCOUNT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBounds(340, 80, 400, 40);
        p.add(title);

        JLabel l1 = fieldLabel("Username:", 310, 170);
        JLabel l2 = fieldLabel("Password:", 310, 230);

        JTextField user = fieldBox(420, 170);
        JPasswordField pass = new JPasswordField();
        pass.setBounds(420, 230, 200, 30);
        pass.setBackground(btn); pass.setForeground(text);
        pass.setCaretColor(Color.WHITE);

        JButton reg = styledButton("Register");
        reg.setBounds(380, 300, 180, 40);

        JButton back = styledButton("Back");
        back.setBounds(380, 360, 180, 40);

        p.add(l1); p.add(l2);
        p.add(user); p.add(pass);
        p.add(reg); p.add(back);

        reg.addActionListener(e -> {
            String u = user.getText().trim();
            String ps = new String(pass.getPassword());

            if (u.isEmpty() || ps.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields");
                return;
            }

            if (users.containsKey(u)) {
                JOptionPane.showMessageDialog(this, "Username exists");
                return;
            }

            String id = "STU" + (1000 + users.size());
            users.put(u, new UserData(u, ps, id));
            saveUsers();

            JOptionPane.showMessageDialog(this,
                    "Account created!\nYour ID: " + id);

            mainCL.show(mainPanel, "login");
        });

        back.addActionListener(e -> mainCL.show(mainPanel, "login"));

        return p;
    }

    private JLabel fieldLabel(String t, int x, int y) {
        JLabel l = new JLabel(t);
        l.setForeground(Color.WHITE);
        l.setBounds(x, y, 150, 30);
        return l;
    }

    private JTextField fieldBox(int x, int y) {
        JTextField f = new JTextField();
        f.setBounds(x, y, 200, 30);
        f.setBackground(btn); f.setForeground(text);
        f.setCaretColor(Color.WHITE);
        return f;
    }
// ===============================================================
// ===============  INITIAL DATA LOADING / SAVING  ===============
// ===============================================================

// Load saved XP, time and recommendation from file
static void loadUserData() {

    try {
        if (!dbFile.exists()) dbFile.createNewFile();

        BufferedReader br = new BufferedReader(new FileReader(dbFile));
        String line;

        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");
            if (p.length == 4) {
                String user = p[0];
                xp.put(user, Integer.parseInt(p[1]));
                timeSpent.put(user, Integer.parseInt(p[2]));
                recommendedTopic.put(user, p[3]);
            }
        }
        br.close();
    } catch (Exception e) {
        System.out.println("Error loading user DB: " + e);
    }
}

// Save user database to file
static void saveUserData() {
    try {
        BufferedWriter bw = new BufferedWriter(new FileWriter(dbFile));
        for (String user : xp.keySet()) {
            bw.write(user + "," + xp.get(user) + "," + timeSpent.get(user) + "," +
                     recommendedTopic.getOrDefault(user, "None"));
            bw.newLine();
        }
        bw.close();
    } catch (Exception e) {
        System.out.println("Error saving user DB: " + e);
    }
}
// ===============================================================
// ===============       MAIN DASHBOARD SCREEN       =============
// ===============================================================

JPanel createDashboardPanel() {
    JPanel panel = new JPanel(new GridLayout(2, 2, 25, 25));
    panel.setBorder(new EmptyBorder(20,20,20,20));
    panel.setBackground(Color.WHITE);

    panel.add(createBox("📘 My Learning Progress", "Check your XP, time spent, and recommended topics.", e -> openProgressScreen()));
    panel.add(createBox("📝 Take a Quiz", "Answer adaptive quizzes and improve your score.", e -> openQuizSelection()));
    panel.add(createBox("📊 Leaderboard", "See top performers and rankings.", e -> openLeaderboard()));
    panel.add(createBox("🎓 Certificate", "Download your course completion certificate.", e -> openCertificate()));

    return panel;
}

JPanel createBox(String title, String description, ActionListener action) {

    JPanel box = new JPanel();
    box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
    box.setBorder(new EmptyBorder(20,20,20,20));
    box.setBackground(new Color(240, 240, 255));
    box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    JLabel t = new JLabel(title);
    t.setFont(new Font("Arial", Font.BOLD, 18));

    JLabel d = new JLabel("<html><p style='width:200px;'>" + description + "</p></html>");
    d.setFont(new Font("Arial", Font.PLAIN, 14));

    JButton btn = new JButton("Open");
    btn.addActionListener(action);

    box.add(t);
    box.add(Box.createVerticalStrut(10));
    box.add(d);
    box.add(Box.createVerticalStrut(15));
    box.add(btn);

    return box;
}
// ===============================================================
// ========================= QUIZ SYSTEM ==========================
// ===============================================================

static class Question {
    String q, a, b, c, d, correct;
    Question(String q, String a, String b, String c, String d, String correct) {
        this.q = q;
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.correct = correct;
    }
}

// ---------------- QUIZ BANK INITIALIZATION ----------------

static void loadQuizzes() {

    // ---------- JAVA QUIZ ----------
    List<Question> javaQuiz = new ArrayList<>();
    javaQuiz.add(new Question(
            "Which keyword is used to inherit a class in Java?",
            "extends", "implements", "super", "this", "A"
    ));
    javaQuiz.add(new Question(
            "Which collection is synchronized?",
            "ArrayList", "HashMap", "Vector", "TreeSet", "C"
    ));
    javaQuiz.add(new Question(
            "Which OOP concept allows methods with same name but different parameters?",
            "Encapsulation", "Polymorphism", "Abstraction", "Inheritance", "B"
    ));

    quizBank.put("Java Programming", javaQuiz);

    // ---------- MATHS QUIZ ----------
    List<Question> mathQuiz = new ArrayList<>();
    mathQuiz.add(new Question(
            "What is 2 × 7?",
            "12", "14", "10", "9", "B"
    ));
    mathQuiz.add(new Question(
            "Derivative of x²?",
            "x", "2x", "x²", "2", "B"
    ));
    mathQuiz.add(new Question(
            "Solve: 9 × 9",
            "72", "89", "81", "90", "C"
    ));

    quizBank.put("Mathematics", mathQuiz);
}

// ===============================================================
// ====================== QUIZ SELECTION ==========================
// ===============================================================

static void openQuizSelection() {
    System.out.println("\n============== SELECT SUBJECT FOR QUIZ ==============");
    System.out.println("1. Java Programming");
    System.out.println("2. Mathematics");
    System.out.println("3. Back");
    System.out.print("Enter choice: ");

    int ch = sc.nextInt();
    sc.nextLine();

    switch (ch) {
        case 1 -> startQuiz("Java Programming");
        case 2 -> startQuiz("Mathematics");
        case 3 -> { return; }
        default -> System.out.println("Invalid!");
    }
}

// ===============================================================
// ========================= START QUIZ ===========================
// ===============================================================

static void startQuiz(String subject) {
    List<Question> list = quizBank.get(subject);

    if (list == null) {
        System.out.println("No quiz found!");
        return;
    }

    long startTime = System.currentTimeMillis();
    int score = 0;

    System.out.println("\n=============== " + subject + " QUIZ STARTED ===============");

    for (Question q : list) {

        System.out.println("\nQ: " + q.q);
        System.out.println("A) " + q.a);
        System.out.println("B) " + q.b);
        System.out.println("C) " + q.c);
        System.out.println("D) " + q.d);

        System.out.print("Your answer (A/B/C/D): ");
        String ans = sc.nextLine().trim().toUpperCase();

        if (ans.equals(q.correct)) score += 10;
    }

    long timeTaken = (System.currentTimeMillis() - startTime) / 60000; // minutes

    // Update XP
    xp.put(currentUser, xp.getOrDefault(currentUser, 0) + score);

    // Update time spent
    timeSpent.put(currentUser, timeSpent.getOrDefault(currentUser, 0) + (int) timeTaken);

    // Recommendation
    if (score < 20) recommendedTopic.put(currentUser, subject + " Basics");
    else recommendedTopic.put(currentUser, "Advanced " + subject);

    System.out.println("\n============== QUIZ FINISHED ==============");
    System.out.println("Score: " + score);
    System.out.println("Time spent: " + timeTaken + " minutes");
    System.out.println("XP added!");
}
// ===============================================================
// ==================== VIEW PROGRESS SECTION ====================
// ===============================================================

static void viewProgress() {
    System.out.println("\n============== YOUR PROGRESS ==============");

    int userXP = xp.getOrDefault(currentUser, 0);
    int minutes = timeSpent.getOrDefault(currentUser, 0);
    String rec = recommendedTopic.getOrDefault(currentUser, "No recommendation yet");

    System.out.println("User: " + currentUser);
    System.out.println("Total XP Earned: " + userXP);
    System.out.println("Total Time Spent: " + minutes + " minutes");
    System.out.println("Recommended Topic: " + rec);
}

// ===============================================================
// ================== CERTIFICATE GENERATION ======================
// ===============================================================

static void generateCertificate() {
    System.out.println("\n============== CERTIFICATE ==============");

    int userXP = xp.getOrDefault(currentUser, 0);

    if (userXP < 30) {
        System.out.println("⚠ You need at least 30 XP to unlock a certificate.");
        return;
    }

    System.out.println("\n------------------------------------------");
    System.out.println("        CERTIFICATE OF ACHIEVEMENT        ");
    System.out.println("------------------------------------------");
    System.out.println("This is to certify that");
    System.out.println(currentUser);
    System.out.println("has successfully completed learning modules");
    System.out.println("with a total of " + userXP + " XP.");
    System.out.println("------------------------------------------");
    System.out.println("Congratulations!");
}

// ===============================================================
// ====================== LEADERBOARD =============================
// ===============================================================

static void leaderboard() {
    System.out.println("\n============== LEADERBOARD ==============");

    List<String> allUsers = new ArrayList<>(xp.keySet());

    // Sort by XP descending
    allUsers.sort((a, b) -> xp.get(b) - xp.get(a));

    for (int i = 0; i < allUsers.size(); i++) {
        String user = allUsers.get(i);
        System.out.println((i + 1) + ". " + user + " - " + xp.get(user) + " XP");
    }
}

// ===============================================================
// ========================= MAIN MENU ============================
// ===============================================================

static void dashboardMenu() {

    while (true) {
        System.out.println("\n=============== MAIN MENU ===============");
        System.out.println("1. Learn Topic");
        System.out.println("2. Take Quiz");
        System.out.println("3. View Progress");
        System.out.println("4. Generate Certificate");
        System.out.println("5. Leaderboard");
        System.out.println("6. Logout");
        System.out.print("Enter choice: ");

        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1 -> openLearningModules();
            case 2 -> openQuizSelection();
            case 3 -> viewProgress();
            case 4 -> generateCertificate();
            case 5 -> leaderboard();
            case 6 -> {
                currentUser = null;
                System.out.println("Logged out!");
                return;
            }
            default -> System.out.println("Invalid choice!");
        }
    }
}

// ===============================================================
// ============================ MAIN ==============================
// ===============================================================

public static void main(String[] args) {

    loadQuizzes();
    loadUserDatabase();

    while (true) {
        System.out.println("\n======= WELCOME TO ADAPTIVE LEARNING DASHBOARD =======");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Enter choice: ");

        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1 -> loginUser();
            case 2 -> registerUser();
            case 3 -> {
                saveUserDatabase();
                System.out.println("Goodbye!");
                return;
            }
            default -> System.out.println("Invalid choice!");
        }

        if (currentUser != null) dashboardMenu();
    }
}
