import { useState } from 'react'
import heroImg from './assets/hero.png'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import './App.css'
import { MainMenu } from "./MainMenu.tsx";
import type {Session} from "./types.ts";
import {Lobby} from "./Lobby.tsx";
import {saveSession} from "./SessionStoreLogic.ts";

type Screen = "menu" | "lobby" | "game"

function App() {
    const [screen, setScreen] = useState<Screen>('menu')

    function handleNewGame(session: Session) {
        setScreen("lobby")
        saveSession(session)
    }

    if (screen === "menu") {
        return <MainMenu playerName={"Bruh"} onCreated={handleNewGame}/>
    }

    if (screen === "lobby") {
        return <Lobby/>
    }

    return <h1>not implemented rest</h1>
}

export default App
