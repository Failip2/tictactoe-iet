# Tic-Tac-Toe Project
This is a tic-tac-toe project, focused on clean code, design choices and deployment using a client-server architecture.
The motivation of this project is for a technical interview project.

## Play on the Web
To play on the web, I have deployed the project on an Ubuntu VPS. It is live at

https://tictactoe.odden.website/

## How to run
I have made a Dockerfile, to ensure that you can run this locally. The steps are as follows

1. Ensure you have Docker Desktop running
2. Ensure you have an internet connection for first build
3. Ensure port 8080 is free (or change in compose.yaml, accordingly)
4. In the root folder (`tictactoe-iet/`) run:
```bash
docker compose up --build
```

## How to play
Once you have the docker container up and running, you can play by following these steps
1. Open a browser at http://localhost:8080/
2. Choose a name and create a game
3. Take note of the invite code
4. Open a second browser at http://localhost:8080/
5. Enter a name, and the invite code, and press join
6. A game should start, where browser 1 gets the first move.
7. In case of errors, look in console for API exception or similar, but should work out the box - it has been tested by my roommate on a clean pc (:

## Architecture
### Frontend
The frontend is React.ts, built with Vite. It is quite primitive, and for simplicity, i have used Pico CSS, to help in styling.

It is located at `frontend/src/`

### Backend
The backend is written in Java, using Spring Boot (STOMP included). 

The backend is located at `src/main/java/com.failip2.tictactoe/`

### Testing
I have opted to simply test the game-logic, since testing the server-side (STOMP, the REST API, etc.) seemed out of the scope of this challenge, as it would be like an end-to-end test.

I used JUnit for unit testing, and tried my hand at Property Based Testing using the **jqwik** library.

The game tests are located at `src/test/java/com.failip2.tictactoe/`.

### REST API
The project exposes a REST API, to communicate between the client and server, see more below.

### Live updates
This project uses STOMP for a pub/sub architecture, to get live updates on when a move is made, and when the second player joins, to solve the issue of constantly polling.\
From research, this seems to be the industry standard for like a websocket and pub/sub arch, and is why STOMP is chosen.


## Design choices
### Compositional design
The code is very compositional and layered, e.g. Board -> Game -> Match -> ServerMatch -> Service -> Controller.
This is a code style i have grown in love with - it allows for testing the Board separately from the Game, for instance. 

### Authorization
To authorize a request, i keep a ``playerToken`` to make sure that no-one can just make a move in a random match.
There is no validation for getting the match state though - I dont see any issue with this, actually, I believe this could help integrate new features, e.g. spectating a game.

### Invite Code
The server generates a random ``inviteCode`` upon a match being created, which is an easy lobbying system, instead of having a friend system, links or similar.

### REST vs STOMP
In most cases, we use the REST API for POST requests, i.e. for actions, and STOMP for updates, which is mostly updating the ``gameState``

## Known Limitations
### In-memory storage
The matches are not stored in a DB. This was a conscious choice; i felt that the benefits of a DB didn't outweigh the time it takes to implement, given that it is a simple tic-tac-toe game. If something goes wrong, you can simply start a new game (:

If you were to scale this up to say >1 million users, it would probably be smart, for it to be stateless, but i doubt we will get there - who knows:)

### Primitive Match Garbage Collection
To cleanup old matches, there is simply a scheduler that looks at when there last has been activity on the game.
If there hasn't been activity on a game for more than 15 minutes, the game is removed.

This could be improved in future, by also looking at if both players have left the match.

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
      { "name": "Bob", "piece": "O"}
    ]
}
````

the winner is displayed as the player's name, that wins, e.g.:
````json
"winner": "Bob"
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