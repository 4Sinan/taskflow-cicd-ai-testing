package com.example.taskflow;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AiAgentTest {

    private static final String GEMINI =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private static final String PROMPT = """
            Bir gorev takip uygulamasi icin 6 farkli test senaryosu uret.
            Kurallar: Yeni gorev YAPILACAK olur. 1 kez ilerletilirse DEVAM EDIYOR olur.
            2 veya daha fazla ilerletilirse TAMAMLANDI olur.
            Bos ya da sadece bosluk olan baslik eklenmez, beklenen EKLENMEZ olur.
            Basliklar en fazla 100 karakter olsun.
            Sadece JSON dizisi dondur. Her eleman su alanlari icersin:
            "ad" (metin), "baslik" (metin), "ilerletme" (0 ile 3 arasi sayi),
            "beklenen" (YAPILACAK, DEVAM EDIYOR, TAMAMLANDI ya da EKLENMEZ).
            """;

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private TaskService service;

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void yapayZekaSenaryoUretirVeDener() throws Exception {
        JsonNode scenarios = json.readTree(askGemini());
        StringBuilder report = new StringBuilder(
                "# AI Agent Test Raporu\n\n| Senaryo | Beklenen | Gercek | Sonuc |\n|---|---|---|---|\n");
        int failed = 0;

        for (JsonNode s : scenarios) {
            service.list().forEach(t -> service.delete(t.id()));
            post("/add", "title=" + URLEncoder.encode(s.path("baslik").asString(""), UTF_8));

            for (int i = 0; i < s.path("ilerletme").asInt(0) && !service.list().isEmpty(); i++) {
                post("/advance", "id=" + service.list().get(0).id());
            }

            String expected = s.path("beklenen").asString("");
            String actual = service.list().isEmpty() ? "EKLENMEZ" : service.list().get(0).status();
            boolean ok = expected.equals(actual);
            if (!ok) {
                failed++;
            }
            report.append("| ").append(s.path("ad").asString("")).append(" | ").append(expected)
                    .append(" | ").append(actual).append(" | ").append(ok ? "GECTI" : "KALDI").append(" |\n");
        }

        Files.writeString(Path.of("target", "ai-agent-raporu.md"), report);
        System.out.println(report);
        assertTrue(scenarios.size() > 0, "Senaryo uretilemedi");
        assertEquals(0, failed, report.toString());
    }

    private void post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        int status = client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
        assertEquals(302, status);
    }

    private String askGemini() throws Exception {
        String body = json.writeValueAsString(Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", PROMPT)))),
                "generationConfig", Map.of("responseMimeType", "application/json")));
        HttpRequest request = HttpRequest.newBuilder(URI.create(GEMINI))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", System.getenv("GEMINI_API_KEY"))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        for (int i = 0; i < 3 && (response.statusCode() == 429 || response.statusCode() >= 500); i++) {
            Thread.sleep(20000);
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).path("candidates").path(0)
                .path("content").path("parts").path(0).path("text").asString("");
    }
}