package backend;

import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;


public class Players {

    private JSONObject playersCache = null;

    private HashMap<String, JSONObject> playerMap = new HashMap<>();

    private String fetchPlayers() throws Exception {
        HttpClient sleeperAPI = HttpClient.newHttpClient();
        HttpRequest rosters = HttpRequest.newBuilder()
                .uri(URI.create("https://api.sleeper.app/v1/players/nfl")).GET().build();
        HttpResponse<String> response = sleeperAPI.send(rosters, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    //cache players
    private void loadPlayers() throws Exception{
        if(playersCache == null){
            System.out.println("Loading players data from Sleeper API");
            playersCache = new JSONObject(fetchPlayers());

            for(String key: playersCache.keySet()){
                playerMap.put(key, playersCache.getJSONObject(key));
            }
        }
    }

    public String[] getOnePlayer(String playerId) throws Exception {
        //load the cache
        loadPlayers();
        //create return string
        String player[] = new String[4];

            if(playerMap.containsKey(playerId) && isNumeric(playerId)){
                JSONObject playersObj = playerMap.get(playerId);
                player[0] = playersObj.optString("full_name", "Unknown Player") + " ";
                player[1] = playersObj.optString("fantasy_positions", "Unknown Position") + " ";
                player[2] = playersObj.optString("team", "Unknown Team") + " ";
                player[3] = playersObj.optString("injury_status", "Healthy");
            }else{
                player[0] = playerId + " Defense";
                player[1] = ""; player[2] =""; player[3]="";
            }
        return player;
    }

    private boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            Integer.parseInt(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }
}

