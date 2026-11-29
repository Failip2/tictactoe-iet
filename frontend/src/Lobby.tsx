import {useState} from "react";
import type {Session} from "./types.ts";
import {loadSession} from "./SessionStoreLogic.ts";

export function Lobby() {
    const session: Session | null = loadSession()

    if (session == null) { return <h1>Session not found, please return and try again</h1> }

    const inviteCode: String = session.inviteCode

    return <>
        <h1>Waiting for Player</h1>
        <h2>Invite Code: {inviteCode}</h2>
        <h3>Players: 1/2</h3>
    </>
}