import type {Session} from "./types.ts";

const KEY = "session"

export function saveSession(session: Session) {
    sessionStorage.setItem('session', JSON.stringify(session))
    console.log(session)
}

export function loadSession(): Session | null {
    const saved = sessionStorage.getItem(KEY)
    return saved ? JSON.parse(saved) : null
}

export function clearSession() {
    sessionStorage.removeItem(KEY)
}