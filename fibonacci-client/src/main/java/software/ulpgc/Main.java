package software.ulpgc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {

    private static final String ADDRESS = "http://localhost:9090";
    private static final List<String> ROUTES = List.of("/api/v1/fibonacci", "/api/v2/fibonacci");
    private static final int REQUESTS = 6;
    private static final int TERMS = 10;

    static void main() throws InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            for (String route : ROUTES) {
                Map<String, Integer> nodes = new LinkedHashMap<>();
                for (int i = 0; i < REQUESTS; i++) {
                    String node = send(client, route);
                    nodes.put(node, nodes.getOrDefault(node, 0) + 1);
                }
                System.out.println("Summary " + route + ": " + nodes);
                System.out.println();
            }
        }
    }

    private static String send(HttpClient client, String route) throws InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(ADDRESS + route + "?n=" + TERMS))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String node = response.headers().firstValue("X-Node").orElse("none");
            System.out.println(route + " -> " + response.statusCode() + " " + node + " " + response.body());
            return node;
        } catch (java.io.IOException e) {
            System.out.println(route + " -> error " + e);
            return "error";
        }
    }
}
