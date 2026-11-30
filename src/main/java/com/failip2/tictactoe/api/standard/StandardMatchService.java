package com.failip2.tictactoe.api.standard;

import com.failip2.tictactoe.api.dto.CreateMatchResponse;
import com.failip2.tictactoe.api.dto.JoinMatchResponse;
import com.failip2.tictactoe.api.dto.MatchStateResponse;
import com.failip2.tictactoe.api.dto.PlayerResponse;
import com.failip2.tictactoe.api.framework.MatchService;
import com.failip2.tictactoe.api.framework.ServerMatch;
import com.failip2.tictactoe.api.utility.ApiException;
import com.failip2.tictactoe.api.utility.LobbyStatus;
import com.failip2.tictactoe.framework.*;
import com.failip2.tictactoe.standard.StandardBoard;
import com.failip2.tictactoe.utility.GameConstants;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StandardMatchService implements MatchService {
    private static final String CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;

    private static final Duration MATCH_TIMEOUT = Duration.ofMinutes(15);

    // Map from invite codes to ServerMatch
    private final Map<String, ServerMatch> matches = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final SimpMessagingTemplate messagingTemplate;

    public StandardMatchService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public CreateMatchResponse createMatch(String playerName) {
        if(!(validatePlayerName(playerName))) { throw new ApiException(400, "INVALID_PLAYER_NAME", "The player name is invalid."); }

        ServerMatch serverMatch = createMatchWithUniqueCode();

        // join the player, who created the game
        String playerToken = serverMatch.join(playerName);
        String piece = serverMatch.getPlayer(playerToken).getPiece().name();

        return new CreateMatchResponse(serverMatch.getInviteCode(), playerToken, piece, getState(serverMatch));
    }

    @Override
    public JoinMatchResponse joinMatch(String code, String playerName) {
        if(!(validatePlayerName(playerName))) { throw new ApiException(400, "INVALID_PLAYER_NAME", "The player name is invalid."); }

        ServerMatch serverMatch = findMatch(code);
        String playerToken = serverMatch.join(playerName);
        String piece = serverMatch.getPlayer(playerToken).getPiece().name();

        MatchStateResponse state = getState(serverMatch);

        // here we want to STOMP switch insta, so we broadcast
        broadcast(serverMatch, state);

        return new JoinMatchResponse(playerToken, piece, state);
    }

    @Override
    public MatchStateResponse getMatch(String code) {
        return getState(findMatch(code));
    }

    @Override
    public MatchStateResponse playMove(String code, String playerToken, Integer x, Integer y) {
        if (x == null || y == null) {
            throw new ApiException(400, "INVALID_MOVE", "x and y are required.");
        }

        ServerMatch serverMatch = findMatch(code);
        Status result = serverMatch.playMove(x, y, playerToken);

        throwIfRejected(result);

        MatchStateResponse state= getState(serverMatch);

        // this is the only other place we need live updates, so broadcast it
        broadcast(serverMatch, state);

        return state;
    }

    private ServerMatch findMatch(String code) {
        ServerMatch serverMatch = matches.get(code);
        if (serverMatch == null) {
            throw new ApiException(404, "MATCH_NOT_FOUND", "No match with that invite code.");
        }
        return serverMatch;
    }

    private ServerMatch createMatchWithUniqueCode() {
            String code = generateInviteCode();
            ServerMatch serverMatch = new StandardServerMatch(code);

            if (!matches.containsKey(code)) {
                // probably a race condition hazard here, perhaps an atomic insert?
                // very very very unlikely tho ! fix it in future
                matches.put(code, serverMatch);
                return serverMatch;    // code was free
            }
            // if collision, simply try to run it again.
            return createMatchWithUniqueCode();
    }

    private String generateInviteCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        }
        return code.toString();
    }

    /** Take a serverMatch and transform to a MatchStateResponse
     *
     * @return the transformed ServerMatch
     * @param serverMatch the ServerMatch to transform
     */
    private MatchStateResponse getState(ServerMatch serverMatch) {
        // if the match has not started, and there is not yet a match object
        // we return a match state with template empty board etc.
        if (serverMatch.getLobbyStatus() == LobbyStatus.MATCH_HAS_NOT_STARTED) {
            return getWaitingMatchState(serverMatch);
        }

        MatchViewOnly match = serverMatch.getMatchView();
        String inviteCode = serverMatch.getInviteCode();
        String gameState = match.getGameState().name();
        String[][] board = getBoardResponse(match.getBoardView());
        String currentTurn = match.getPieceInTurn().name();

        Player winnerPlayer = match.getWinner();
        String winner = (winnerPlayer == null) ? null : winnerPlayer.getName();

        List<PlayerResponse> players = getPlayerResponseList(serverMatch.getPlayers());

        return new MatchStateResponse(inviteCode, gameState, board, currentTurn, winner, players);
    }

    /** Transform a board into the 2d array representation of the board.
     *
     * @param board the board to transform
     * @return the 2d array of the board
     */
    private String[][] getBoardResponse(BoardViewOnly board) {
        int size = GameConstants.GAME_BOARD_SIZE;

        String[][] boardArray = new String[size][size];
        for(int y = 0; y < size; y++) {
            for(int x = 0; x < size; x++) {
                Piece p = board.getPiece(x, y);
                // per api docs: how to index y
                boardArray[size-1-y][x] = (p == null) ? null : p.name();
            }
        }

        return boardArray;
    }

    private List<PlayerResponse> getPlayerResponseList(List<Player> players) {
        return players.stream().
                map(p -> getPlayerResponse(p))
                .toList();
    }

    private PlayerResponse getPlayerResponse(Player player) {
        return new PlayerResponse(player.getName(), player.getPiece().name());
    }

    private void throwIfRejected(Status result) {
        switch (result) {
            case OK, WINNER_FOUND, DRAW -> { }   // accepted
            case NOT_ON_BOARD     -> throw new ApiException(400, "NOT_ON_BOARD", "That square is outside the board.");
            case ALREADY_OCCUPIED -> throw new ApiException(409, "SQUARE_OCCUPIED", "That square is already taken.");
            case GAME_NOT_IN_PROGRESS        -> throw new ApiException(409, "GAME_NOT_IN_PROGRESS", "The game is not in progress");
        }
    }

    private MatchStateResponse getWaitingMatchState(ServerMatch serverMatch) {
        List<PlayerResponse> players = getPlayerResponseList(serverMatch.getPlayers());
        return new MatchStateResponse(serverMatch.getInviteCode(), "WAITING_FOR_PLAYER",
                getEmptyBoard(), null, null, players);
    }

    private String[][] getEmptyBoard() {
        int size = GameConstants.GAME_BOARD_SIZE;

        // Return an initialized list, since all entries are null by default, so it is an empty board
        return new String[size][size];
    }

    private boolean validatePlayerName(String playerName) {
        return playerName != null
                && !playerName.isBlank()
                && playerName.length() <= GameConstants.PLAYER_NAME_MAX_LENGTH;
    }

    private void broadcast(ServerMatch serverMatch, MatchStateResponse state) {
        // Publish the change to the STOMP endpoint, for instant updates.
        messagingTemplate.convertAndSend("/topic/matches/" + serverMatch.getInviteCode(), state);
    }

    // Every 10 minutes, remove matches that have had no activity for MATCH_TIMEOUT.
    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void removeInactiveMatches() {
        // cutoff = the oldest allowed game right now
        Instant cutoff = Instant.now().minus(MATCH_TIMEOUT);
        // for each game, remove iff they are older than oldest allowed game
        matches.values().removeIf(match -> match.getLastActivity().isBefore(cutoff));
    }
}
