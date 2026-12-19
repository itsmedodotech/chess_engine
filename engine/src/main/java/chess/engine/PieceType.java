package chess.engine;

enum PieceColor {
    WHITE,
    BLACK,
    NULL
}

public enum PieceType {

    PAWN('p'),
    ROOK('r'),
    KNIGHT('n'),
    BISHOP('b'),
    QUEEN('q'),
    KING('k'),
    EMPTY('.');

    private final char symbol;

    PieceType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}

enum MoveDirection {
    // Straight movements
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),

    // Diagonal movements
    UP_LEFT(-1, -1),
    UP_RIGHT(-1, 1),
    DOWN_LEFT(1, -1),
    DOWN_RIGHT(1, 1),

    // Knight movements
    KNIGHT_1(-2, -1),
    KNIGHT_2(-2, 1),
    KNIGHT_3(-1, -2),
    KNIGHT_4(-1, 2),
    KNIGHT_5(1, -2),
    KNIGHT_6(1, 2),
    KNIGHT_7(2, -1),
    KNIGHT_8(2, 1);

    private final int rowOffset;
    private final int colOffset;

    MoveDirection(int rowOffset, int colOffset) {
        this.rowOffset = rowOffset;
        this.colOffset = colOffset;
    }

    public int getRowOffset() {
        return rowOffset;
    }

    public int getColOffset() {
        return colOffset;
    }
}
