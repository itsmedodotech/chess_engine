import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const files = 'abcdefgh'.split('');
const ranks = [8, 7, 6, 5, 4, 3, 2, 1];
const symbols = { p: '♟', r: '♜', n: '♞', b: '♝', q: '♛', k: '♚' };
const names = { p: 'pawn', r: 'rook', n: 'knight', b: 'bishop', q: 'queen', k: 'king' };

function colorOf(piece) {
  return piece === piece.toLowerCase() ? 'white' : 'black';
}

function Piece({ piece }) {
  if (!piece || piece === '.') return null;
  return <span aria-hidden="true" className={'piece ' + colorOf(piece)}>{symbols[piece.toLowerCase()]}</span>;
}

function pieceAt(board, square) {
  return board[8 - Number(square[1])][files.indexOf(square[0])];
}

async function request(path, options) {
  const response = await fetch('/api/chess' + path, options);
  if (!response.ok) {
    throw new Error(response.status === 400 ? 'That move is not allowed.' : 'Could not connect to the chess engine.');
  }
  return response.json();
}

function Board({ state, flipped, selected, onSelect, busy }) {
  const displayFiles = flipped ? [...files].reverse() : files;
  const displayRanks = flipped ? [...ranks].reverse() : ranks;
  const destinations = selected ? state.legalMoves[selected] || [] : [];
  const lastMove = state.lastMove;

  return (
    <div className="board-frame">
      <div className="rank-labels" aria-hidden="true">
        {displayRanks.map(rank => <span key={rank}>{rank}</span>)}
      </div>
      <div className="board" aria-label="Chess board">
        {displayRanks.flatMap(rank => displayFiles.map(file => {
          const square = file + rank;
          const piece = pieceAt(state.board, square);
          const light = (files.indexOf(file) + rank) % 2 === 0;
          const destination = destinations.includes(square);
          const isLast = lastMove && (lastMove.from === square || lastMove.to === square);
          const className = [
            'square', light ? 'light-square' : 'dark-square',
            selected === square && 'selected', isLast && 'last-move',
            destination && 'destination', destination && piece !== '.' && 'capture-target',
          ].filter(Boolean).join(' ');
          const description = piece === '.' ? 'empty' : colorOf(piece) + ' ' + names[piece.toLowerCase()];

          return (
            <button key={square} className={className} disabled={busy}
              aria-label={square + ', ' + description + (destination ? ', legal move' : '')}
              aria-pressed={selected === square} onClick={() => onSelect(square)}>
              <Piece piece={piece} />
              {destination && piece === '.' && <span className="move-dot" aria-hidden="true" />}
            </button>
          );
        }))}
      </div>
      <div className="file-labels" aria-hidden="true">
        {displayFiles.map(file => <span key={file}>{file}</span>)}
      </div>
    </div>
  );
}

