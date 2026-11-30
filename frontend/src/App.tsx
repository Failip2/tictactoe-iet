import {useState} from 'react'
import './App.css'
import {MainMenu} from "./MainMenu.tsx";
import type {Session} from "./types.ts";
import {clearSession, loadSession, saveSession} from "./SessionStoreLogic.ts";
import {MatchPollDecider} from "./MatchPollDecider.tsx";

type Screen = "menu" | "matchRoom"

function App() {
    const [screen, setScreen] = useState<Screen>('menu')

    function handleNewGame(session: Session) {
        clearSession()
        setScreen("matchRoom")
        saveSession(session)
    }

    function handleLeave() {
        clearSession()
        setScreen("menu")
    }

    if (screen === "menu") {
        return <MainMenu onCreated={handleNewGame}/>
    }

    if (screen === "matchRoom") {
        const session: Session | null = loadSession()
        if (session === null) return <h1>Session error: session not found in browser</h1>
        return <MatchPollDecider session={session} onLeave={handleLeave}/>
    }

    return <h1>not implemented rest</h1>
}

export default App
