import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static java.nio.charset.StandardCharsets.UTF_8;

/** Serves one in-memory workout log to local browsers. */
public final class Server {
  private static final Gson JSON = new Gson();

  private Server() {}

  /**
   * @param args ignored
   * @effects starts an empty log on localhost port 8080
   * @throws IOException if the page cannot be read or the server cannot bind
   */
  public static void main(String[] args) throws IOException {
    start(8080);
    System.out.println("Open http://127.0.0.1:8080/");
  }

  /**
   * @param port a free local port or zero to choose one automatically
   * @effects starts a server with its own empty log
   * @return the running server
   * @throws IOException if index.html cannot be read or the port cannot be bound
   */
  static HttpServer start(int port) throws IOException {
    String page = Files.readString(Path.of("index.html"));
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
    WorkoutLog log = new WorkoutLog();
    // The default executor handles one request at a time.
    server.createContext("/", request -> handle(request, log, page));
    server.start();
    return server;
  }

  // Serve the page and API. Only send success after the operation completes.
  private static void handle(HttpExchange request, WorkoutLog log, String page) throws IOException {
    try (request) {
      String path = request.getRequestURI().getPath();
      String method = request.getRequestMethod();
      if (path.equals("/") && method.equals("GET")) {
        send(request, 200, "text/html", page);
      } else if (path.equals("/entries") && method.equals("GET")) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Entry e : log.getEntries()) {
          rows.add(Map.of("id", e.getId(), "date", e.getDate().toString(),
              "exercise", e.getExercise(), "sets", e.getSets(),
              "reps", e.getReps(), "seconds", e.getSeconds()));
        }
        send(request, 200, "application/json", JSON.toJson(rows));
      } else if (List.of("/add", "/edit", "/delete").contains(path) && method.equals("POST")) {
        try {
          Map<String, String> fields = parse(request.getRequestURI().getRawQuery());
          send(request, 200, "application/json", JSON.toJson(change(log, path, fields)));
        } catch (IllegalArgumentException | DateTimeParseException ex) {
          send(request, 400, "text/plain", "Check the date, exercise and whole numbers. "
              + "Enter sets and reps together, a hold, or both.");
        }
      } else {
        send(request, 404, "text/plain", "Unknown request");
      }
    }
  }

  // Decode form parameters after splitting so encoded '&' and '=' stay in names.
  private static Map<String, String> parse(String query) {
    Map<String, String> fields = new HashMap<>();
    if (query != null) {
      for (String pair : query.split("&", -1)) {
        String[] parts = pair.split("=", 2);
        if (parts.length != 2 || fields.containsKey(parts[0])) {
          throw new IllegalArgumentException("Malformed or duplicate parameter");
        }
        fields.put(parts[0], URLDecoder.decode(parts[1], UTF_8));
      }
    }
    return fields;
  }

  // Apply a POST to one of the three known paths. Invalid fields leave the log intact.
  private static Map<String, Object> change(WorkoutLog log, String path, Map<String, String> fields) {
    if (path.equals("/delete")) {
      return Map.of("removed", log.remove(Integer.parseInt(fields.get("id"))));
    }
    String rawDate = fields.getOrDefault("date", "");
    if (!rawDate.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
      throw new IllegalArgumentException("Expected YYYY-MM-DD");
    }
    LocalDate date = LocalDate.parse(rawDate);
    String exercise = fields.getOrDefault("exercise", "");
    int sets = Integer.parseInt(fields.get("sets"));
    int reps = Integer.parseInt(fields.get("reps"));
    int seconds = Integer.parseInt(fields.get("seconds"));
    if (path.equals("/add")) {
      return Map.of("id", log.add(date, exercise, sets, reps, seconds));
    }
    int id = Integer.parseInt(fields.get("id"));
    return Map.of("edited", log.edit(id, date, exercise, sets, reps, seconds));
  }

  // Write a UTF-8 response. The caller closes the exchange.
  private static void send(HttpExchange request, int status, String type, String body)
      throws IOException {
    byte[] bytes = body.getBytes(UTF_8);
    request.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
    request.getResponseHeaders().set("Cache-Control", "no-store");
    request.sendResponseHeaders(status, bytes.length);
    request.getResponseBody().write(bytes);
  }
}
