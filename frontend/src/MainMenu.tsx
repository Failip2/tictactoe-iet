function CreateMatchButton() {
    async function createMatch() {
        const result = await fetch("/api/matches", {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ playerName: 'Bob' }),
        })
        const data = await result.json()
        console.log(result.status, data.inviteCode, data.match.gameState)

    }

    return <button onClick={createMatch}>Create a match</button>
}

export function MainMenu() {
    return <h1>Main Menu</h1>
}