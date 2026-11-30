import type {
    CreateMatchRequest,
    CreateMatchResponse,
    ErrorResponse,
    GetMatchRequest,
    JoinMatchRequest,
    JoinMatchResponse,
    MatchStateResponse
} from './types'


export async function createMatch(request: CreateMatchRequest): Promise<CreateMatchResponse> {
    const result: Response = await fetch('/api/matches', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerName: request.playerName }),
    })

    // check for error
    await throwIfError(result)

    return result.json()
}

export async function joinMatch(request: JoinMatchRequest): Promise<JoinMatchResponse> {
    const code: string = request.inviteCode
    const result: Response = await fetch('/api/matches/'+code+'/players', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerName: request.playerName })
    })

    // check for error
    await throwIfError(result)

    return result.json()
}

export async function getMatch(request: GetMatchRequest): Promise<MatchStateResponse> {
    const result: Response = await fetch('/api/matches/'+request.inviteCode, {
        method: 'GET',
        headers: { 'Content-Type': 'application/json' }
    })

    // check for error
    await throwIfError(result)

    return result.json();
}

export async function playMove(inviteCode: string, playerToken: string,
                               x: number, y: number): Promise<MatchStateResponse> {
    const result = await fetch('/api/matches/'+inviteCode+'/moves', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerToken, x, y }),
    })

    // check for error
    await throwIfError(result)

    return result.json()
}

async function throwIfError(result: Response) {
    // if status isnt good
    if (!result.ok) {
        // it is an error
        const error: ErrorResponse = await result.json()
        throw new Error(error.message)
    }
}