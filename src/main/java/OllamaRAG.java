import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.cdimascio.dotenv.Dotenv;
import org.apache.commons.io.FileUtils;
import org.apache.commons.text.similarity.CosineDistance;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OllamaRAG {

    public static List<String> loadFilesFromResources(String folderPath) throws IOException {
        List<String> fileContents = new ArrayList<>();
        ClassLoader classLoader = OllamaRAG.class.getClassLoader();

        URL resource = classLoader.getResource(folderPath);
        if (resource == null) {
            throw new IOException("Resources folder not found: " + folderPath);
        }

        File folder = new File(URLDecoder.decode(resource.getFile(), StandardCharsets.UTF_8));

        File[] files = folder.listFiles();
        if (files == null || files.length == 0) {
            throw new IOException("No files found in resources folder: " + folderPath);
        }

        for (File file : files) {
            if (file.isFile()) {
                String fileContent = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
                fileContents.add(fileContent);
            }
        }

        return fileContents;
    }

    public static String findClosestMatch(List<String> list, String query) {
        String closestMatch = null;
        double minDistance = Double.MAX_VALUE;
        CosineDistance cosineDistance = new CosineDistance();

        for (String item : list) {
            double distance = cosineDistance.apply(item, query);
            if (distance < minDistance) {
                minDistance = distance;
                closestMatch = item;
            }
        }

        return closestMatch;
    }

    public static String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String callOllama(String model, String prompt, String ollamaUrl) throws IOException, InterruptedException {
        String jsonBody = """
                {
                  "model": "%s",
                  "prompt": "%s",
                  "stream": false
                }
                """.formatted(model, escapeJson(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ollamaUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Ollama request failed. HTTP " + response.statusCode() + ": " + response.body());
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        return root.path("response").asText();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("What would you like help with?");
        Scanner in = new Scanner(System.in);
        String userInput = in.nextLine();

        List<String> corpus = loadFilesFromResources("data");

        String prompt = """
            You are an expert software tester that makes recommendations for testing ideas and risks.
            You answer with suggested risks to test for based on the provided user story delimited by three hashes
            and user input that is delimited by three back ticks.

            Compile a list of suggested risks based on the user story provided to test for based on the user story
            and the user input. Cite which part of the user story the risk is based on.
            Check that the risk matches the part of the user story before outputting.

            ###
            {relevant_document}
            ###
            ```
            {user_input}
            ```
            """;

        String closestMatch = findClosestMatch(corpus, userInput);

        if (closestMatch == null || closestMatch.isBlank()) {
            throw new IllegalStateException("No matching document found.");
        }

        prompt = prompt.replace("{relevant_document}", closestMatch)
                .replace("{user_input}", userInput);

        System.out.println("Created prompt:");
        System.out.println(prompt);

        Dotenv dotenv = Dotenv.load();
        String model = dotenv.get("OLLAMA_MODEL", "phi3");
        String ollamaUrl = dotenv.get("OLLAMA_URL", "http://localhost:11434/api/generate");
        String response = callOllama(model, prompt, ollamaUrl);

        System.out.println("Response received:");
        System.out.println(response);
    }
}