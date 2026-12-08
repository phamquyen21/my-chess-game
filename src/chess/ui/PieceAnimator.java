package chess.ui;

import chess.model.board.Board;
import chess.model.board.Move;
import chess.model.piece.Piece;

import javax.swing.Timer;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PieceAnimator {
    private static final int FPS_DELAY_MS = 12;

    public static class MovingPiece {
        private final Piece piece;
        private final double startX;
        private final double startY;
        private final double endX;
        private final double endY;
        private final int hideBoardRow;
        private final int hideBoardCol;

        public MovingPiece(Piece piece, double startX, double startY, double endX, double endY,
                           int hideBoardRow, int hideBoardCol) {
            this.piece = piece;
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
            this.hideBoardRow = hideBoardRow;
            this.hideBoardCol = hideBoardCol;
        }

        public Piece getPiece() {
            return piece;
        }

        public double getStartX() {
            return startX;
        }

        public double getStartY() {
            return startY;
        }

        public double getEndX() {
            return endX;
        }

        public double getEndY() {
            return endY;
        }

        public int getHideBoardRow() {
            return hideBoardRow;
        }

        public int getHideBoardCol() {
            return hideBoardCol;
        }
    }

    private final Runnable onRepaint;
    private final Timer timer;
    private final List<MovingPiece> activePieces = new ArrayList<>();

    private long startNanos = 0L;
    private long durationNanos = 1L;
    private double progress = 0.0;
    private Piece fadingCapturedPiece = null;
    private int fadingRow = -1;
    private int fadingCol = -1;
    private Runnable onComplete = null;

    public PieceAnimator(Runnable onRepaint) {
        this.onRepaint = onRepaint;
        this.timer = new Timer(FPS_DELAY_MS, e -> tick());
    }

    public boolean isAnimating() {
        return !activePieces.isEmpty();
    }

    public List<MovingPiece> getActivePieces() {
        return Collections.unmodifiableList(activePieces);
    }

    public double getProgress() {
        return progress;
    }

    public double getEasedProgress() {
        double inv = 1.0 - progress;
        return 1.0 - inv * inv * inv;
    }

    public double getArcLift() {
        return Math.sin(Math.PI * progress);
    }

    public Piece getFadingCapturedPiece() {
        return fadingCapturedPiece;
    }

    public int getFadingRow() {
        return fadingRow;
    }

    public int getFadingCol() {
        return fadingCol;
    }

    public boolean isHiddenOnBoard(int row, int col) {
        for (MovingPiece mp : activePieces) {
            if (mp.hideBoardRow == row && mp.hideBoardCol == col) {
                return true;
            }
        }
        return false;
    }

    public void stop() {
        timer.stop();
        activePieces.clear();
        fadingCapturedPiece = null;
        fadingRow = -1;
        fadingCol = -1;
        progress = 0.0;
        onComplete = null;
        onRepaint.run();
    }

    public void animateMove(Board board, Move move, double startX, double startY,
                            boolean fromDrop, Runnable onComplete) {
        stop();
        if (move == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        double endX = BoardTheme.tileCenterX(move.getToCol());
        double endY = BoardTheme.tileCenterY(move.getToRow());
        activePieces.add(new MovingPiece(
                move.getMovedPiece(), startX, startY, endX, endY, move.getToRow(), move.getToCol()
        ));

        if (move.isCastling()) {
            int row = move.getFromRow();
            if (move.getToCol() == 6) {
                Piece rook = board.getPiece(row, 5);
                if (rook != null) {
                    activePieces.add(new MovingPiece(
                            rook,
                            BoardTheme.tileCenterX(7), BoardTheme.tileCenterY(row),
                            BoardTheme.tileCenterX(5), BoardTheme.tileCenterY(row),
                            row, 5
                    ));
                }
            } else if (move.getToCol() == 2) {
                Piece rook = board.getPiece(row, 3);
                if (rook != null) {
                    activePieces.add(new MovingPiece(
                            rook,
                            BoardTheme.tileCenterX(0), BoardTheme.tileCenterY(row),
                            BoardTheme.tileCenterX(3), BoardTheme.tileCenterY(row),
                            row, 3
                    ));
                }
            }
        }

        if (move.getCapturedPiece() != null) {
            fadingCapturedPiece = move.getCapturedPiece();
            fadingRow = move.getToRow();
            fadingCol = move.getToCol();
        }

        double maxDistPx = 0.0;
        for (MovingPiece mp : activePieces) {
            maxDistPx = Math.max(maxDistPx, Math.hypot(mp.endX - mp.startX, mp.endY - mp.startY));
        }
        double distTiles = maxDistPx / BoardTheme.TILE_SIZE;
        long durationMs = (fromDrop && !move.isCastling())
                ? Math.round(95 + Math.min(3.0, distTiles) * 35)
                : Math.round(170 + Math.min(7.0, distTiles) * 24);

        startTimer(durationMs, onComplete);
    }

    public void animateSnapBack(Piece piece, int origRow, int origCol, double fromX, double fromY) {
        if (piece == null) {
            onRepaint.run();
            return;
        }
        double endX = BoardTheme.tileCenterX(origCol);
        double endY = BoardTheme.tileCenterY(origRow);
        double distPx = Math.hypot(endX - fromX, endY - fromY);
        if (distPx < 3.0) {
            onRepaint.run();
            return;
        }

        stop();
        activePieces.add(new MovingPiece(piece, fromX, fromY, endX, endY, origRow, origCol));
        long durationMs = Math.round(120 + Math.min(5.0, distPx / BoardTheme.TILE_SIZE) * 20);
        startTimer(durationMs, null);
    }

    private void startTimer(long durationMs, Runnable callback) {
        this.durationNanos = Math.max(1L, durationMs * 1_000_000L);
        this.startNanos = System.nanoTime();
        this.progress = 0.0;
        this.onComplete = callback;
        this.timer.start();
        onRepaint.run();
    }

    private void tick() {
        double nextProgress = (double) (System.nanoTime() - startNanos) / durationNanos;
        if (nextProgress >= 1.0) {
            timer.stop();
            progress = 1.0;
            activePieces.clear();
            fadingCapturedPiece = null;
            fadingRow = -1;
            fadingCol = -1;
            Runnable callback = onComplete;
            onComplete = null;
            onRepaint.run();
            Toolkit.getDefaultToolkit().sync();
            if (callback != null) {
                callback.run();
            }
        } else {
            progress = Math.max(0.0, nextProgress);
            onRepaint.run();
            Toolkit.getDefaultToolkit().sync();
        }
    }
}
