package com.example.space_api.client;

import okhttp3.*;
import java.io.IOException;

public class SpaceApiClient {

    private static final String BASE_URL = "http://localhost:8000";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /**
     * ТОЧКА ВХОДА. Запускает тестирование всех 3 эндпоинтов по новой спецификации.
     */
    public static void main(String[] args) {
        System.out.println("🛰️  Запуск тестового клиента (новая спецификация)...");
        System.out.println("📡 Целевой сервер: " + BASE_URL);
        System.out.println("--------------------------------------------------");

        testRobinsonCruise();
        testStarVisibility();
        testConstellationFinder();

        System.out.println("--------------------------------------------------");
        System.out.println("✅ Тестирование завершено.");
    }

    // ==================== 1️⃣ КРУИЗ РОБИНСОНА ====================
    private static void testRobinsonCruise() {
        String json = """
            {
              "mass_shuttle": 1000.0,
              "mass_fuel_unit": 1.0,
              "power_per_unit": 1000.0,
              "oxygen_time": 864000,
              "total_fuel": 7000,
              "fuel_consumption": 3.0,
              "bodies": [
                {
                  "id": "planet1",
                  "gravity_assists": [
                    {
                      "velocity_gain": 10000.0,
                      "fuel_consumption": 40,
                      "time_to_execute": 1095
                    },
                    {
                      "velocity_gain": 24000.0,
                      "fuel_consumption": 84,
                      "time_to_execute": 2026
                    }
                  ]
                },
                {
                  "id": "gas_giant",
                  "gravity_assists": []
                }
              ],
              "edges": [
                {"from": "start_point", "to": "planet1", "distance": 2e8},
                {"from": "planet1", "to": "gas_giant", "distance": 1e5},
                {"from": "gas_giant", "to": "rescue_point", "distance": 4e6}
              ]
            }
            """;
        sendRequest("/api/v1/robinson_cruise", "1. Круиз Робинсона", json);
    }

    // ==================== 2️⃣ ГОРИ, ГОРИ, МОЯ ЗВЕЗДА ====================
    private static void testStarVisibility() {
        String json = """
            {
              "target_star_vector": {"x": 1.0, "y": 0.0},
              "celestial_bodies": [
                {
                  "type": "star",
                  "id": "star_alpha",
                  "position": {"x": 5.0e10, "y": 6.5e9},
                  "radius": 6.0e9
                },
                {
                  "type": "planet",
                  "id": "planet_1",
                  "parent_id": "star_alpha",
                  "orbit_radius": 3.0e10,
                  "angular_velocity": 2.0e-3,
                  "initial_angle": 150.0,
                  "radius": 4.0e6,
                  "rotation_clockwise": false
                },
                {
                  "type": "moon",
                  "id": "moon_1",
                  "parent_id": "planet_1",
                  "orbit_radius": 2.0e9,
                  "angular_velocity": 7.2e-3,
                  "initial_angle": 90.0,
                  "radius": 1.5e6,
                  "rotation_clockwise": true
                }
              ],
              "observation_params": {
                "start_time": "2026-03-21T00:00:00Z",
                "required_transmission_time": 70000
              }
            }
            """;
        sendRequest("/api/v1/star_visibility", "2. Гори, гори, моя звезда", json);
    }

    // ==================== 3️⃣ ЗВЕЗДОЧЁТНОСТЬ ====================
    private static void testConstellationFinder() {
        String json = """
            {
              "stars": [
                {"name": "star_1", "x": 1.2e6, "y": 12.5e7, "z": 9.0e8},
                {"name": "star_2", "x": 2.3e6, "y": -1.2e6, "z": 9.3e8},
                {"name": "star_3", "x": 3.1e6, "y": 1.8e7, "z": 9.1e8},
                {"name": "star_4", "x": 4.5e6, "y": 2.1e7, "z": 9.4e8},
                {"name": "star_5", "x": 5.0e6, "y": 3.0e7, "z": 9.5e8}
              ],
              "cluster_params": {
                "min_size": 3,
                "max_size": 10,
                "max_neighbor_distance": 1e10
              },
              "target_constellation": {
                "edges": [
                  {"from": 0, "to": 1, "distance": 4e8},
                  {"from": 1, "to": 2, "distance": 2e9},
                  {"from": 2, "to": 3, "distance": 3e9}
                ]
              }
            }
            """;
        sendRequest("/api/v1/constellation_finder", "3. Звездочётность", json);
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
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String result = response.body().string();
                System.out.println("✅ HTTP " + response.code());
                System.out.println("📦 Ответ:\n" + formatJson(result));
            } else {
                System.err.println("❌ Ошибка: HTTP " + response.code() + " " + response.message());
                if (response.body() != null) {
                    String errorBody = response.body().string();
                    System.err.println("📝 Детали: " + formatJson(errorBody));
                }
            }
        } catch (IOException e) {
            System.err.println("⚠️ Сетевая ошибка: " + e.getMessage());
            System.err.println("💡 Убедитесь, что Spring Boot запущен на порту 8000");
        }
    }

    /** Простое форматирование JSON для читаемости в консоли */
    private static String formatJson(String raw) {
        if (raw == null || raw.isEmpty()) return "(пустой ответ)";
        // Базовое форматирование без внешних зависимостей
        return raw.replaceAll("(?<=\\{|\\[|,)\\s*(?=\"|\\{|\\[)", "\n  ")
                .replaceAll("(?<=,)(?!\\s)", " ")
                .replaceAll("(?<=\\}|\\])(?!\\n)", "\n");
    }
}