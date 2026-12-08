package chess.model.piece;

import java.util.ArrayList;
import java.util.List;

import chess.model.board.Board;
import chess.model.board.Move;

public class Knight extends Piece {
    private static final int[][] OFFSETS = {
        {-2, -1}, {-2, 1},
        {-1, -2}, {-1, 2},
        {1, -2},  {1, 2},
        {2, -1},  {2, 1}
    };

    public Knight(PieceColor color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        for (int[] offset : OFFSETS) {
            int nextRow = row + offset[0];
            int nextCol = col + offset[1];
            if (board.isInside(nextRow, nextCol)) {
                Piece target = board.getPiece(nextRow, nextCol);
                if (target == null || target.getColor() != getColor()) {
                    moves.add(new Move(row, col, nextRow, nextCol, this, target));
                }
            }
        }
        return moves;
    }

    @Override
    public Piece copy() {
        Knight cloned = new Knight(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
