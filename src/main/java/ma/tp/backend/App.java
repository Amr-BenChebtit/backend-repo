package ma.tp.backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class App {
    private static String env(String name, String fallback) {
        return System.getenv().getOrDefault(name, fallback);
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                env("DB_URL", "jdbc:postgresql://db:5432/tp"),
                env("DB_USER", "tp"), env("DB_PASSWORD", ""));
    }

    private static void initDatabase() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS produit (nom TEXT PRIMARY KEY)");
            s.execute("INSERT INTO produit VALUES ('Clavier'), ('Souris'), ('Ecran') ON CONFLICT DO NOTHING");
        }
    }

    private static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, body.length);
        try (var out = ex.getResponseBody()) {
            out.write(body);
        }
    }

    private static void produits(HttpExchange ex) throws IOException {
        List<String> noms = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT nom FROM produit ORDER BY nom")) {
            while (r.next()) noms.add(r.getString(1));
        } catch (SQLException e) {
            System.err.println("Base inaccessible : " + e.getMessage());
            send(ex, 503, "{\"erreur\":\"base de donnees inaccessible\"}");
            return;
        }
        send(ex, 200, Json.array(noms));
    }

    public static void main(String[] args) throws Exception {
        initDatabase();
        String version = env("APP_VERSION", "dev");
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/version", ex -> send(ex, 200, "{\"version\":" + Json.quote(version) + "}"));
        server.createContext("/api/produits", App::produits);
        server.start();
        System.out.println("Backend " + version + " demarre sur le port 8080");
    }
}
