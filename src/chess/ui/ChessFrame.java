package chess.ui;

import chess.model.board.Move;
import chess.model.game.Game;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.BorderLayout;

public class ChessFrame extends JFrame {
    private final Game game;
    private final BoardPanel boardPanel;
    private final SidebarPanel sidebarPanel;
    private final Timer aiTimer;

    public ChessFrame() {
        super("Cờ Vua Java OOP");
        this.game = new Game();
        this.boardPanel = new BoardPanel(game, this::handleHumanMove);
        this.sidebarPanel = new SidebarPanel(
                this::handleUndo,
                () -> startNewMode(false),
                () -> startNewMode(true)
        );

        this.aiTimer = new Timer(200, e -> executeAIMove());
        this.aiTimer.setRepeats(false);

        setLayout(new BorderLayout());
        add(boardPanel, BorderLayout.CENTER);
        add(sidebarPanel, BorderLayout.EAST);

        refreshUI();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void handleHumanMove(Move move) {
        game.makeMove(move);
        boardPanel.animateHumanMove(move, () -> {
            refreshUI();
            if (game.isGameOver()) {
                showGameOverDialog();
            } else if (game.isAITurn()) {
                aiTimer.restart();
            }
        });
        refreshUI();
    }

    private void executeAIMove() {
        if (!game.isAITurn()) {
            return;
        }
        Move aiMove = game.makeAIMove();
        if (aiMove != null) {
            boardPanel.animateMove(aiMove, () -> {
                refreshUI();
                if (game.isGameOver()) {
                    showGameOverDialog();
                }
            });
        }
        refreshUI();
    }

    private void handleUndo() {
        aiTimer.stop();
        boardPanel.stopAnimation();
        if (game.undo()) {
            boardPanel.clearSelection();
            refreshUI();
        }
    }

    private void startNewMode(boolean vsAI) {
        aiTimer.stop();
        boardPanel.stopAnimation();
        game.startNewGame(vsAI);
        boardPanel.clearSelection();
        refreshUI();
    }

    private void refreshUI() {
        sidebarPanel.updateFromGame(game);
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
