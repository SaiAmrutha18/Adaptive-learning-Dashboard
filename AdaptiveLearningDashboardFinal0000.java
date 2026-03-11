import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/*
 ==========================================================
   PART 1: LOGIN + REGISTRATION + ANIMATED LOGIN PANEL
 ==========================================================
*/

public class AdaptiveLearningDashboardFinal0000 extends JFrame {

    // =======================
    // USER DATA STRUCTURE
    // =======================
    static class UserData {
        String username;
        String password;
        String studentId;
        int xp = 0;
        int quizzesTaken = 0;
        int correctAnswers = 0;
        int wrongAnswers = 0;
        long totalTimeSpentMinutes = 0;

        UserData(String u, String p, String id) {
            username = u;
            password = p;
            studentId = id;
        }
    }

    // Store all users
    HashMap<String, UserData> users = new HashMap<>();

    // Currently logged-in user
    UserData currentUser = null;

    // File to store user database
    File dbFile = new File("users_db.txt");

    // Panels for switching screens
    CardLayout cl = new CardLayout();
    JPanel mainPanel = new JPanel(cl);

    // =======================
    // CONSTRUCTOR
    // =======================
    public AdaptiveLearningDashboardFinal() {
        setTitle("Adaptive Learning Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadUsers();

        mainPanel.add(buildLoginPanel(), "login");
        mainPanel.add(buildRegistrationPanel(), "register");

        add(mainPanel);
        cl.show(mainPanel, "login");
    }

    // =======================================================
    // PART 1.1 — BUILD ANIMATED LOGIN PANEL
    // =======================================================
    private JPanel buildLoginPanel() {

        JPanel loginPanel = new JPanel() {
            float opacity = 0f;

            {   
                // Fade-in animation timer
                javax.swing.Timer timer = new javax.swing.Timer(15, new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        opacity += 0.02f;
                        if (opacity >= 1f) {
                            opacity = 1f;
                            ((javax.swing.Timer)e.getSource()).stop();
                        }
                        repaint();
                    }
                });
                timer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                // background gradient
                GradientPaint gp = new GradientPaint(0,0,new Color(60,80,255),0,getHeight(),new Color(120,255,255));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                // fade layer
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            }
        };

        loginPanel.setLayout(null);

        // Glass Card UI
        JPanel box = new JPanel();
        box.setLayout(new GridLayout(6,1,10,10));
        box.setBounds(270,130,350,300);
        box.setBackground(new Color(255,255,255,200));
        box.setBorder(new EmptyBorder(20,20,20,20));

