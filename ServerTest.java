import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServerTest {
  private static final String DATA = "date=2026-12-11&exercise=A%26B%3DC&sets=2&reps=3&seconds=0";
  private final HttpClient client = HttpClient.newHttpClient();
  private HttpServer server;

  @BeforeEach void start() throws Exception {
    server = Server.start(0);
  }

  @AfterEach void stop() {
    server.stop(0);
    client.close();
  }

  private String request(String method, String path, int status) throws Exception {
    URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + path);
    HttpRequest req = HttpRequest.newBuilder(uri).method(method, HttpRequest.BodyPublishers.noBody())
        .build();
    HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
    assertEquals(status, res.statusCode(), path);
    return res.body();
  }

  @Test void emptyAndUnknownRequests() throws Exception {
    assertTrue(request("GET", "/", 200).contains("Calisthenics Log"));
    assertEquals("[]", request("GET", "/entries", 200));
    request("GET", "/add?" + DATA, 404);
    request("POST", "/entries", 404);
    request("GET", "/unknown", 404);
    assertEquals("[]", request("GET", "/entries", 200));
  }

  @Test void roundTrip() throws Exception {
    assertTrue(request("GET", "/", 200).contains("<form"));
    assertEquals("{\"id\":0}", request("POST", "/add?" + DATA, 200));
    String original = "{\"id\":0,\"date\":\"2026-12-11\",\"exercise\":\"A&B=C\","
        + "\"sets\":2,\"reps\":3,\"seconds\":0}";
    assertEquals("[" + original + "]", request("GET", "/entries", 200));
    request("POST", "/add?" + DATA, 200);
    String edit = "/edit?id=0&date=2026-12-10&exercise=L-sit&sets=0&reps=0&seconds=10";
    assertEquals("{\"edited\":true}", request("POST", edit, 200));
    String changed = "{\"id\":0,\"date\":\"2026-12-10\",\"exercise\":\"L-sit\","
        + "\"sets\":0,\"reps\":0,\"seconds\":10}";
    String second = original.replace("\"id\":0", "\"id\":1");
    assertEquals("[" + changed + "," + second + "]", request("GET", "/entries", 200));
    assertEquals("{\"removed\":true}", request("POST", "/delete?id=0", 200));
    assertEquals("{\"removed\":false}", request("POST", "/delete?id=0", 200));
    assertEquals("{\"edited\":false}", request("POST", edit, 200));
  }

  @Test void oneLetterName() throws Exception {
    request("POST", "/add?" + DATA.replace("A%26B%3DC", "X"), 200);
    assertTrue(request("GET", "/entries", 200).contains("\"exercise\":\"X\""));
  }

  @Test void specialCharacters() throws Exception {
    request("POST", "/add?" + DATA.replace("A%26B%3DC", "A%22%5C%09B"), 200);
    assertTrue(request("GET", "/entries", 200).contains("A\\\"\\\\\\u0009B"));
  }

  // Parameter parsing with no query, one field, and many fields.
  @Test void badRequestsDoNotChangeLog() throws Exception {
    request("POST", "/add?" + DATA, 200);
    String before = request("GET", "/entries", 200);
    request("POST", "/delete", 400);
    request("POST", "/delete?id=x", 400);
    request("POST", "/delete?id", 400);
    request("POST", "/delete?id=0&id=1", 400);
    request("POST", "/add?date=12-11-2026", 400);
    request("POST", "/add?" + DATA.replace("12-11", "02-30"), 400);
    request("POST", "/add?" + DATA.replace("sets=2", "sets=1.5"), 400);
    request("POST", "/edit?id=0&" + DATA.replace("sets=2", "sets=0"), 400);
    assertEquals(before, request("GET", "/entries", 200));
  }
}
