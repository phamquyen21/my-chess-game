package chess.ui;

import chess.model.Game;
import chess.model.Move;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class ChessFrame extends JFrame {
    private static final Color SIDEBAR_BG = new Color(247, 245, 240);
    private static final Color STATUS_NORMAL_BG = new Color(228, 238, 248);
    private static final Color STATUS_CHECK_BG = new Color(253, 226, 224);
    private static final Color STATUS_END_BG = new Color(224, 245, 228);

    private final Game game;
    private final BoardPanel boardPanel;
    private final JLabel modeLabel;
    private final JLabel statusLabel;
    private final JTextArea historyArea;
    private final JButton undoButton;
    private final Timer aiTimer;

    public ChessFrame() {
        super("Cờ Vua Java OOP");
        this.game = new Game();
        this.boardPanel = new BoardPanel(game, this::handleHumanMove);

        this.modeLabel = new JLabel();
        this.statusLabel = new JLabel();
        this.historyArea = new JTextArea();
        this.undoButton = createStyledButton("Đi lại (Undo)", new Color(108, 117, 125));

        this.aiTimer = new Timer(350, e -> executeAIMove());
        this.aiTimer.setRepeats(false);

        initializeLayout();
        refreshUI();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void initializeLayout() {
        setLayout(new BorderLayout());
        add(boardPanel, BorderLayout.CENTER);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(310, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(18, 16, 18, 16));

        JLabel titleLabel = new JLabel("CỜ VUA QUỐC TẾ");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(45, 36, 28));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        modeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        modeLabel.setForeground(new Color(90, 90, 90));
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setOpaque(true);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(10, 12, 10, 12)
        ));
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel historyTitle = new JLabel("Lịch sử nước đi:");
        historyTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        historyTitle.setForeground(new Color(50, 50, 50));
        historyTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        historyArea.setEditable(false);
        historyArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setBackground(Color.WHITE);
        historyArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        historyScroll.setBorder(BorderFactory.createLineBorder(new Color(205, 205, 205)));

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        buttonPanel.setBackground(SIDEBAR_BG);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JButton newPvPButton = createStyledButton("Ván mới: Chơi 2 Người", new Color(46, 125, 50));
        JButton newAIButton = createStyledButton("Ván mới: Đấu với Máy", new Color(25, 118, 210));

        undoButton.addActionListener(e -> handleUndo());
        newPvPButton.addActionListener(e -> startNewMode(false));
        newAIButton.addActionListener(e -> startNewMode(true));

        buttonPanel.add(undoButton);
        buttonPanel.add(newPvPButton);
        buttonPanel.add(newAIButton);

        sidebar.add(titleLabel);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(modeLabel);
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(statusLabel);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(historyTitle);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(historyScroll);
        sidebar.add(Box.createVerticalStrut(14));
        sidebar.add(buttonPanel);

        add(sidebar, BorderLayout.EAST);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void handleHumanMove(Move move) {
        game.makeMove(move);
        refreshUI();

        if (game.isGameOver()) {
            showGameOverDialog();
            return;
        }

        if (game.isAITurn()) {
            aiTimer.restart();
        }
    }

    private void executeAIMove() {
        if (!game.isAITurn()) {
            return;
        }
        game.makeAIMove();
        refreshUI();

        if (game.isGameOver()) {
            showGameOverDialog();
        }
    }

    private void handleUndo() {
        aiTimer.stop();
        if (game.undo()) {
            boardPanel.clearSelection();
            refreshUI();
        }
    }

    private void startNewMode(boolean vsAI) {
        aiTimer.stop();
        game.startNewGame(vsAI);
        boardPanel.clearSelection();
        refreshUI();
    }

    private void refreshUI() {
        modeLabel.setText(game.getModeDisplayText());
        statusLabel.setText("<html>" + game.getStatusDisplayText() + "</html>");

        if (game.isGameOver()) {
            statusLabel.setBackground(STATUS_END_BG);
            statusLabel.setForeground(new Color(27, 94, 32));
        } else if (game.getBoard().isInCheck(game.getCurrentTurn())) {
            statusLabel.setBackground(STATUS_CHECK_BG);
            statusLabel.setForeground(new Color(183, 28, 28));
        } else {
            statusLabel.setBackground(STATUS_NORMAL_BG);
            statusLabel.setForeground(new Color(21, 67, 96));
        }

        List<String> history = game.getMoveHistory();
        if (history.isEmpty()) {
            historyArea.setText("Chưa có nước đi nào.");
        } else {
            historyArea.setText(String.join("\n", history));
            historyArea.setCaretPosition(historyArea.getDocument().getLength());
        }

        boolean canUndo = game.canUndo();
        undoButton.setEnabled(canUndo);
        undoButton.setBackground(canUndo ? new Color(90, 98, 104) : new Color(215, 218, 222));
        boardPanel.repaint();
    }

    private void showGameOverDialog() {
        String message = switch (game.getState()) {
            case WHITE_WINS -> game.isVsAI()
                    ? "Chúc mừng! Bạn (Quân Trắng) đã chiếu hết Máy!"
                    : "Chiếu hết! Người chơi Quân Trắng giành chiến thắng!";
            case BLACK_WINS -> game.isVsAI()
                    ? "Máy (Quân Đen) đã chiếu hết bạn!"
                    : "Chiếu hết! Người chơi Quân Đen giành chiến thắng!";
            case DRAW_STALEMATE -> "Ván đấu kết thúc Hòa (Hết nước đi hợp lệ - Stalemate)!";
            default -> "";
        };

        if (!message.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Kết thúc ván cờ",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
