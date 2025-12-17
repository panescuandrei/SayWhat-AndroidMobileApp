package es.udc.psi.saywhat.game;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private String gameId;
    private String hostId;
    private String status;
//    private long timestamp;
    private List<String> playerNames;
    private List<String> playerIds;
    private List<Integer> sequence = new ArrayList<>();
    private List<Integer> activePlayerIds = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private int buttonsUnlocked = 4;
    private long lastUpdateTimestamp = 0;

    public Game() {}

    public Game(String gameId, String hostId, List<String> playerNames, List<String> playerIds) {
        this.gameId = gameId;
        this.hostId = hostId;
        this.status = "WAITING";
//        this.timestamp = System.currentTimeMillis();
        this.playerNames = playerNames;
        this.playerIds = playerIds;
    }

//    public String getGameId() { return gameId; }
//    public String getHostId() { return hostId; }
    public String getStatus() { return status; }
    public List<String> getPlayerNames() { return playerNames; }
    public List<String> getPlayerIds() { return playerIds; }
    public List<Integer> getSequence() { return sequence; }
//    public void setSequence(List<Integer> sequence) { this.sequence = sequence; }

    public List<Integer> getActivePlayerIds() { return activePlayerIds; }
//    public void setActivePlayerIds(List<Integer> activePlayerIds) { this.activePlayerIds = activePlayerIds; }

    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
//    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    public int getButtonsUnlocked() { return buttonsUnlocked; }
//    public void setButtonsUnlocked(int buttonsUnlocked) { this.buttonsUnlocked = buttonsUnlocked; }

//    public long getLastUpdateTimestamp() { return lastUpdateTimestamp; }
//    public void setLastUpdateTimestamp(long lastUpdateTimestamp) { this.lastUpdateTimestamp = lastUpdateTimestamp; }
}