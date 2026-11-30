# Tic-Tac-Toe Project
This is a tic-tac-toe project, focused on clean code, design choices and deployment using a client-server architecture.
The motivation of this project is for a technical interview project.

## How to run
I have made a Dockerfile, to ensure that you can run this locally. The steps are as follows

1. Ensure you have Docker Desktop running
2. Ensure you have an internet connection for first build
3. Ensure port 8080 is free (or change in compose.yaml, accordingly)
3. In the root folder (`tictactoe-iet/`) run:
```bash
docker compose up --build
```

## API
This project exposes a REST API, that is as follows. For Match data and Errors, they follow the conventions described below the endpoints.

---
### POST /api/matches
**Description:**\
Attempts to create a new match, for the given Player. The player who creates the match becomes Player 1, and starts, as piece X.

**Request body:** 

````json
{ "playerName": "Bob" }
````

**Success: 201 Created**
````json
{
    "inviteCode": "S4KLP6",
    "playerToken": "8hig9aw6-",
    "piece": "X",
    "match": { ...match state as described below... }    
}
````

**Errors:**\
**400 Bad Request:** playerName missing or empty

---
### POST /api/matches/{code}/players
**Description:**\
Attempts to join a match at invite code **{code}**. If successful, becomes Player 2, and is second in turn, as piece O.

**Request body:**

````json
{ "playerName": "Alice" }
````

**Success: 201 Created**
````json
{
    "playerToken": "5fc2ko9a-",
    "piece": "O",
    "match": { ...match state as described below... }    
}
````

**Errors:**\
**400 Bad Request:** playerName missing or empty\
**404 Not Found:** Unknown match code\
**409 Conflict:** Match already full


---
### GET /api/matches/{code}
**Description:**\
Attempts to get match state, at invite code **{code}**

**Request body:** None

**Success: 200 OK**
````json
{
    "match": { ...match state as described below... }    
}
````

**Errors:**\
**404 Not Found:** Unknown match code

---
### POST /api/matches/{code}/moves
**Description:**\
Attempts to make a move on match with invite code **{code}**

**Request body:**

````json
{
  "playerToken": "a6kal5ow-",
  "x": 1,
  "y": 2
}
````

**Success: 200 OK**
````json
{
    "match": { ...match state as described below... }    
}
````

**Errors:**\
**404 Not Found:** Unknown match code\
**401 Unauthorized:** playerToken is not equal to either player in the game\
**409 Conflict:**\
SQUARE_OCCUPIED\
NOT_YOUR_TURN\
WAITING_FOR_PLAYER\
GAME_OVER

### Match state format
The format for a match state is as follows
````json
{
  "match": {
    "inviteCode": "AL5K4H",
    "gameState": "IN_PROGRESS",
    "board": [
      ["X", null, "O"],
      [null, "X", "O"],
      [null, null, null]
    ],
    "currentTurn": "X",
    "winner": null,
    "players": [
      { "name": "Alice", "piece": "X"},
      { "name": "Bob", "piece": "Y"}
    ]
  }
}
````

the winner is displayed as the piece, that wins, e.g.:
````json
"winner": "X"
````

a position on the board is given as (x, y). the board uses that (0, 0) is bottom left, where x increases to the right and y increases upward.
the board is sent as a 2d array, indexed as board[row][x], where row=BOARD_SIZE-1-y where board[0][0] is top-left, board[2][0] is bottom-left, etc etc.

we assume BOARD_SIZE = 3.

---
### Error format
Errors are always sent in this format
````json
{
  "error": "SQUARE_OCCUPIED",
  "message": "That square is already taken."
}
````
---
## Live updates
This project uses STOMP for a pub/sub architecture, to get live updates on when a move is made, and when the second player joins, to solve the issue of constantly polling.\
From research, this seems to be the industry standard for like a websocket and pub/sub arch, and is why STOMP is chosen.
