Chess Board Representation

Pieces on each side - 

1. pawn (p,P) - 8
2. rook (r,R) - 2
3. knight (k,K) - 2
4. bishop (b,B) - 2
5. queen (q,Q) - 1
6. king (k,K) - 1

* small caps for white and big caps for black

How to repersent =>

board - Terminal
Pieces - By their first alphabet
Colours - Small and capital letters
Positions - vertical by alphabet (a-h) and horizontal by integers (1-8)
Moves - change of position
Game state - first option position of each state and second option is storing matrix of pieces


Movement Logic =>

Types => F, B, D NE, D NW, D SE, D SW, N TL, N TR, N LT, N RT, N BL, N BR, N LB, N RB

	








