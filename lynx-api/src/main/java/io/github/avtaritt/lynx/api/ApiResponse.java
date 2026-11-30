package io.github.avtaritt.lynx.api;

import io.restassured.http.Header;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

public final class ApiResponse {

    private final Response response;

    private ApiResponse(Response response) {
        this.response = Objects.requireNonNull(response, "response");
    }

    public static ApiResponse of(Response response) {
        return new ApiResponse(response);
    }

    public int getStatusCode() {
        return response.getStatusCode();
    }

    public String getStatusLine() {
        return response.getStatusLine();
    }

    public String getHeader(String name) {
        return response.getHeader(name);
    }

    public Map<String, String> getHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        for (Header header : response.getHeaders()) {
            headers.merge(header.getName(), header.getValue(), (first, second) -> first + ", " + second);
        }
        return headers;
    }

    public String getCookie(String name) {
        return response.getCookie(name);
    }

    public String getContentType() {
        return response.getContentType();
    }

    public long getResponseTimeMs() {
        return response.getTime();
    }

    public String getBody() {
        return response.asString();
    }

    public <T> T getBodyAs(Class<T> type) {
        return response.as(type);
    }

    public String getValue(String jsonPath) {
        return response.jsonPath().getString(jsonPath);
    }

    public int getInt(String jsonPath) {
        return response.jsonPath().getInt(jsonPath);
    }

    public Map<String, Object> getMap(String jsonPath) {
        return response.jsonPath().getMap(jsonPath);
    }

    public <T> List<T> getList(String jsonPath, Class<T> type) {
        return response.jsonPath().getList(jsonPath, type);
    }

    public List<Object> getList(String jsonPath) {
        return response.jsonPath().getList(jsonPath);
    }

    public ApiResponse verifyStatus(int expectedStatus) {
        assertThat(getStatusCode()).as("HTTP status of %s, body: %s", getStatusLine(), shortBody())
                .isEqualTo(expectedStatus);
        return this;
    }

    public ApiResponse verifyStatusIsSuccess() {
        assertThat(getStatusCode()).as("HTTP status, body: %s", shortBody()).isBetween(200, 299);
        return this;
    }

    public ApiResponse verifyStatusIsRedirect() {
        assertThat(getStatusCode()).as("HTTP status").isBetween(300, 399);
        return this;
    }

    public ApiResponse verifyValue(String jsonPath, String expected) {
        assertThat(getValue(jsonPath)).as("value at '%s'", jsonPath).isEqualTo(expected);
        return this;
    }

    public ApiResponse verifyValue(String jsonPath, int expected) {
        assertThat(getInt(jsonPath)).as("value at '%s'", jsonPath).isEqualTo(expected);
        return this;
    }

    public ApiResponse verifyValue(String jsonPath, boolean expected) {
        assertThat(response.jsonPath().getBoolean(jsonPath)).as("value at '%s'", jsonPath).isEqualTo(expected);
        return this;
    }

    public ApiResponse verifyValues(Map<String, String> expected) {
        SoftAssertions softly = new SoftAssertions();
        expected.forEach((jsonPath, value) ->
                softly.assertThat(getValue(jsonPath)).as("value at '%s'", jsonPath).isEqualTo(value));
        softly.assertAll();
        return this;
    }

    public ApiResponse verifyValuePresent(String jsonPath) {
        assertThat(getValue(jsonPath)).as("value at '%s'", jsonPath).isNotNull();
        return this;
    }

    public ApiResponse verifyValueAbsent(String jsonPath) {
        assertThat(getValue(jsonPath)).as("value at '%s'", jsonPath).isNull();
        return this;
    }

    public ApiResponse verifyListContains(String jsonPath, Object... expectedItems) {
        assertThat(getList(jsonPath)).as("list at '%s'", jsonPath).contains(expectedItems);
        return this;
    }

    public ApiResponse verifyListSize(String jsonPath, int expectedSize) {
        assertThat(getList(jsonPath)).as("list at '%s'", jsonPath).hasSize(expectedSize);
        return this;
    }

    public ApiResponse verifyHeader(String name, String expected) {
        assertThat(getHeader(name)).as("header '%s'", name).isEqualTo(expected);
        return this;
    }

    public ApiResponse verifyHeaderContains(String name, String expectedPart) {
        assertThat(getHeader(name)).as("header '%s'", name).contains(expectedPart);
        return this;
    }

    public ApiResponse verifyContentType(String expectedPart) {
        assertThat(getContentType()).as("content type").contains(expectedPart);
        return this;
    }

    public ApiResponse verifyCookiePresent(String name) {
        assertThat(getCookie(name)).as("cookie '%s'", name).isNotBlank();
        return this;
    }

    public ApiResponse verifyBodyContains(String expectedPart) {
        assertThat(getBody()).as("response body").contains(expectedPart);
        return this;
    }

    public <T> ApiResponse verifyBodyEquals(Class<T> type, T expected) {
        assertThat(getBodyAs(type)).as("response body as %s", type.getSimpleName()).isEqualTo(expected);
        return this;
    }

    public ApiResponse verifyResponseTimeBelow(long maxMs) {
        assertThat(getResponseTimeMs()).as("response time in ms").isLessThan(maxMs);
        return this;
    }

    public ApiResponse verifyMatchesSchema(String classpathSchemaFile) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(classpathSchemaFile));
        return this;
    }

    private String shortBody() {
        String body = getBody();
        return body.length() > 300 ? body.substring(0, 300) + "..." : body;
    }
}
