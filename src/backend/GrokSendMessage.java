package backend;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Prepares and sends a complete fantasy-football report request to GrokAI
 * using the active roster, positions and league data retrieved from the Sleeper API
 */
public class GrokSendMessage{
    private final Rosters activeRoster;
    private final String CONTENT_TYPE = "application/json";
    private final String AUTH = "API key goes here";
    private String grokInstructions = "Hey grok give me a report on my fantasy team for this upcoming week. " +
            "Make sure you do your research online on who I should start and sit. " +
            "Then return text that says who I should start who should I sit and why, include your confidence estimation per position. " +
            "Also include your overall confidence. Do not return any emojis or anything that would look weird in a telegram chat or the terminal of a computer."+
            "Analyze for this week only, not next week or the week before. For the current year. It is very extremely important you get the matchup for this week the correct one. To make a correct decision.\\nRoster:\\n";


    public GrokSendMessage(Rosters activeRoster) {
        this.activeRoster = activeRoster;
    }

    private String getGrokInstructions() {
        return grokInstructions;
    }

    private String setInstructions(String teamRoster, String teamPosition){
        return getGrokInstructions() + teamPosition + teamRoster;
    }

    //Prepare and send final request to GrokAI
    public String sendGrok(){
        try {
            //gets the league ready
            System.out.println("Getting your league and team information...");
            activeRoster.getLeague();
            activeRoster.getUserRoster();

            System.out.println("Setting up your Team Data for Report...");
            String cleanUserContent = setInstructions(activeRoster.printUserTeamForGrok(activeRoster.getUserRoster()), activeRoster.printTeamPositionsForGrok(activeRoster.getLeagueTeamPositions()))
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");

            System.out.println("Finalizing your Fantasy Team Report...");

            String body = """
                    {
                      "messages": [
                        {
                          "role": "system",
                          "content": "You are the best Fantasy Football analyzer in the world. I need you to analyze the team, make sure you let the user now the different starts/sits based on the positions provided. Look online make a lot of fast reaserch for the user.Make sure you give them a full report and try to predict how the team is going to do in the week. Make sure you get the data for the actual week. look at the most important websites only. If the fantasy week is not over yet look at the current fantasy week. Pay attention at the outs, not the questionables. (Questionables can change from min to min).If the team only has one player in that position then there is nothing to analyze that is 100 percent confidence. Make sure you look at matchup and compare the matchups with the other players in that position. I need you to give your honest and educated confidence level for every single position start/sit. I need you to make sure like mega sure that you are getting the matchup for the week. First get all the matchups for the week. Then go player by player position by position using those matchups you looked for before. DO NOT GIVE ME RANDOM MATCHUPS. Return MAX 3500 characters"
                        },
                        {
                          "role": "user",
                          "content": "%s"
                        }
                      ],
                      "model": "grok-2-latest",
                      "search": true,
                      "search_parameters": { "max_results": 5 },
                      "stream": false,
                      "temperature": 0
                    }
                    """.formatted(cleanUserContent);

            HttpClient sleeperAPI = HttpClient.newHttpClient();
            HttpRequest GrokAI = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.x.ai/v1/chat/completions"))
                    .header("Content-Type", CONTENT_TYPE)
                    .header("Authorization", AUTH)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = sleeperAPI.send(GrokAI, HttpResponse.BodyHandlers.ofString());
            JSONObject sentBack = new JSONObject(response.body());
            JSONArray choices = sentBack.getJSONArray("choices");
            JSONObject message = choices.getJSONObject(0).getJSONObject("message");
            return message.getString("content");
        } catch (Exception e) {
            e.printStackTrace();
            return "Error sending data to GrokAI";
        }
    }
}
