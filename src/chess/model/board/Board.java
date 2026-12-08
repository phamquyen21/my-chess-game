package chess.model.board;

import chess.model.piece.Bishop;
import chess.model.piece.King;
import chess.model.piece.Knight;
import chess.model.piece.Pawn;
import chess.model.piece.Piece;
import chess.model.piece.PieceColor;
import chess.model.piece.PieceType;
import chess.model.piece.Queen;
import chess.model.piece.Rook;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Board {
    public static final int SIZE = 8;
    private final Piece[][] grid;

    public Board() {
        this.grid = new Piece[SIZE][SIZE];
    }

    public void setupInitialPosition() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = null;
            }
        }

        setupBackRank(0, PieceColor.BLACK);
        for (int c = 0; c < SIZE; c++) {
            grid[1][c] = new Pawn(PieceColor.BLACK);
            grid[6][c] = new Pawn(PieceColor.WHITE);
        }
        setupBackRank(7, PieceColor.WHITE);
    }

    private void setupBackRank(int row, PieceColor color) {
        grid[row][0] = new Rook(color);
        grid[row][1] = new Knight(color);
        grid[row][2] = new Bishop(color);
        grid[row][3] = new Queen(color);
        grid[row][4] = new King(color);
        grid[row][5] = new Bishop(color);
        grid[row][6] = new Knight(color);
        grid[row][7] = new Rook(color);
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public Piece getPiece(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        if (isInside(row, col)) {
            grid[row][col] = piece;
        }
    }

    public Board copy() {
        Board cloned = new Board();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] != null) {
                    cloned.grid[r][c] = grid[r][c].copy();
                }
            }
        }
        return cloned;
    }

    public void applyMove(Move move) {
        Piece movingPiece = grid[move.getFromRow()][move.getFromCol()];
        if (movingPiece == null) {
            return;
        }

        grid[move.getFromRow()][move.getFromCol()] = null;
        movingPiece.setMoved(true);

        if (move.isCastling()) {
            int row = move.getFromRow();
            if (move.getToCol() == 6) {
                Piece rook = grid[row][7];
                grid[row][7] = null;
                if (rook != null) {
                    rook.setMoved(true);
                    grid[row][5] = rook;
                }
            } else if (move.getToCol() == 2) {
                Piece rook = grid[row][0];
                grid[row][0] = null;
                if (rook != null) {
                    rook.setMoved(true);
                    grid[row][3] = rook;
                }
            }
        }

        if (move.isPromotion() && move.getPromotionType() != null) {
            Piece promoted = createPiece(movingPiece.getColor(), move.getPromotionType());
            promoted.setMoved(true);
            grid[move.getToRow()][move.getToCol()] = promoted;
        } else {
            grid[move.getToRow()][move.getToCol()] = movingPiece;
        }
    }

    public static Piece createPiece(PieceColor color, PieceType type) {
        return switch (type) {
            case KING -> new King(color);
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            case PAWN -> new Pawn(color);
        };
    }

    public int[] findKingPosition(PieceColor color) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece piece = grid[r][c];
                if (piece != null && piece.getColor() == color && piece.getType() == PieceType.KING) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    public boolean isSquareAttacked(int targetRow, int targetCol, PieceColor attackerColor) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece piece = grid[r][c];
                if (piece != null && piece.getColor() == attackerColor) {
                    if (piece.canAttack(this, r, c, targetRow, targetCol)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isInCheck(PieceColor color) {
        int[] kingPos = findKingPosition(color);
        if (kingPos == null) {
            return false;
        }
        return isSquareAttacked(kingPos[0], kingPos[1], color.opposite());
    }

    public List<Move> getLegalMovesAt(int row, int col) {
        Piece piece = getPiece(row, col);
        if (piece == null) {
            return Collections.emptyList();
        }

        List<Move> legalMoves = new ArrayList<>();
        PieceColor color = piece.getColor();

        for (Move candidate : piece.getPseudoLegalMoves(this, row, col)) {
            if (candidate.isCastling()) {
                if (isInCheck(color)) {
                    continue;
                }
                int transitCol = (candidate.getFromCol() + candidate.getToCol()) / 2;
                if (isSquareAttacked(row, transitCol, color.opposite())) {
                    continue;
                }
            }

            Board simulated = this.copy();
            simulated.applyMove(candidate);
            if (!simulated.isInCheck(color)) {
                legalMoves.add(candidate);
            }
        }

        return legalMoves;
    }

    public List<Move> getAllLegalMoves(PieceColor color) {
        List<Move> allMoves = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece piece = grid[r][c];
                if (piece != null && piece.getColor() == color) {
                    allMoves.addAll(getLegalMovesAt(r, c));
                }
            }
        }
        return allMoves;
    }
}
