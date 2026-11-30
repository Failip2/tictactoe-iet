package com.failip2.tictactoe.api.framework;

import com.failip2.tictactoe.api.utility.LobbyStatus;
import com.failip2.tictactoe.api.utility.ServerStatus;
import com.failip2.tictactoe.framework.MatchViewOnly;
import com.failip2.tictactoe.framework.Player;
import com.failip2.tictactoe.framework.Status;

import java.time.Instant;
import java.util.List;

/** This interface is a Match wrapper, that only exposes the methods required for clients to play.
 * Motivation for it, is to validate authorization of moves, by holding invite code and player tokens.
 */
public interface ServerMatch {
    String getInviteCode();

    /** Attempts to join the game
     *
     * @param playerName the name of the player, to be displayed
     * @return the generated playerToken
     */
    String join(String playerName);

    Status playMove(int x, int y, String playerToken);

    MatchViewOnly getMatchView();

    LobbyStatus getLobbyStatus();

    List<Player> getPlayers();

    Player getPlayer(String playerToken);

    Instant getLastActivity();
}