        JLabel title = new JLabel("LOGIN",SwingConstants.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,26));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JButton loginBtn = new JButton("Login");
        JButton gotoRegBtn = new JButton("Create New Account");

        // Button hover animation
        loginBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e){
                loginBtn.setBackground(Color.BLACK);
                loginBtn.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e){
                loginBtn.setBackground(new JButton().getBackground());
                loginBtn.setForeground(Color.BLACK);
            }
        });

        // Login action
        loginBtn.addActionListener(e->{
            String u = usernameField.getText().trim();
            String p = new String(passwordField.getPassword());

            if(users.containsKey(u) && users.get(u).password.equals(p)) {
                currentUser = users.get(u);
                JOptionPane.showMessageDialog(null,"Welcome, "+u);
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(null,"Invalid credentials");
            }
        });

        gotoRegBtn.addActionListener(e->{
            cl.show(mainPanel,"register");
        });

        box.add(title);
        box.add(usernameField);
        box.add(passwordField);
        box.add(loginBtn);
        box.add(gotoRegBtn);

        loginPanel.add(box);
        return loginPanel;
    }

    // =======================================================
    // PART 1.2 — BUILD REGISTRATION PANEL
    // =======================================================
    private JPanel buildRegistrationPanel() {
        JPanel p = new JPanel();
        p.setLayout(null);

        JLabel title = new JLabel("CREATE ACCOUNT");
        title.setFont(new Font("Arial",Font.BOLD,26));
        title.setBounds(300,50,400,40);
        p.add(title);

        JLabel l1 = new JLabel("Username:");
        l1.setBounds(280,140,150,30);
        p.add(l1);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(380,140,180,30);
        p.add(usernameField);

        JLabel l2 = new JLabel("Password:");
        l2.setBounds(280,200,150,30);
        p.add(l2);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(380,200,180,30);
        p.add(passwordField);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(350,270,150,35);
        p.add(registerBtn);

        JButton backBtn = new JButton("Back to Login");
        backBtn.setBounds(350,330,150,35);
        p.add(backBtn);

        registerBtn.addActionListener(e->{
            String u = usernameField.getText().trim();
            String p2 = new String(passwordField.getPassword());
            if(u.isEmpty() || p2.isEmpty()){
                JOptionPane.showMessageDialog(null,"Fill all fields");
                return;
            }

            if(users.containsKey(u)){
                JOptionPane.showMessageDialog(null,"Username already exists");
                return;
            }

            String studentId = "STU" + (1000 + users.size());
            UserData ud = new UserData(u,p2,studentId);
            users.put(u,ud);
            saveUsers();

            JOptionPane.showMessageDialog(null,"Account created!\nYour Student ID: "+studentId);
            cl.show(mainPanel,"login");
        });

        backBtn.addActionListener(e->{
            cl.show(mainPanel,"login");
        });

        return p;
    }

    // =======================================================
    // PART 1.3 — LOAD USER DATABASE
    // =======================================================
    private void loadUsers() {
        try {
            if(!dbFile.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(dbFile));
            String line;

            while((line = br.readLine()) != null){
                String[] p = line.split(",");
                UserData u = new UserData(p[0],p[1],p[2]);
                u.xp = Integer.parseInt(p[3]);
                u.quizzesTaken = Integer.parseInt(p[4]);
                u.correctAnswers = Integer.parseInt(p[5]);
                u.wrongAnswers = Integer.parseInt(p[6]);
                u.totalTimeSpentMinutes = Long.parseLong(p[7]);
                users.put(p[0],u);
            }
            br.close();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // =======================================================
    // PART 1.4 — SAVE USER DATABASE
    // =======================================================
    private void saveUsers() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(dbFile));
            for(UserData u : users.values()) {
                bw.write(u.username + "," + u.password + "," + u.studentId + "," 
                + u.xp + "," + u.quizzesTaken + "," + u.correctAnswers + "," 
                + u.wrongAnswers + "," + u.totalTimeSpentMinutes);
                bw.newLine();
            }
            bw.close();
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // Placeholder — next part will replace this
        // =======================================================
    // PART 2 — DASHBOARD + NOTES + VIDEO LINKS
    // =======================================================
    private void showDashboard() {

        JPanel dashboard = new JPanel(new BorderLayout());

        // ========== LEFT SIDEBAR ==========
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(10,1,0,10));
        sidebar.setPreferredSize(new Dimension(180,0));
        sidebar.setBackground(new Color(30,30,30));

        JButton homeBtn = makeSideButton("Home");
        JButton quizBtn = makeSideButton("Quizzes");
        JButton progressBtn = makeSideButton("Progress");
        JButton reviewBtn = makeSideButton("Review");
        JButton notesBtn = makeSideButton("Notes");
        JButton certBtn = makeSideButton("Certificate");
        JButton logoutBtn = makeSideButton("Logout");

        sidebar.add(homeBtn);
        sidebar.add(quizBtn);
        sidebar.add(progressBtn);
        sidebar.add(reviewBtn);
        sidebar.add(notesBtn);
        sidebar.add(certBtn);
        sidebar.add(logoutBtn);

        // ========== MAIN CONTENT AREA ==========
        JPanel contentArea = new JPanel(new CardLayout());
        CardLayout contentCL = (CardLayout) contentArea.getLayout();

        JPanel homePanel = buildHomePanel();
        JPanel notesPanel = buildNotesPanel();
        JPanel quizPanel = buildQuizPanelPlaceholder();
        JPanel progressPanel = buildProgressPanelPlaceholder();
        JPanel reviewPanel = buildReviewPanelPlaceholder();
        JPanel certificatePanel = buildCertificatePanelPlaceholder();

        contentArea.add(homePanel,"home");
        contentArea.add(quizPanel,"quiz");
        contentArea.add(progressPanel,"progress");
        contentArea.add(reviewPanel,"review");
        contentArea.add(notesPanel,"notes");
        contentArea.add(certificatePanel,"cert");

        // ========== BUTTON ACTIONS ==========
        homeBtn.addActionListener(e-> contentCL.show(contentArea,"home"));
        quizBtn.addActionListener(e-> contentCL.show(contentArea,"quiz"));
        progressBtn.addActionListener(e-> contentCL.show(contentArea,"progress"));
        reviewBtn.addActionListener(e-> contentCL.show(contentArea,"review"));
        notesBtn.addActionListener(e-> contentCL.show(contentArea,"notes"));
        certBtn.addActionListener(e-> contentCL.show(contentArea,"cert"));

        logoutBtn.addActionListener(e->{
            currentUser = null;
            cl.show(mainPanel,"login");
        });

        // ========== ADD TO MAIN PANEL ==========
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(sidebar,BorderLayout.WEST);
        wrapper.add(contentArea,BorderLayout.CENTER);

        mainPanel.add(wrapper,"dashboard");
        cl.show(mainPanel,"dashboard");
    }

    // Make sidebar buttons
    private JButton makeSideButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(50,50,50));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial",Font.BOLD,14));

        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){
                b.setBackground(new Color(70,70,70));
            }
            public void mouseExited(MouseEvent e){
                b.setBackground(new Color(50,50,50));
            }
        });

        return b;
    }

    // =======================================================
    // HOME PANEL
    // =======================================================
    private JPanel buildHomePanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(40,40,40,40));

        JLabel title = new JLabel("Welcome, " + currentUser.username);
        title.setFont(new Font("Arial",Font.BOLD,30));

        JLabel studentId = new JLabel("Student ID: " + currentUser.studentId);
        studentId.setFont(new Font("Arial",Font.PLAIN,18));

        JLabel xp = new JLabel("XP: " + currentUser.xp);
        xp.setFont(new Font("Arial",Font.PLAIN,18));

        JLabel time = new JLabel("Total Time Spent: " + currentUser.totalTimeSpentMinutes + " minutes");
        time.setFont(new Font("Arial",Font.PLAIN,18));

        p.add(title);
        p.add(Box.createVerticalStrut(20));
        p.add(studentId);
        p.add(xp);
        p.add(time);

        return p;
    }

    // =======================================================
    // NOTES PANEL (Java + Maths)
    // =======================================================
    private JPanel buildNotesPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20,20,20,20));

        JLabel title = new JLabel("Study Notes & Video Resources");
        title.setFont(new Font("Arial",Font.BOLD,26));
        p.add(title);
        p.add(Box.createVerticalStrut(20));

        // Java Notes
        p.add(new JLabel("► Java Programming Notes:"));
        JTextArea javaNotes = new JTextArea(
            "1. OOP Concepts (Encapsulation, Inheritance, Polymorphism, Abstraction)\n" +
            "2. Interfaces & Abstract Classes\n" +
            "3. Collections (ArrayList, HashMap, TreeSet)\n" +
            "4. Multithreading\n" +
            "5. Exception Handling\n" +
            "6. AWT & Swing GUI"
        );
        javaNotes.setEditable(false);
        javaNotes.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        p.add(javaNotes);
        p.add(Box.createVerticalStrut(15));

        p.add(new JLabel("Java Video Links:"));
        p.add(makeLink("Java Full Course – Apna College","https://youtu.be/BGTx91t8q50"));
        p.add(makeLink("Java OOP Crash Course","https://youtu.be/SiBw7os-_zI"));
        p.add(Box.createVerticalStrut(25));

        // Maths Notes
        p.add(new JLabel("► Mathematics Topics: 2, 7, 8, 9, 10"));
        JTextArea mathNotes = new JTextArea(
            "2. Sequences & Series\n" +
            "7. Recurrence Relations\n" +
            "8. Generating Functions\n" +
            "9. Relations & Functions\n" +
            "10. Graph Theory Basics"
        );
        mathNotes.setEditable(false);
        mathNotes.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        p.add(mathNotes);
        p.add(Box.createVerticalStrut(15));

        p.add(new JLabel("Maths Video Links:"));
        p.add(makeLink("Sequences & Series Basics","https://youtu.be/_hGdZkRbdqU"));
        p.add(makeLink("Recurrence Relations","https://youtu.be/kZ-cvQYc7Rk"));
        p.add(makeLink("Generating Functions","https://youtu.be/QqOE_xo77eE"));

        return p;
    }

    private JLabel makeLink(String text, String url) {
        JLabel l = new JLabel("<html><a href=''>" + text + "</a></html>");
        l.setCursor(new Cursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                try {
                    Desktop.getDesktop().browse(new java.net.URI(url));
                } catch(Exception ex){}
            }
        });
        return l;
    }

    // =======================================================
    // PLACEHOLDERS — PARTS 3,4,5 WILL FILL THESE
    // =======================================================
    private JPanel buildQuizPanelPlaceholder() {
        JPanel p = new JPanel();
        p.add(new JLabel("QUIZ SYSTEM WILL BE ADDED IN PART 3"));
        return p;
    }

    private JPanel buildProgressPanelPlaceholder() {
        JPanel p = new JPanel();
        p.add(new JLabel("PROGRESS GRAPHS WILL BE ADDED IN PART 4"));
        return p;
    }

    private JPanel buildReviewPanelPlaceholder() {
        JPanel p = new JPanel();
        p.add(new JLabel("REVIEW INCORRECT ANSWERS IN PART 5"));
        return p;
    }

    private JPanel buildCertificatePanelPlaceholder() {
        JPanel p = new JPanel();
        p.add(new JLabel("CERTIFICATE GENERATOR IN PART 5"));
        return p;
    }
