import type {CreateMatchRequest, CreateMatchResponse, ErrorResponse, JoinMatchRequest, JoinMatchResponse} from './types'



export async function createMatch(request: CreateMatchRequest): Promise<CreateMatchResponse> {
    const result: Response = await fetch('/api/matches', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request.playerName),
    })

    if (!result.ok) {
        const error: ErrorResponse = await result.json()
        throw new Error(error.message)
    }

    return result.json()
}

export async function joinMatch(request: JoinMatchRequest): Promise<JoinMatchResponse> {
    const code = request.inviteCode
    const result: Response = await fetch('/api/matches/'+code+'/players', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ })
    })


}