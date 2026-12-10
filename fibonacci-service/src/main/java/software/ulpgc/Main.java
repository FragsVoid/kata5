package software.ulpgc;

public class Main {

    private static final String ADDRESS = "host.docker.internal";
    private static final String CONSUL = "http://localhost:8500";

    static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.out.println("Usage: java -jar fibonacci-service.jar <id> <service> <port>");
            return;
        }
        String id = args[0];
        String service = args[1];
        int port = Integer.parseInt(args[2]);

        Webservice webservice = new Webservice(id, port);
        webservice.start();
        try {
            new ConsulRegistration(CONSUL).register(id, service, ADDRESS, port);
            System.out.println("Registered " + id + " in " + service + " on port " + port);
        } catch (Exception e) {
            webservice.stop();
            System.out.println("Could not register in Consul: " + e);
        }
    }
}
