package chess.model.piece;

public enum PieceType {
    KING("Vua", 1000, "\u265A"),
    QUEEN("Hậu", 9, "\u265B"),
    ROOK("Xe", 5, "\u265C"),
    BISHOP("Tượng", 3, "\u265D"),
    KNIGHT("Mã", 3, "\u265E"),
    PAWN("Tốt", 1, "\u265F");

    private final String vietnameseName;
    private final int value;
    private final String symbol;

    PieceType(String vietnameseName, int value, String symbol) {
        this.vietnameseName = vietnameseName;
        this.value = value;
        this.symbol = symbol;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }

    public int getValue() {
        return value;
    }

    public String getSymbol() {
        return symbol;
    }
}
