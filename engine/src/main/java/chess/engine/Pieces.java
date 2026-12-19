package chess.engine;

class PiecePosition {
    char x;
    int y;
    public PiecePosition(char x, int y) {
        this.x = x;
        this.y = y;
    }
}

class PieceMoves {
    MoveDirection[] direction;
    int maxDistance;  
    public PieceMoves(MoveDirection[] direction, int maxDistance) {
        this.direction = direction;
        this.maxDistance = maxDistance;
    }  

    public MoveDirection[] getDirection() {
        return direction;
    }

    public int getMaxDistance() {
        return maxDistance;
    }
}

public abstract class Pieces {
    PieceColor color;
    PieceType value;
    PiecePosition position;
    PieceMoves moves;
    private boolean moved;

    public Pieces(PieceColor color,PieceType value, PiecePosition position, PieceMoves moves) {
        this.color = color;
        this.value = value;
        this.position = position;
        this.moves = moves;
    }

    public PieceMoves getMoves() {
        return moves;
    }

    public PieceColor getColor() {
        return color;
    }

    public PiecePosition getPosition() {
        return position;
    }

    public void setPosition(PiecePosition position) {
        this.position = position;
    }

    public boolean hasMoved() {
        return moved;
    }

    void markMoved() {
        moved = true;
    }

    public PieceType getValue() {
        return value;
    }
}


class Pawn extends Pieces {

    public Pawn(PieceColor color, PiecePosition position) {
        super(color,
            PieceType.PAWN,position, 
            new PieceMoves(
                new MoveDirection[]{color == PieceColor.WHITE ? MoveDirection.UP : MoveDirection.DOWN}, 
                2
            ));
    }

}

class Rook extends Pieces {
    public Rook(PieceColor color, PiecePosition position) {
        super(color,PieceType.ROOK,position, new PieceMoves(new MoveDirection[]{MoveDirection.UP, MoveDirection.DOWN, MoveDirection.LEFT, MoveDirection.RIGHT}, 7));
    }
}

class Bishop extends Pieces {
    public Bishop(PieceColor color, PiecePosition position) {
        super(color,PieceType.BISHOP,position, new PieceMoves(new MoveDirection[]{MoveDirection.UP_LEFT, MoveDirection.DOWN_LEFT, MoveDirection.UP_RIGHT, MoveDirection.DOWN_RIGHT}, 7));
    }
}

class Queen extends Pieces {
    public Queen(PieceColor color, PiecePosition position) {
        super(color,PieceType.QUEEN,position, new PieceMoves(new MoveDirection[]{MoveDirection.UP, MoveDirection.DOWN, MoveDirection.LEFT, MoveDirection.RIGHT, MoveDirection.UP_LEFT, MoveDirection.DOWN_LEFT, MoveDirection.UP_RIGHT, MoveDirection.DOWN_RIGHT}, 7));
    }
}

class King extends Pieces {
    public King(PieceColor color, PiecePosition position) {
        super(color,PieceType.KING,position, new PieceMoves(new MoveDirection[]{MoveDirection.UP, MoveDirection.DOWN, MoveDirection.LEFT, MoveDirection.RIGHT, MoveDirection.UP_LEFT, MoveDirection.DOWN_LEFT, MoveDirection.UP_RIGHT, MoveDirection.DOWN_RIGHT}, 1));
    }
}

class Knight extends Pieces {
    public Knight(PieceColor color, PiecePosition position) {
        super(color,PieceType.KNIGHT,position, new PieceMoves(new MoveDirection[]{MoveDirection.KNIGHT_1,MoveDirection.KNIGHT_2,MoveDirection.KNIGHT_3,MoveDirection.KNIGHT_4,MoveDirection.KNIGHT_5,MoveDirection.KNIGHT_6,MoveDirection.KNIGHT_7,MoveDirection.KNIGHT_8}, 1));
    }
}

