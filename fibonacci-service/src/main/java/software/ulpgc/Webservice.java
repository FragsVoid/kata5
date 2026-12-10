package software.ulpgc;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;

public class Webservice {

    private final String id;
    private final int port;
    private Javalin app;

    public Webservice(String id, int port) {
        this.id = id;
        this.port = port;
    }

    public void start() {
        app = Javalin.create(config -> {
            config.routes.get("/", this::fibonacci);
            config.routes.get("/health", this::health);
        }).start(port);
    }

    public void stop() {
        app.stop();
    }

    private void health(Context ctx) {
        ctx.result("OK");
    }

    private void fibonacci(Context ctx) {
        ctx.header("X-Node", id);
        ctx.contentType("application/json");
        try {
            int n = Integer.parseInt(ctx.queryParam("n"));
            ctx.result(new Gson().toJson(Fibonacci.terms(n)));
        } catch (IllegalArgumentException e) {
            ctx.status(400).result("{\"error\":\"n must be a number between 1 and " + Fibonacci.MAX_TERMS + "\"}");
        }
    }
}
