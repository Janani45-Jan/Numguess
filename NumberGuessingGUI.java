
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.util.Random;

public class NumberGuessingGUI extends JFrame {

    // Game settings
    private final Random random = new Random();
    private int targetNumber;
    private int attempts;
    private int maxAttempts;
    private int wins = 0;
    private int losses = 0;
    private boolean gameActive = false;

    // Player and timer
    private String playerName = "";
    private long startTime;
    private long elapsedSeconds = 0;

    // Local leaderboard
    private final File leaderboardFile = new File("leaderboard.txt");

    // GUI components
    private JTextField playerField;
    private JTextField guessField;
    private JComboBox<String> difficultyBox;

    private JLabel statusLabel;
    private JLabel attemptsLabel;
    private JLabel timerLabel;
    private JLabel scoreLabel;

    private JButton startButton;
    private JButton guessButton;
    private JButton playAgainButton;
    private JButton historyButton;

    private JTextArea historyArea;
    private JTextArea leaderboardArea;

    // Timers
    private Timer clockTimer;
    private Timer animationTimer;
    private int animationStep = 0;

    public NumberGuessingGUI() {

        setTitle("Number Guessing Game");
        setSize(1000, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createInterface();

        clockTimer = new Timer(1000, e -> updateClock());

        loadLeaderboard();
    }

    // Create interface
    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(240, 235, 255));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Heading
        JLabel heading = new JLabel(
                "NUMBER GUESSING GAME",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(new Color(90, 50, 150));

        JLabel subtitle = new JLabel(
                "Guess the secret number and become the champion!",
                SwingConstants.CENTER);

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setOpaque(false);
        headingPanel.add(heading);
        headingPanel.add(subtitle);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        // Game controls using GridBagLayout
        JPanel gamePanel = new JPanel(new GridBagLayout());
        gamePanel.setBackground(Color.WHITE);

        gamePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(190, 170, 230), 2),
                        BorderFactory.createEmptyBorder(20, 25, 20, 25)));

        // Player name box
        playerField = new JTextField();
        playerField.setFont(new Font("Arial", Font.PLAIN, 16));
        playerField.setPreferredSize(new Dimension(400, 42));
        playerField.setBorder(
                new LineBorder(new Color(130, 100, 190), 2));

        // Difficulty box
        difficultyBox = new JComboBox<>(
                new String[]{"Easy", "Medium", "Hard"});

        difficultyBox.setFont(new Font("Arial", Font.PLAIN, 16));
        difficultyBox.setPreferredSize(new Dimension(400, 42));

        // Guess box
        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.PLAIN, 16));
        guessField.setPreferredSize(new Dimension(400, 42));

        // Buttons
        startButton = new JButton("Start Game");
        guessButton = new JButton("Submit Guess");
        playAgainButton = new JButton("Play Again");
        historyButton = new JButton("View Game History");

        // Labels
        statusLabel = new JLabel(
                "Enter your name and start a game.");

        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        attemptsLabel = new JLabel("Attempts: 0 / 0");
        timerLabel = new JLabel("Time: 0 seconds");
        scoreLabel = new JLabel("Wins: 0    Losses: 0");

        attemptsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timerLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Style buttons
        styleButton(startButton);
        styleButton(guessButton);
        styleButton(playAgainButton);
        styleButton(historyButton);

        // Add controls with fixed row spacing
        addRow(gamePanel, "Player Name:", playerField, 0);
        addRow(gamePanel, "Difficulty:", difficultyBox, 1);
        addRow(gamePanel, "Start:", startButton, 2);
        addRow(gamePanel, "Enter Your Guess:", guessField, 3);
        addRow(gamePanel, "Action:", guessButton, 4);
        addRow(gamePanel, "New Round:", playAgainButton, 5);
        addRow(gamePanel, "Game Records:", historyButton, 6);
        addRow(gamePanel, "Game Status:", statusLabel, 7);
        addRow(gamePanel, "Attempts:", attemptsLabel, 8);
        addRow(gamePanel, "Round Timer:", timerLabel, 9);
        addRow(gamePanel, "Overall Score:", scoreLabel, 10);

        // Initial button states
        guessButton.setEnabled(false);
        playAgainButton.setEnabled(false);
        guessField.setEnabled(false);

        // History area
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        // Leaderboard area
        leaderboardArea = new JTextArea();
        leaderboardArea.setEditable(false);
        leaderboardArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JPanel historyPanel = createTextPanel(
                "ROUND HISTORY", historyArea);

        JPanel leaderboardPanel = createTextPanel(
                "TOP 10 LEADERBOARD", leaderboardArea);

        JPanel bottomPanel = new JPanel(
                new GridLayout(1, 2, 12, 0));

        bottomPanel.setOpaque(false);
        bottomPanel.add(historyPanel);
        bottomPanel.add(leaderboardPanel);

        // Center layout
        JPanel centerPanel = new JPanel(
                new BorderLayout(12, 12));

        centerPanel.setOpaque(false);
        centerPanel.add(gamePanel, BorderLayout.CENTER);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Button actions
        startButton.addActionListener(e -> startGame());
        guessButton.addActionListener(e -> checkGuess());
        playAgainButton.addActionListener(e -> startGame());
        historyButton.addActionListener(e -> showGameHistory());

        guessField.addActionListener(e -> checkGuess());
    }

    // Add a label and component in one row
    private void addRow(
            JPanel panel,
            String labelText,
            JComponent component,
            int row) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridy = row;
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label column
        gbc.gridx = 0;
        gbc.weightx = 0.35;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(label, gbc);

        // Input/control column
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        gbc.ipady = 8;

        panel.add(component, gbc);
    }

    // Create history and leaderboard panels
    private JPanel createTextPanel(
            String title,
            JTextArea area) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                new Color(170, 150, 210)),
                        title));

        JScrollPane scrollPane = new JScrollPane(area);

        scrollPane.setPreferredSize(new Dimension(400, 170));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setBackground(new Color(115, 75, 180));
        button.setForeground(Color.WHITE);

        button.setFont(new Font("Arial", Font.BOLD, 14));

        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(300, 38));
    }

    // Start a new game
    private void startGame() {

        if (gameActive) {
            return;
        }

        String enteredName = playerField.getText().trim();

        if (enteredName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your name first.");

            return;
        }

        playerName = enteredName
                .replace("|", "/")
                .replace("\n", " ")
                .replace("\r", " ");

        String difficulty =
                (String) difficultyBox.getSelectedItem();

        if ("Easy".equals(difficulty)) {

            targetNumber = random.nextInt(50) + 1;
            maxAttempts = 10;

        } else if ("Medium".equals(difficulty)) {

            targetNumber = random.nextInt(100) + 1;
            maxAttempts = 7;

        } else {

            targetNumber = random.nextInt(200) + 1;
            maxAttempts = 5;
        }

        attempts = 0;
        elapsedSeconds = 0;

        startTime = System.currentTimeMillis();
        gameActive = true;

        statusLabel.setText(
                "Game started! Make your first guess.");

        statusLabel.setForeground(new Color(70, 70, 150));

        attemptsLabel.setText(
                "Attempts: 0 / " + maxAttempts);

        timerLabel.setText("Time: 0 seconds");

        guessField.setText("");
        guessField.setEnabled(true);

        guessButton.setEnabled(true);
        startButton.setEnabled(false);
        playAgainButton.setEnabled(false);

        playerField.setEnabled(false);
        difficultyBox.setEnabled(false);

        guessField.requestFocusInWindow();

        clockTimer.start();

        historyArea.append(
                "\n" + playerName
                        + " started a new "
                        + difficulty + " round.\n");
    }

    // Check the player's guess
    private void checkGuess() {

        if (!gameActive) {
            return;
        }

        String input = guessField.getText().trim();

        int guess;

        try {

            guess = Integer.parseInt(input);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number.");

            guessField.setText("");
            return;
        }

        int maximumNumber = getMaximumNumber();

        if (guess < 1 || guess > maximumNumber) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a number between 1 and "
                            + maximumNumber + ".");

            guessField.setText("");
            return;
        }

        attempts++;

        attemptsLabel.setText(
                "Attempts: " + attempts
                        + " / " + maxAttempts);

        // Correct guess
        if (guess == targetNumber) {

            wins++;

            finishRound();

            statusLabel.setText(
                    "CORRECT! You won, " + playerName + "!");

            statusLabel.setForeground(new Color(20, 150, 60));

            playSound();
            startWinningAnimation();

            historyArea.append(
                    playerName + " won in "
                            + attempts + " attempts and "
                            + elapsedSeconds + " seconds.\n");

            saveScore();
            updateScore();

            GameDataManager.saveGame(
                    playerName,
                    (String) difficultyBox.getSelectedItem(),
                    attempts,
                    (int) elapsedSeconds,
                    "WIN"
            );

            loadLeaderboard();
        }

        // Maximum attempts reached
        else if (attempts >= maxAttempts) {

            losses++;

            finishRound();

            statusLabel.setText(
                    "You Lost! The number was " + targetNumber);

            statusLabel.setForeground(Color.RED);

            playSound();

            historyArea.append(
                    playerName + " lost. Answer: "
                            + targetNumber + "\n");

            updateScore();

            GameDataManager.saveGame(
                    playerName,
                    (String) difficultyBox.getSelectedItem(),
                    attempts,
                    (int) elapsedSeconds,
                    "LOSS"
            );

            loadLeaderboard();
        }

        // Guess is too high
        else if (guess > targetNumber) {

            statusLabel.setText(
                    "Too High! Try a smaller number.");

            statusLabel.setForeground(new Color(200, 100, 20));

            playSound();
        }

        // Guess is too low
        else {

            statusLabel.setText(
                    "Too Low! Try a bigger number.");

            statusLabel.setForeground(new Color(50, 100, 200));

            playSound();
        }

        guessField.setText("");
        guessField.requestFocusInWindow();
    }

    // Get maximum number
    private int getMaximumNumber() {

        String difficulty =
                (String) difficultyBox.getSelectedItem();

        if ("Easy".equals(difficulty)) {
            return 50;
        } else if ("Medium".equals(difficulty)) {
            return 100;
        } else {
            return 200;
        }
    }

    // Finish current round
    private void finishRound() {

        gameActive = false;

        clockTimer.stop();

        guessField.setEnabled(false);
        guessButton.setEnabled(false);

        startButton.setEnabled(true);
        playAgainButton.setEnabled(true);

        playerField.setEnabled(true);
        difficultyBox.setEnabled(true);

        startButton.setText("Start New Game");
    }

    // Update timer
    private void updateClock() {

        if (gameActive) {

            elapsedSeconds =
                    (System.currentTimeMillis()
                            - startTime) / 1000;

            timerLabel.setText(
                    "Time: " + elapsedSeconds + " seconds");
        }
    }

    // Sound effect
    private void playSound() {

        Toolkit.getDefaultToolkit().beep();
    }

    // Winning animation
    private void startWinningAnimation() {

        if (animationTimer != null
                && animationTimer.isRunning()) {

            animationTimer.stop();
        }

        animationStep = 0;

        animationTimer = new Timer(250, e -> {

            if (animationStep % 2 == 0) {

                statusLabel.setForeground(
                        new Color(20, 150, 60));

            } else {

                statusLabel.setForeground(
                        new Color(130, 60, 200));
            }

            animationStep++;

            if (animationStep >= 12) {

                animationTimer.stop();

                statusLabel.setForeground(
                        new Color(20, 150, 60));
            }
        });

        animationTimer.start();
    }

    // Update score
    private void updateScore() {

        scoreLabel.setText(
                "Wins: " + wins
                        + "    Losses: " + losses);
    }

    // Save winning score to local file
    private void saveScore() {

        String difficulty =
                (String) difficultyBox.getSelectedItem();

        String record = playerName + "|"
                + difficulty + "|"
                + attempts + "|"
                + elapsedSeconds;

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(leaderboardFile, true))) {

            writer.write(record);
            writer.newLine();

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save leaderboard.");
        }
    }

    // Load leaderboard from MySQL
    private void loadLeaderboard() {

        leaderboardArea.setText(
                LeaderboardManager.getLeaderboard());
    }

    // Display game history from MySQL
    private void showGameHistory() {

        String currentPlayer = playerField.getText().trim();

        if (currentPlayer.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your player name first!");

            return;
        }

        String history =
                GameHistoryManager.getGameHistory(currentPlayer);

        JTextArea historyDisplay = new JTextArea(history);

        historyDisplay.setEditable(false);

        historyDisplay.setFont(
                new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(historyDisplay);

        scrollPane.setPreferredSize(
                new Dimension(450, 350));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Your Game History",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            NumberGuessingGUI game =
                    new NumberGuessingGUI();

            game.setVisible(true);
        });
    }
}
