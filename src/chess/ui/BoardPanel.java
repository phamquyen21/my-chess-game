package chess.ui;

import chess.model.board.Move;
import chess.model.game.Game;
import chess.model.piece.Piece;
import chess.model.piece.PieceType;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class BoardPanel extends JPanel {
    private final Game game;
    private final Consumer<Move> onHumanMove;
    private final BoardRenderer renderer;
    private final PieceAnimator animator;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private int hoverRow = -1;
    private int hoverCol = -1;
    private List<Move> currentLegalMoves = Collections.emptyList();

    private boolean potentialDrag = false;
    private boolean dragging = false;
    private boolean wasAlreadySelected = false;
    private int pressX = 0;
    private int pressY = 0;
    private double dragPixelX = 0;
    private double dragPixelY = 0;
    private boolean hasPendingDropOrigin = false;
    private double pendingDropX = 0;
    private double pendingDropY = 0;

    public BoardPanel(Game game, Consumer<Move> onHumanMove) {
        this.game = game;
        this.onHumanMove = onHumanMove;
        this.renderer = new BoardRenderer();
        this.animator = new PieceAnimator(this::repaint);

        setPreferredSize(new Dimension(BoardTheme.TOTAL_PIXELS, BoardTheme.TOTAL_PIXELS));
        setBackground(BoardTheme.BORDER_BG);
        installMouseHandlers();
    }

    private void installMouseHandlers() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    handleMousePressed(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDragged(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    handleMouseReleased(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateHoverAndCursor(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!dragging && (hoverRow != -1 || hoverCol != -1)) {
                    hoverRow = -1;
                    hoverCol = -1;
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        currentLegalMoves = Collections.emptyList();
        potentialDrag = false;
        dragging = false;
        wasAlreadySelected = false;
        repaint();
    }

    public void stopAnimation() {
        hasPendingDropOrigin = false;
        potentialDrag = false;
        dragging = false;
        setCursor(Cursor.getDefaultCursor());
        animator.stop();
    }

    public void animateHumanMove(Move move, Runnable onComplete) {
        boolean fromDrop = hasPendingDropOrigin;
        double startX = fromDrop ? pendingDropX : BoardTheme.tileCenterX(move.getFromCol());
        double startY = fromDrop ? pendingDropY : BoardTheme.tileCenterY(move.getFromRow());
        hasPendingDropOrigin = false;
        animator.animateMove(game.getBoard(), move, startX, startY, fromDrop, onComplete);
    }

    public void animateMove(Move move, Runnable onComplete) {
        if (move == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        animator.animateMove(
                game.getBoard(), move,
                BoardTheme.tileCenterX(move.getFromCol()),
                BoardTheme.tileCenterY(move.getFromRow()),
                false, onComplete
        );
    }

    private void handleMousePressed(int x, int y) {
        if (game.isGameOver() || game.isAITurn() || animator.isAnimating()) {
            return;
        }
        if (!BoardTheme.isInsideBoardPixels(x, y)) {
            clearSelection();
            return;
        }

        int col = BoardTheme.pixelToCol(x);
        int row = BoardTheme.pixelToRow(y);

        if (selectedRow != -1) {
            Move chosenMove = findLegalMoveTo(row, col);
            if (chosenMove != null) {
                chosenMove = resolvePromotionIfNeeded(chosenMove);
                if (chosenMove == null) {
                    return;
                }
                hasPendingDropOrigin = false;
                clearSelection();
                onHumanMove.accept(chosenMove);
                return;
            }
        }

        Piece clickedPiece = game.getBoard().getPiece(row, col);
        if (clickedPiece != null && clickedPiece.getColor() == game.getCurrentTurn()) {
            wasAlreadySelected = (selectedRow == row && selectedCol == col);
            selectedRow = row;
            selectedCol = col;
            currentLegalMoves = game.getBoard().getLegalMovesAt(row, col);
            potentialDrag = true;
            dragging = false;
            pressX = x;
            pressY = y;
            dragPixelX = x;
            dragPixelY = y;
        } else {
            clearSelection();
        }
        repaint();
    }

    private void handleMouseDragged(int x, int y) {
        if (!potentialDrag || game.isGameOver() || game.isAITurn() || animator.isAnimating()) {
            return;
        }
        if (!dragging && Math.hypot(x - pressX, y - pressY) >= BoardTheme.DRAG_THRESHOLD_PX) {
            dragging = true;
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        }
        if (dragging) {
            double minCoord = BoardTheme.MARGIN / 2.0;
            double maxCoord = BoardTheme.MARGIN + BoardTheme.BOARD_PIXELS + BoardTheme.MARGIN / 2.0;
            dragPixelX = Math.max(minCoord, Math.min(maxCoord, x));
            dragPixelY = Math.max(minCoord, Math.min(maxCoord, y));
            hoverCol = BoardTheme.isInsideBoardPixels(x, y) ? BoardTheme.pixelToCol(x) : -1;
            hoverRow = BoardTheme.isInsideBoardPixels(x, y) ? BoardTheme.pixelToRow(y) : -1;
            repaint();
        }
    }

    private void handleMouseReleased(int x, int y) {
        if (!potentialDrag) {
            return;
        }
        boolean wasDragging = dragging;
        potentialDrag = false;
        dragging = false;

        if (!wasDragging) {
            if (wasAlreadySelected) {
                clearSelection();
            }
            updateHoverAndCursor(x, y);
            return;
        }

        Piece draggedPiece = game.getBoard().getPiece(selectedRow, selectedCol);
        double dropX = dragPixelX;
        double dropY = dragPixelY;

        if (BoardTheme.isInsideBoardPixels(x, y)) {
            Move chosenMove = findLegalMoveTo(BoardTheme.pixelToRow(y), BoardTheme.pixelToCol(x));
            if (chosenMove != null) {
                chosenMove = resolvePromotionIfNeeded(chosenMove);
                if (chosenMove == null) {
                    animator.animateSnapBack(draggedPiece, selectedRow, selectedCol, dropX, dropY);
                    updateHoverAndCursor(x, y);
                    return;
                }
                hasPendingDropOrigin = true;
                pendingDropX = dropX;
                pendingDropY = dropY;
                clearSelection();
                updateHoverAndCursor(x, y);
                onHumanMove.accept(chosenMove);
                return;
            }
        }

        animator.animateSnapBack(draggedPiece, selectedRow, selectedCol, dropX, dropY);
        updateHoverAndCursor(x, y);
    }

    private void updateHoverAndCursor(int x, int y) {
        if (dragging) {
            return;
        }
        int newRow = -1;
        int newCol = -1;
        boolean interactive = false;

        if (!game.isGameOver() && !game.isAITurn() && !animator.isAnimating()
                && BoardTheme.isInsideBoardPixels(x, y)) {
            newCol = BoardTheme.pixelToCol(x);
            newRow = BoardTheme.pixelToRow(y);
            Piece hoveredPiece = game.getBoard().getPiece(newRow, newCol);
            interactive = (hoveredPiece != null && hoveredPiece.getColor() == game.getCurrentTurn())
                    || (selectedRow != -1 && findLegalMoveTo(newRow, newCol) != null);
        }

        setCursor(interactive ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        if (newRow != hoverRow || newCol != hoverCol) {
            hoverRow = newRow;
            hoverCol = newCol;
            repaint();
        }
    }

    private Move findLegalMoveTo(int targetRow, int targetCol) {
        for (Move move : currentLegalMoves) {
            if (move.getToRow() == targetRow && move.getToCol() == targetCol) {
                return move;
            }
        }
        return null;
    }

    private Move resolvePromotionIfNeeded(Move move) {
        if (!move.isPromotion()) {
            return move;
        }
        String[] options = {"Hậu (\u265B)", "Xe (\u265C)", "Tượng (\u265D)", "Mã (\u265E)"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Tốt đã đi đến cuối bàn cờ. Chọn quân muốn phong cấp:",
                "Phong cấp Tốt",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        PieceType chosenType = switch (choice) {
            case 0 -> PieceType.QUEEN;
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> null;
        };
        return chosenType != null ? move.withPromotionType(chosenType) : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        renderer.render(
                g2, game, animator,
                selectedRow, selectedCol, hoverRow, hoverCol,
                currentLegalMoves, dragging, dragPixelX, dragPixelY
        );
        g2.dispose();
    }
}
