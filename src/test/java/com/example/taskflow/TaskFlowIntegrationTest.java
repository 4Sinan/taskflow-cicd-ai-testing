package com.example.taskflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskFlowIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void eklenenGorevSayfadaGorunur() throws Exception {
        URI base = URI.create("http://localhost:" + port);

        HttpRequest post = HttpRequest.newBuilder(base.resolve("/add"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("title=Rapor"))
                .build();
        assertEquals(302, client.send(post, HttpResponse.BodyHandlers.ofString()).statusCode());

        HttpRequest get = HttpRequest.newBuilder(base.resolve("/")).build();
        String page = client.send(get, HttpResponse.BodyHandlers.ofString()).body();

        assertTrue(page.contains("Rapor"));
        assertTrue(page.contains("YAPILACAK"));
    }
}