package chess.model;

import java.util.ArrayList;
import java.util.List;

public class Rook extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public Rook(PieceColor color) {
        super(color, PieceType.ROOK);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        addSlidingMoves(board, row, col, DIRECTIONS, moves);
        return moves;
    }

    @Override
    public Piece copy() {
        Rook cloned = new Rook(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