// ================= GLOBAL QUIZ + PROGRESS DATA STORES ======================

// Stores XP of each user
static Map<String, Integer> xp = new HashMap<>();

// Stores time spent (minutes) for each user
static Map<String, Long> timeSpent = new HashMap<>();

// Stores Student IDs (username → ID)
static Map<String, String> userIds = new HashMap<>();

// Stores recommended topics (username → recommendation string)
static Map<String, String> recommendedTopic = new HashMap<>();

   // ========================= PART 3 — QUIZ ENGINE ===============================

// QUIZ QUESTION TEMPLATE
static class Question {
    String q, a, b, c, d;
    char correct;

    Question(String q, String a, String b, String c, String d, char correct) {
        this.q = q; this.a = a; this.b = b; this.c = c; this.d = d;
        this.correct = Character.toUpperCase(correct);
    }
}

// QUIZ LISTS
static Map<String, java.util.List<Question>> quizBank = new HashMap<>();

// LOAD QUESTIONS
static void loadQuestions() {

    java.util.List<Question> javaQuiz = new ArrayList<>();
    javaQuiz.add(new Question("What is JVM?", 
        "Java Very Machine", "Java Virtual Machine", "Just Virtual Module", "None",
        'B'));
    javaQuiz.add(new Question("Which keyword is used to inherit a class?", 
        "extends", "implements", "import", "super",
        'A'));

    java.util.List<Question> mathQuiz = new ArrayList<>();
    mathQuiz.add(new Question("Derivative of x^2 ?", 
        "2", "2x", "x", "x^2",
        'B'));
    mathQuiz.add(new Question("Integral of 1/x ?", 
        "1/x^2", "x^2", "ln(x)", "1",
        'C'));

    quizBank.put("Java Programming", javaQuiz);
    quizBank.put("Mathematics", mathQuiz);
}

