package chess.model.piece;

import java.util.ArrayList;
import java.util.List;

import chess.model.board.Board;
import chess.model.board.Move;

public class Bishop extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Bishop(PieceColor color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        addSlidingMoves(board, row, col, DIRECTIONS, moves);
        return moves;
    }

    @Override
    public Piece copy() {
        Bishop cloned = new Bishop(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
