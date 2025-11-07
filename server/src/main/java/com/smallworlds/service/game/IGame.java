package com.smallworlds.service.game;

import java.util.List;

public interface IGame {
    String getGameId();
    void addPlayer(String playerId);
    void removePlayer(String playerId);
    void setPlayerReady(String playerId, boolean ready);
    boolean isPlayerReady(String playerId);
    List<String> getPlayers();
    boolean canStart();
    void start();
    void end();
    boolean isInProgress();
    String getGameState();
}