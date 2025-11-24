package backend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Handles all the Sleeper API interactions related to team positions, rosters, and league info.
 * Extends Players to reuse the players caching system
 */

public class Rosters extends Players{
    private String userId;
    private String userName;
    private String leagueId;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setLeagueId(String leagueId) {
        this.leagueId = leagueId;
    }

    public String getLeagueId() {
        return leagueId;
    }

    //Retrieves the user's Sleeper ID and league ID for the season
    public void getLeague() throws Exception{
        HttpClient sleeperAPI = HttpClient.newHttpClient();
        HttpRequest getData = HttpRequest.newBuilder()
                .uri(URI.create("https://api.sleeper.app/v1/user/" + getUserName())).GET().build();

        HttpResponse<String> response = sleeperAPI.send(getData, HttpResponse.BodyHandlers.ofString());
        JSONObject userData = new JSONObject(response.body());
        String userId = userData.getString("user_id");
        setUserId(userId);

         getData = HttpRequest.newBuilder()
                .uri(URI.create("https://api.sleeper.app/v1/user/"+userId+"/leagues/nfl/2025")).GET().build();
        response = sleeperAPI.send(getData, HttpResponse.BodyHandlers.ofString());
        JSONArray userData2 = new JSONArray(response.body());
        userData = userData2.getJSONObject(0); //first league
        setLeagueId(userData.getString("league_id"));
    }

    //Retrieves the roster for the active league ID
    private String getRosters() throws Exception{
        HttpClient sleeperAPI = HttpClient.newHttpClient();
        HttpRequest rosters = HttpRequest.newBuilder()
                .uri(URI.create("https://api.sleeper.app/v1/league/"+getLeagueId()+"/rosters")).GET().build();

        HttpResponse<String> response = sleeperAPI.send(rosters, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    //Retrieves the roster for the active userID
    public ArrayList<String[]> getUserRoster() throws Exception {
        JSONArray rosters = new JSONArray(getRosters());
        ArrayList<String[]> teamPlayers = new ArrayList<>();
        for (int i = 0; i < rosters.length(); i++) {
            String ownerId = rosters.getJSONObject(i).getString("owner_id");
            if (ownerId.equals(getUserId())){
                for(int j = 0; j < rosters.getJSONObject(i).getJSONArray("players").length(); j++){
                    teamPlayers.add(getOnePlayer(rosters.getJSONObject(i).getJSONArray("players").getString(j)));
                }
            }
        }
        return teamPlayers;
    }

    //Retrieves the positions for the specific leagueID
    public ArrayList<String[]> getLeagueTeamPositions() throws Exception {
        ArrayList<String[]> teamPosition = new ArrayList<>();
        HttpClient sleeperAPI = HttpClient.newHttpClient();
        HttpRequest rosters = HttpRequest.newBuilder()
                .uri(URI.create("https://api.sleeper.app/v1/user/"+getUserId()+"/leagues/nfl/2025")).GET().build();

        HttpResponse<String> response = sleeperAPI.send(rosters, HttpResponse.BodyHandlers.ofString());
        JSONArray leagues = new JSONArray(response.body());

        for (int i = 0; i < leagues.length(); i++) {
            JSONArray positions = leagues.getJSONObject(i).getJSONArray("roster_positions");
            for (int j = 0; j < positions.length(); j++) {
                teamPosition.add(new String[]{ positions.getString(j) });
            }
        }
        return teamPosition;
    }

    //Just prints the user's team
    public void printUserTeam(ArrayList<String[]> team) {
        for (String[] player : team) {
            for (String value : player) {
                System.out.print(value);
            }
            System.out.println();
        }
    }

    //Returns the players from the specific user to send to GrokAI
    public String printUserTeamForGrok(ArrayList<String[]> team) {
        String returnTeam = "";
        for (String[] player : team) {
            for (String value : player) {
                returnTeam += value;
            }
            returnTeam += " \n";
        }
        return returnTeam;
    }

    //Returns the positions to send to GrokAI
    public String printTeamPositionsForGrok(ArrayList<String[]> position){
        String returnTeamPosition = "";
        for (String[] player : position) {
            for (String value : player) {
                returnTeamPosition += value;
            }
            returnTeamPosition += " \n";
        }
        return returnTeamPosition;
    }
}

