package chess.model.ai;

import chess.model.board.Board;
import chess.model.board.Move;
import chess.model.piece.PieceColor;
import chess.model.piece.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimpleAI {
    private final Random random = new Random();

    public Move chooseMove(Board board, PieceColor aiColor) {
        List<Move> legalMoves = board.getAllLegalMoves(aiColor);
        if (legalMoves.isEmpty()) {
            return null;
        }

        int bestScore = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();

        for (Move move : legalMoves) {
            int score = evaluateGreedyScore(move);
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }

        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    private int evaluateGreedyScore(Move move) {
        int score = 0;
        if (move.getCapturedPiece() != null) {
            score += move.getCapturedPiece().getType().getValue();
        }
        if (move.isPromotion()) {
            score += PieceType.QUEEN.getValue() - PieceType.PAWN.getValue();
        }
        return score;
    }
}
