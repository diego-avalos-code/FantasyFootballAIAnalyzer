package backend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

/**
 * Retrieves a user's display name from the Sleeper API given their Sleeper username.
 */

public class Username{
    public String getDisplayName(String username){
        try {
            HttpClient sleeperAPI = HttpClient.newHttpClient();
            HttpRequest userid = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.sleeper.app/v1/user/" + username)).GET().build();

            HttpResponse<String> response = sleeperAPI.send(userid, HttpResponse.BodyHandlers.ofString());
            String body = response.body();

            if (body == null || body.trim().isEmpty() || body.trim().equalsIgnoreCase("null")) {
                return "notfound";
            }

            JSONObject userData = new JSONObject(response.body());
            return userData.getString("display_name");

        } catch (Exception e) {
            return "notfound";
        }
    }
}
