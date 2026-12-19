package chess.api;

import chess.engine.Board;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chess")
public class ChessController {
    @GetMapping
    public GameState initialState() {
        return state(new Board(), null);
    }

    @PostMapping("/move")
    public GameState move(@RequestBody MoveRequest request) {
        if (request == null || request.history() == null || request.move() == null) {
            throw badRequest("A move and its history are required.");
        }

        Board board = new Board();
        for (Move prior : request.history()) {
            if (prior == null || !board.move(prior.from(), prior.to())) {
                throw badRequest("The supplied move history is invalid.");
            }
        }

        Move move = request.move();
        char piece;
        try {
            piece = board.pieceAt(move.from());
        } catch (IllegalArgumentException exception) {
            throw badRequest(exception.getMessage());
        }
        if (!board.move(move.from(), move.to())) {
            throw badRequest("That move is not legal.");
        }
        char captured = board.getLastCaptured();
        return state(board, new PlayedMove(move.from(), move.to(), piece,
                captured == '.' ? null : captured));
    }

    private GameState state(Board board, PlayedMove lastMove) {
        Map<String, List<String>> legalMoves = board.availableMoves();
        boolean check = board.isInCheck();
        String status = legalMoves.isEmpty()
                ? (check ? "checkmate" : "stalemate")
                : (check ? "check" : "playing");
        return new GameState(board.snapshot(), board.getTurn(), legalMoves, status, lastMove);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public record Move(String from, String to) {}
    public record MoveRequest(List<Move> history, Move move) {}
    public record PlayedMove(String from, String to, char piece, Character captured) {}
    public record GameState(List<String> board, String turn, Map<String, List<String>> legalMoves,
                            String status, PlayedMove lastMove) {}
}
