package chess.model.piece;

import java.util.ArrayList;
import java.util.List;

import chess.model.board.Board;
import chess.model.board.Move;

public class Queen extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public Queen(PieceColor color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        addSlidingMoves(board, row, col, DIRECTIONS, moves);
        return moves;
    }

    @Override
    public Piece copy() {
        Queen cloned = new Queen(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
