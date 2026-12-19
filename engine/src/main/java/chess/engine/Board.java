package chess.engine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Board {
    private final Pieces[][] board = new Pieces[8][8];
    private PieceColor turn;
    private int enPassantRow;
    private int enPassantCol;
    private char lastCaptured;

    public Board() {
        resetBoard();
    }

    public final void resetBoard() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                PieceColor color = row < 2 ? PieceColor.BLACK : PieceColor.WHITE;
                PiecePosition position = position(row, col);
                board[row][col] = switch (row) {
                    case 1, 6 -> new Pawn(color, position);
                    case 0, 7 -> switch (col) {
                        case 0, 7 -> new Rook(color, position);
                        case 1, 6 -> new Knight(color, position);
                        case 2, 5 -> new Bishop(color, position);
                        case 3 -> new Queen(color, position);
                        default -> new King(color, position);
                    };
                    default -> null;
                };
            }
        }
        turn = PieceColor.WHITE;
        enPassantRow = -1;
        enPassantCol = -1;
        lastCaptured = '.';
    }

    public String getTurn() {
        return turn.name().toLowerCase(java.util.Locale.ROOT);
    }

    public char getLastCaptured() {
        return lastCaptured;
    }

    public List<String> snapshot() {
        List<String> rows = new ArrayList<>();
        for (Pieces[] row : board) {
            StringBuilder symbols = new StringBuilder();
            for (Pieces piece : row) {
                symbols.append(symbol(piece));
            }
            rows.add(symbols.toString());
        }
        return rows;
    }

    public char pieceAt(String square) {
        if (!validSquare(square)) {
            throw new IllegalArgumentException("Invalid square: " + square);
        }
        return symbol(board[8 - (square.charAt(1) - '0')][square.charAt(0) - 'a']);
    }

    public void display() {
        List<String> rows = snapshot();
        for (int row = 0; row < 8; row++) {
            System.out.println((8 - row) + " " + String.join(" ", rows.get(row).split("")));
        }
        System.out.println("  a b c d e f g h");
    }

    public boolean move(char fromFile, int fromRank, char toFile, int toRank) {
        return move("" + fromFile + fromRank, "" + toFile + toRank);
    }

    public boolean move(String from, String to) {
        if (!validSquare(from) || !validSquare(to)) {
            return false;
        }

        int fromRow = 8 - (from.charAt(1) - '0');
        int fromCol = from.charAt(0) - 'a';
        int toRow = 8 - (to.charAt(1) - '0');
        int toCol = to.charAt(0) - 'a';
        Pieces piece = board[fromRow][fromCol];

        if (piece == null || piece.getColor() != turn) {
            return false;
        }

        boolean allowed = legalMoves(piece, fromRow, fromCol).stream()
                .anyMatch(move -> move[0] == toRow && move[1] == toCol);
        if (!allowed) {
            return false;
        }

        MoveEffect effect = moveOnBoard(piece, fromRow, fromCol, toRow, toCol);
        lastCaptured = symbol(effect.captured());
        PiecePosition destination = position(toRow, toCol);

        if (piece.getValue() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2) {
            enPassantRow = (fromRow + toRow) / 2;
            enPassantCol = toCol;
        } else {
            enPassantRow = -1;
            enPassantCol = -1;
        }

        if (piece.getValue() == PieceType.PAWN && (toRow == 0 || toRow == 7)) {
            piece = new Queen(piece.getColor(), destination);
            board[toRow][toCol] = piece;
        }
        piece.setPosition(destination);
        piece.markMoved();
        if (effect.rook() != null) {
            effect.rook().setPosition(position(toRow, effect.rookToCol()));
            effect.rook().markMoved();
        }
        turn = opposite(turn);
        return true;
    }

    public Map<String, List<String>> availableMoves() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Pieces piece = board[row][col];
                if (piece != null && piece.getColor() == turn) {
                    List<String> moves = legalMoves(piece, row, col).stream()
                            .map(move -> square(move[0], move[1]))
                            .toList();
                    if (!moves.isEmpty()) {
                        result.put(square(row, col), moves);
                    }
                }
            }
        }
        return result;
    }

    public boolean isInCheck() {
        return isInCheck(turn);
    }

    private List<int[]> legalMoves(Pieces piece, int row, int col) {
        List<int[]> candidates = getAvailableMoves(piece, row, col);
        if (piece.getValue() == PieceType.KING) {
            if (canCastle(piece, row, col, 0)) {
                candidates.add(new int[]{row, 2});
            }
            if (canCastle(piece, row, col, 7)) {
                candidates.add(new int[]{row, 6});
            }
        }

        List<int[]> result = new ArrayList<>();
        for (int[] move : candidates) {
            int toRow = move[0];
            int toCol = move[1];
            Pieces captured = board[toRow][toCol];
            if (captured != null && captured.getValue() == PieceType.KING) {
                continue;
            }
            if (!leavesKingInCheck(piece, row, col, toRow, toCol)) {
                result.add(move);
            }
        }
        return result;
    }

    private boolean canCastle(Pieces king, int row, int col, int rookCol) {
        int homeRow = king.getColor() == PieceColor.WHITE ? 7 : 0;
        if (king.hasMoved() || row != homeRow || col != 4 || isInCheck(king.getColor())) {
            return false;
        }

        Pieces rook = board[row][rookCol];
        if (rook == null || rook.getValue() != PieceType.ROOK
                || rook.getColor() != king.getColor() || rook.hasMoved()) {
            return false;
        }

        int direction = rookCol > col ? 1 : -1;
        for (int pathCol = col + direction; pathCol != rookCol; pathCol += direction) {
            if (board[row][pathCol] != null) {
                return false;
            }
        }
        // The king may not cross an attacked square during castling.
        return !leavesKingInCheck(king, row, col, row, col + direction);
    }

    private boolean leavesKingInCheck(Pieces piece, int row, int col, int toRow, int toCol) {
        MoveEffect effect = moveOnBoard(piece, row, col, toRow, toCol);
        try {
            return isInCheck(piece.getColor());
        } finally {
            board[toRow][toCol] = null;
            board[row][col] = piece;
            board[effect.capturedRow()][toCol] = effect.captured();
            if (effect.rook() != null) {
                board[row][effect.rookFromCol()] = effect.rook();
                board[row][effect.rookToCol()] = null;
            }
        }
    }

    // Apply the board changes for both real moves and king-safety simulations.
    private MoveEffect moveOnBoard(Pieces piece, int row, int col, int toRow, int toCol) {
        int capturedRow = toRow;
        if (piece.getValue() == PieceType.PAWN && col != toCol && board[toRow][toCol] == null) {
            capturedRow = row;
        }
        Pieces captured = board[capturedRow][toCol];
        board[capturedRow][toCol] = null;
        board[row][col] = null;
        board[toRow][toCol] = piece;

        Pieces rook = null;
        int rookFromCol = -1;
        int rookToCol = -1;
        if (piece.getValue() == PieceType.KING && Math.abs(toCol - col) == 2) {
            rookFromCol = toCol > col ? 7 : 0;
            rookToCol = toCol > col ? toCol - 1 : toCol + 1;
            rook = board[row][rookFromCol];
            board[row][rookFromCol] = null;
            board[row][rookToCol] = rook;
        }
        return new MoveEffect(captured, capturedRow, rook, rookFromCol, rookToCol);
    }

    private record MoveEffect(Pieces captured, int capturedRow, Pieces rook,
                              int rookFromCol, int rookToCol) {}

    public ArrayList<int[]> getAvailableMoves(Pieces piece, int row, int col) {
        ArrayList<int[]> result = new ArrayList<>();
        if (piece.getValue() == PieceType.PAWN) {
            int step = piece.getColor() == PieceColor.WHITE ? -1 : 1;
            int startRow = piece.getColor() == PieceColor.WHITE ? 6 : 1;
            int nextRow = row + step;
            if (!inside(nextRow, col)) {
                return result;
            }
            if (board[nextRow][col] == null) {
                result.add(new int[]{nextRow, col});
                if (row == startRow && board[row + 2 * step][col] == null) {
                    result.add(new int[]{row + 2 * step, col});
                }
            }
            for (int targetCol : new int[]{col - 1, col + 1}) {
                if (inside(nextRow, targetCol)) {
                    Pieces target = board[nextRow][targetCol];
                    if (target != null && target.getColor() != piece.getColor()) {
                        result.add(new int[]{nextRow, targetCol});
                    } else if (target == null && nextRow == enPassantRow && targetCol == enPassantCol) {
                        Pieces adjacent = board[row][targetCol];
                        if (adjacent != null && adjacent.getValue() == PieceType.PAWN
                                && adjacent.getColor() != piece.getColor()) {
                            result.add(new int[]{nextRow, targetCol});
                        }
                    }
                }
            }
            return result;
        }

        PieceMoves moves = piece.getMoves();
        for (MoveDirection direction : moves.getDirection()) {
            for (int distance = 1; distance <= moves.getMaxDistance(); distance++) {
                int targetRow = row + direction.getRowOffset() * distance;
                int targetCol = col + direction.getColOffset() * distance;
                if (!inside(targetRow, targetCol)) {
                    break;
                }
                Pieces target = board[targetRow][targetCol];
                if (target == null || target.getColor() != piece.getColor()) {
                    result.add(new int[]{targetRow, targetCol});
                }
                if (target != null) {
                    break;
                }
            }
        }
        return result;
    }

    private boolean isInCheck(PieceColor color) {
        int kingRow = -1;
        int kingCol = -1;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Pieces piece = board[row][col];
                if (piece != null && piece.getColor() == color && piece.getValue() == PieceType.KING) {
                    kingRow = row;
                    kingCol = col;
                }
            }
        }
        if (kingRow < 0) {
            return true;
        }
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Pieces piece = board[row][col];
                if (piece == null || piece.getColor() == color) {
                    continue;
                }
                if (piece.getValue() == PieceType.PAWN) {
                    int step = piece.getColor() == PieceColor.WHITE ? -1 : 1;
                    if (row + step == kingRow && Math.abs(col - kingCol) == 1) {
                        return true;
                    }
                } else {
                    for (int[] attack : getAvailableMoves(piece, row, col)) {
                        if (attack[0] == kingRow && attack[1] == kingCol) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean validSquare(String square) {
        return square != null && square.matches("[a-h][1-8]");
    }

    private static boolean inside(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    private static PiecePosition position(int row, int col) {
        return new PiecePosition((char) ('a' + col), 8 - row);
    }

    private static String square(int row, int col) {
        return "" + (char) ('a' + col) + (8 - row);
    }

    private static PieceColor opposite(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }

    private static char symbol(Pieces piece) {
        if (piece == null) {
            return '.';
        }
        char symbol = piece.getValue().getSymbol();
        return piece.getColor() == PieceColor.WHITE ? symbol : Character.toUpperCase(symbol);
    }
}
