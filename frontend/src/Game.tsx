import {useState} from 'react'
import type {MatchStateResponse, Session} from './types'
import {playMove} from './Api'

interface GameProps {
    match: MatchStateResponse
    session: Session
    onMoveMade: (newState: MatchStateResponse) => void,
    onLeave: () => void
}

interface GameOverSectionProps {
    match: MatchStateResponse
    onLeave: () => void
}

export function Game({ match, session, onMoveMade, onLeave }: GameProps) {
    const [error, setError] = useState<string | null>(null)

    const size = match.board.length
    const isMyTurn = match.gameState === 'IN_PROGRESS' && match.currentTurn === session.piece

    async function handleSquareClick(row: number, col: number) {
        // per api docs (0,0) is bottom-left
        const x = col
        const y = size - 1 - row

        try {
            const newState = await playMove(session.inviteCode, session.playerToken, x, y)
            setError(null)
            onMoveMade(newState)
        } catch (e) {
            setError((e as Error).message)
        }
    }

    function statusText(): string {
        if (match.gameState === 'WON') return `${match.winner} wins!`
        if (match.gameState === 'DRAW') return "It's a draw!"
        return isMyTurn ? 'Your turn' : "Opponent's turn"
    }

    function isGameOver(): boolean {
        return (match.gameState === "DRAW" || match.gameState === "WON")
    }

    return (
        <>
            <h1>Tic-Tac-Toe</h1>

            <ul className="players">
                {match.players.map(p => (
                    <li key={p.piece}>
                        {p.name} ({p.piece}){p.piece === session.piece && ' (you)'}
                    </li>
                ))}
            </ul>

            <p>You are <strong>{session.piece}</strong></p>
            <p className="status">{statusText()}</p>

            <div className="board" style={{ gridTemplateColumns: `repeat(${size}, 80px)` }}>
                {match.board.map((rowCells, row) =>
                    rowCells.map((cell, col) => (
                        <button
                            key={`${row}-${col}`}
                            className="square"
                            onClick={() => handleSquareClick(row, col)}
                            disabled={!isMyTurn || cell !== null}
                        >
                            {cell}
                        </button>
                    ))
                )}
            </div>

            {isGameOver() &&
                <GameOverSection match={match} onLeave={onLeave}/>
            }

            {error!==null &&
                <h1>{error}</h1>
            }
        </>
    )
}

function GameOverSection({ match, onLeave }: GameOverSectionProps) {
    const result = match.gameState === 'WON' ? `${match.winner} wins!` : "It's a draw!"

    return (
        <section className="game-over">
            <h2>{result}</h2>
            <button onClick={onLeave}>Back to main menu</button>
        </section>
    )
}