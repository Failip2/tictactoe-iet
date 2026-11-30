package com.failip2.tictactoe.api.standard;

import com.failip2.tictactoe.api.framework.ServerMatch;
import com.failip2.tictactoe.api.utility.ApiException;
import com.failip2.tictactoe.api.utility.LobbyStatus;
import com.failip2.tictactoe.api.utility.ServerStatus;
import com.failip2.tictactoe.framework.*;
import com.failip2.tictactoe.standard.StandardMatch;
import com.failip2.tictactoe.utility.GameConstants;

import java.time.Instant;
import java.util.*;

public class StandardServerMatch implements ServerMatch {
    private String inviteCode;
    private SequencedMap<String, Player> playerTokenMap;
    private LobbyStatus status;

    private Instant lastActivity = Instant.now();

    // is null before players join !!
    private Match match;

    public StandardServerMatch(String inviteCode) {
        this.inviteCode = inviteCode;

        // linked hashmap to get ordering.
        this.playerTokenMap = new LinkedHashMap<>();

        this.status = LobbyStatus.MATCH_HAS_NOT_STARTED;
    }

    @Override
    public String getInviteCode() {
        return inviteCode;
    }

    @Override
    public String join(String playerName) throws ApiException {
        // Given that someone is actively trying to join, there is activity, so touch
        touch();

        // is lobby full?
        if (!(playerTokenMap.size() < GameConstants.GAME_MAX_PLAYERS)) {
            throw new ApiException(409, "MATCH_IS_FULL", "You tried to join a game that was already full");
        }

        // If it is the first player, they are piece X, and if second player, they are piece O
        Piece piece = playerTokenMap.isEmpty() ? Piece.X : Piece.O;
        String playerToken = generatePlayerToken();

        playerTokenMap.put(playerToken, new Player(playerName, piece));
        startMatchIfPossible();
        return playerToken;
    }

    @Override
    public Status playMove(int x, int y, String playerToken) {
        // Given that someone is actively trying to play a move, there is activity, so touch
        touch();

        if (getLobbyStatus() == LobbyStatus.MATCH_HAS_NOT_STARTED) { throw new ApiException(409, "WAITING FOR PLAYER", "Game has not started yet."); }
        if (!(playerTokenMap.containsKey(playerToken))) { throw new ApiException(401, "UNAUTHORIZED", "You are not part of this game."); }
        if (!(playerTokenMap.get(playerToken)== match.getPlayerInTurn())) { throw new ApiException(409, "NOT_YOUR_TURN", "It is not your turn."); }

        return match.playMove(x, y);
    }

    @Override
    public MatchViewOnly getMatchView() {
        return match;
    }

    @Override
    public LobbyStatus getLobbyStatus() {
        return status;
    }

    @Override
    public List<Player> getPlayers() {
        return new ArrayList<>(playerTokenMap.values());
    }

    @Override
    public Player getPlayer(String playerToken) {
        return playerTokenMap.get(playerToken);
    }

    @Override
    public Instant getLastActivity() {
        return lastActivity;
    }

    private String generatePlayerToken() {
        return UUID.randomUUID().toString();
    }

    private void startMatchIfPossible() {
        if (playerTokenMap.size() == GameConstants.GAME_MAX_PLAYERS) {
            Player player1 = playerTokenMap.firstEntry().getValue();
            Player player2 = playerTokenMap.lastEntry().getValue();

            match = new StandardMatch(player1, player2);
            status = LobbyStatus.MATCH_HAS_STARTED;
        }
    }

    // there has been activity, so update
    private void touch() {
        lastActivity = Instant.now();
    }
}