function MoveHistory({ moves }) {
  const rows = [];
  for (let index = 0; index < moves.length; index += 2) {
    rows.push([moves[index], moves[index + 1]]);
  }

  function Move({ move }) {
    if (!move) return <span className="missing-move">—</span>;
    const castle = move.piece.toLowerCase() === 'k' && Math.abs(files.indexOf(move.from[0]) - files.indexOf(move.to[0])) === 2;
    const notation = castle ? (move.to[0] === 'g' ? 'O-O' : 'O-O-O')
      : move.from + (move.captured ? ' × ' : ' – ') + move.to;
    return (
      <span className="history-move" title={move.from + ' to ' + move.to}>
        <Piece piece={move.piece} />
        <span>{notation}</span>
      </span>
    );
  }

  return (
    <section className="history" aria-label="Move history">
      <div className="section-heading">
        <h2>Move history</h2>
        <span className="count">{moves.length} {moves.length === 1 ? 'move' : 'moves'}</span>
      </div>
      <div className="history-columns"><span>#</span><span>White</span><span>Black</span></div>
      {rows.length === 0 ? (
        <div className="empty-history">
          <span className="empty-icon" aria-hidden="true">♘</span>
          <p>No moves yet</p>
          <small>White makes the first move.</small>
        </div>
      ) : (
        <div className="history-list">
          {rows.map(([white, black], index) => (
            <div className="history-row" key={index}>
              <span className="move-number">{index + 1}.</span>
              <Move move={white} />
              <Move move={black} />
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

function Captured({ moves, color }) {
  const captured = moves.map(move => move.captured).filter(piece => piece && colorOf(piece) !== color);
  return (
    <div className="captures" aria-label={color + ' captured pieces'}>
      {captured.length ? captured.map((piece, index) => <Piece key={index} piece={piece} />) : <span className="no-captures">—</span>}
    </div>
  );
}

function App() {
  const [positions, setPositions] = useState([]);
  const [flipped, setFlipped] = useState(false);
  const [selected, setSelected] = useState(null);
  const [busy, setBusy] = useState(true);
  const [error, setError] = useState('');
  const state = positions.at(-1);
  const moves = positions.slice(1).map(position => position.lastMove);

  async function loadBoard() {
    setBusy(true);
    setError('');
    try {
      setPositions([await request('')]);
      setSelected(null);
    } catch (problem) {
      setError(problem.message);
    } finally {
      setBusy(false);
    }
  }

  useEffect(() => { loadBoard(); }, []);

  async function selectSquare(square) {
    if (busy || !state) return;
    setError('');
    if (selected === square) {
      setSelected(null);
      return;
    }
    if (selected && state.legalMoves[selected]?.includes(square)) {
      setBusy(true);
      try {
        const next = await request('/move', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            history: moves.map(({ from, to }) => ({ from, to })),
            move: { from: selected, to: square },
          }),
        });
        setPositions(previous => [...previous, next]);
        setSelected(null);
      } catch (problem) {
        setError(problem.message);
      } finally {
        setBusy(false);
      }
      return;
    }

    const piece = pieceAt(state.board, square);
    setSelected(piece !== '.' && colorOf(piece) === state.turn ? square : null);
  }

  function undo() {
    setPositions(previous => previous.length > 1 ? previous.slice(0, -1) : previous);
    setSelected(null);
    setError('');
  }

  function reset() {
    setPositions(previous => previous.slice(0, 1));
    setSelected(null);
    setError('');
  }

  function Player({ color }) {
    const active = state?.turn === color && !['checkmate', 'stalemate'].includes(state?.status);
    return (
      <div className={'player ' + (active ? 'active-player' : '')}>
        <div className={'player-icon ' + color}><Piece piece={color === 'white' ? 'k' : 'K'} /></div>
        <div className="player-name">{color === 'white' ? 'White' : 'Black'}</div>
        <Captured moves={moves} color={color} />
        {active && <span className="turn-indicator" aria-label="Current player" />}
      </div>
    );
  }

  const side = state?.turn === 'black' ? 'Black' : 'White';
  const status = state?.status === 'checkmate' ? (side === 'White' ? 'Black' : 'White') + ' wins'
    : state?.status === 'stalemate' ? 'Draw by stalemate'
    : state?.status === 'check' ? side + ' is in check'
    : side + ' to move';

  return (
    <main className="app">
      <header className="header">
        <div className="brand"><span className="brand-icon" aria-hidden="true">♞</span><h1>Chess</h1></div>
        <span className="game-mode">Local game</span>
      </header>

      <div className="game-layout">
        <section className="game" aria-label="Game">
          <Player color={flipped ? 'white' : 'black'} />
          {state ? (
            <Board state={state} flipped={flipped} selected={selected} onSelect={selectSquare} busy={busy} />
          ) : (
            <div className="board-placeholder">
              {busy ? 'Loading board…' : <button onClick={loadBoard}>Retry connection</button>}
            </div>
          )}
          <Player color={flipped ? 'black' : 'white'} />
        </section>

        <aside className="sidebar">
          <div className="game-status" aria-live="polite">
            <span className={'status-dot ' + (state?.turn === 'black' ? 'black-dot' : '')} />
            <div><span className="status-label">Game status</span><strong>{state ? status : (busy ? 'Connecting…' : 'Engine unavailable')}</strong></div>
          </div>
          <div className="controls">
            <button onClick={undo} disabled={busy || positions.length < 2}><span aria-hidden="true">↶</span> Undo</button>
            <button onClick={() => { setFlipped(value => !value); setSelected(null); }} disabled={!state}><span aria-hidden="true">⇅</span> Flip</button>
            <button onClick={reset} disabled={busy || positions.length < 2}><span aria-hidden="true">↻</span> Reset</button>
          </div>
          {error && <p className="error" role="alert">{error}</p>}
          <MoveHistory moves={moves} />
          <p className="help">Select a piece, then a highlighted square to move.</p>
        </aside>
      </div>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
