package com.smallworlds.service.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class GameData implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean gameStarted;
    private boolean gameFinished;
    private List<String> playerQueue;
    private Map<String, Object> gameState;

    public GameData() {
        this.gameStarted = false;
        this.gameFinished = false;
        this.playerQueue = new ArrayList<>();
        this.gameState = new HashMap<>();
    }

    public void addPlayer(String playerId) {
        playerQueue.add(playerId);
    }

    // Add getters/setters
//}
//public class GameData implements IGame {
//    private static final Logger log = LoggerFactory.getLogger(GameData.class);
//
//    private String gameId;
//    private Map<String, Boolean> players;
//    private boolean inProgress;
//    private int minPlayers;
//    private int maxPlayers;
//    private String gameState;
//
//    public GameData(String gameId, int minPlayers, int maxPlayers) {
//        this.gameId = gameId;
//        this.players = new HashMap<>();
//        this.inProgress = false;
//        this.minPlayers = minPlayers;
//        this.maxPlayers = maxPlayers;
//        this.gameState = "WAITING";
//    }
//
//    public GameData() {
//        this.players = new HashMap<>();
//        this.inProgress = false;
//        this.gameState = "WAITING";
//    }
//
//    @Override
//    public String getGameId() {
//        return gameId;
//    }
//
//    @Override
//    public void addPlayer(String playerId) {
//        if (players.size() < maxPlayers && !inProgress) {
//            players.put(playerId, false);
//            log.debug("Player {} added to game {}", playerId, gameId);
//        }
//    }
//
//    @Override
//    public void removePlayer(String playerId) {
//        players.remove(playerId);
//        log.debug("Player {} removed from game {}", playerId, gameId);
//    }
//
//    @Override
//    public void setPlayerReady(String playerId, boolean ready) {
//        if (players.containsKey(playerId)) {
//            players.put(playerId, ready);
//            log.debug("Player {} ready state set to {} in game {}", playerId, ready, gameId);
//        }
//    }
//
//    @Override
//    public boolean isPlayerReady(String playerId) {
//        return players.getOrDefault(playerId, false);
//    }
//
//    @Override
//    public List<String> getPlayers() {
//        return new ArrayList<>(players.keySet());
//    }
//
//    @Override
//    public boolean canStart() {
//        if (players.size() < minPlayers || players.size() > maxPlayers) {
//            return false;
//        }
//        return players.values().stream().allMatch(ready -> ready);
//    }
//
//    @Override
//    public void start() {
//        if (canStart()) {
//            inProgress = true;
//            gameState = "IN_PROGRESS";
//            log.debug("Game {} started", gameId);
//        }
//    }
//
//    @Override
//    public void end() {
//        inProgress = false;
//        gameState = "FINISHED";
//        log.debug("Game {} ended", gameId);
//    }
//
//    @Override
//    public boolean isInProgress() {
//        return inProgress;
//    }
//
//    @Override
//    public String getGameState() {
//        return gameState;
//    }
}