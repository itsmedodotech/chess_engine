package chess.engine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpecialMovesTest {
    @Test
    void bothColorsCanCastleKingside() {
        Board board = play("e2e4", "e7e5", "g1f3", "g8f6", "f1c4", "f8c5");
        assertTrue(board.availableMoves().get("e1").contains("g1"));
        assertTrue(board.move("e1", "g1"));
        assertEquals('k', board.pieceAt("g1"));
        assertEquals('r', board.pieceAt("f1"));
        assertEquals('.', board.pieceAt("e1"));
        assertEquals('.', board.pieceAt("h1"));

        assertTrue(board.availableMoves().get("e8").contains("g8"));
        assertTrue(board.move("e8", "g8"));
        assertEquals('K', board.pieceAt("g8"));
        assertEquals('R', board.pieceAt("f8"));
        assertEquals('.', board.pieceAt("e8"));
        assertEquals('.', board.pieceAt("h8"));
        assertEquals('.', board.getLastCaptured());
    }

    @Test
    void bothColorsCanCastleQueenside() {
        Board board = play("d2d4", "d7d5", "b1c3", "b8c6", "c1f4", "c8f5", "d1d2", "d8d7");
        assertTrue(board.move("e1", "c1"));
        assertEquals('k', board.pieceAt("c1"));
        assertEquals('r', board.pieceAt("d1"));
        assertEquals('.', board.pieceAt("a1"));

        assertTrue(board.move("e8", "c8"));
        assertEquals('K', board.pieceAt("c8"));
        assertEquals('R', board.pieceAt("d8"));
        assertEquals('.', board.pieceAt("a8"));
    }

    @Test
    void cannotCastleWithBlockedPathOrAfterMovingKingOrRook() {
        Board blocked = new Board();
        assertFalse(blocked.move("e1", "g1"));
        assertFalse(blocked.move("e1", "c1"));

        Board blockedByKnight = play("d2d4", "d7d5", "c1f4", "b8c6", "d1d2", "g8f6");
        assertFalse(blockedByKnight.move("e1", "c1"));

        Board movedRook = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6",
                "h1g1", "a7a6", "g1h1", "a6a5");
        assertFalse(movedRook.move("e1", "g1"));

        Board movedKing = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6",
                "e1f1", "a7a6", "f1e1", "a6a5");
        assertFalse(movedKing.move("e1", "g1"));
    }

    @Test
    void cannotCastleAcrossAttackedSquares() {
        Board throughCheck = play("g2g3", "d7d6", "e2e4", "c8h3",
                "g1f3", "a7a6", "f1e2", "a6a5");
        assertFalse(throughCheck.isInCheck());
        assertFalse(throughCheck.availableMoves().getOrDefault("e1", List.of()).contains("g1"));
        assertFalse(throughCheck.move("e1", "g1"));

        Board intoCheck = play("e2e4", "e7e5", "g1h3", "f8c5", "f1c4", "c5b6", "f2f4", "a7a6");
        assertFalse(intoCheck.isInCheck());
        assertFalse(intoCheck.move("e1", "g1"));

        Board inCheck = play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "a7a6", "d2d4", "f8b4");
        assertTrue(inCheck.isInCheck());
        assertFalse(inCheck.move("e1", "g1"));
    }

    @Test
    void bothColorsCanCaptureEnPassant() {
        Board white = play("e2e4", "a7a6", "e4e5", "d7d5");
        assertTrue(white.availableMoves().get("e5").contains("d6"));
        assertTrue(white.move("e5", "d6"));
        assertEquals('p', white.pieceAt("d6"));
        assertEquals('.', white.pieceAt("d5"));
        assertEquals('.', white.pieceAt("e5"));
        assertEquals('P', white.getLastCaptured());

        Board black = play("a2a3", "e7e5", "a3a4", "e5e4", "d2d4");
        assertTrue(black.availableMoves().get("e4").contains("d3"));
        assertTrue(black.move("e4", "d3"));
        assertEquals('P', black.pieceAt("d3"));
        assertEquals('.', black.pieceAt("d4"));
        assertEquals('p', black.getLastCaptured());
    }

    @Test
    void enPassantExpiresAfterOneTurnAndCannotExposeKing() {
        Board expired = play("e2e4", "a7a6", "e4e5", "d7d5", "g1f3", "a6a5");
        assertFalse(expired.move("e5", "d6"));
        assertEquals('p', expired.pieceAt("e5"));
        assertEquals('P', expired.pieceAt("d5"));

        Board pinned = play("e2e4", "e7e6", "d2d4", "e6e5", "g1f3", "e5d4",
                "e4e5", "d8e7", "f1d3", "f7f5");
        assertFalse(pinned.availableMoves().getOrDefault("e5", List.of()).contains("f6"));
        assertFalse(pinned.move("e5", "f6"));
        assertEquals('P', pinned.pieceAt("f5"));
        assertEquals('p', pinned.pieceAt("e5"));
    }

    @Test
    void resetRestoresCastlingRightsAndClearsEnPassant() {
        Board board = play("e2e4", "a7a6", "e4e5", "d7d5");
        board.resetBoard();
        assertEquals('.', board.getLastCaptured());
        assertEquals("white", board.getTurn());
        assertFalse(board.move("e5", "d6"));
        playOn(board, "e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6");
        assertTrue(board.move("e1", "g1"));
        board.resetBoard();
        playOn(board, "e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6");
        assertTrue(board.move("e1", "g1"));
    }

    private Board play(String... moves) {
        Board board = new Board();
        playOn(board, moves);
        return board;
    }

    private void playOn(Board board, String... moves) {
        for (String move : moves) {
            assertTrue(board.move(move.substring(0, 2), move.substring(2)),
                    "Expected legal move: " + move);
        }
    }
}
