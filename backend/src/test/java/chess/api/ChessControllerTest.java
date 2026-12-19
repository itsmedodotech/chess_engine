package chess.api;

import chess.engine.Board;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChessControllerTest {
    private final ChessController controller = new ChessController();

    @Test
    void initialPositionAndLegalMoves() {
        var state = controller.initialState();
        assertEquals("RNBQKBNR", state.board().get(0));
        assertEquals("rnbqkbnr", state.board().get(7));
        assertEquals("white", state.turn());
        assertEquals(20, state.legalMoves().values().stream().mapToInt(List::size).sum());
        assertEquals(List.of("e3", "e4"), state.legalMoves().get("e2"));
        assertFalse(state.legalMoves().containsKey("a1"));
    }

    @Test
    void captureAndReplayFromFrontendHistory() {
        var e4 = new ChessController.Move("e2", "e4");
        var d5 = new ChessController.Move("d7", "d5");
        var capture = new ChessController.Move("e4", "d5");
        var state = controller.move(new ChessController.MoveRequest(List.of(e4, d5), capture));
        assertEquals('P', state.lastMove().captured());
        assertEquals('p', state.board().get(3).charAt(3));
        assertEquals('.', state.board().get(4).charAt(4));
        assertEquals("black", state.turn());

        var beforeCapture = controller.move(new ChessController.MoveRequest(List.of(e4), d5));
        assertEquals('P', beforeCapture.board().get(3).charAt(3));
        assertEquals('p', beforeCapture.board().get(4).charAt(4));
        assertEquals("white", beforeCapture.turn());
        assertEquals("white", controller.initialState().turn());
    }

    @Test
    void rejectsInvalidMovesAndHistory() {
        var illegal = new ChessController.Move("a1", "a4");
        assertThrows(ResponseStatusException.class,
                () -> controller.move(new ChessController.MoveRequest(List.of(), illegal)));
        assertThrows(ResponseStatusException.class,
                () -> controller.move(new ChessController.MoveRequest(List.of(illegal), illegal)));
        assertThrows(ResponseStatusException.class,
                () -> controller.move(new ChessController.MoveRequest(List.of(), new ChessController.Move("z9", "e4"))));
        assertThrows(ResponseStatusException.class,
                () -> controller.move(new ChessController.MoveRequest(List.of(), new ChessController.Move("e7", "e5"))));
    }

    @Test
    void pawnsCannotCaptureStraightOrAdvanceTwiceAfterOpening() {
        Board board = new Board();
        assertTrue(board.move("e2", "e4"));
        assertTrue(board.move("e7", "e5"));
        assertFalse(board.move("e4", "e5"));
        assertTrue(board.move("d2", "d3"));
        assertTrue(board.move("a7", "a6"));
        assertFalse(board.move("d3", "d5"));
    }

    @Test
    void knightsCannotRepeatTheirOffset() {
        Board board = new Board();
        assertFalse(board.move("b1", "d5"));
        assertTrue(board.move("b1", "c3"));
    }

    @Test
    void checkmateEndsGame() {
        var moves = List.of(new ChessController.Move("f2", "f3"),
                new ChessController.Move("e7", "e5"),
                new ChessController.Move("g2", "g4"));
        var state = controller.move(new ChessController.MoveRequest(moves, new ChessController.Move("d8", "h4")));
        assertEquals("checkmate", state.status());
        assertTrue(state.legalMoves().isEmpty());
    }

    @Test
    void enPassantReportsCapturedPawnWhenReplayingHistory() {
        var history = List.of(new ChessController.Move("e2", "e4"),
                new ChessController.Move("a7", "a6"),
                new ChessController.Move("e4", "e5"),
                new ChessController.Move("d7", "d5"));
        var state = controller.move(new ChessController.MoveRequest(history, new ChessController.Move("e5", "d6")));

        assertEquals('P', state.lastMove().captured());
        assertEquals('p', state.board().get(2).charAt(3));
        assertEquals('.', state.board().get(3).charAt(3));
    }

    @Test
    void castleReplaysAsOneMove() {
        var history = List.of(new ChessController.Move("e2", "e4"),
                new ChessController.Move("e7", "e5"),
                new ChessController.Move("g1", "f3"),
                new ChessController.Move("b8", "c6"),
                new ChessController.Move("f1", "c4"),
                new ChessController.Move("g8", "f6"));
        var state = controller.move(new ChessController.MoveRequest(history, new ChessController.Move("e1", "g1")));

        assertEquals('k', state.board().get(7).charAt(6));
        assertEquals('r', state.board().get(7).charAt(5));
        assertEquals('.', state.board().get(7).charAt(7));
        assertNull(state.lastMove().captured());
        assertEquals("black", state.turn());
    }
}
