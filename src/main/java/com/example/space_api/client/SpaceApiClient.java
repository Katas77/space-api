package com.example.space_api.client;

import okhttp3.*;
import java.io.IOException;

public class SpaceApiClient {

    private static final String BASE_URL = "http://localhost:8000";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /**
     * ТОЧКА ВХОДА. Запускает последовательное тестирование всех 3 эндпоинтов.
     */
    public static void main(String[] args) {
        System.out.println("🛰️  Запуск тестового клиента...");
        System.out.println("📡 Целевой сервер: " + BASE_URL);
        System.out.println("--------------------------------------------------");

        testCruise();
        testVisibility();
        testConstellation();

        System.out.println("--------------------------------------------------");
        System.out.println("✅ Тестирование завершено.");
    }

    // 1️⃣ Круиз Робинсона
    private static void testCruise() {
        String json = """
            {
              "startPos": [0, 0, 0],
              "startVel": [1, 0.1, 0],
              "targetPos": [100, 50, 20],
              "bodies": [
                {"mass": 5.97e24, "pos": [30, 20, 10]}
              ]
            }
            """;
        sendRequest("/api/cruise", "1. Круиз Робинсона", json);
    }

    // 2️⃣ Гори, гори, моя звезда
    private static void testVisibility() {
        String json = """
            {
              "observerPos": [0, 0, 0],
              "targetPos": [10, 10, 10],
              "timeRange": {"start": 0.0, "end": 10.0},
              "occluders": [
                {"center": [5, 5, 5], "radius": 2.0}
              ]
            }
            """;
        sendRequest("/api/visibility", "2. Гори, гори, моя звезда", json);
    }

    // 3️⃣ Звездочётность
    private static void testConstellation() {
        String json = """
            {
              "stars": [
                [0, 0, 0], [1, 1, 1], [2, 2, 2],
                [3, 3, 3], [4, 4, 4]
              ],
              "pattern": [[0, 0, 0], [1, 1, 1], [2, 2, 2]],
              "maxError": 0.5
            }
            """;
        sendRequest("/api/constellation", "3. Звездочётность", json);
    }

    /** Универсальный метод отправки POST-запроса */
    private static void sendRequest(String endpoint, String testName, String jsonBody) {
        System.out.println("\n🔹 " + testName);
        System.out.println("📤 POST " + BASE_URL + endpoint);

        RequestBody body = RequestBody.create(JSON, jsonBody);
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .addHeader("Accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String result = response.body().string();
                System.out.println("✅ HTTP " + response.code());
                System.out.println("📦 Ответ:\n" + formatJson(result));
            } else {
                System.err.println("❌ Ошибка: HTTP " + response.code() + " " + response.message());
                if (response.body() != null) {
                    System.err.println("📝 Детали: " + response.body().string());
                }
            }
        } catch (IOException e) {
            System.err.println("⚠️ Сетевая ошибка: " + e.getMessage());
            System.err.println("💡 Убедитесь, что Spring Boot запущен на порту 8000");
        }
    }

    /** Простое форматирование JSON для читаемости в консоли */
    private static String formatJson(String raw) {
        return raw.replaceAll("(?<=\\{|\\[|,)\\s*(?=\"|\\{|\\[)", "\n  ")
                .replaceAll("(?<=,)(?!\\s)", " ")
                .replaceAll("(?<=\\}|\\])(?!\\n)", "\n");
    }
}