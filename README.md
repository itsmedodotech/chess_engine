# Chess

A local two-player chess game with a Java engine, Spring Boot REST API, and React frontend.

## Objective:
To build a chess engine from scratch without AI and build a frontend interface along with the backend API's to test the Chess Engine.

## Run

Requires Java 17 or newer and Node.js 20.19+ or 22.12+.

Start the backend in one terminal:

```sh
cd backend
./mvnw spring-boot:run
```

Start the frontend in another:

```sh
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally http://localhost:5173). Vite proxies
API requests to the backend on port 8080.

Select a piece and then a highlighted destination. The interface supports
captures, board flipping, reset, and undo. Move history and board snapshots
are held in React for the current game. The backend replays that history
and validates legal moves using the engine. Pawns promote automatically to
queens. Normal movement, captures, check, checkmate, stalemate, castling,
and en passant are supported.

## Build and test

```sh
cd backend
./mvnw verify
cd ../frontend
npm run build
```

To preview the production frontend, run `npm run preview` with the backend running.

## Run the engine in the terminal

From the project root, compile the Java sources and run the original console demo:

```sh
javac -d engine/out engine/src/main/java/chess/engine/*.java
java -cp engine/out chess.engine.Main
```

The source tree follows the `chess.engine` package structure. Spring Boot uses
these same source files through the backend Maven configuration.

## Engine design notes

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

board - Terminal / react UI
Pieces - By their first alphabet / Piece structure
Colours - Small and capital letters / Black and white
Positions - vertical by alphabet (a-h) and horizontal by integers (1-8)
Moves - change of position - e2 -> e4
Game state - first option position of each state and second option is storing matrix of pieces


## What is accomplished

Piece definition, basic movement
Handing the movement constraints - board boundry, attack opponent or same piece, check, en passant, castle, promotion
UI interface to test the engine which handles the history in the frontend.
Stateless backend to check the legal moves using engine.


## Next objective

1. Pawn promotion
2. Draw detection
3. Game state management in backend

## Future objectives

1. Multi device play - Web socket support
2. Add time support
3. Add Chess AI (evaluation engine)






	








