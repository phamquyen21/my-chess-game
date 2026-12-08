package chess.ui;

import chess.model.board.Board;

import java.awt.Color;
import java.awt.Font;

public final class BoardTheme {
    public static final int TILE_SIZE = 74;
    public static final int MARGIN = 28;
    public static final int BOARD_PIXELS = TILE_SIZE * Board.SIZE;
    public static final int TOTAL_PIXELS = BOARD_PIXELS + MARGIN * 2;
    public static final int DRAG_THRESHOLD_PX = 8;

    public static final Color BORDER_BG = new Color(54, 43, 34);
    public static final Color BOARD_OUTLINE = new Color(30, 22, 16);
    public static final Color COORD_TEXT_COLOR = new Color(235, 222, 204);
    public static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    public static final Color DARK_SQUARE = new Color(181, 136, 99);

    public static final Color SELECTED_HIGHLIGHT = new Color(246, 246, 105, 195);
    public static final Color LAST_MOVE_HIGHLIGHT = new Color(205, 210, 106, 140);
    public static final Color HOVER_HIGHLIGHT = new Color(255, 255, 255, 55);
    public static final Color DRAG_TARGET_HIGHLIGHT = new Color(106, 190, 88, 130);
    public static final Color CHECK_HIGHLIGHT = new Color(230, 57, 46, 195);
    public static final Color LEGAL_DOT_COLOR = new Color(40, 115, 55, 145);
    public static final Color LEGAL_CAPTURE_COLOR = new Color(210, 50, 45, 185);

    public static final Color WHITE_PIECE_FILL = new Color(255, 252, 242);
    public static final Color WHITE_PIECE_OUTLINE = new Color(138, 138, 138);
    public static final Color BLACK_PIECE_FILL = new Color(36, 36, 40);
    public static final Color BLACK_PIECE_OUTLINE = new Color(138, 138, 138);
    public static final Color PIECE_SHADOW = new Color(0, 0, 0, 70);
    public static final Color PIECE_LIFTED_SHADOW = new Color(0, 0, 0, 95);

    public static final Font COORD_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PIECE_FONT = resolveChessFont(52);

    private BoardTheme() {
    }

    public static double tileCenterX(int col) {
        return MARGIN + col * TILE_SIZE + TILE_SIZE / 2.0;
    }

    public static double tileCenterY(int row) {
        return MARGIN + row * TILE_SIZE + TILE_SIZE / 2.0;
    }

    public static int pixelToCol(int x) {
        return (x - MARGIN) / TILE_SIZE;
    }

    public static int pixelToRow(int y) {
        return (y - MARGIN) / TILE_SIZE;
    }

    public static boolean isInsideBoardPixels(int x, int y) {
        return x >= MARGIN && y >= MARGIN && x < MARGIN + BOARD_PIXELS && y < MARGIN + BOARD_PIXELS;
    }

    private static Font resolveChessFont(int size) {
        String testSymbols = "\u265A\u265B\u265C\u265D\u265E\u265F";
        String[] candidates = {"Segoe UI Symbol", "Serif", "SansSerif", "Dialog"};
        for (String name : candidates) {
            Font font = new Font(name, Font.PLAIN, size);
            if (font.canDisplayUpTo(testSymbols) == -1) {
                return font;
            }
        }
        return new Font(Font.SERIF, Font.PLAIN, size);
    }
}
