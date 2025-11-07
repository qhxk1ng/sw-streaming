package com.smallworlds.widget.game.data;

import com.smallworlds.transaction.Currency;
import com.smallworlds.util.CompressionUtil;

import java.util.HashMap;
import java.util.Map;

public class GamePlayerData {
    private String playerId;
    private int playerState;
    private double playerScore;
    private Currency wager;
    private Currency winnings;
    private int rank;
    private Object playerExtraInformation;

    public GamePlayerData() {
        this.playerId = "";
        this.playerState = 0;
        this.playerScore = 0;
        this.wager = null;
        this.winnings = null;
        this.rank = 0;
        this.playerExtraInformation = null;
    }

    public GamePlayerData(String playerId, int playerState, double playerScore, Currency wager, Currency winnings, int rank, Object playerExtraInformation) {
        this.playerId = playerId;
        this.playerState = playerState;
        this.playerScore = playerScore;
        this.wager = wager;
        this.winnings = winnings;
        this.rank = rank;
        this.playerExtraInformation = playerExtraInformation;
    }

    public static GamePlayerData deserialise(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        Object extraInfo = CompressionUtil.uncompressObject((String) data.get("info"));
        Currency wager = data.get("gold") != null ? new Currency((int) data.get("gold"), Currency.GOLD) : (data.get("tokens") != null ? new Currency((int) data.get("tokens"), Currency.TOKENS) : null);
        Currency winnings = data.get("winningsGold") != null ? new Currency((int) data.get("winningsGold"), Currency.GOLD) : (data.get("winningsTokens") != null ? new Currency((int) data.get("winningsTokens"), Currency.TOKENS) : null);
        return new GamePlayerData(
            (String) data.get("id"),
            (int) data.get("state"),
            (double) data.get("score"),
            wager,
            winnings,
            (int) data.get("rank"),
            extraInfo
        );
    }

    public static Map<String, Object> serialise(GamePlayerData playerData) {
        if (playerData == null) {
            return null;
        }
        int goldWager = playerData.wager != null && playerData.wager.getCurrency() == Currency.GOLD ? playerData.wager.getAmount() : 0;
        int tokenWager = playerData.wager != null && playerData.wager.getCurrency() == Currency.TOKENS ? playerData.wager.getAmount() : 0;
        int goldWinnings = playerData.winnings != null && playerData.winnings.getCurrency() == Currency.GOLD ? playerData.winnings.getAmount() : 0;
        int tokenWinnings = playerData.winnings != null && playerData.winnings.getCurrency() == Currency.TOKENS ? playerData.winnings.getAmount() : 0;
        String extraInfo = CompressionUtil.compressObject(playerData.playerExtraInformation);

        Map<String, Object> data = new HashMap<>();
        data.put("id", playerData.playerId);
        data.put("state", playerData.playerState);
        data.put("score", playerData.playerScore);
        data.put("gold", goldWager);
        data.put("tokens", tokenWager);
        data.put("winningsGold", goldWinnings);
        data.put("winningsTokens", tokenWinnings);
        data.put("rank", playerData.rank);
        data.put("info", extraInfo);

        return data;
    }

    public GamePlayerData synchronisePermittable(GamePlayerData other) {
        GamePlayerData clone = this.clone();
        clone.playerScore = other.playerScore;
        clone.playerExtraInformation = other.playerExtraInformation;
        return clone;
    }

    public boolean equal(GamePlayerData other) {
        return this.playerId.equals(other.playerId) &&
               this.playerState == other.playerState &&
               this.playerScore == other.playerScore &&
               this.playerExtraInformation.equals(other.playerExtraInformation);
    }

    public GamePlayerData clone() {
        return new GamePlayerData(this.playerId, this.playerState, this.playerScore, this.wager, this.winnings, this.rank, this.playerExtraInformation);
    }

    // Getters and setters for all fields
    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public int getPlayerState() {
        return playerState;
    }

    public void setPlayerState(int playerState) {
        this.playerState = playerState;
    }

    public double getPlayerScore() {
        return playerScore;
    }

    public void setPlayerScore(double playerScore) {
        this.playerScore = playerScore;
    }

    public Currency getWager() {
        return wager;
    }

    public void setWager(Currency wager) {
        this.wager = wager;
    }

    public Currency getWinnings() {
        return winnings;
    }

    public void setWinnings(Currency winnings) {
        this.winnings = winnings;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Object getPlayerExtraInformation() {
        return playerExtraInformation;
    }

    public void setPlayerExtraInformation(Object playerExtraInformation) {
        this.playerExtraInformation = playerExtraInformation;
    }
}