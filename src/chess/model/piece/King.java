package chess.model.piece;

import java.util.ArrayList;
import java.util.List;

import chess.model.board.Board;
import chess.model.board.Move;

public class King extends Piece {
    private static final int[][] OFFSETS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public King(PieceColor color) {
        super(color, PieceType.KING);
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

        // Castling candidates (check constraints are validated in Board.getLegalMoves)
        if (!isMoved() && col == 4) {
            // Kingside castling
            Piece kingSideRook = board.getPiece(row, 7);
            if (isUnmovedFriendlyRook(kingSideRook)
                    && board.getPiece(row, 5) == null
                    && board.getPiece(row, 6) == null) {
                moves.add(new Move(row, col, row, 6, this, null, true, false, null));
            }

            // Queenside castling
            Piece queenSideRook = board.getPiece(row, 0);
            if (isUnmovedFriendlyRook(queenSideRook)
                    && board.getPiece(row, 1) == null
                    && board.getPiece(row, 2) == null
                    && board.getPiece(row, 3) == null) {
                moves.add(new Move(row, col, row, 2, this, null, true, false, null));
            }
        }

        return moves;
    }

    private boolean isUnmovedFriendlyRook(Piece piece) {
        return piece != null
                && piece.getType() == PieceType.ROOK
                && piece.getColor() == getColor()
                && !piece.isMoved();
    }

    @Override
    public boolean canAttack(Board board, int fromRow, int fromCol, int targetRow, int targetCol) {
        int dr = Math.abs(targetRow - fromRow);
        int dc = Math.abs(targetCol - fromCol);
        return (dr <= 1 && dc <= 1) && (dr != 0 || dc != 0);
    }

    @Override
    public Piece copy() {
        King cloned = new King(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
