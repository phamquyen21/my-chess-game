package chess.model.piece;

public enum PieceColor {
    WHITE("Trắng"),
    BLACK("Đen");

    private final String vietnameseName;

    PieceColor(String vietnameseName) {
        this.vietnameseName = vietnameseName;
    }

    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }
}
