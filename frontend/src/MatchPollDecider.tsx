import {useEffect, useState} from "react";
import type {MatchStateResponse, Session} from "./types.ts";
import {getMatch} from "./Api.ts";
import {Lobby} from "./Lobby.tsx";
import {Game} from "./Game.tsx";
import {Client} from '@stomp/stompjs'

export interface MatchPollDeciderProps {
    session: Session
    onLeave: () => void
}

export function MatchPollDecider({session, onLeave}: MatchPollDeciderProps) {
    const [match, setMatch] = useState<MatchStateResponse>()

    useEffect(() => {
        // STOMP is only update based, so client only call setMatch on update, so call REST API 1 time initially.
        getMatch({ inviteCode: session.inviteCode }).then(setMatch).catch(onLeave)

        // Tutorial code.
        const client = new Client({
            // This must be so that we can work locally. broker url is then like ws://localhost:5173/ws for local dev
            brokerURL: `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws`,
            onConnect: () => {
                // when message received call setMatch to force reload.
                client.subscribe(`/topic/matches/${session.inviteCode}`, message => {
                    setMatch(JSON.parse(message.body))
                })
            },
        })

        client.activate()

        // Closes the client, when game is left (comp is deleted)
        return () => { client.deactivate() }
    }, [session.inviteCode])

    // there is delay because first poll to match is async, so fix null exception
    if (match == null) return <h1>Loading please wait</h1>

    // this should re-render every time refresh poll
    if (match.gameState === "WAITING_FOR_PLAYER") {
        return <Lobby/>
    }

    // We want to show the Game still, even after game has ended, so the board is still visible.
    if (match.gameState === "IN_PROGRESS" || match.gameState === "DRAW" || match.gameState === "WON" ) {
        return <Game match={match} session={session} onMoveMade={setMatch} onLeave={onLeave}/>
    }


}