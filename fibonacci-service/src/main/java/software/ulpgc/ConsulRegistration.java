package software.ulpgc;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ConsulRegistration {

    private final String consul;

    public ConsulRegistration(String consul) {
        this.consul = consul;
    }

    public void register(String id, String service, String address, int port) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            HttpResponse<String> response = client.send(request(body(id, service, address, port)), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("Consul responded with status " + response.statusCode() + ": " + response.body());
            }
        }
    }

    private HttpRequest request(String json) {
        return HttpRequest.newBuilder(URI.create(consul + "/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private String body(String id, String service, String address, int port) {
        return new Gson().toJson(Map.of(
                "ID", id,
                "Name", service,
                "Address", address,
                "Port", port,
                "Check", Map.of(
                        "HTTP", "http://" + address + ":" + port + "/health",
                        "Interval", "2s",
                        "Timeout", "1s",
                        "DeregisterCriticalServiceAfter", "1m"
                )
        ));
    }
}
