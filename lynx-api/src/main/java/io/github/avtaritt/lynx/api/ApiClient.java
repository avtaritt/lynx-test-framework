package io.github.avtaritt.lynx.api;

import io.github.avtaritt.lynx.core.LynxConfig;
import io.github.avtaritt.lynx.core.Masking;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.ContentType;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;

import java.io.File;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class ApiClient {

    private final String service;
    private final String baseUrl;
    private final AuthStrategy auth;
    private final RestAssuredConfig restConfig;
    private final Map<String, String> defaultHeaders;

    private ApiClient(String service, String baseUrl, AuthStrategy auth, RestAssuredConfig restConfig,
                      Map<String, String> defaultHeaders) {
        this.service = service;
        this.baseUrl = baseUrl;
        this.auth = auth;
        this.restConfig = restConfig;
        this.defaultHeaders = Map.copyOf(defaultHeaders);
    }

    public static ApiClient forService(String service) {
        Objects.requireNonNull(service, "service");
        int timeoutMs = LynxConfig.getInt(service + ".timeoutMs", LynxConfig.getInt("api.timeoutMs", 15_000));
        return new ApiClient(service, LynxConfig.get(service + ".baseUrl"), AuthStrategy.none(),
                timeoutConfig(timeoutMs), Map.of());
    }

    public static ApiClient forUrl(String baseUrl) {
        Objects.requireNonNull(baseUrl, "baseUrl");
        return new ApiClient(baseUrl, baseUrl, AuthStrategy.none(),
                timeoutConfig(LynxConfig.getInt("api.timeoutMs", 15_000)), Map.of());
    }

    public ApiClient withAuth(AuthStrategy strategy) {
        return new ApiClient(service, baseUrl, Objects.requireNonNull(strategy, "strategy"), restConfig, defaultHeaders);
    }

    public ApiClient withHeader(String name, String value) {
        Map<String, String> headers = new LinkedHashMap<>(defaultHeaders);
        headers.put(name, value);
        return new ApiClient(service, baseUrl, auth, restConfig, headers);
    }

    public String getService() {
        return service;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Request request() {
        return new Request();
    }

    public ApiResponse get(String path) {
        return request().get(path);
    }

    public ApiResponse getWithQuery(String path, Map<String, ?> query) {
        return request().queries(query).get(path);
    }

    public ApiResponse getWithHeaders(String path, Map<String, String> headers) {
        return request().headers(headers).get(path);
    }

    public ApiResponse get(String path, Map<String, String> headers, Map<String, ?> query) {
        return request().headers(headers).queries(query).get(path);
    }

    public ApiResponse post(String path, Object body) {
        return request().body(body).post(path);
    }

    public ApiResponse postWithHeaders(String path, Object body, Map<String, String> headers) {
        return request().headers(headers).body(body).post(path);
    }

    public ApiResponse post(String path, Object body, Map<String, String> headers, Map<String, ?> query) {
        return request().headers(headers).queries(query).body(body).post(path);
    }

    public ApiResponse postForm(String path, Map<String, ?> form) {
        return request().formParams(form).post(path);
    }

    public ApiResponse uploadFile(String path, String fieldName, File file) {
        return request().file(fieldName, file).post(path);
    }

    public ApiResponse put(String path, Object body) {
        return request().body(body).put(path);
    }

    public ApiResponse putWithHeaders(String path, Object body, Map<String, String> headers) {
        return request().headers(headers).body(body).put(path);
    }

    public ApiResponse put(String path, Object body, Map<String, String> headers, Map<String, ?> query) {
        return request().headers(headers).queries(query).body(body).put(path);
    }

    public ApiResponse patch(String path, Object body) {
        return request().body(body).patch(path);
    }

    public ApiResponse patchWithHeaders(String path, Object body, Map<String, String> headers) {
        return request().headers(headers).body(body).patch(path);
    }

    public ApiResponse patch(String path, Object body, Map<String, String> headers, Map<String, ?> query) {
        return request().headers(headers).queries(query).body(body).patch(path);
    }

    public ApiResponse delete(String path) {
        return request().delete(path);
    }

    public ApiResponse deleteWithHeaders(String path, Map<String, String> headers) {
        return request().headers(headers).delete(path);
    }

    public ApiResponse delete(String path, Map<String, String> headers, Map<String, ?> query) {
        return request().headers(headers).queries(query).delete(path);
    }

    public ApiResponse head(String path) {
        return request().head(path);
    }

    public ApiResponse options(String path) {
        return request().options(path);
    }

    public final class Request {

        private final Map<String, String> headers = new LinkedHashMap<>();
        private final Map<String, Object> queries = new LinkedHashMap<>();
        private final Map<String, Object> pathParams = new LinkedHashMap<>();
        private final Map<String, String> cookies = new LinkedHashMap<>();
        private final Map<String, Object> formParams = new LinkedHashMap<>();
        private final Map<String, File> files = new LinkedHashMap<>();
        private String contentType;
        private String accept;
        private Object body;
        private AuthStrategy requestAuth;
        private boolean followRedirects = true;

        private Request() {
        }

        public Request header(String name, String value) {
            headers.put(name, value);
            return this;
        }

        public Request headers(Map<String, String> values) {
            headers.putAll(values);
            return this;
        }

        public Request query(String name, Object value) {
            queries.put(name, value);
            return this;
        }

        public Request queries(Map<String, ?> values) {
            queries.putAll(values);
            return this;
        }

        public Request pathParam(String name, Object value) {
            pathParams.put(name, value);
            return this;
        }

        public Request cookie(String name, String value) {
            cookies.put(name, value);
            return this;
        }

        public Request contentType(String value) {
            contentType = value;
            return this;
        }

        public Request accept(String value) {
            accept = value;
            return this;
        }

        public Request body(Object value) {
            body = value;
            return this;
        }

        public Request formParam(String name, Object value) {
            formParams.put(name, value);
            return this;
        }

        public Request formParams(Map<String, ?> values) {
            formParams.putAll(values);
            return this;
        }

        public Request file(String fieldName, File file) {
            files.put(fieldName, file);
            return this;
        }

        public Request auth(AuthStrategy strategy) {
            requestAuth = strategy;
            return this;
        }

        public Request noRedirects() {
            followRedirects = false;
            return this;
        }

        public ApiResponse get(String path) {
            return send(Method.GET, path);
        }

        public ApiResponse post(String path) {
            return send(Method.POST, path);
        }

        public ApiResponse put(String path) {
            return send(Method.PUT, path);
        }

        public ApiResponse patch(String path) {
            return send(Method.PATCH, path);
        }

        public ApiResponse delete(String path) {
            return send(Method.DELETE, path);
        }

        public ApiResponse head(String path) {
            return send(Method.HEAD, path);
        }

        public ApiResponse options(String path) {
            return send(Method.OPTIONS, path);
        }

        private ApiResponse send(Method method, String path) {
            RequestSpecification spec = RestAssured.given()
                    .config(restConfig)
                    .baseUri(baseUrl)
                    .filter(new ReportToAllure());
            if (!followRedirects) {
                spec.redirects().follow(false);
            }
            defaultHeaders.forEach(spec::header);
            headers.forEach(spec::header);
            spec.queryParams(queries).pathParams(pathParams).cookies(cookies);
            if (!formParams.isEmpty()) {
                spec.formParams(formParams);
            }
            files.forEach(spec::multiPart);
            if (contentType != null) {
                spec.contentType(contentType);
            } else if (body != null) {
                spec.contentType(ContentType.JSON);
            }
            if (accept != null) {
                spec.accept(accept);
            }
            if (body != null) {
                spec.body(body);
            }
            RequestSpecification authorised = (requestAuth != null ? requestAuth : auth).apply(spec);
            return ApiResponse.of(authorised.request(method, path));
        }
    }

    static String describe(String firstLine, Headers headers, String body, Set<String> secrets) {
        StringBuilder text = new StringBuilder(firstLine).append("\n\n");
        for (Header header : headers) {
            text.append(header.getName()).append(": ")
                    .append(Masking.maskHeader(header.getName(), header.getValue())).append('\n');
        }
        if (body != null && !body.isEmpty()) {
            text.append('\n').append(Masking.maskSecrets(Masking.maskJsonFields(body), secrets));
        }
        return text.toString();
    }

    private static RestAssuredConfig timeoutConfig(int timeoutMs) {
        Duration timeout = Duration.ofMillis(timeoutMs);
        return RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig().connectTimeout(timeout).readTimeout(timeout));
    }

    private static final class ReportToAllure implements Filter {

        @Override
        public Response filter(FilterableRequestSpecification request,
                               FilterableResponseSpecification responseSpec,
                               FilterContext context) {
            Response response = context.next(request, responseSpec);
            try {
                Set<String> secrets = LynxConfig.getSecretValues();
                String title = request.getMethod() + " " + request.getURI();
                Object body = request.getBody();
                Allure.attachment(title + " (request)", "text/plain",
                        describe(title, request.getHeaders(), body == null ? null : String.valueOf(body), secrets));
                Allure.attachment(title + " (response " + response.getStatusCode() + ")", "text/plain",
                        describe("HTTP " + response.getStatusCode(), response.getHeaders(), response.asString(), secrets));
            } catch (RuntimeException ignored) {
            }
            return response;
        }
    }
}
