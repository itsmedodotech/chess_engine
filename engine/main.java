
    
    public static void main(String[] args) {
        Board b = new Board();
        b.display();
        System.out.println();

        b.move('e',2,'e', 4);
        b.display();
        System.out.println();
        b.move('e',7,'e', 5);
        b.display();
        System.out.println();

        b.move('b',1,'c', 3);
        b.display();
        System.out.println();
        // System.out.println(b.board[6][4]);
    }

