package chess.engine;

public class Main {
    public static void main(String[] args) {
        Board board = new Board();
        board.display();
        System.out.println();
        board.move('e', 2, 'e', 4);
        board.display();
        System.out.println();
        board.move('e', 7, 'e', 5);
        board.display();
        System.out.println();
        board.move('b', 1, 'c', 3);
        board.display();
    }
}
