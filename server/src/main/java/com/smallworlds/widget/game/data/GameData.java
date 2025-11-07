package com.smallworlds.widget.game.data;

import com.smallworlds.util.CompressionUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class GameData {
    private Object gameRepresentation;
    private List<GamePlayerData> eliminatedPlayerData;
    private List<GamePlayerData> playerData;
    private boolean gameFinished;
    private boolean gameStarted;
    private List<String> currentPlayerIds;
    private int gameStartTime;

    public GameData(List<GamePlayerData> playerData, List<String> currentPlayerIds, Object gameRepresentation, boolean gameStarted, boolean gameFinished, int gameStartTime, List<GamePlayerData> eliminatedPlayerData) {
        this.playerData = playerData;
        this.currentPlayerIds = currentPlayerIds;
        this.gameRepresentation = gameRepresentation;
        this.gameStarted = gameStarted;
        this.gameFinished = gameFinished;
        this.gameStartTime = gameStartTime;
        this.eliminatedPlayerData = eliminatedPlayerData != null ? eliminatedPlayerData : new ArrayList<>();
    }

    public GameData() {

    }

    public static GameData deserialise(Map<String, Object> data) {
        if (data == null) {
            return null;
        }

        List<GamePlayerData> players = new ArrayList<>();
        for (Object player : (List<?>) data.get("players")) {
            players.add(GamePlayerData.deserialise((Map<String, Object>) player));
        }

        List<GamePlayerData> elimPlayers = new ArrayList<>();
        for (Object elimPlayer : (List<?>) data.get("elimPlayers")) {
            elimPlayers.add(GamePlayerData.deserialise((Map<String, Object>) elimPlayer));
        }

        Object gameRepresentation = CompressionUtil.uncompressObject((String) data.get("rep"));
        return new GameData(players, (List<String>) data.get("ids"), gameRepresentation, (boolean) data.get("started"), (boolean) data.get("finished"), (int) data.get("startTime"), elimPlayers);
    }

    public static Map<String, Object> serialise(GameData gameData) {
        if (gameData == null) {
            return null;
        }

        List<Map<String, Object>> players = new ArrayList<>();
        for (GamePlayerData player : gameData.playerData) {
            players.add(GamePlayerData.serialise(player));
        }

        List<Map<String, Object>> elimPlayers = new ArrayList<>();
        for (GamePlayerData elimPlayer : gameData.eliminatedPlayerData) {
            elimPlayers.add(GamePlayerData.serialise(elimPlayer));
        }

        String gameRepresentation = CompressionUtil.compressObject(gameData.gameRepresentation);
        Map<String, Object> data = new HashMap<>();
        data.put("players", players);
        data.put("ids", gameData.currentPlayerIds);
        data.put("rep", gameRepresentation);
        data.put("started", gameData.gameStarted);
        data.put("finished", gameData.gameFinished);
        data.put("startTime", gameData.gameStartTime);
        data.put("elimPlayers", elimPlayers);

        return data;
    }

    public boolean isPlayerOfGame(String playerId) {
        for (GamePlayerData player : playerData) {
            if (player.getPlayerId().equals(playerId)) {
                return true;
            }
        }
        return false;
    }

    // Getters and setters for all fields
    public Object getGameRepresentation() {
        return gameRepresentation;
    }

    public void setGameRepresentation(Object gameRepresentation) {
        this.gameRepresentation = gameRepresentation;
    }

    public List<GamePlayerData> getEliminatedPlayerData() {
        return eliminatedPlayerData;
    }

    public void setEliminatedPlayerData(List<GamePlayerData> eliminatedPlayerData) {
        this.eliminatedPlayerData = eliminatedPlayerData;
    }

    public List<GamePlayerData> getPlayerData() {
        return playerData;
    }

    public void setPlayerData(List<GamePlayerData> playerData) {
        this.playerData = playerData;
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public void setGameFinished(boolean gameFinished) {
        this.gameFinished = gameFinished;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void setGameStarted(boolean gameStarted) {
        this.gameStarted = gameStarted;
    }

    public List<String> getCurrentPlayerIds() {
        return currentPlayerIds;
    }

    public void setCurrentPlayerIds(List<String> currentPlayerIds) {
        this.currentPlayerIds = currentPlayerIds;
    }

    public int getGameStartTime() {
        return gameStartTime;
    }

    public void setGameStartTime(int gameStartTime) {
        this.gameStartTime = gameStartTime;
    }
}