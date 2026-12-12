package com.api.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = {"eureka.client.enabled=false", "logging.file.name=target/test-logs/api.log"})
class ApiApplicationTests {

	private static final Map<String, HttpServer> services = Map.of(
			"auth", startService("auth"),
			"event", startService("event"),
			"ticket", startService("ticket"),
			"booking", startService("booking"));

	private final HttpClient client = HttpClient.newHttpClient();

	@LocalServerPort
	private int port;

	@DynamicPropertySource
	static void registerServiceUrls(DynamicPropertyRegistry registry) {
		services.forEach((name, server) -> registry.add(
				"spring.cloud.discovery.client.simple.instances." + name + "[0].uri",
				() -> "http://127.0.0.1:" + server.getAddress().getPort()));
	}

	@AfterAll
	static void stopServices() {
		services.values().forEach(server -> server.stop(0));
	}

	@ParameterizedTest
	@CsvSource({
			"POST, auth, /api/auth/login",
			"GET, auth, /api/users/me",
			"GET, auth, /api/admin/users",
			"PATCH, auth, /api/admin/organizers/3/approve",
			"GET, event, /api/events?page=1",
			"GET, event, /api/events/3/image",
			"GET, event, /api/categories",
			"PATCH, event, /api/admin/events/3/approve",
			"POST, event, /api/admin/categories",
			"GET, event, /api/organizer/events",
			"GET, event, /api/organizer/events/3/image",
			"GET, ticket, /api/tickets/events/3/types",
			"GET, booking, /api/bookings"
	})
	void routesToTheServiceAndPreservesTheRequest(String method, String service, String path)
			throws IOException, InterruptedException {
		HttpResponse<String> response = request(method, path);

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo(service + " " + method + " " + path + " Bearer test-token");
	}

	@Test
	void forwardsTheMultipartBodyAndBoundaryToTheEventService() throws IOException, InterruptedException {
		String contentType = "multipart/form-data; boundary=event-form-boundary";
		String formParts = "--event-form-boundary\r\n"
				+ "Content-Disposition: form-data; name=\"event\"\r\n"
				+ "Content-Type: application/json\r\n\r\n"
				+ "{\"title\":\"Test event\"}\r\n--event-form-boundary\r\n"
				+ "Content-Disposition: form-data; name=\"image\"; filename=\"cover.png\"\r\n"
				+ "Content-Type: image/png\r\n\r\n";
		ByteArrayOutputStream body = new ByteArrayOutputStream();
		body.writeBytes(formParts.getBytes(StandardCharsets.UTF_8));
		body.writeBytes(new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0, (byte) 0xff});
		body.writeBytes("\r\n--event-form-boundary--\r\n".getBytes(StandardCharsets.UTF_8));
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/organizer/events"))
				.timeout(Duration.ofSeconds(10))
				.header("Content-Type", contentType)
				.POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
				.build();

		HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

		assertThat(response.statusCode()).isEqualTo(200);
		var receivedType = MediaType.parseMediaType(response.headers().firstValue("X-Test-Received-Content-Type").orElseThrow());
		assertThat(receivedType.isCompatibleWith(MediaType.MULTIPART_FORM_DATA)).isTrue();
		assertThat(receivedType.getParameter("boundary")).isEqualTo("event-form-boundary");
		assertThat(response.body()).isEqualTo(body.toByteArray());
	}

	@Test
	void hasNoRouteToInternalTicketReservations() throws IOException, InterruptedException {
		assertThat(request("POST", "/internal/ticket-reservations").statusCode()).isEqualTo(404);
	}

	@Test
	void logsAndForwardsTheRequestIdWithoutLoggingCredentials() throws IOException, InterruptedException {
		String requestId = UUID.randomUUID().toString();
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port
				+ "/api/events?secret=private-query-value"))
				.timeout(Duration.ofSeconds(5))
				.header("Authorization", "Bearer private-token-value")
				.header("X-Request-Id", requestId)
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().allValues("X-Request-Id")).containsExactly(requestId);
		assertThat(response.headers().firstValue("X-Test-Forwarded-Request-Id")).contains(requestId);
		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> {
			String logs = Files.readString(Path.of("target/test-logs/api.log"));
			assertThat(logs.lines().filter(line -> line.contains(requestId)).toList())
					.singleElement().asString()
					.contains("http_request", "status=200")
					.doesNotContain("private-token-value", "private-query-value");
		});
	}

	@Test
	void generatesAndForwardsARequestId() throws IOException, InterruptedException {
		HttpResponse<String> response = request("GET", "/api/events");
		String requestId = response.headers().firstValue("X-Request-Id").orElseThrow();

		assertThat(UUID.fromString(requestId).toString()).isEqualTo(requestId);
		assertThat(response.headers().firstValue("X-Test-Forwarded-Request-Id")).contains(requestId);
	}

	private HttpResponse<String> request(String method, String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
				.timeout(Duration.ofSeconds(5))
				.header("Authorization", "Bearer test-token")
				.method(method, HttpRequest.BodyPublishers.noBody())
				.build();
		return client.send(request, HttpResponse.BodyHandlers.ofString());
	}

	private static HttpServer startService(String name) {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
			server.createContext("/", exchange -> {
				String response = name + " " + exchange.getRequestMethod() + " " + exchange.getRequestURI()
						+ " " + exchange.getRequestHeaders().getFirst("Authorization");
				String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
				byte[] responseBody = response.getBytes(StandardCharsets.UTF_8);
				if (contentType != null && contentType.startsWith("multipart/form-data")) {
					exchange.getResponseHeaders().set("X-Test-Received-Content-Type", contentType);
					responseBody = exchange.getRequestBody().readAllBytes();
				}
				try {
					String requestId = exchange.getRequestHeaders().getFirst("X-Request-Id");
					if (requestId != null) {
						exchange.getResponseHeaders().set("X-Test-Forwarded-Request-Id", requestId);
					}
					exchange.sendResponseHeaders(200, responseBody.length);
					exchange.getResponseBody().write(responseBody);
				} finally {
					exchange.close();
				}
			});
			server.start();
			return server;
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

}
