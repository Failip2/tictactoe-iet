export type Piece = 'X' | 'O'
export type GameState = 'IN_PROGRESS' | 'WON' | 'DRAW' | 'WAITING_FOR_PLAYER'


export interface MatchStateResponse {
    inviteCode: string,
    gameState: GameState,
    board: (Piece | null)[][],
    currentTurn: Piece | null,
    winner: Piece | null,
    players: PlayerResponse[]
}

export interface CreateMatchRequest {
    playerName: string,
}

export interface CreateMatchResponse {
    inviteCode: string,
    playerToken: string,
    piece: Piece,
    match: MatchStateResponse
}

export interface JoinMatchResponse {
    playerToken: string,
    piece: Piece,
    match: MatchStateResponse
}

export interface JoinMatchRequest {
    inviteCode: string,
    playerName: string
}

export interface GetMatchRequest {
    inviteCode: string
}

export interface PlayMoveResponse {
    match: MatchStateResponse
}

export interface ErrorResponse {
    error: string,
    message: string
}

export interface PlayerResponse {
    name: string,
    piece: Piece
}

export interface Session {
    inviteCode: string,
    playerToken: string,
    piece: Piece
}