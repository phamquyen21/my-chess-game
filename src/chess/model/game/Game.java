package chess.model.game;

import chess.model.ai.SimpleAI;
import chess.model.board.Board;
import chess.model.board.Move;
import chess.model.piece.PieceColor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Game {
    private Board board;
    private PieceColor currentTurn;
    private boolean vsAI;
    private GameState state;
    private Move lastMove;
    private final SimpleAI ai;
    private final List<String> moveHistory;
    private final Deque<Snapshot> undoStack;

    private static class Snapshot {
        private final Board boardCopy;
        private final PieceColor turn;
        private final GameState state;
        private final Move lastMove;

        Snapshot(Board boardCopy, PieceColor turn, GameState state, Move lastMove) {
            this.boardCopy = boardCopy;
            this.turn = turn;
            this.state = state;
            this.lastMove = lastMove;
        }
    }

    public Game() {
        this.ai = new SimpleAI();
        this.moveHistory = new ArrayList<>();
        this.undoStack = new ArrayDeque<>();
        startNewGame(false);
    }

    public void startNewGame(boolean vsAI) {
        this.vsAI = vsAI;
        this.board = new Board();
        this.board.setupInitialPosition();
        this.currentTurn = PieceColor.WHITE;
        this.state = GameState.PLAYING;
        this.lastMove = null;
        this.moveHistory.clear();
        this.undoStack.clear();
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public boolean isVsAI() {
        return vsAI;
    }

    public boolean isAITurn() {
        return vsAI && state == GameState.PLAYING && currentTurn == PieceColor.BLACK;
    }

    public GameState getState() {
        return state;
    }

    public boolean isGameOver() {
        return state != GameState.PLAYING;
    }

    public Move getLastMove() {
        return lastMove;
    }

    public List<String> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public void makeMove(Move move) {
        if (isGameOver() || move == null) {
            return;
        }

        undoStack.push(new Snapshot(board.copy(), currentTurn, state, lastMove));

        board.applyMove(move);
        lastMove = move;
        currentTurn = currentTurn.opposite();

        boolean inCheck = board.isInCheck(currentTurn);
        boolean hasLegalMoves = !board.getAllLegalMoves(currentTurn).isEmpty();

        String suffix = "";
        if (!hasLegalMoves) {
            if (inCheck) {
                state = (currentTurn == PieceColor.WHITE) ? GameState.BLACK_WINS : GameState.WHITE_WINS;
                suffix = " (Chiếu hết!)";
            } else {
                state = GameState.DRAW_STALEMATE;
                suffix = " (Hòa cờ!)";
            }
        } else {
            state = GameState.PLAYING;
            if (inCheck) {
                suffix = " (Chiếu!)";
            }
        }

        int moveNumber = moveHistory.size() + 1;
        moveHistory.add(moveNumber + ". " + move.toVietnameseText() + suffix);
    }

    public Move makeAIMove() {
        if (!isAITurn()) {
            return null;
        }
        Move chosen = ai.chooseMove(board, currentTurn);
        if (chosen != null) {
            makeMove(chosen);
        }
        return chosen;
    }

    public boolean undo() {
        if (!canUndo()) {
            return false;
        }

        int stepsToUndo = 1;
        if (vsAI && currentTurn == PieceColor.WHITE && undoStack.size() >= 2) {
            stepsToUndo = 2;
        }

        for (int i = 0; i < stepsToUndo && !undoStack.isEmpty(); i++) {
            Snapshot snapshot = undoStack.pop();
            this.board = snapshot.boardCopy;
            this.currentTurn = snapshot.turn;
            this.state = snapshot.state;
            this.lastMove = snapshot.lastMove;
            if (!moveHistory.isEmpty()) {
                moveHistory.remove(moveHistory.size() - 1);
            }
        }
        return true;
    }

    public String getModeDisplayText() {
        return vsAI ? "Chế độ: Đấu với Máy (Bạn cầm Trắng)" : "Chế độ: Chơi 2 Người (Cùng máy)";
    }

    public String getStatusDisplayText() {
        return switch (state) {
            case WHITE_WINS -> "Kết thúc: Chiếu hết! Quân Trắng thắng!";
            case BLACK_WINS -> vsAI
                    ? "Kết thúc: Chiếu hết! Máy (Quân Đen) thắng!"
                    : "Kết thúc: Chiếu hết! Quân Đen thắng!";
            case DRAW_STALEMATE -> "Kết thúc: Hòa cờ (Hết nước đi hợp lệ)!";
            case PLAYING -> {
                String turnName = (vsAI && currentTurn == PieceColor.BLACK)
                        ? "Máy (Quân Đen)"
                        : "Quân " + currentTurn.getVietnameseName();
                String checkWarning = board.isInCheck(currentTurn) ? " - ĐANG BỊ CHIẾU!" : "";
                yield "Lượt đi: " + turnName + checkWarning;
            }
        };
    }
}
