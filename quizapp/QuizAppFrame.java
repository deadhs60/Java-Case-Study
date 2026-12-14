package quizapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuizAppFrame extends JFrame {

    private static final String CARD_LANDING = "LANDING";
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_GUIDELINES = "GUIDELINES";
    private static final String CARD_ADMIN = "ADMIN";
    private static final String CARD_QUIZ = "QUIZ";

    private static final int QUIZ_DURATION_SECONDS = 10 * 60; // 10 minutes

    private final QuizStore store;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private String currentUser = "";
    private String currentRole = "";

    // Login components
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblLoginError;

    // Guidelines components
    private JLabel lblGuidelinesWelcome;

    // Admin components
    private DefaultListModel<String> adminQuestionListModel;
    private JList<String> adminQuestionList;
    private JTextArea txtAdminPrompt;
    private JTextField txtOpt1;
    private JTextField txtOpt2;
    private JTextField txtOpt3;
    private JTextField txtOpt4;
    private JComboBox<Integer> cmbCorrectOption;
    private JLabel lblAdminStats;

    // Quiz session state & components
    private List<Question> sessionQuestions = new ArrayList<>();
    private int[] selectedAnswers;
    private int currentQuestionIdx = 0;
    private int remainingSeconds = QUIZ_DURATION_SECONDS;
    private Timer countdownTimer;
    private boolean quizSubmitted = false;

    private JLabel lblQuizUser;
    private JLabel lblQuestionCounter;
    private JLabel lblTimerCounter;
    private JTextArea txtQuizQuestion;
    private JPanel quizOptionsContainer;
    private ButtonGroup quizOptionGroup;
    private JRadioButton[] quizRadios;
    private JLabel lblQuizStatus;
    private JButton btnSaveAndNext;

    public QuizAppFrame(QuizStore store) {
        this.store = store;
        setTitle("Java Quiz Portal - Case Study 1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 600);
        setLocationRelativeTo(null);

        initCountdownTimer();

        mainPanel.add(buildLandingPanel(), CARD_LANDING);
        mainPanel.add(buildLoginPanel(), CARD_LOGIN);
        mainPanel.add(buildGuidelinesPanel(), CARD_GUIDELINES);
        mainPanel.add(buildAdminPanel(), CARD_ADMIN);
        mainPanel.add(buildQuizPanel(), CARD_QUIZ);

        add(mainPanel);
        showCard(CARD_LANDING);
    }

    private void initCountdownTimer() {
        countdownTimer = new Timer(1000, e -> {
            remainingSeconds--;
            updateTimerLabel();
            if (remainingSeconds <= 0) {
                countdownTimer.stop();
                finishQuiz(true);
            }
        });
    }

    private void stopCountdownTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
    }

    private void updateTimerLabel() {
        int mins = Math.max(0, remainingSeconds) / 60;
        int secs = Math.max(0, remainingSeconds) % 60;
        lblTimerCounter.setText(String.format("Time Left: %02d:%02d", mins, secs));
        if (remainingSeconds <= 60) {
            lblTimerCounter.setForeground(new Color(180, 30, 30));
        } else {
            lblTimerCounter.setForeground(UIManager.getColor("Label.foreground"));
        }
    }

    private void showCard(String cardName) {
        if (!CARD_QUIZ.equals(cardName)) {
            stopCountdownTimer();
        }
        if (CARD_ADMIN.equals(cardName)) {
            refreshAdminList();
            clearAdminForm();
        } else if (CARD_GUIDELINES.equals(cardName)) {
            lblGuidelinesWelcome.setText("Welcome, " + currentUser + " - Please Read the Guidelines Before Starting");
        }
        cardLayout.show(mainPanel, cardName);
    }

    // =========================================================================
    // 1. LANDING PAGE
    // =========================================================================
    private JPanel buildLandingPanel() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heroPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        JLabel title = new JLabel("Interactive Java Quiz System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
                "Timed online assessment portal designed to test, challenge, and sharpen your Java programming skills",
                SwingConstants.CENTER
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        heroPanel.add(title);
        heroPanel.add(subtitle);

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFocusable(false);
        infoArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        infoArea.setText(
                "Welcome to the Quiz Portal\n\n" +
                "Overview:\n" +
                "  - Question Bank: Includes 20 default multiple-choice questions; each quiz randomly selects 8 questions.\n" +
                "  - Timed Test: Each quiz session runs on a strict 10:00 countdown timer and auto-submits when time expires.\n" +
                "  - Final Evaluation & Review: Answers are graded at the end of the quiz, with a full response status view.\n" +
                "  - Role Access: Admins manage the question bank and conduct quizzes; users view guidelines and start the test.\n\n"
        );

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton btnGoToLogin = new JButton("Proceed to Login ->");
        btnGoToLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnGoToLogin.setPreferredSize(new Dimension(190, 40));
        btnGoToLogin.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            lblLoginError.setText(" ");
            showCard(CARD_LOGIN);
        });
        bottomBar.add(btnGoToLogin);

        root.add(heroPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        root.add(bottomBar, BorderLayout.SOUTH);
        return root;
    }

    // =========================================================================
    // 2. LOGIN PAGE
    // =========================================================================
    private JPanel buildLoginPanel() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Account Login", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        root.add(header, BorderLayout.NORTH);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBorder(BorderFactory.createTitledBorder("Sign In"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);
        lblLoginError = new JLabel(" ", SwingConstants.CENTER);
        lblLoginError.setForeground(new Color(180, 30, 30));
        lblLoginError.setFont(new Font("SansSerif", Font.BOLD, 12));

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.addActionListener(e -> handleLogin());

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formCard.add(btnLogin, gbc);

        gbc.gridy = 3;
        formCard.add(lblLoginError, gbc);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.add(formCard);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBackLanding = new JButton("<- Back to Landing Page");
        btnBackLanding.addActionListener(e -> showCard(CARD_LANDING));
        footer.add(btnBackLanding);

        root.add(centerWrapper, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());
        String role = store.authenticate(user, pass);

        if (role == null) {
            lblLoginError.setText("Invalid username or password.");
            return;
        }

        currentUser = user.trim();
        currentRole = role;
        lblLoginError.setText(" ");

        if ("ADMIN".equals(role)) {
            showCard(CARD_ADMIN);
        } else {
            showCard(CARD_GUIDELINES);
        }
    }

    // =========================================================================
    // 2B. USER GUIDELINES SCREEN (AFTER LOGIN)
    // =========================================================================
    private JPanel buildGuidelinesPanel() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        JLabel title = new JLabel("Test Guidelines & Instructions", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        lblGuidelinesWelcome = new JLabel("", SwingConstants.CENTER);
        lblGuidelinesWelcome.setFont(new Font("SansSerif", Font.PLAIN, 14));

        topPanel.add(title);
        topPanel.add(lblGuidelinesWelcome);

        JTextArea guidelinesArea = new JTextArea();
        guidelinesArea.setEditable(false);
        guidelinesArea.setFocusable(false);
        guidelinesArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        guidelinesArea.setLineWrap(true);
        guidelinesArea.setWrapStyleWord(true);
        guidelinesArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        guidelinesArea.setText(
                "Please read these rules carefully before clicking Start Quiz:\n\n" +
                "  1. Number of Questions: You will receive up to 8 randomly selected questions from the question bank.\n" +
                "  2. Time Limit: You have exactly 10 minutes (10:00) once the quiz starts. The timer begins immediately.\n" +
                "  3. Auto-Submission: When the 10-minute timer reaches 00:00, your test is automatically submitted.\n" +
                "  4. No Immediate Answer Feedback: Selecting an option and moving forward will not show right or wrong status during the test.\n" +
                "  5. Final Score & Review: Your total score is shown at the end, along with an option to inspect every question, option, and right answer."
        );

        JPanel bottomBar = new JPanel(new BorderLayout());
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> showCard(CARD_LOGIN));

        JButton btnStartQuiz = new JButton("Start Quiz");
        btnStartQuiz.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnStartQuiz.setPreferredSize(new Dimension(150, 40));
        btnStartQuiz.addActionListener(e -> startQuizSession());

        bottomBar.add(btnLogout, BorderLayout.WEST);
        bottomBar.add(btnStartQuiz, BorderLayout.EAST);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(guidelinesArea), BorderLayout.CENTER);
        root.add(bottomBar, BorderLayout.SOUTH);
        return root;
    }

    // =========================================================================
    // 3. ADMIN QUESTION MANAGER & QUIZ CONDUCTOR
    // =========================================================================
    private JPanel buildAdminPanel() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topBar = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Admin Console - Manage Questions & Conduct Quiz");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        lblAdminStats = new JLabel("Total Questions: 0");
        lblAdminStats.setFont(new Font("SansSerif", Font.BOLD, 13));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(lblAdminStats, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        adminQuestionListModel = new DefaultListModel<>();
        adminQuestionList = new JList<>(adminQuestionListModel);
        adminQuestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        adminQuestionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedQuestionIntoForm();
            }
        });

        JScrollPane listScroll = new JScrollPane(adminQuestionList);
        listScroll.setPreferredSize(new Dimension(320, 300));
        listScroll.setBorder(BorderFactory.createTitledBorder("Question Bank"));

        JPanel editorPanel = new JPanel(new GridBagLayout());
        editorPanel.setBorder(BorderFactory.createTitledBorder("Add / Modify Question & Answer"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtAdminPrompt = new JTextArea(3, 28);
        txtAdminPrompt.setLineWrap(true);
        txtAdminPrompt.setWrapStyleWord(true);
        JScrollPane promptScroll = new JScrollPane(txtAdminPrompt);

        txtOpt1 = new JTextField();
        txtOpt2 = new JTextField();
        txtOpt3 = new JTextField();
        txtOpt4 = new JTextField();
        cmbCorrectOption = new JComboBox<>(new Integer[]{1, 2, 3, 4});

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        editorPanel.add(new JLabel("Question Prompt:"), gbc);
        gbc.gridy = ++row;
        editorPanel.add(promptScroll, gbc);

        gbc.gridy = ++row; editorPanel.add(new JLabel("Option 1:"), gbc);
        gbc.gridy = ++row; editorPanel.add(txtOpt1, gbc);

        gbc.gridy = ++row; editorPanel.add(new JLabel("Option 2:"), gbc);
        gbc.gridy = ++row; editorPanel.add(txtOpt2, gbc);

        gbc.gridy = ++row; editorPanel.add(new JLabel("Option 3:"), gbc);
        gbc.gridy = ++row; editorPanel.add(txtOpt3, gbc);

        gbc.gridy = ++row; editorPanel.add(new JLabel("Option 4:"), gbc);
        gbc.gridy = ++row; editorPanel.add(txtOpt4, gbc);

        gbc.gridy = ++row; editorPanel.add(new JLabel("Correct Answer (Option 1-4):"), gbc);
        gbc.gridy = ++row; editorPanel.add(cmbCorrectOption, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, editorPanel);
        splitPane.setDividerLocation(330);
        root.add(splitPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnNew = new JButton("Clear Form");
        btnNew.addActionListener(e -> clearAdminForm());

        JButton btnAdd = new JButton("Add Question");
        btnAdd.addActionListener(e -> handleAddQuestion());

        JButton btnUpdate = new JButton("Save Changes");
        btnUpdate.addActionListener(e -> handleUpdateQuestion());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.addActionListener(e -> handleDeleteQuestion());

        JButton btnConductQuiz = new JButton("Conduct Quiz Now ->");
        btnConductQuiz.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConductQuiz.addActionListener(e -> startQuizSession());

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> showCard(CARD_LOGIN));

        actions.add(btnNew);
        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnConductQuiz);
        actions.add(btnLogout);

        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void refreshAdminList() {
        int selected = adminQuestionList.getSelectedIndex();
        adminQuestionListModel.clear();
        List<Question> list = store.getQuestions();
        for (int i = 0; i < list.size(); i++) {
            Question q = list.get(i);
            adminQuestionListModel.addElement((i + 1) + ". " + q.getPrompt() + " [Ans: " + q.getCorrectOptionIndex() + "]");
        }
        lblAdminStats.setText("Total Questions: " + list.size());
        if (selected >= 0 && selected < list.size()) {
            adminQuestionList.setSelectedIndex(selected);
        }
    }

    private void clearAdminForm() {
        adminQuestionList.clearSelection();
        txtAdminPrompt.setText("");
        txtOpt1.setText("");
        txtOpt2.setText("");
        txtOpt3.setText("");
        txtOpt4.setText("");
        cmbCorrectOption.setSelectedIndex(0);
    }

    private void loadSelectedQuestionIntoForm() {
        int idx = adminQuestionList.getSelectedIndex();
        if (idx < 0 || idx >= store.getCount()) {
            return;
        }
        Question q = store.getQuestions().get(idx);
        txtAdminPrompt.setText(q.getPrompt());
        List<String> opts = q.getOptions();
        txtOpt1.setText(opts.get(0));
        txtOpt2.setText(opts.get(1));
        txtOpt3.setText(opts.get(2));
        txtOpt4.setText(opts.get(3));
        cmbCorrectOption.setSelectedItem(q.getCorrectOptionIndex());
    }

    private Question buildQuestionFromForm() {
        String prompt = txtAdminPrompt.getText();
        List<String> opts = List.of(
                txtOpt1.getText().trim(),
                txtOpt2.getText().trim(),
                txtOpt3.getText().trim(),
                txtOpt4.getText().trim()
        );
        int correctIdx = (Integer) cmbCorrectOption.getSelectedItem();
        return new Question(prompt, opts, correctIdx);
    }

    private void handleAddQuestion() {
        try {
            Question q = buildQuestionFromForm();
            store.addQuestion(q);
            refreshAdminList();
            clearAdminForm();
            JOptionPane.showMessageDialog(this, "Question added successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateQuestion() {
        int idx = adminQuestionList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Select a question from the list to modify.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String prompt = txtAdminPrompt.getText();
            List<String> opts = List.of(
                    txtOpt1.getText().trim(),
                    txtOpt2.getText().trim(),
                    txtOpt3.getText().trim(),
                    txtOpt4.getText().trim()
            );
            int correctIdx = (Integer) cmbCorrectOption.getSelectedItem();
            store.updateQuestion(idx, prompt, opts, correctIdx);
            refreshAdminList();
            JOptionPane.showMessageDialog(this, "Question updated successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteQuestion() {
        int idx = adminQuestionList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Select a question to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        store.deleteQuestion(idx);
        refreshAdminList();
        clearAdminForm();
    }

    // =========================================================================
    // 4. TIMED QUIZ EXECUTION SCREEN (RANDOM 8 QUESTIONS, DEFERRED RESULT)
    // =========================================================================
    private JPanel buildQuizPanel() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel statsBar = new JPanel(new GridLayout(1, 3, 10, 0));
        lblQuizUser = new JLabel("Player: ", SwingConstants.LEFT);
        lblQuestionCounter = new JLabel("Question: 0 / 0", SwingConstants.CENTER);
        lblTimerCounter = new JLabel("Time Left: 10:00", SwingConstants.RIGHT);

        Font counterFont = new Font("SansSerif", Font.BOLD, 14);
        lblQuizUser.setFont(counterFont);
        lblQuestionCounter.setFont(counterFont);
        lblTimerCounter.setFont(counterFont);

        statsBar.add(lblQuizUser);
        statsBar.add(lblQuestionCounter);
        statsBar.add(lblTimerCounter);
        root.add(statsBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 12));
        txtQuizQuestion = new JTextArea(3, 40);
        txtQuizQuestion.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtQuizQuestion.setLineWrap(true);
        txtQuizQuestion.setWrapStyleWord(true);
        txtQuizQuestion.setEditable(false);
        txtQuizQuestion.setFocusable(false);
        txtQuizQuestion.setOpaque(false);

        quizOptionsContainer = new JPanel();
        quizOptionsContainer.setLayout(new BoxLayout(quizOptionsContainer, BoxLayout.Y_AXIS));

        center.add(txtQuizQuestion, BorderLayout.NORTH);
        center.add(new JScrollPane(quizOptionsContainer), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 8));
        lblQuizStatus = new JLabel("Answers are evaluated after completing or submitting the test.");
        lblQuizStatus.setFont(new Font("SansSerif", Font.ITALIC, 13));

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnExitToMenu = new JButton("Exit");
        btnExitToMenu.addActionListener(e -> {
            stopCountdownTimer();
            if ("ADMIN".equals(currentRole)) {
                showCard(CARD_ADMIN);
            } else {
                showCard(CARD_GUIDELINES);
            }
        });

        btnSaveAndNext = new JButton("Save & Next");
        btnSaveAndNext.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSaveAndNext.addActionListener(e -> handleSaveAndAdvance());

        rightButtons.add(btnExitToMenu);
        rightButtons.add(btnSaveAndNext);

        bottom.add(lblQuizStatus, BorderLayout.WEST);
        bottom.add(rightButtons, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    private void startQuizSession() {
        sessionQuestions = store.getRandomSessionQuestions(QuizStore.QUESTIONS_PER_SESSION);
        if (sessionQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No questions available in the question bank.",
                    "Empty Quiz",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        selectedAnswers = new int[sessionQuestions.size()];
        currentQuestionIdx = 0;
        remainingSeconds = QUIZ_DURATION_SECONDS;
        quizSubmitted = false;

        lblQuizUser.setText("Player: " + currentUser + " (" + currentRole + ")");
        updateTimerLabel();
        loadQuizQuestion();
        showCard(CARD_QUIZ);
        countdownTimer.start();
    }

    private void loadQuizQuestion() {
        quizOptionsContainer.removeAll();
        quizOptionGroup = new ButtonGroup();

        int total = sessionQuestions.size();
        lblQuestionCounter.setText("Question: " + (currentQuestionIdx + 1) + " / " + total);

        Question q = sessionQuestions.get(currentQuestionIdx);
        txtQuizQuestion.setText("Q" + (currentQuestionIdx + 1) + ": " + q.getPrompt());

        List<String> opts = q.getOptions();
        quizRadios = new JRadioButton[opts.size()];
        for (int i = 0; i < opts.size(); i++) {
            JRadioButton rb = new JRadioButton((i + 1) + ". " + opts.get(i));
            rb.setFont(new Font("SansSerif", Font.PLAIN, 14));
            rb.setFocusPainted(false);
            quizRadios[i] = rb;
            quizOptionGroup.add(rb);
            quizOptionsContainer.add(rb);
            quizOptionsContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        btnSaveAndNext.setText(currentQuestionIdx == total - 1 ? "Submit Quiz" : "Save & Next");
        quizOptionsContainer.revalidate();
        quizOptionsContainer.repaint();
    }

    private void handleSaveAndAdvance() {
        if (quizSubmitted) {
            return;
        }

        int chosen = -1;
        for (int i = 0; i < quizRadios.length; i++) {
            if (quizRadios[i].isSelected()) {
                chosen = i + 1;
                break;
            }
        }

        if (chosen == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an option before continuing.",
                    "No Option Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        selectedAnswers[currentQuestionIdx] = chosen;

        if (currentQuestionIdx < sessionQuestions.size() - 1) {
            currentQuestionIdx++;
            loadQuizQuestion();
        } else {
            finishQuiz(false);
        }
    }

    private void finishQuiz(boolean timedOut) {
        if (quizSubmitted) {
            return;
        }
        quizSubmitted = true;
        stopCountdownTimer();

        int score = 0;
        for (int i = 0; i < sessionQuestions.size(); i++) {
            int ans = selectedAnswers[i];
            if (ans > 0 && sessionQuestions.get(i).isCorrect(ans)) {
                score++;
            }
        }

        int total = sessionQuestions.size();
        double pct = (total > 0) ? (score * 100.0) / total : 0.0;
        String statusNote = timedOut ? "Time expired - test automatically submitted.\n\n" : "Test completed.\n\n";

        String[] options = {"View Response Status", "Exit to Start"};
        int choice = JOptionPane.showOptionDialog(
                this,
                String.format(
                        "%sUser: %s%nFinal Score: %d / %d%nPercentage: %.1f%%",
                        statusNote, currentUser, score, total, pct
                ),
                "Quiz Result",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            showResponseReviewDialog(score, total, pct);
        }

        showCard(CARD_LANDING);
    }

    private void showResponseReviewDialog(int score, int total, double pct) {
        JDialog dialog = new JDialog(this, "Response Status Review", true);
        dialog.setSize(760, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel summaryBanner = new JLabel(
                String.format("User: %s   |   Score: %d / %d (%.1f%%)", currentUser, score, total, pct),
                SwingConstants.CENTER
        );
        summaryBanner.setFont(new Font("SansSerif", Font.BOLD, 15));
        summaryBanner.setBorder(new EmptyBorder(12, 12, 6, 12));
        dialog.add(summaryBanner, BorderLayout.NORTH);

        JPanel cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBorder(new EmptyBorder(8, 14, 14, 14));

        Color correctBg = new Color(232, 248, 236);
        Color wrongBg = new Color(253, 236, 236);
        Color correctFg = new Color(20, 115, 45);
        Color wrongFg = new Color(175, 25, 25);

        for (int i = 0; i < sessionQuestions.size(); i++) {
            Question q = sessionQuestions.get(i);
            int userAns = selectedAnswers[i];
            int rightAns = q.getCorrectOptionIndex();
            boolean isCorrect = (userAns > 0 && q.isCorrect(userAns));

            JPanel qCard = new JPanel(new BorderLayout(6, 6));
            qCard.setBackground(isCorrect ? correctBg : wrongBg);
            qCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isCorrect ? new Color(120, 195, 135) : new Color(220, 130, 130)),
                    new EmptyBorder(10, 12, 10, 12)
            ));

            String badgeText = isCorrect ? "[CORRECT]" : "[WRONG]";
            JLabel lblHeader = new JLabel("Q" + (i + 1) + ". " + q.getPrompt() + "   " + badgeText);
            lblHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblHeader.setForeground(isCorrect ? correctFg : wrongFg);
            qCard.add(lblHeader, BorderLayout.NORTH);

            JPanel optsBox = new JPanel();
            optsBox.setLayout(new BoxLayout(optsBox, BoxLayout.Y_AXIS));
            optsBox.setOpaque(false);

            List<String> opts = q.getOptions();
            for (int j = 0; j < opts.size(); j++) {
                int optNum = j + 1;
                StringBuilder line = new StringBuilder("   " + optNum + ". " + opts.get(j));
                if (optNum == rightAns) {
                    line.append("   <-- Right Option");
                }
                if (optNum == userAns) {
                    line.append("   [Your Selection]");
                }
                JLabel lblOpt = new JLabel(line.toString());
                lblOpt.setFont(new Font("SansSerif", optNum == rightAns || optNum == userAns ? Font.BOLD : Font.PLAIN, 13));
                optsBox.add(lblOpt);
            }
            qCard.add(optsBox, BorderLayout.CENTER);

            String userAnsText = (userAns > 0 && userAns <= opts.size())
                    ? userAns + ". " + opts.get(userAns - 1)
                    : "Not Answered";
            String footerText = String.format(
                    "Your Answer: %s   |   Correct Answer: %d. %s",
                    userAnsText, rightAns, q.getCorrectOptionText()
            );
            JLabel lblFooter = new JLabel(footerText);
            lblFooter.setFont(new Font("SansSerif", Font.ITALIC, 12));
            qCard.add(lblFooter, BorderLayout.SOUTH);

            cardsContainer.add(qCard);
            cardsContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBorder(new EmptyBorder(4, 14, 10, 14));
        JButton btnClose = new JButton("Done & Exit to Start");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClose.addActionListener(e -> dialog.dispose());
        bottomBar.add(btnClose);
        dialog.add(bottomBar, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            QuizStore store = new QuizStore();
            QuizAppFrame frame = new QuizAppFrame(store);
            frame.setVisible(true);
        });
    }
}