// QUIZ PLAY FUNCTION (NON-BLINKING + TIME TRACKING + XP)
static void attemptQuiz(String user, String subject, Scanner sc) {
    java.util.List<Question> list = quizBank.get(subject);
    if (list == null) {
        System.out.println("No quiz found!");
        return;
    }

    long start = System.currentTimeMillis();
    int score = 0;

    System.out.println("\n===== " + subject + " QUIZ STARTED =====\n");

    for (Question q : list) {
        System.out.println(q.q);
        System.out.println("A) " + q.a);
        System.out.println("B) " + q.b);
        System.out.println("C) " + q.c);
        System.out.println("D) " + q.d);
        System.out.print("Your answer: ");

        String ans = sc.next().trim().toUpperCase();
        if (ans.length() == 0) ans = "Z";
        char c = ans.charAt(0);

        if (c == q.correct) {
            System.out.println("✔ Correct!\n");
            score += 10;
        } else {
            System.out.println("✘ Wrong! Correct: " + q.correct + "\n");
        }

        // IMPORTANT: Avoid blinking screen by NOT refreshing UI or clearing console
    }

    long end = System.currentTimeMillis();
    
    // TIME IN MINUTES
    long durationMs = end - start;
    long minutes = durationMs / 60000;
    if (minutes == 0) minutes = 1;  // minimum 1 minute

    xp.put(user, xp.get(user) + score);
    timeSpent.put(user, timeSpent.get(user) +(int)minutes);

    System.out.println("===== QUIZ COMPLETED =====");
    System.out.println("Score: " + score);
    System.out.println("XP Added: " + score);
    System.out.println("Time Spent: " + minutes + " minute(s)\n");

    updateRecommendation(user, subject, score);
}
// ========================= PART 4 — RECOMMENDATIONS + RESOURCES ===============================

