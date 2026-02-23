import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RockPaperScissorsFrame extends JFrame {

    private JButton btnRock;
    private JButton btnPaper;
    private JButton btnScissors;
    private JButton btnQuit;

    private JTextField tfPlayerWins;
    private JTextField tfComputerWins;
    private JTextField tfTies;

    private JTextArea taHistory;

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    private int playerRockCount = 0;
    private int playerPaperCount = 0;
    private int playerScissorsCount = 0;

    private String lastPlayerMove = null;

    private final Strategy cheatStrategy = new Cheat();
    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy leastUsedStrategy = new LeastUsed();
    private final Strategy mostUsedStrategy = new MostUsed();
    private final Strategy lastUsedStrategy = new LastUsed();

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors Game");
        initUI();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Rock Paper Scissors Game", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        JPanel movesPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        movesPanel.setBorder(new TitledBorder("Choose Your Move"));

        btnRock = new JButton("Rock", loadIcon("rock.png"));
        btnPaper = new JButton("Paper", loadIcon("paper.png"));
        btnScissors = new JButton("Scissors", loadIcon("scissors.png"));
        btnQuit = new JButton("Quit");

        Dimension buttonSize = new Dimension(160, 50);
        for (JButton b : new JButton[]{btnRock, btnPaper, btnScissors, btnQuit}) {
            b.setPreferredSize(buttonSize);
            movesPanel.add(b);
        }
        add(movesPanel, BorderLayout.WEST);

        taHistory = new JTextArea();
        taHistory.setEditable(false);
        taHistory.setLineWrap(true);
        taHistory.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(taHistory);
        scroll.setBorder(new TitledBorder("Game Results"));
        add(scroll, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new GridBagLayout());
        statsPanel.setBorder(new TitledBorder("Stats"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;

        tfPlayerWins = createReadOnlyField("0");
        tfComputerWins = createReadOnlyField("0");
        tfTies = createReadOnlyField("0");

        int row = 0;
        addRow(statsPanel, gbc, row++, new JLabel("Player Wins:"), tfPlayerWins);
        addRow(statsPanel, gbc, row++, new JLabel("Computer Wins:"), tfComputerWins);
        addRow(statsPanel, gbc, row, new JLabel("Ties:"), tfTies);

        add(statsPanel, BorderLayout.SOUTH);

        ActionListener moveListener = new MoveListener();
        btnRock.addActionListener(moveListener);
        btnPaper.addActionListener(moveListener);
        btnScissors.addActionListener(moveListener);
        btnQuit.addActionListener(e -> System.exit(0));
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, JComponent label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; panel.add(label, gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(field, gbc);
    }

    private JTextField createReadOnlyField(String text) {
        JTextField tf = new JTextField(text, 6);
        tf.setEditable(false);
        tf.setHorizontalAlignment(SwingConstants.RIGHT);
        return tf;
    }

    private ImageIcon loadIcon(String fileName) {
        try {
            URL url = getClass().getResource("/" + fileName);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private class MoveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String playerMove = null;
            Object src = e.getSource();
            if (src == btnRock) playerMove = "R";
            else if (src == btnPaper) playerMove = "P";
            else if (src == btnScissors) playerMove = "S";

            if (playerMove == null) return;

            int roll = ThreadLocalRandom.current().nextInt(1, 101);
            Strategy strategy;
            if (roll <= 10) strategy = cheatStrategy;
            else if (roll <= 30) strategy = leastUsedStrategy;
            else if (roll <= 50) strategy = mostUsedStrategy;
            else if (roll <= 70) strategy = lastUsedStrategy;
            else strategy = randomStrategy;

            String computerMove = strategy.getMove(playerMove);

            String result = determineResult(playerMove, computerMove);

            String message = buildRoundMessage(playerMove, computerMove, result, strategy.getName());
            appendHistory(message);

            switch (result) {
                case "Player":
                    playerWins++;
                    tfPlayerWins.setText(String.valueOf(playerWins));
                    break;
                case "Computer":
                    computerWins++;
                    tfComputerWins.setText(String.valueOf(computerWins));
                    break;
                default:
                    ties++;
                    tfTies.setText(String.valueOf(ties));
            }

            incrementPlayerMoveCount(playerMove);
            lastPlayerMove = playerMove;
        }
    }

    private void incrementPlayerMoveCount(String playerMove) {
        switch (playerMove) {
            case "R": playerRockCount++; break;
            case "P": playerPaperCount++; break;
            case "S": playerScissorsCount++; break;
        }
    }

    private String buildRoundMessage(String playerMove, String computerMove, String winner, String strategyName) {
        String playerWord = toWord(playerMove);
        String computerWord = toWord(computerMove);

        String action = actionVerb(playerMove, computerMove);
        String outcome;
        if ("Tie".equals(winner)) {
            outcome = "It's a tie!";
            return String.format("%s vs %s. %s (Computer: %s)", playerWord, computerWord, outcome, strategyName);
        } else if ("Player".equals(winner)) {
            return String.format("%s %s %s. (Player wins! Computer: %s)", playerWord, action, computerWord, strategyName);
        } else {
            String compAction = actionVerb(computerMove, playerMove);
            return String.format("%s %s %s. (Computer wins! Computer: %s)", computerWord, compAction, playerWord, strategyName);
        }
    }

    private void appendHistory(String line) {
        taHistory.append(line);
        taHistory.append("\n");
        taHistory.setCaretPosition(taHistory.getDocument().getLength());
    }

    private String determineResult(String playerMove, String computerMove) {
        if (playerMove.equals(computerMove)) return "Tie";
        if (beats(playerMove, computerMove)) return "Player";
        return "Computer";
    }

    private boolean beats(String a, String b) {
        return ("R".equals(a) && "S".equals(b)) ||
               ("P".equals(a) && "R".equals(b)) ||
               ("S".equals(a) && "P".equals(b));
    }

    private String toWord(String move) {
        switch (move) {
            case "R": return "Rock";
            case "P": return "Paper";
            case "S": return "Scissors";
            default: return "?";
        }
    }

    private String actionVerb(String winnerMove, String loserMove) {
        if ("R".equals(winnerMove) && "S".equals(loserMove)) return "breaks";
        if ("P".equals(winnerMove) && "R".equals(loserMove)) return "covers";
        if ("S".equals(winnerMove) && "P".equals(loserMove)) return "cuts";
        return "vs";
    }

    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int min = Math.min(playerRockCount, Math.min(playerPaperCount, playerScissorsCount));
            List<String> least = new ArrayList<>();
            if (playerRockCount == min) least.add("R");
            if (playerPaperCount == min) least.add("P");
            if (playerScissorsCount == min) least.add("S");
            String target = pickRandom(least);
            return counterMove(target);
        }

        @Override
        public String getName() { return "Least Used"; }
    }

    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int max = Math.max(playerRockCount, Math.max(playerPaperCount, playerScissorsCount));
            List<String> most = new ArrayList<>();
            if (playerRockCount == max) most.add("R");
            if (playerPaperCount == max) most.add("P");
            if (playerScissorsCount == max) most.add("S");
            String target = pickRandom(most);
            return counterMove(target);
        }

        @Override
        public String getName() { return "Most Used"; }
    }

    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                return randomStrategy.getMove(playerMove);
            }
            return counterMove(lastPlayerMove);
        }

        @Override
        public String getName() { return "Last Used"; }
    }

    private String counterMove(String move) {
        switch (move) {
            case "R": return "P";
            case "P": return "S";
            case "S": return "R";
            default: return randomStrategy.getMove(null);
        }
    }

    private String pickRandom(List<String> options) {
        if (options == null || options.isEmpty()) return randomStrategy.getMove(null);
        int idx = ThreadLocalRandom.current().nextInt(options.size());
        return options.get(idx);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RockPaperScissorsFrame().setVisible(true));
    }
}
