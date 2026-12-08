package chess.model.piece;

import java.util.ArrayList;
import java.util.List;

import chess.model.board.Board;
import chess.model.board.Move;

public class Pawn extends Piece {

    public Pawn(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public List<Move> getPseudoLegalMoves(Board board, int row, int col) {
        List<Move> moves = new ArrayList<>();
        int direction = (getColor() == PieceColor.WHITE) ? -1 : 1;
        int startRow = (getColor() == PieceColor.WHITE) ? 6 : 1;
        int promotionRow = (getColor() == PieceColor.WHITE) ? 0 : 7;

        // Move forward 1 square
        int oneStepRow = row + direction;
        if (board.isInside(oneStepRow, col) && board.getPiece(oneStepRow, col) == null) {
            boolean promote = (oneStepRow == promotionRow);
            moves.add(new Move(row, col, oneStepRow, col, this, null,
                    false, promote, promote ? PieceType.QUEEN : null));

            // Move forward 2 squares from starting rank
            int twoStepRow = row + 2 * direction;
            if (row == startRow && board.isInside(twoStepRow, col) && board.getPiece(twoStepRow, col) == null) {
                moves.add(new Move(row, col, twoStepRow, col, this, null));
            }
        }

        // Diagonal captures
        int[] captureCols = {col - 1, col + 1};
        for (int nextCol : captureCols) {
            if (board.isInside(oneStepRow, nextCol)) {
                Piece target = board.getPiece(oneStepRow, nextCol);
                if (target != null && target.getColor() != getColor()) {
                    boolean promote = (oneStepRow == promotionRow);
                    moves.add(new Move(row, col, oneStepRow, nextCol, this, target,
                            false, promote, promote ? PieceType.QUEEN : null));
                }
            }
        }

        return moves;
    }

    @Override
    public boolean canAttack(Board board, int fromRow, int fromCol, int targetRow, int targetCol) {
        int direction = (getColor() == PieceColor.WHITE) ? -1 : 1;
        return targetRow == fromRow + direction && Math.abs(targetCol - fromCol) == 1;
    }

    @Override
    public Piece copy() {
        Pawn cloned = new Pawn(getColor());
        cloned.setMoved(isMoved());
        return cloned;
    }
}
