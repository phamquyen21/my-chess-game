package chess.ui;

import chess.model.game.Game;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class SidebarPanel extends JPanel {
    private static final Color SIDEBAR_BG = new Color(247, 245, 240);
    private static final Color STATUS_NORMAL_BG = new Color(228, 238, 248);
    private static final Color STATUS_CHECK_BG = new Color(253, 226, 224);
    private static final Color STATUS_END_BG = new Color(224, 245, 228);

    private final JLabel modeLabel;
    private final JLabel statusLabel;
    private final JTextArea historyArea;
    private final JButton undoButton;

    public SidebarPanel(Runnable onUndo, Runnable onNewPvP, Runnable onNewAI) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(310, 0));
        setBackground(SIDEBAR_BG);
        setBorder(new EmptyBorder(18, 16, 18, 16));

        JLabel titleLabel = new JLabel("CỜ VUA QUỐC TẾ");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(45, 36, 28));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.modeLabel = new JLabel();
        modeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        modeLabel.setForeground(new Color(90, 90, 90));
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.statusLabel = new JLabel();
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

        this.historyArea = new JTextArea();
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

        this.undoButton = createStyledButton("Đi lại (Undo)", new Color(108, 117, 125));
        JButton newPvPButton = createStyledButton("Ván mới: Chơi 2 Người", new Color(46, 125, 50));
        JButton newAIButton = createStyledButton("Ván mới: Đấu với Máy", new Color(25, 118, 210));

        undoButton.addActionListener(e -> onUndo.run());
        newPvPButton.addActionListener(e -> onNewPvP.run());
        newAIButton.addActionListener(e -> onNewAI.run());

        buttonPanel.add(undoButton);
        buttonPanel.add(newPvPButton);
        buttonPanel.add(newAIButton);

        add(titleLabel);
        add(Box.createVerticalStrut(4));
        add(modeLabel);
        add(Box.createVerticalStrut(14));
        add(statusLabel);
        add(Box.createVerticalStrut(16));
        add(historyTitle);
        add(Box.createVerticalStrut(6));
        add(historyScroll);
        add(Box.createVerticalStrut(14));
        add(buttonPanel);
    }

    public void updateFromGame(Game game) {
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
}
