import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.*;

public class AdaptiveLearningDashboardEnhanced extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardRoot;

    private String currentUser;
    private String currentStudentID;
    private long sessionStartMillis;

    private Map<String, Map<String, Integer>> scores = new HashMap<>();
    private Map<String, Integer> xp = new HashMap<>();
    private Map<String, Integer> streak = new HashMap<>();
    private Map<String, Long> timeSpent = new HashMap<>();
    private Map<String, String> studentIDs = new HashMap<>();
    private final File DATA_FILE = new File("learning_game_data.txt");

    private JLabel userLabel, idLabel, xpLabel, timeLabel;
    private JProgressBar xpBar;
    private JPanel badgesPanel;

    private JLabel quizTitleLabel, questionLabel, timerLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JButton quizNextButton, quizQuitButton;
    private javax.swing.Timer questionTimer;
    private String currentSubject;
    private String[][] subjectQuestions;
    private int quizIndex, quizScore, timeLeft;
    private int timePerQuestion = 15;
    private long quizStartTime;

    public AdaptiveLearningDashboardEnhanced() {
        super("Adaptive Learning Dashboard — Enhanced Version");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        loadData();

        cardLayout = new CardLayout();
        cardRoot = new JPanel(cardLayout);

        cardRoot.add(buildSplashPanel(), "splash");
        cardRoot.add(buildLoginPanel(), "login");
        cardRoot.add(buildDashboardPanel(), "dashboard");
        cardRoot.add(buildQuizPanel(), "quiz");

        add(cardRoot);
        cardLayout.show(cardRoot, "splash");

        new javax.swing.Timer(2200, e -> {
            ((javax.swing.Timer) e.getSource()).stop();
            cardLayout.show(cardRoot, "login");
        }).start();
    }

    private JPanel buildSplashPanel() {
        JPanel p = new JPanel() {
            float hue = 0f;
            {
                new javax.swing.Timer(40, evt -> {
                    hue += 0.008f;
                    repaint();
                }).start();
            }
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = Color.getHSBColor(hue % 1f, 0.6f, 1f);
                Color c2 = Color.getHSBColor((hue + 0.4f) % 1f, 0.6f, 1f);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
                g2.drawString("Adaptive Learning Dashboard", 260, 320);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                g2.drawString("Enhanced — XP, Time, Topics, Profile", 340, 360);
            }
        };
        return p;
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(null);
        p.setBackground(new Color(30, 34, 40));

        JLabel title = new JLabel("Adaptive Learning — Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBounds(200, 60, 700, 40);
        p.add(title);

        JLabel userLbl = new JLabel("Username:");
        userLbl.setForeground(Color.WHITE);
        userLbl.setBounds(320, 200, 100, 28);
        p.add(userLbl);

        JTextField tfUser = new JTextField();
        tfUser.setBounds(420, 200, 220, 28);
        p.add(tfUser);

        JLabel idLbl = new JLabel("Student ID (optional):");
        idLbl.setForeground(Color.WHITE);
        idLbl.setBounds(280, 250, 150, 28);
        p.add(idLbl);

        JTextField tfID = new JTextField();
        tfID.setBounds(420, 250, 220, 28);
        p.add(tfID);

        JButton bLogin = new JButton("Login");
        bLogin.setBounds(430, 310, 200, 36);
        bLogin.setBackground(new Color(0, 130, 215));
        bLogin.setForeground(Color.WHITE);
        p.add(bLogin);

        JLabel msg = new JLabel("", SwingConstants.CENTER);
        msg.setForeground(Color.ORANGE);
        msg.setBounds(250, 370, 500, 22);
        p.add(msg);

        bLogin.addActionListener(e -> {
            String u = tfUser.getText().trim();
            if (u.isEmpty()) {
                msg.setText("Please enter a username");
                return;
            }
            currentUser = u;
            currentStudentID = tfID.getText().trim();
            if (currentStudentID.isEmpty()) {
                currentStudentID = "ID" + (1000 + new Random().nextInt(9000));
            }
            studentIDs.put(currentUser, currentStudentID);
            scores.putIfAbsent(currentUser, new HashMap<>());
            xp.putIfAbsent(currentUser, 0);
            streak.putIfAbsent(currentUser, 0);
            timeSpent.putIfAbsent(currentUser, 0L);
            streak.put(currentUser, streak.get(currentUser) + 1);
            saveData();
            sessionStartMillis = System.currentTimeMillis();
            updateDashboardLive();
            cardLayout.show(cardRoot, "dashboard");
        });
        return p;
    }

   private JPanel buildDashboardPanel() {
    JPanel p = new JPanel(new BorderLayout());
    p.setBackground(Color.WHITE);

    JLabel header = new JLabel("Adaptive Learning Dashboard", SwingConstants.CENTER);
    header.setFont(new Font("Segoe UI", Font.BOLD, 26));
    header.setForeground(new Color(10, 90, 170));
    header.setBorder(new EmptyBorder(18, 10, 18, 10));
    p.add(header, BorderLayout.NORTH);

    JPanel left = new JPanel();
    left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
    left.setBorder(new EmptyBorder(20, 20, 20, 20));
    left.setBackground(Color.WHITE);
    left.setPreferredSize(new Dimension(300, 0));

    // --- User Info Labels ---
    userLabel = new JLabel("User: -");
    idLabel = new JLabel("Student ID: -");
    xpLabel = new JLabel("XP: 0");
    timeLabel = new JLabel("Time Spent: 0 min");
    for (JLabel l : new JLabel[]{userLabel, idLabel, xpLabel, timeLabel}) {
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(l);
        left.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    // --- XP Progress Bar ---
    xpBar = new JProgressBar(0, 1000);
    xpBar.setValue(0);
    xpBar.setStringPainted(true);
    xpBar.setPreferredSize(new Dimension(260, 24));
    left.add(xpBar);
    left.add(Box.createRigidArea(new Dimension(0, 16)));

    // --- Quiz Buttons ---
    JButton btnJava = makeQuizButton("Java");
    JButton btnHTML = makeQuizButton("HTML");
    JButton btnMath = makeQuizButton("Math");
    left.add(btnJava);
    left.add(btnHTML);
    left.add(btnMath);
    left.add(Box.createRigidArea(new Dimension(0, 12)));

    // --- Leaderboard Button ---
    JButton btnLeaderboard = new JButton("Leaderboard");
    btnLeaderboard.setBackground(new Color(80, 160, 80));
    btnLeaderboard.setForeground(Color.WHITE);
    btnLeaderboard.addActionListener(e -> showLeaderboardsDialog());
    left.add(btnLeaderboard);
    left.add(Box.createRigidArea(new Dimension(0, 12)));

    // --- Badges Panel ---
    badgesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
    badgesPanel.setBackground(Color.WHITE);
    badgesPanel.setBorder(BorderFactory.createTitledBorder("Badges"));
    badgesPanel.setPreferredSize(new Dimension(260, 120));
    left.add(badgesPanel);
    left.add(Box.createRigidArea(new Dimension(0, 12)));

    // --- Videos Panel ---
    JPanel videosPanel = new JPanel();
    videosPanel.setLayout(new BoxLayout(videosPanel, BoxLayout.Y_AXIS));
    videosPanel.setBackground(Color.WHITE);
    videosPanel.setBorder(BorderFactory.createTitledBorder("Video Resources"));
    videosPanel.setPreferredSize(new Dimension(260, 180));

    addVideoButton("Java Tutorial", "https://www.youtube.com/watch?v=grEKMHGYyns", videosPanel);
    addVideoButton("HTML Full Course", "https://www.youtube.com/watch?v=pQN-pnXPaVg", videosPanel);
    addVideoButton("Math Basics", "https://www.youtube.com/watch?v=X98-TJRMZRk&pp=ygUMbWF0aHMgYmFzaWNz", videosPanel);

    left.add(videosPanel);
    left.add(Box.createRigidArea(new Dimension(0, 12)));

    // --- Notes Panel ---
    JPanel notesPanel = new JPanel();
    notesPanel.setLayout(new BoxLayout(notesPanel, BoxLayout.Y_AXIS));
    notesPanel.setBackground(Color.WHITE);
    notesPanel.setBorder(BorderFactory.createTitledBorder("Theory Notes"));
    notesPanel.setPreferredSize(new Dimension(260, 180));

    addNotesButton("Java Notes", "resources/java_notes.html", notesPanel);
    addNotesButton("HTML Notes", "resources/html_notes.html", notesPanel);
    addNotesButton("Math Notes", "resources/math_notes.html", notesPanel);

    left.add(notesPanel);

    p.add(left, BorderLayout.WEST);

    // --- Main Info / Dashboard Content ---
    JEditorPane info = new JEditorPane("text/html", getDashboardHTML());
    info.setEditable(false);
    JScrollPane scroll = new JScrollPane(info);
    p.add(scroll, BorderLayout.CENTER);

    return p;
}

// --- Helper method to add Video Buttons ---
private void addVideoButton(String title, String url, JPanel parent) {
    JButton btn = new JButton(title);
    btn.setBackground(new Color(0, 180, 130));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    btn.addActionListener(e -> {
        try {
            Desktop.getDesktop().browse(new java.net.URI(url));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open link");
        }
    });
    parent.add(btn);
    parent.add(Box.createRigidArea(new Dimension(0, 6)));
}

// --- Helper method to add Notes Buttons ---
private void addNotesButton(String title, String filePath, JPanel parent) {
    JButton btn = new JButton(title);
    btn.setBackground(new Color(180, 120, 220));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    btn.addActionListener(e -> {
        try {
            JDialog dialog = new JDialog(this, title, true);
            JEditorPane ep = new JEditorPane("text/html",
                    new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath))));
            ep.setEditable(false);
            dialog.add(new JScrollPane(ep));
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to load notes");
        }
    });
    parent.add(btn);
    parent.add(Box.createRigidArea(new Dimension(0, 6)));
}
private JButton makeQuizButton(String subject) {
    JButton b = new JButton("Take " + subject + " Quiz");
    b.setBackground(new Color(0, 130, 215));
    b.setForeground(Color.WHITE);
    b.setFocusPainted(false);
    b.setAlignmentX(Component.LEFT_ALIGNMENT);
    b.addActionListener(e -> startQuizEmbedded(subject));
    return b;
}
    private JPanel buildQuizPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(10, 10, 10, 10));
        quizTitleLabel = new JLabel("Quiz", SwingConstants.CENTER);
        quizTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        timerLabel = new JLabel("Time: 0s", SwingConstants.RIGHT);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        top.add(quizTitleLabel, BorderLayout.CENTER);
        top.add(timerLabel, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(18, 48, 18, 48));
        questionLabel = new JLabel("Question appears here", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        center.add(questionLabel);
        center.add(Box.createRigidArea(new Dimension(0, 18)));

        optionsGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton("Option " + (i + 1));
            optionButtons[i].setFont(new Font("Segoe UI", Font.PLAIN, 16));
            optionsGroup.add(optionButtons[i]);
            center.add(optionButtons[i]);
            center.add(Box.createRigidArea(new Dimension(0, 6)));
        }
        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        quizQuitButton = new JButton("Quit");
        quizNextButton = new JButton("Next");
        quizQuitButton.setBackground(new Color(200, 60, 60));
        quizQuitButton.setForeground(Color.WHITE);
        quizNextButton.setBackground(new Color(0, 130, 215));
        quizNextButton.setForeground(Color.WHITE);
        bottom.add(quizQuitButton);
        bottom.add(quizNextButton);
        panel.add(bottom, BorderLayout.SOUTH);

        quizQuitButton.addActionListener(e -> {
            if (questionTimer != null) questionTimer.stop();
            updateTimeSpent();
            cardLayout.show(cardRoot, "dashboard");
        });
        quizNextButton.addActionListener(e -> proceedToNextQuestion());
        return panel;
    }

    private void startQuizEmbedded(String subject) {
        currentSubject = subject;
        quizStartTime = System.currentTimeMillis();

        // Questions
        if (subject.equals("Java")) {
            subjectQuestions = new String[][]{
                    {"Which keyword is used for inheritance in Java?", "extends", "implements", "inherits", "super", "0"},
                    {"Which collection stores unique elements?", "HashMap", "ArrayList", "HashSet", "Vector", "2"},
                    {"Thread priority in Java is?","long","Float","double","Integer","3"},
                    {"What is the superclass of every class in Java?","String class","Object class","Abstract class","ArrayList class","1"}
            };
        } else if (subject.equals("HTML")) {
            subjectQuestions = new String[][]{
                    {"Which tag defines a hyperlink?", "<a>", "<link>", "<href>", "<url>", "0"},
                    {"Which tag inserts a line break?", "<br>", "<lb>", "<break>", "<newline>", "0"},
                    {"Which attribute specifies image source?", "src", "href", "alt", "img", "0"},
                    {"Which tag denotes a table row?", "<tr>", "<td>", "<th>", "<table>", "0"}
            };
        } else {
            subjectQuestions = new String[][]{
                    {"2 + 3 * 4 = ?", "14", "20", "24", "12", "0"},
                    {"√64 = ?", "6", "7", "8", "9", "2"},
                    {"(10 + 2)^2 = ?", "100", "121", "144", "196", "2"},
                    {"What is the average of the numbers:0,0,4,10,5, and 5?","2","3","4","5","2"}
            };
        }

        quizIndex = 0;
        quizScore = 0;
        loadQuestionAtIndex(0);
        cardLayout.show(cardRoot, "quiz");
    }

    private void loadQuestionAtIndex(int idx) {
        if (idx >= subjectQuestions.length) {
            finishQuiz();
            return;
        }
        if (questionTimer != null) questionTimer.stop();

        String[] qRow = subjectQuestions[idx];
        questionLabel.setText("<html><div style='text-align:center;'>" + qRow[0] + "</div></html>");
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(qRow[i + 1]);
            optionButtons[i].setSelected(false);
        }

        timeLeft = timePerQuestion;
        timerLabel.setText("Time left: " + timeLeft + "s");
        questionTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            if (timeLeft < 0) {
                ((javax.swing.Timer) e.getSource()).stop();
                proceedToNextQuestion();
            } else {
                timerLabel.setText("Time left: " + timeLeft + "s");
            }
        });
        questionTimer.start();
    }

    private void proceedToNextQuestion() {
        if (quizIndex < subjectQuestions.length) {
            int correct = Integer.parseInt(subjectQuestions[quizIndex][5]);
            int selected = -1;
            for (int i = 0; i < 4; i++) if (optionButtons[i].isSelected()) selected = i;
            if (selected == correct) quizScore++;
        }
        quizIndex++;
        if (quizIndex < subjectQuestions.length) loadQuestionAtIndex(quizIndex);
        else finishQuiz();
    }

    private void finishQuiz() {
        if (questionTimer != null) questionTimer.stop();
        long quizTimeMs = System.currentTimeMillis() - quizStartTime;

        Map<String, Integer> userMap = scores.get(currentUser);
        userMap.put(currentSubject, quizScore);
        int gainedXP = quizScore * 50;
        xp.put(currentUser, xp.getOrDefault(currentUser, 0) + gainedXP);
        timeSpent.put(currentUser, timeSpent.getOrDefault(currentUser, 0L) + quizTimeMs);
        saveData();
        updateDashboardLive();

        String rec = getRecommendedTopics(currentSubject, quizScore);

        JOptionPane.showMessageDialog(this,
                "Quiz Complete!\nScore: " + quizScore + "/" + subjectQuestions.length +
                        "\nXP: +" + gainedXP +
                        "\nTime: " + (quizTimeMs / 60000.0) + " min\n" +
                        rec,
                "Quiz Result", JOptionPane.INFORMATION_MESSAGE);

        updateTimeSpent();
        cardLayout.show(cardRoot, "dashboard");
    }

    private String getRecommendedTopics(String subject, int score) {
        if (score >= 3) return "✅ Great job! You’re mastering " + subject + ".";
        if (score == 2) return "📘 Review core " + subject + " concepts.";
        return "📕 Recommended: Revisit basics of " + subject + ".";
    }

    private String getDashboardHTML() {
        return "<html><body style='font-family:Segoe UI; color:#333;'>"
                + "<h2>Welcome to your personalized dashboard</h2>"
                + "<p>Track your learning progress, XP, and performance insights.</p>"
                + "<ul><li>Time spent updates automatically</li>"
                + "<li>Badges unlock at XP milestones</li>"
                + "<li>Leaderboards show top learners</li></ul></body></html>";
    }

    private void updateDashboardLive() {
        if (currentUser == null) return;
        userLabel.setText("User: " + currentUser);
        idLabel.setText("Student ID: " + currentStudentID);
        xpLabel.setText("XP: " + xp.getOrDefault(currentUser, 0));
        xpBar.setValue(Math.min(xp.getOrDefault(currentUser, 0), 1000));
        long minutes = timeSpent.getOrDefault(currentUser, 0L) / 60000;
        timeLabel.setText("Time Spent: " + minutes + " min");
        updateBadges();
    }

    private void updateTimeSpent() {
        if (currentUser != null && sessionStartMillis > 0) {
            long session = System.currentTimeMillis() - sessionStartMillis;
            timeSpent.put(currentUser, timeSpent.getOrDefault(currentUser, 0L) + session);
            saveData();
            updateDashboardLive();
        }
    }

    private void updateBadges() {
        badgesPanel.removeAll();
        int x = xp.getOrDefault(currentUser, 0);
        if (x >= 200) badgesPanel.add(new JLabel("🌱 Learner"));
        if (x >= 400) badgesPanel.add(new JLabel("🔥 Consistent"));
        if (x >= 600) badgesPanel.add(new JLabel("⭐ Achiever"));
        if (x >= 800) badgesPanel.add(new JLabel("🏆 Master"));
        badgesPanel.revalidate();
        badgesPanel.repaint();
    }

    private void showLeaderboardsDialog() {
        StringBuilder sb = new StringBuilder("<html><body><table border=1 cellpadding=4>");
        sb.append("<tr><th>User</th><th>XP</th><th>Time (min)</th></tr>");
        java.util.List<String> users = new ArrayList<>(xp.keySet());
        users.sort((a, b) -> Integer.compare(xp.get(b), xp.get(a)));
        for (String u : users) {
            long mins = timeSpent.getOrDefault(u, 0L) / 60000;
            sb.append("<tr><td>").append(u).append("</td><td>")
                    .append(xp.get(u)).append("</td><td>")
                    .append(mins).append("</td></tr>");
        }
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(this, new JLabel(sb.toString()), "Leaderboard", JOptionPane.PLAIN_MESSAGE);
    }

    private void saveData() {
        try (PrintWriter pw = new PrintWriter(DATA_FILE)) {
            for (String u : xp.keySet()) {
                pw.printf("%s;%s;%d;%d;%d%n", u, studentIDs.getOrDefault(u, "-"), xp.get(u),
                        streak.getOrDefault(u, 0), timeSpent.getOrDefault(u, 0L));
            }
        } catch (Exception ignored) {}
    }

    private void loadData() {
        if (!DATA_FILE.exists()) return;
        try (Scanner sc = new Scanner(DATA_FILE)) {
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(";");
                if (parts.length >= 5) {
                    studentIDs.put(parts[0], parts[1]);
                    xp.put(parts[0], Integer.parseInt(parts[2]));
                    streak.put(parts[0], Integer.parseInt(parts[3]));
                    timeSpent.put(parts[0], Long.parseLong(parts[4]));
                }
            }
        } catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdaptiveLearningDashboardEnhanced().setVisible(true));
    }
}