// VIDEO LINKS + NOTES FOR EACH SUBJECT
static Map<String, String> videoLinks = new HashMap<>();
static Map<String, String> notes = new HashMap<>();

static void loadResources() {

    videoLinks.put("Java Programming",
        "Java Full Course (Telugu/English Mix): https://youtu.be/ntLJmHOJ0ME\n"
      + "OOP Concepts: https://youtu.be/pTB0EiLXUC8");

    notes.put("Java Programming",
        "Java Notes:\n"
      + "- Variables & Data Types\n"
      + "- Operators\n"
      + "- Loops & Conditionals\n"
      + "- OOP: Classes, Objects, Inheritance, Polymorphism\n"
      + "- Exception Handling\n"
      + "- Collections Framework");

    videoLinks.put("Mathematics",
        "Calculus Basics: https://youtu.be/WUvTyaaNkzM\n"
      + "Derivatives & Integrals: https://youtu.be/ci5FKawJ10E");

    notes.put("Mathematics",
        "Math Notes:\n"
      + "- Limits\n"
      + "- Derivatives\n"
      + "- Integrals\n"
      + "- Matrices & Determinants\n"
      + "- Probability\n");
}


// RECOMMENDATION LOGIC
static void updateRecommendation(String user, String subject, int score) {

    if (score < 10) {
        recommendedTopic.put(user, "You need to improve more in: " + subject);
    } else if (score < 20) {
        recommendedTopic.put(user, "Good attempt! Revise: " + subject);
    } else {
        recommendedTopic.put(user, "Excellent! Try advancing to next level in " + subject);
    }
}


// DISPLAY RESOURCES
static void showResources(String subject) {
    System.out.println("\n===== LEARNING RESOURCES: " + subject + " =====");

    System.out.println("\n★ Recommended Videos:");
    System.out.println(videoLinks.getOrDefault(subject, "No videos available"));

    System.out.println("\n★ Notes:");
    System.out.println(notes.getOrDefault(subject, "No notes available"));
}


// VIEW STUDENT PERFORMANCE
static void viewDashboard(String user) {
    System.out.println("\n======================== DASHBOARD ========================");
    System.out.println("Student ID: " + userIds.getOrDefault(user, "N/A"));
    System.out.println("Name: " + user);
    System.out.println("XP: " + xp.getOrDefault(user, 0));
    System.out.println("Time Spent: " + timeSpent.getOrDefault(user, 0) + " minutes");
    System.out.println("Recommended Topic: " + recommendedTopic.getOrDefault(user, "-"));
    System.out.println("===========================================================\n");
}


// DISPLAY ALL USERS LEADERBOARD
static void showLeaderboard() {
    System.out.println("\n=========== LEADERBOARD ===========");

   java.util.List<String> allUsers = new ArrayList<>(xp.keySet());
    allUsers.sort((a, b) -> xp.get(b) - xp.get(a));

    for (int i = 0; i < allUsers.size(); i++) {
        String u = allUsers.get(i);
        System.out.println((i + 1) + ". " + u + " - " + xp.get(u) + " XP (" +
                           timeSpent.get(u) + " min)");
    }

    System.out.println("===================================\n");
}
// =========================== PART 5 — CERTIFICATE GENERATOR ==========================

static void generateCertificate(String user) {
    System.out.println("\n================= COURSE COMPLETION CERTIFICATE =================");
    System.out.println("                 Adaptive Learning Dashboard");
    System.out.println("-----------------------------------------------------------------");
    System.out.println("This is to certify that student:");
    System.out.println("Name      : " + user);
    System.out.println("Student ID: " + userIds.getOrDefault(user, "N/A"));
    System.out.println("Total XP  : " + xp.getOrDefault(user, 0));
    System.out.println("Time Spent: " + timeSpent.getOrDefault(user, 0) + " minutes");
    System.out.println("-----------------------------------------------------------------");
    System.out.println("Status: Successfully completed quizzes and learning modules.");
    System.out.println("=================================================================\n");
}


// ============================= EXIT SCREEN ==================================

static void exitScreen() {
    System.out.println("\n************************************************");
    System.out.println(" Thank you for using Adaptive Learning Dashboard");
    System.out.println(" Keep Learning. Keep Growing. All the best!");
    System.out.println("************************************************\n");
}


// =============================== END OF MAIN MENU ==================================

 public static void main(String[] args){
        new AdaptiveLearningDashboardFinal0000().setVisible(true);
    }


} // END OF CLASS




    

