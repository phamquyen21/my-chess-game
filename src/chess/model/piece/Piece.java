package chess.model.piece;

import chess.model.board.Board;
import chess.model.board.Move;

import java.util.List;

public abstract class Piece {
    private final PieceColor color;
    private final PieceType type;
    private boolean moved;

    protected Piece(PieceColor color, PieceType type) {
        this.color = color;
        this.type = type;
        this.moved = false;
    }

    public PieceColor getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    public boolean isMoved() {
        return moved;
    }

    public void setMoved(boolean moved) {
        this.moved = moved;
    }

    public abstract List<Move> getPseudoLegalMoves(Board board, int row, int col);

    public abstract Piece copy();

    public boolean canAttack(Board board, int fromRow, int fromCol, int targetRow, int targetCol) {
        for (Move move : getPseudoLegalMoves(board, fromRow, fromCol)) {
            if (move.getToRow() == targetRow && move.getToCol() == targetCol) {
                return true;
            }
        }
        return false;
    }

    protected void addSlidingMoves(Board board, int row, int col, int[][] directions, List<Move> moves) {
        for (int[] dir : directions) {
            int nextRow = row + dir[0];
            int nextCol = col + dir[1];
            while (board.isInside(nextRow, nextCol)) {
                Piece target = board.getPiece(nextRow, nextCol);
                if (target == null) {
                    moves.add(new Move(row, col, nextRow, nextCol, this, null));
                } else {
                    if (target.getColor() != this.color) {
                        moves.add(new Move(row, col, nextRow, nextCol, this, target));
                    }
                    break;
                }
                nextRow += dir[0];
                nextCol += dir[1];
            }
        }
    }
}
