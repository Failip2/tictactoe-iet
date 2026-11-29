import type {Session} from "./types.ts";
import {createMatch} from "./Api.ts";
import {useState} from "react";

interface CreateSessionProps {
    playerName: string
    onCreated: (session: Session) => void
}

function CreateMatchButton({ playerName, onCreated }: CreateSessionProps) {
    async function handleClick() {
        const data = await createMatch({
            playerName: playerName
        })

        onCreated({
            inviteCode: data.inviteCode,
            playerToken: data.playerToken
        })
    }

    return <button onClick={handleClick}>Create a match</button>
}

function JoinMatchSection( {playerName, onCreated}: CreateSessionProps ) {
    async function handleClick() {
        const data = await
    }

}

export function MainMenu( { onCreated }: CreateSessionProps) {
    const [playerName, setPlayerName] = useState<string>("")
    return <>
        <h1>Main Menu</h1>
        <input name={"playerName"} value={playerName} onChange={e => setPlayerName(e.target.value)} placeholder={"Player name, e.g. Bob"}/>
        <CreateMatchButton playerName={playerName} onCreated={onCreated}/>

        <JoinMatchSection playerName={playerName} onCreated={onCreated}/>
    </>
}