package es.udc.psi.saywhat.game;

import java.util.List;

public class Game {
    private String gameId;
    private String hostId;
    private String status;
//    private long timestamp;
    private List<String> playerNames;
    private List<String> playerIds;

    public Game() {}

    public Game(String gameId, String hostId, List<String> playerNames, List<String> playerIds) {
        this.gameId = gameId;
        this.hostId = hostId;
        this.status = "WAITING";
//        this.timestamp = System.currentTimeMillis();
        this.playerNames = playerNames;
        this.playerIds = playerIds;
    }

    public String getGameId() { return gameId; }
    public String getHostId() { return hostId; }
    public String getStatus() { return status; }
    public List<String> getPlayerNames() { return playerNames; }
    public List<String> getPlayerIds() { return playerIds; }
}