import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import ua.model.Student;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger("ua.Client");
    private static final String BASE_URL = "http://localhost:8080/api/students";
    private static final HttpClient client = HttpClient.newHttpClient();

    public static void main(String[] args) {
        LOGGER.info("--- STARTING HTTP CLIENT ---");
        LOGGER.info("Target URL: " + BASE_URL);

        try {
            sendGetRequest(BASE_URL);

            String newStudentJson = """
                {
                    "firstName": "Rest",
                    "lastName": "User"
                }
                """;
            String createdId = sendPostRequest(BASE_URL, newStudentJson);

            if (createdId != null) {
                sendGetRequest(BASE_URL + "/" + createdId);

                String updateJson = """
                {
                    "firstName": "Rest_Updated",
                    "lastName": "User_Updated"
                }
                """;
                sendPutRequest(BASE_URL + "/" + createdId, updateJson);

                sendDeleteRequest(BASE_URL + "/" + createdId);
            }

        } catch (Exception e) {
            LOGGER.severe("Client Error: " + e.getMessage());
            System.out.println("NOTE: Ensure Tomcat is running correctly.");
        }
    }

    private static void sendGetRequest(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("GET " + url + " [" + response.statusCode() + "]: " + response.body());
    }

    private static String sendPostRequest(String url, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("POST " + url + " [" + response.statusCode() + "]: " + response.body());

        if (response.statusCode() == 201) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
            mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
            mapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);

            Student s = mapper.readValue(response.body(), Student.class);
            return s.getId();
        }
        return null;
    }

    private static void sendPutRequest(String url, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("PUT " + url + " [" + response.statusCode() + "]: " + response.body());
    }

    private static void sendDeleteRequest(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).DELETE().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("DELETE " + url + " [" + response.statusCode() + "]");
    }
}