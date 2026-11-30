import type {CreateMatchResponse, JoinMatchResponse, Session} from "./types.ts";
import {createMatch, joinMatch} from "./Api.ts";
import {useState} from "react";

interface MainMenuProps {
    onCreated: (session: Session) => void
}

interface CreateSessionProps {
    playerName: string,
    onCreated: (session: Session) => void
}


function CreateMatchButton({ playerName, onCreated }: CreateSessionProps) {
    async function handleClick() {
        const data: CreateMatchResponse = await createMatch({
            playerName: playerName
        })
        console.log('response', data)

        onCreated({
            inviteCode: data.inviteCode,
            playerToken: data.playerToken,
            piece: data.piece
        })
    }

    return (
        <button onClick={handleClick} disabled={!playerName} className="full-width">
            Create match
        </button>
    )
}

function JoinMatchSection( {playerName, onCreated}: CreateSessionProps ) {
    const [inviteCode, setInviteCode] = useState<string>("")

    async function handleClick() {
        const data: JoinMatchResponse = await joinMatch({
            inviteCode: inviteCode,
            playerName: playerName
        })

        onCreated({
            inviteCode: inviteCode,
            playerToken: data.playerToken,
            piece: data.piece
        })
    }

    return (
        <fieldset role="group">
            <input
                value={inviteCode}
                onChange={e => setInviteCode(e.target.value.toUpperCase())}
                placeholder="Invite code, e.g. 6KW7MP"
                maxLength={6}
            />
            <button onClick={handleClick} disabled={!playerName || !inviteCode}>
                Join
            </button>
        </fieldset>
    )
}

export function MainMenu( { onCreated }: MainMenuProps) {
    const [playerName, setPlayerName] = useState<string>("")
    return (
        <main className="menu">
            <h1>Tic-Tac-Toe</h1>

            <label htmlFor="name">Your name</label>
            <input
                id="name"
                value={playerName}
                onChange={e => setPlayerName(e.target.value)}
                placeholder="e.g. Bob"
            />
            {!playerName && <small>Enter a name to create or join a match</small>}

            <CreateMatchButton playerName={playerName} onCreated={onCreated} />

            <p>or</p>

            <JoinMatchSection playerName={playerName} onCreated={onCreated} />
        </main>
    )
}