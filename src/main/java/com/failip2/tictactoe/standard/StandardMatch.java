package com.failip2.tictactoe.standard;

import com.failip2.tictactoe.framework.*;

public class StandardMatch implements Match {
    private Game game;
    private Player player1;
    private Player player2;


    public StandardMatch(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;

        // Assume player 1 always starts.
        this.game = new StandardGame(player1.getPiece());
    }

    @Override
    public Player getPlayer(Piece piece) {
       return player1.getPiece() == piece ? player1 : player2;
    }

    @Override
    public Player getWinner() {
        Piece winningPiece = game.getWinner();
        // Ternary to avoid getPlayer(winningPiece) returning player2, when winningPiece is null.
        return winningPiece == null ? null : getPlayer(winningPiece);
    }

    @Override
    public Status playMove(int x, int y) {
        return game.playMove(x, y);
    }

    @Override
    public Player getPlayerInTurn() {
        return getPlayer(game.getPieceInTurn());
    }

    @Override
    public Piece getPieceInTurn() {
        return game.getPieceInTurn();
    }

    @Override
    public GameState getGameState() {
        return game.getGameState();
    }

    @Override
    public BoardViewOnly getBoardView() {
        return game.getBoardView();
    }
}
