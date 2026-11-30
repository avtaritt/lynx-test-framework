package io.github.avtaritt.lynx.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiClientTest {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static HttpServer server;
    private static ApiClient api;

    @BeforeAll
    static void startEchoServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ApiClientTest::echo);
        server.start();
        api = ApiClient.forUrl("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterAll
    static void stopEchoServer() {
        server.stop(0);
    }

    @Test
    void getWithQuerySendsQueryParameters() {
        api.getWithQuery("/search", Map.of("q", "apple"))
                .verifyStatus(200)
                .verifyValue("method", "GET")
                .verifyValue("query", "q=apple");
    }

    @Test
    void getWithHeadersSendsHeaders() {
        api.getWithHeaders("/items", Map.of("X-Lynx", "yes")).verifyValue("headers.'x-lynx'", "yes");
    }

    @Test
    void getWithHeadersAndQuerySendsBoth() {
        api.get("/items", Map.of("X-Lynx", "yes"), Map.of("page", 2))
                .verifyValue("headers.'x-lynx'", "yes")
                .verifyValue("query", "page=2");
    }

    @Test
    void postSendsJsonBody() {
        ApiResponse response = api.post("/items", Map.of("name", "lynx"))
                .verifyValue("method", "POST")
                .verifyValue("body", "{\"name\":\"lynx\"}");

        assertThat(response.getValue("headers.'content-type'")).startsWith("application/json");
    }

    @Test
    void putPatchAndDeleteUseTheirMethods() {
        api.put("/items/1", Map.of("a", 1)).verifyValue("method", "PUT");
        api.patchWithHeaders("/items/1", Map.of("a", 1), Map.of("X-Lynx", "yes"))
                .verifyValue("method", "PATCH")
                .verifyValue("headers.'x-lynx'", "yes");
        api.delete("/items/1").verifyValue("method", "DELETE");
        assertThat(api.head("/items/1").getStatusCode()).isEqualTo(200);
    }

    @Test
    void postFormSendsFormFields() {
        ApiResponse response = api.postForm("/login", Map.of("username", "tom")).verifyValue("body", "username=tom");

        assertThat(response.getValue("headers.'content-type'")).startsWith("application/x-www-form-urlencoded");
    }

    @Test
    void uploadFileSendsMultipart() throws IOException {
        Path file = Files.createTempFile("lynx", ".txt");
        Files.writeString(file, "hello lynx");

        ApiResponse response = api.uploadFile("/upload", "file", file.toFile());

        assertThat(response.getValue("headers.'content-type'")).startsWith("multipart/form-data");
        response.verifyBodyContains("hello lynx");
    }

    @Test
    void fluentRequestFillsPathParametersCookiesAndAccept() {
        api.request()
                .pathParam("id", 7)
                .cookie("session", "abc")
                .accept("text/plain")
                .header("X-Trace", "t1")
                .query("expand", "all")
                .get("/items/{id}")
                .verifyValue("path", "/items/7")
                .verifyValue("headers.cookie", "session=abc")
                .verifyValue("headers.accept", "text/plain")
                .verifyValue("headers.'x-trace'", "t1")
                .verifyValue("query", "expand=all");
    }

    @Test
    void redirectsCanBeSwitchedOff() {
        api.request().noRedirects().get("/redirect")
                .verifyStatus(303)
                .verifyStatusIsRedirect()
                .verifyHeader("Location", "/target");
    }

    @Test
    void authStrategiesAddCredentials() {
        api.withAuth(AuthStrategy.basic("admin", "secret")).get("/a")
                .verifyValue("headers.authorization", "Basic YWRtaW46c2VjcmV0");
        api.withAuth(AuthStrategy.bearer("t-1")).get("/a")
                .verifyValue("headers.authorization", "Bearer t-1");
        api.withAuth(AuthStrategy.apiKey("X-Api-Key", "k-1")).get("/a")
                .verifyValue("headers.'x-api-key'", "k-1");
        api.withAuth(AuthStrategy.apiKeyInQuery("key", "k-2")).get("/a")
                .verifyValue("query", "key=k-2");
        api.withAuth(AuthStrategy.cookie("token", () -> "c-1")).get("/a")
                .verifyValue("headers.cookie", "token=c-1");
        api.request().auth(AuthStrategy.bearer("per-request")).get("/a")
                .verifyValue("headers.authorization", "Bearer per-request");
    }

    @Test
    void defaultHeadersGoOnEveryRequest() {
        api.withHeader("X-Client", "lynx").get("/a").verifyValue("headers.'x-client'", "lynx");
    }

    @Test
    void responseGettersAndChecksWork() {
        ApiResponse response = api.get("/items?x=1");

        assertThat(response.getStatusLine()).contains("200");
        assertThat(response.getHeaders()).isNotEmpty();
        assertThat(response.getHeader("content-type")).startsWith("application/json");
        assertThat(response.getCookie("visited")).isEqualTo("yes");
        assertThat(response.getMap("headers")).isNotEmpty();
        assertThat(response.getInt("number")).isEqualTo(42);
        response.verifyStatusIsSuccess()
                .verifyValue("number", 42)
                .verifyValue("ok", true)
                .verifyValuePresent("method")
                .verifyValueAbsent("missing")
                .verifyListContains("tags", "api", "ui")
                .verifyListSize("tags", 2)
                .verifyHeaderContains("Content-Type", "json")
                .verifyContentType("application/json")
                .verifyCookiePresent("visited")
                .verifyResponseTimeBelow(5_000)
                .verifyMatchesSchema("echo-schema.json");
    }

    @Test
    void verifyValuesReportsEveryMismatchAtOnce() {
        assertThatThrownBy(() -> api.get("/a").verifyValues(Map.of("method", "POST", "number", "7", "ok", "true")))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("value at 'method'")
                .hasMessageContaining("value at 'number'")
                .hasMessageNotContaining("value at 'ok'");
    }

    @Test
    void failedCheckExplainsWhatWasExpected() {
        assertThatThrownBy(() -> api.get("/a").verifyStatus(404))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("HTTP status")
                .hasMessageContaining("404");
    }

    @Test
    void reportTextMasksCredentialsInHeadersBodyAndKnownSecrets() {
        Headers headers = new Headers(new Header("Cookie", "token=abc123"), new Header("Accept", "application/json"));
        String body = "{\"username\":\"admin\",\"password\":\"password123\",\"note\":\"key sk-live-9999\"}";

        String text = ApiClient.describe("PUT http://localhost/booking/1", headers, body, Set.of("sk-live-9999"));

        assertThat(text).isEqualTo("PUT http://localhost/booking/1\n\n"
                + "Cookie: ****\n"
                + "Accept: application/json\n"
                + "\n{\"username\":\"admin\",\"password\":\"****\",\"note\":\"key ****\"}");
    }

    private static void echo(HttpExchange exchange) throws IOException {
        if (exchange.getRequestURI().getPath().equals("/redirect")) {
            exchange.getResponseHeaders().add("Location", "/target");
            exchange.sendResponseHeaders(303, -1);
            exchange.close();
            return;
        }
        Map<String, Object> headers = new LinkedHashMap<>();
        exchange.getRequestHeaders().forEach((name, values) -> headers.put(name.toLowerCase(), String.join(",", values)));
        Map<String, Object> echo = new LinkedHashMap<>();
        echo.put("method", exchange.getRequestMethod());
        echo.put("path", exchange.getRequestURI().getPath());
        echo.put("query", exchange.getRequestURI().getRawQuery());
        echo.put("headers", headers);
        echo.put("body", new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        echo.put("number", 42);
        echo.put("ok", true);
        echo.put("tags", List.of("api", "ui"));
        byte[] response = JSON.writeValueAsBytes(echo);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Set-Cookie", "visited=yes");
        if (exchange.getRequestMethod().equals("HEAD")) {
            exchange.sendResponseHeaders(200, -1);
        } else {
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
        }
        exchange.close();
    }
}
