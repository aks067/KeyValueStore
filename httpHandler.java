import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;

public class httpHandler {
    private HttpHandler handler;
    private HttpServer server;
    private KVStore kvstore;

    public void startServer() {
        try {
            server = HttpServer.create();
            InetSocketAddress socket = new InetSocketAddress(8080);
            server.bind(socket, 0);
            kvstore = new KVStore();
            server.createContext("/keys", exchange -> {
                switch (exchange.getRequestMethod()) {
                    case "GET": handleGET(exchange); break;
                    case "PUT": handlePUT(exchange); break;
                    case "DELETE": handleDELETE(exchange); break;
                    default: try {
                        exchange.sendResponseHeaders(200, "INVALID METHOD\n".length());
                        OutputStream os = exchange.getResponseBody();
                        os.write("INVALID METHOD\n".getBytes());
                        os.close();
                    } catch (IOException e) {
                        System.out.println(e.getMessage());
                    }
                };
            });
            server.start();
            System.out.println("Server started!");
        } catch (IOException e) {
            System.out.print("Could not create server " + e.getMessage());
        }
    }

    public void stopServer() {
        server.stop(0);
    }

    private static String getKey(String path) {
        int pos = path.lastIndexOf("/keys/");
        return path.substring(pos + "/keys/".length());
    }

    public void handleGET(HttpExchange exchange) {
        try {
            String value = kvstore.getValue(getKey(exchange.getRequestURI().getPath()));
            if (value == null) {
                exchange.sendResponseHeaders(404, "404 Not Found\n".length());
                OutputStream os = exchange.getResponseBody();
                os.write("404 Not Found\n".getBytes());
                os.close();
                return;
            }
            exchange.sendResponseHeaders(200, value.length());
            OutputStream os = exchange.getResponseBody();
            os.write(value.getBytes());
            os.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void handlePUT(HttpExchange exchange) {
        try {
            String key = getKey(exchange.getRequestURI().getPath());
            byte[] buffer = new byte[256];
            int byteread = exchange.getRequestBody().read(buffer, 0, buffer.length);
            kvstore.storeValue(key, new String(buffer, 0, byteread));
            exchange.sendResponseHeaders(200, "Value Stored!\n".length());
            OutputStream os = exchange.getResponseBody();
            os.write("Value Stored!\n".getBytes());
            os.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void handleDELETE(HttpExchange exchange) {
        try {
            String value = kvstore.getValue(getKey(exchange.getRequestURI().getPath()));
            if (value == null) {
                exchange.sendResponseHeaders(404, "404 Not Found\n".length());
                OutputStream os = exchange.getResponseBody();
                os.write("404 Not Found\n".getBytes());
                os.close();
                return;
            }
            kvstore.deleteValue(getKey(exchange.getRequestURI().getPath()));
            exchange.sendResponseHeaders(200, "Value Deleted\n".length());
            OutputStream os = exchange.getResponseBody();
            os.write("Value Deleted\n".getBytes());
            os.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

public void main() {
    httpHandler server = new httpHandler();

    server.startServer();

}
