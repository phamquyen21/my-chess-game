package chess.ui;

import chess.model.board.Board;
import chess.model.board.Move;
import chess.model.game.Game;
import chess.model.piece.Piece;
import chess.model.piece.PieceColor;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Composite;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class BoardRenderer {

    public void render(Graphics2D g2, Game game, PieceAnimator animator,
                       int selectedRow, int selectedCol, int hoverRow, int hoverCol,
                       List<Move> legalMoves, boolean dragging, double dragX, double dragY) {
        drawCoordinates(g2);
        drawSquaresAndHighlights(g2, game, animator, selectedRow, selectedCol, hoverRow, hoverCol, legalMoves, dragging);
        drawLegalMoveHints(g2, legalMoves);
        drawPieces(g2, game.getBoard(), animator, selectedRow, selectedCol, dragging, dragX, dragY);
    }

    private void drawCoordinates(Graphics2D g2) {
        g2.setFont(BoardTheme.COORD_FONT);
        g2.setColor(BoardTheme.COORD_TEXT_COLOR);
        FontMetrics fm = g2.getFontMetrics();

        for (int c = 0; c < Board.SIZE; c++) {
            String file = String.valueOf((char) ('a' + c));
            int textWidth = fm.stringWidth(file);
            int x = BoardTheme.MARGIN + c * BoardTheme.TILE_SIZE + (BoardTheme.TILE_SIZE - textWidth) / 2;
            g2.drawString(file, x, BoardTheme.MARGIN - 8);
            g2.drawString(file, x, BoardTheme.MARGIN + BoardTheme.BOARD_PIXELS + fm.getAscent() + 5);
        }

        for (int r = 0; r < Board.SIZE; r++) {
            String rank = String.valueOf(8 - r);
            int textWidth = fm.stringWidth(rank);
            int y = BoardTheme.MARGIN + r * BoardTheme.TILE_SIZE
                    + (BoardTheme.TILE_SIZE + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(rank, (BoardTheme.MARGIN - textWidth) / 2, y);
            g2.drawString(rank, BoardTheme.MARGIN + BoardTheme.BOARD_PIXELS + (BoardTheme.MARGIN - textWidth) / 2, y);
        }
    }

    private void drawSquaresAndHighlights(Graphics2D g2, Game game, PieceAnimator animator,
                                          int selectedRow, int selectedCol, int hoverRow, int hoverCol,
                                          List<Move> legalMoves, boolean dragging) {
        Board board = game.getBoard();
        Move lastMove = game.getLastMove();
        PieceColor turn = game.getCurrentTurn();
        int[] checkedKingPos = (!animator.isAnimating() && board.isInCheck(turn))
                ? board.findKingPosition(turn)
                : null;

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int x = BoardTheme.MARGIN + c * BoardTheme.TILE_SIZE;
                int y = BoardTheme.MARGIN + r * BoardTheme.TILE_SIZE;

                boolean isLight = (r + c) % 2 == 0;
                g2.setColor(isLight ? BoardTheme.LIGHT_SQUARE : BoardTheme.DARK_SQUARE);
                g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);

                if (lastMove != null && ((r == lastMove.getFromRow() && c == lastMove.getFromCol())
                        || (r == lastMove.getToRow() && c == lastMove.getToCol()))) {
                    g2.setColor(BoardTheme.LAST_MOVE_HIGHLIGHT);
                    g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);
                }

                if (checkedKingPos != null && r == checkedKingPos[0] && c == checkedKingPos[1]) {
                    g2.setColor(BoardTheme.CHECK_HIGHLIGHT);
                    g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);
                }

                if (r == selectedRow && c == selectedCol) {
                    g2.setColor(BoardTheme.SELECTED_HIGHLIGHT);
                    g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);
                }

                if (r == hoverRow && c == hoverCol) {
                    if (dragging && hasLegalTarget(legalMoves, r, c)) {
                        g2.setColor(BoardTheme.DRAG_TARGET_HIGHLIGHT);
                        g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);
                    } else if (!dragging && !animator.isAnimating()) {
                        g2.setColor(BoardTheme.HOVER_HIGHLIGHT);
                        g2.fillRect(x, y, BoardTheme.TILE_SIZE, BoardTheme.TILE_SIZE);
                    }
                }
            }
        }

        g2.setColor(BoardTheme.BOARD_OUTLINE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(BoardTheme.MARGIN, BoardTheme.MARGIN, BoardTheme.BOARD_PIXELS, BoardTheme.BOARD_PIXELS);
    }

    private boolean hasLegalTarget(List<Move> legalMoves, int row, int col) {
        for (Move move : legalMoves) {
            if (move.getToRow() == row && move.getToCol() == col) {
                return true;
            }
        }
        return false;
    }

    private void drawLegalMoveHints(Graphics2D g2, List<Move> legalMoves) {
        for (Move move : legalMoves) {
            int x = BoardTheme.MARGIN + move.getToCol() * BoardTheme.TILE_SIZE;
            int y = BoardTheme.MARGIN + move.getToRow() * BoardTheme.TILE_SIZE;

            if (move.getCapturedPiece() != null) {
                g2.setColor(BoardTheme.LEGAL_CAPTURE_COLOR);
                g2.setStroke(new BasicStroke(4f));
                g2.drawOval(x + 6, y + 6, BoardTheme.TILE_SIZE - 12, BoardTheme.TILE_SIZE - 12);
            } else {
                int dotSize = 20;
                g2.setColor(BoardTheme.LEGAL_DOT_COLOR);
                g2.fillOval(
                        x + (BoardTheme.TILE_SIZE - dotSize) / 2,
                        y + (BoardTheme.TILE_SIZE - dotSize) / 2,
                        dotSize, dotSize
                );
            }
        }
    }

    private void drawPieces(Graphics2D g2, Board board, PieceAnimator animator,
                            int selectedRow, int selectedCol, boolean dragging, double dragX, double dragY) {
        FontRenderContext frc = g2.getFontRenderContext();

        // 1. Vẽ các quân cờ đứng yên
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if ((dragging && r == selectedRow && c == selectedCol) || animator.isHiddenOnBoard(r, c)) {
                    continue;
                }
                Piece piece = board.getPiece(r, c);
                if (piece != null) {
                    drawPieceAtPixel(g2, frc, piece, BoardTheme.tileCenterX(c), BoardTheme.tileCenterY(r), 1.0, 0.0, 1.0f);
                }
            }
        }

        // 2. Vẽ hiệu ứng mờ dần & thu nhỏ cho quân bị ăn
        Piece captured = animator.getFadingCapturedPiece();
        if (animator.isAnimating() && captured != null) {
            double progress = animator.getProgress();
            float alpha = 1.0f;
            double scale = 1.0;
            if (progress > 0.35) {
                double fadeT = Math.min(1.0, (progress - 0.35) / 0.60);
                alpha = (float) (1.0 - fadeT);
                scale = 1.0 - 0.24 * fadeT;
            }
            if (alpha > 0.01f) {
                drawPieceAtPixel(
                        g2, frc, captured,
                        BoardTheme.tileCenterX(animator.getFadingCol()),
                        BoardTheme.tileCenterY(animator.getFadingRow()),
                        scale, 0.0, alpha
                );
            }
        }

        // 3. Vẽ các quân cờ đang lướt chuyển động
        if (animator.isAnimating()) {
            double eased = animator.getEasedProgress();
            double arcLift = animator.getArcLift();
            for (PieceAnimator.MovingPiece mp : animator.getActivePieces()) {
                double curX = mp.getStartX() + (mp.getEndX() - mp.getStartX()) * eased;
                double curY = mp.getStartY() + (mp.getEndY() - mp.getStartY()) * eased;
                double distFactor = Math.min(1.0,
                        Math.hypot(mp.getEndX() - mp.getStartX(), mp.getEndY() - mp.getStartY()) / BoardTheme.TILE_SIZE);
                double effectiveLift = arcLift * distFactor;
                drawPieceAtPixel(g2, frc, mp.getPiece(), curX, curY, 1.0 + 0.09 * effectiveLift, effectiveLift, 1.0f);
            }
        }

        // 4. Vẽ quân cờ đang kéo bằng chuột
        if (dragging && selectedRow != -1 && selectedCol != -1) {
            Piece draggedPiece = board.getPiece(selectedRow, selectedCol);
            if (draggedPiece != null) {
                drawPieceAtPixel(g2, frc, draggedPiece, dragX, dragY, 1.12, 1.0, 1.0f);
            }
        }
    }

    private void drawPieceAtPixel(Graphics2D g2, FontRenderContext frc, Piece piece,
                                  double centerX, double centerY, double scale, double lift, float alpha) {
        GlyphVector gv = BoardTheme.PIECE_FONT.createGlyphVector(frc, piece.getType().getSymbol());
        Shape glyphShape = gv.getOutline();
        Rectangle2D bounds = glyphShape.getBounds2D();

        AffineTransform pieceTx = new AffineTransform();
        pieceTx.translate(centerX, centerY - 4.0 * lift);
        pieceTx.scale(scale, scale);
        pieceTx.translate(-bounds.getCenterX(), -bounds.getCenterY());
        Shape centeredShape = pieceTx.createTransformedShape(glyphShape);

        Shape shadowShape = AffineTransform.getTranslateInstance(2.0 + 4.0 * lift, 2.5 + 6.0 * lift)
                .createTransformedShape(centeredShape);

        Composite originalComposite = g2.getComposite();
        if (alpha < 0.999f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        }

        g2.setColor(lift > 0.05 ? BoardTheme.PIECE_LIFTED_SHADOW : BoardTheme.PIECE_SHADOW);
        g2.fill(shadowShape);

        if (piece.getColor() == PieceColor.WHITE) {
            g2.setColor(BoardTheme.WHITE_PIECE_FILL);
            g2.fill(centeredShape);
            g2.setColor(BoardTheme.WHITE_PIECE_OUTLINE);
            g2.setStroke(new BasicStroke((float) (2.1 * scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(centeredShape);
        } else {
            g2.setColor(BoardTheme.BLACK_PIECE_FILL);
            g2.fill(centeredShape);
            g2.setColor(BoardTheme.BLACK_PIECE_OUTLINE);
            g2.setStroke(new BasicStroke((float) (1.4 * scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(centeredShape);
        }

        if (alpha < 0.999f) {
            g2.setComposite(originalComposite);
        }
    }
}
