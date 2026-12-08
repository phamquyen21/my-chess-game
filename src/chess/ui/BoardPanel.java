package chess.ui;

import chess.model.Board;
import chess.model.Game;
import chess.model.Move;
import chess.model.Piece;
import chess.model.PieceColor;
import chess.model.PieceType;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class BoardPanel extends JPanel {
    private static final int TILE_SIZE = 74;
    private static final int MARGIN = 28;
    private static final int BOARD_PIXELS = TILE_SIZE * Board.SIZE;

    private static final Color BORDER_BG = new Color(54, 43, 34);
    private static final Color COORD_TEXT_COLOR = new Color(235, 222, 204);
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color SELECTED_HIGHLIGHT = new Color(246, 246, 105, 195);
    private static final Color LAST_MOVE_HIGHLIGHT = new Color(205, 210, 106, 140);
    private static final Color CHECK_HIGHLIGHT = new Color(230, 57, 46, 195);
    private static final Color LEGAL_DOT_COLOR = new Color(40, 115, 55, 145);
    private static final Color LEGAL_CAPTURE_COLOR = new Color(210, 50, 45, 185);

    private static final Color WHITE_PIECE_FILL = new Color(255, 252, 242);
    private static final Color WHITE_PIECE_OUTLINE = new Color(128, 128, 130);
    private static final Color BLACK_PIECE_FILL = new Color(36, 36, 40);
    private static final Color BLACK_PIECE_OUTLINE = new Color(142, 142, 142);
    private static final Color PIECE_SHADOW = new Color(0, 0, 0, 70);

    private final Game game;
    private final Consumer<Move> onHumanMove;
    private final Font pieceFont;
    private final Font coordFont;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Move> currentLegalMoves = Collections.emptyList();

    public BoardPanel(Game game, Consumer<Move> onHumanMove) {
        this.game = game;
        this.onHumanMove = onHumanMove;
        this.pieceFont = resolveChessFont(52);
        this.coordFont = new Font("SansSerif", Font.BOLD, 13);

        int totalSize = BOARD_PIXELS + MARGIN * 2;
        setPreferredSize(new Dimension(totalSize, totalSize));
        setBackground(BORDER_BG);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private static Font resolveChessFont(int size) {
        String testSymbols = "\u265A\u265B\u265C\u265D\u265E\u265F";
        String[] candidates = {"Segoe UI Symbol", "Serif", "SansSerif", "Dialog"};
        for (String name : candidates) {
            Font font = new Font(name, Font.PLAIN, size);
            if (font.canDisplayUpTo(testSymbols) == -1) {
                return font;
            }
        }
        return new Font(Font.SERIF, Font.PLAIN, size);
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        currentLegalMoves = Collections.emptyList();
        repaint();
    }

    private void handleMouseClick(int x, int y) {
        if (game.isGameOver() || game.isAITurn()) {
            return;
        }
        if (x < MARGIN || y < MARGIN || x >= MARGIN + BOARD_PIXELS || y >= MARGIN + BOARD_PIXELS) {
            return;
        }

        int col = (x - MARGIN) / TILE_SIZE;
        int row = (y - MARGIN) / TILE_SIZE;

        if (selectedRow != -1) {
            Move chosenMove = findLegalMoveTo(row, col);
            if (chosenMove != null) {
                if (chosenMove.isPromotion()) {
                    PieceType promotedType = askPromotionPiece();
                    if (promotedType == null) {
                        return;
                    }
                    chosenMove = chosenMove.withPromotionType(promotedType);
                }
                clearSelection();
                onHumanMove.accept(chosenMove);
                return;
            }
        }

        Piece clickedPiece = game.getBoard().getPiece(row, col);
        if (clickedPiece != null && clickedPiece.getColor() == game.getCurrentTurn()) {
            selectedRow = row;
            selectedCol = col;
            currentLegalMoves = game.getBoard().getLegalMovesAt(row, col);
        } else {
            selectedRow = -1;
            selectedCol = -1;
            currentLegalMoves = Collections.emptyList();
        }
        repaint();
    }

    private Move findLegalMoveTo(int targetRow, int targetCol) {
        for (Move move : currentLegalMoves) {
            if (move.getToRow() == targetRow && move.getToCol() == targetCol) {
                return move;
            }
        }
        return null;
    }

    private PieceType askPromotionPiece() {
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

        return switch (choice) {
            case 0 -> PieceType.QUEEN;
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> null;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawCoordinates(g2);
        drawSquaresAndHighlights(g2);
        drawLegalMoveHints(g2);
        drawPieces(g2);

        g2.dispose();
    }

    private void drawCoordinates(Graphics2D g2) {
        g2.setFont(coordFont);
        g2.setColor(COORD_TEXT_COLOR);
        FontMetrics fm = g2.getFontMetrics();

        for (int c = 0; c < Board.SIZE; c++) {
            String file = String.valueOf((char) ('a' + c));
            int textWidth = fm.stringWidth(file);
            int x = MARGIN + c * TILE_SIZE + (TILE_SIZE - textWidth) / 2;
            g2.drawString(file, x, MARGIN - 8);
            g2.drawString(file, x, MARGIN + BOARD_PIXELS + fm.getAscent() + 5);
        }

        for (int r = 0; r < Board.SIZE; r++) {
            String rank = String.valueOf(8 - r);
            int textWidth = fm.stringWidth(rank);
            int y = MARGIN + r * TILE_SIZE + (TILE_SIZE + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(rank, (MARGIN - textWidth) / 2, y);
            g2.drawString(rank, MARGIN + BOARD_PIXELS + (MARGIN - textWidth) / 2, y);
        }
    }

    private void drawSquaresAndHighlights(Graphics2D g2) {
        Board board = game.getBoard();
        Move lastMove = game.getLastMove();
        PieceColor turn = game.getCurrentTurn();
        int[] checkedKingPos = board.isInCheck(turn) ? board.findKingPosition(turn) : null;

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int x = MARGIN + c * TILE_SIZE;
                int y = MARGIN + r * TILE_SIZE;

                boolean isLight = (r + c) % 2 == 0;
                g2.setColor(isLight ? LIGHT_SQUARE : DARK_SQUARE);
                g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                if (lastMove != null && ((r == lastMove.getFromRow() && c == lastMove.getFromCol())
                        || (r == lastMove.getToRow() && c == lastMove.getToCol()))) {
                    g2.setColor(LAST_MOVE_HIGHLIGHT);
                    g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                }

                if (checkedKingPos != null && r == checkedKingPos[0] && c == checkedKingPos[1]) {
                    g2.setColor(CHECK_HIGHLIGHT);
                    g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                }

                if (r == selectedRow && c == selectedCol) {
                    g2.setColor(SELECTED_HIGHLIGHT);
                    g2.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                }
            }
        }

        g2.setColor(new Color(30, 22, 16));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(MARGIN, MARGIN, BOARD_PIXELS, BOARD_PIXELS);
    }

    private void drawLegalMoveHints(Graphics2D g2) {
        for (Move move : currentLegalMoves) {
            int x = MARGIN + move.getToCol() * TILE_SIZE;
            int y = MARGIN + move.getToRow() * TILE_SIZE;

            if (move.getCapturedPiece() != null) {
                g2.setColor(LEGAL_CAPTURE_COLOR);
                g2.setStroke(new BasicStroke(4f));
                g2.drawOval(x + 6, y + 6, TILE_SIZE - 12, TILE_SIZE - 12);
            } else {
                int dotSize = 20;
                g2.setColor(LEGAL_DOT_COLOR);
                g2.fillOval(x + (TILE_SIZE - dotSize) / 2, y + (TILE_SIZE - dotSize) / 2, dotSize, dotSize);
            }
        }
    }

    private void drawPieces(Graphics2D g2) {
        Board board = game.getBoard();
        FontRenderContext frc = g2.getFontRenderContext();

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Piece piece = board.getPiece(r, c);
                if (piece != null) {
                    drawSinglePiece(g2, frc, piece, r, c);
                }
            }
        }
    }

    private void drawSinglePiece(Graphics2D g2, FontRenderContext frc, Piece piece, int row, int col) {
        String symbol = piece.getType().getSymbol();
        GlyphVector gv = pieceFont.createGlyphVector(frc, symbol);
        Shape glyphShape = gv.getOutline();
        Rectangle2D bounds = glyphShape.getBounds2D();

        double tileCenterX = MARGIN + col * TILE_SIZE + TILE_SIZE / 2.0;
        double tileCenterY = MARGIN + row * TILE_SIZE + TILE_SIZE / 2.0;
        double dx = tileCenterX - bounds.getCenterX();
        double dy = tileCenterY - bounds.getCenterY();

        Shape centeredShape = AffineTransform.getTranslateInstance(dx, dy).createTransformedShape(glyphShape);
        Shape shadowShape = AffineTransform.getTranslateInstance(2.0, 2.5).createTransformedShape(centeredShape);

        g2.setColor(PIECE_SHADOW);
        g2.fill(shadowShape);

        if (piece.getColor() == PieceColor.WHITE) {
            g2.setColor(WHITE_PIECE_FILL);
            g2.fill(centeredShape);
            g2.setColor(WHITE_PIECE_OUTLINE);
            g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(centeredShape);
        } else {
            g2.setColor(BLACK_PIECE_FILL);
            g2.fill(centeredShape);
            g2.setColor(BLACK_PIECE_OUTLINE);
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(centeredShape);
        }
    }
}
