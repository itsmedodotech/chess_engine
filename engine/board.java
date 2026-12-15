import java.util.ArrayList;

class Board {
    Pieces[][] board;

    public Board() {
        board = new Pieces[8][8];
        resetBoard();
    }

    private void resetBoard() {
        // build the initial board
        for(int i=0; i<8; i++) {
            for(int j=0; j<8; j++) {
                //pawn
                if(i==1) {
                    board[i][j] = new Pawn(PieceColor.BLACK, new PiecePosition((char)('a'+j-1),2));
                }
                else if(i==6) {
                    board[i][j] = new Pawn(PieceColor.WHITE, new PiecePosition((char)('a'+j-1),7));
                }            
                else if(i==0 || i==7) {
                    //rook
                    if((j==0 || j==7)) {
                        board[i][j] = i==0 ? new Rook(PieceColor.BLACK,new PiecePosition((char)('a'+j-1),i+1)) : new Rook(PieceColor.WHITE,new PiecePosition((char)('a'+j-1),i+1));
                    }

                    //knight
                    if(j==1 || j==6) {
                        board[i][j] = i==0 ? new Knight(PieceColor.BLACK,new PiecePosition((char)('a'+j-1),i+1)) : new Knight(PieceColor.WHITE,new PiecePosition((char)('a'+j-1),i+1));
                    }

                    //bishop
                    if(j==2 || j== 5) {
                        board[i][j] = i==0 ? new Bishop(PieceColor.BLACK,new PiecePosition((char)('a'+j-1),i+1)) : new Bishop(PieceColor.WHITE,new PiecePosition((char)('a'+j-1),i+1));
                    }

                    //queen
                    if(j==3) {
                        board[i][j] = i==0 ? new Queen(PieceColor.BLACK,new PiecePosition((char)('a'+j-1),i+1)) : new Queen(PieceColor.WHITE,new PiecePosition((char)('a'+j-1),i+1));
                    }

                    //king
                    if(j==4) {
                        board[i][j] = i==0 ? new King(PieceColor.BLACK,new PiecePosition((char)('a'+j-1),i+1)) : new King(PieceColor.WHITE,new PiecePosition((char)('a'+j-1),i+1));
                    }
                } else {
                    // empty
                    board[i][j] = null;
                }
                
            }
        }
    }

    public void display() {

        for(int i=0;i<=8;i++) {
            
            for(int j=0;j<=8; j++) {
                
                if(j==0) {
                    System.out.print(8-i);
                    System.out.print(" ");  
                    continue;
                } else {
                    if(i==8) {
                        System.out.print((char)('a'+j-1));
                        System.out.print(" ");  
                        continue;
                    }

                    ;
                    if(board[i][j-1] != null) {

                        System.out.print(board[i][j-1].color == PieceColor.WHITE ? board[i][j-1].value.getSymbol() : Character.toUpperCase(board[i][j-1].value.getSymbol()) ); 
                    } else {
                        System.out.print("."); 
                    }
                } 
                System.out.print(" ");                              
                
            }
            System.out.println();
        }
    }

    public void move(char from_x, int from_y, char to_x, int to_y) {

        //check if what piece is present on the from square
        int y1 = (int) from_x - (int) 'a';
        int x1 = 8 - from_y;

        if(board[x1][y1] == null) {
            System.out.println("There is no piece on the from square =>" + x1 + " " + y1);
            return;
        }

        Pieces piece = board[x1][y1];
        
        //find all the possible squares the piece can move to
        ArrayList<int[]> arr = getAvailableMoves(piece,x1,y1);

        int y2 = (int) to_x - (int) 'a';
        int x2 = 8 - to_y;

        // is the to square among the possible square if not return error
        boolean check = false;
        for(int i=0; i<arr.size(); i++) {
            if(arr.get(i)[0] == x2 && arr.get(i)[1] == y2) {
                check = true;
            }
        }


        // move piece to new position
        if(!check) {
            System.out.println("The piece movement is not allowed.");
            return;
        }

        board[x2][y2] = board[x1][y1];
        board[x1][y1] = null;
        board[x2][y2].setPosition(new PiecePosition(to_x, to_y));  

    }

    public ArrayList<int[]> getAvailableMoves(Pieces piece, int x, int y) {

        ArrayList<int[]> out = new ArrayList<>();

        PieceMoves moves = piece.getMoves();

        for (MoveDirection dir : moves.getDirection()) {
            for(int i=0; i<moves.getMaxDistance(); i++) {

                int to_x = x + dir.getRowOffset() * (i+1);
                int to_y = y + dir.getColOffset() * (i+1);
    
                //check if it is not out of board
                if(to_x < 0 || to_x > 7 || to_y < 0 || to_y > 7) {
                    continue;
                }
    
                //check if it is not colliding with my own piece
                Pieces p = board[to_x][to_y];
                if(p != null && p.getColor() == piece.getColor()) {
                    continue;
                }

                out.add(new int[]{to_x,to_y});
            }

        }
        return out;

    }
    
}

