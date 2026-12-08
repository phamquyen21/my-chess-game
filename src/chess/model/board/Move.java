package chess.model.board;

import chess.model.piece.Piece;
import chess.model.piece.PieceType;

public class Move {
    private final int fromRow;
    private final int fromCol;
    private final int toRow;
    private final int toCol;
    private final Piece movedPiece;
    private final Piece capturedPiece;
    private final boolean castling;
    private final boolean promotion;
    private final PieceType promotionType;

    public Move(int fromRow, int fromCol, int toRow, int toCol,
                Piece movedPiece, Piece capturedPiece) {
        this(fromRow, fromCol, toRow, toCol, movedPiece, capturedPiece, false, false, null);
    }

    public Move(int fromRow, int fromCol, int toRow, int toCol,
                Piece movedPiece, Piece capturedPiece,
                boolean castling, boolean promotion, PieceType promotionType) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
        this.castling = castling;
        this.promotion = promotion;
        this.promotionType = promotion ? (promotionType != null ? promotionType : PieceType.QUEEN) : null;
    }

    public Move withPromotionType(PieceType chosenType) {
        return new Move(fromRow, fromCol, toRow, toCol,
                movedPiece, capturedPiece, castling, true, chosenType);
    }

    public int getFromRow() {
        return fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public int getToCol() {
        return toCol;
    }

    public Piece getMovedPiece() {
        return movedPiece;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }

    public boolean isCastling() {
        return castling;
    }

    public boolean isPromotion() {
        return promotion;
    }

    public PieceType getPromotionType() {
        return promotionType;
    }

    public static String toSquareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;
        return "" + file + rank;
    }

    public String toVietnameseText() {
        StringBuilder sb = new StringBuilder();
        sb.append(movedPiece.getColor().getVietnameseName())
          .append(": ")
          .append(movedPiece.getType().getVietnameseName())
          .append(" ")
          .append(toSquareName(fromRow, fromCol));

        if (capturedPiece != null) {
            sb.append(" x ").append(toSquareName(toRow, toCol))
              .append(" (ăn ").append(capturedPiece.getType().getVietnameseName()).append(")");
        } else {
            sb.append(" -> ").append(toSquareName(toRow, toCol));
        }

        if (castling) {
            sb.append(" [Nhập thành]");
        }
        if (promotion && promotionType != null) {
            sb.append(" [Phong ").append(promotionType.getVietnameseName()).append("]");
        }
        return sb.toString();
    }
}
