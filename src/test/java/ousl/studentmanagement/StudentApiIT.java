package ousl.studentmanagement;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentApiIT {
    static final PostgreSQLContainer DATABASE = new PostgreSQLContainer("postgres:17-alpine");
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) {
        DATABASE.start();
        registry.add("spring.datasource.url", DATABASE::getJdbcUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
        registry.add("management.endpoint.health.show-details", () -> "always");
    }
    @LocalServerPort int port;
    final HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> request(String method, String path, String json) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json")
            .method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json))
            .build(), HttpResponse.BodyHandlers.ofString());
    }
    @Test void completeCrudAndErrorContract() throws Exception {
        String student = """
            {"name":"Ada Lovelace","email":"ada@example.com","course":"Computing","registrationDate":"2025-01-01"}
            """;
        var created = request("POST", "/api/students", student); assertEquals(201, created.statusCode());
        String location = created.headers().firstValue("Location").orElseThrow();
        assertEquals(200, request("GET", location, null).statusCode());
        assertTrue(request("GET", "/api/students", null).body().contains("Ada Lovelace"));
        assertEquals(409, request("POST", "/api/students", student).statusCode());
        var updated = request("PUT", location, student.replace("Computing", "Mathematics"));
        assertEquals(200, updated.statusCode()); assertTrue(updated.body().contains("Mathematics"));
        var invalid = request("POST", "/api/students", "{\"name\":\" \",\"email\":\"bad\",\"course\":\"\",\"registrationDate\":\"2999-01-01\"}");
        assertEquals(400, invalid.statusCode()); assertTrue(invalid.body().contains("errors"));
        assertEquals(400, request("POST", "/api/students", "{}").statusCode());
        assertEquals(400, request("POST", "/api/students", "{").statusCode());
        assertEquals(400, request("GET", "/api/students/abc", null).statusCode());
        assertEquals(404, request("PUT", "/api/students/999999", student).statusCode());
        assertEquals(204, request("DELETE", location, null).statusCode());
        assertEquals(404, request("GET", location, null).statusCode());
        assertEquals(404, request("DELETE", location, null).statusCode());
    }
    @Test void servesPageAndDatabaseHealth() throws Exception {
        var page = request("GET", "/", null); assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("Student directory"));
        assertEquals(200, request("GET", "/js/students.js", null).statusCode());
        var health = request("GET", "/actuator/health", null); assertEquals(200, health.statusCode());
        assertTrue(health.body().contains("\"db\"")); assertTrue(health.body().contains("PostgreSQL"));
        assertEquals(200, request("GET", "/actuator/health/readiness", null).statusCode());
    }
}
