package com.example.space_api.client;

import okhttp3.*;
import java.io.IOException;
import java.time.Duration;

public class SpaceApiClient {

    private static final String BASE_URL = "http://localhost:8000";
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(5))
            .readTimeout(Duration.ofSeconds(30))
            .writeTimeout(Duration.ofSeconds(10))
            .build();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public static void main(String[] args) {
        System.out.println("🛰️  Запуск тестового клиента...");
        System.out.println("📡 Целевой сервер: " + BASE_URL);
        System.out.println("--------------------------------------------------");

        testRobinsonCruiseTrivial();
        testRobinsonCruise();
        testRobinsonCruiseNoPath();
        testRobinsonCruiseInvalid();
        testStarVisibility();
        testStarVisibilityNoWindow();
        testConstellationFinder();
        testConstellationFinderEmpty();

        System.out.println("--------------------------------------------------");
        System.out.println("✅ Тестирование завершено.");
    }

    private static void testRobinsonCruiseTrivial() {
        String json = """
            {
              "mass_shuttle": 10.0,
              "mass_fuel_unit": 1.0,
              "power_per_unit": 1000.0,
              "oxygen_time": 100000,
              "total_fuel": 100,
              "fuel_consumption": 1.0,
              "bodies": [],
              "edges": [
                {"from": "start_point", "to": "rescue_point", "distance": 1000}
              ]
            }
            """;
        sendRequest("/api/v1/robinson_cruise", "Робинзон (тривиальный)", json, 200);
    }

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
                    {"velocity_gain": 10000.0, "fuel_consumption": 40, "time_to_execute": 1095},
                    {"velocity_gain": 24000.0, "fuel_consumption": 84, "time_to_execute": 2026}
                  ]
                },
                {"id": "gas_giant", "gravity_assists": []}
              ],
              "edges": [
                {"from": "start_point", "to": "planet1", "distance": 2e8},
                {"from": "planet1", "to": "gas_giant", "distance": 1e5},
                {"from": "gas_giant", "to": "rescue_point", "distance": 4e6}
              ]
            }
            """;
        sendRequest("/api/v1/robinson_cruise", "1. Круиз Робинсона", json, 200);
    }

    private static void testRobinsonCruiseNoPath() {
        String json = """
            {
              "mass_shuttle": 100.0,
              "mass_fuel_unit": 1.0,
              "power_per_unit": 10.0,
              "oxygen_time": 100,
              "total_fuel": 50,
              "fuel_consumption": 1.0,
              "bodies": [],
              "edges": [
                {"from": "start_point", "to": "rescue_point", "distance": 1e12}
              ]
            }
            """;
        sendRequest("/api/v1/robinson_cruise", "Робинзон (недостижимо)", json, 200);
    }

    private static void testRobinsonCruiseInvalid() {
        String json = """
            {
              "mass_shuttle": -100,
              "total_fuel": 7000,
              "bodies": [],
              "edges": []
            }
            """;
        sendRequest("/api/v1/robinson_cruise", "Робинзон (валидация)", json, 400);
    }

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
        sendRequest("/api/v1/star_visibility", "2. Гори, гори, моя звезда", json, 200);
    }

    private static void testStarVisibilityNoWindow() {
        String json = """
            {
              "target_star_vector": {"x": 1.0, "y": 0.0},
              "celestial_bodies": [
                {
                  "type": "planet",
                  "id": "blocker",
                  "parent_id": "Atlas",
                  "orbit_radius": 1e7,
                  "angular_velocity": 1.0,
                  "initial_angle": 0.0,
                  "radius": 1e9,
                  "rotation_clockwise": false
                }
              ],
              "observation_params": {
                "start_time": "2026-03-21T00:00:00Z",
                "required_transmission_time": 1000
              }
            }
            """;
        sendRequest("/api/v1/star_visibility", "Звезда (окно не найдено)", json, 200);
    }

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
        sendRequest("/api/v1/constellation_finder", "3. Звездочётность", json, 200);
    }

    private static void testConstellationFinderEmpty() {
        String json = """
            {
              "stars": [],
              "cluster_params": {
                "min_size": 3,
                "max_size": 10,
                "max_neighbor_distance": 1e10
              },
              "target_constellation": {
                "edges": [
                  {"from": 0, "to": 1, "distance": 4e8}
                ]
              }
            }
            """;
        sendRequest("/api/v1/constellation_finder", "Созвездия (пустой список)", json, 200);
    }

    private static void sendRequest(String endpoint, String testName, String jsonBody, int expectedCode) {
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
            int code = response.code();
            String result = response.body() != null ? response.body().string() : "";

            if (code == expectedCode) {
                System.out.println("✅ HTTP " + code + " (ожидаемый)");
                if (expectedCode == 200 && !result.contains("status")) {
                    System.out.println("📦 Ответ:\n" + formatJson(result));
                } else if (expectedCode == 400) {
                    System.out.println("📦 Ответ валидации: " + result);
                }
            } else {
                System.err.println("❌ Ошибка: ожидался " + expectedCode + ", получен " + code);
                System.err.println("📝 Ответ: " + formatJson(result));
            }
        } catch (IOException e) {
            System.err.println("⚠️ Сетевая ошибка: " + e.getMessage());
            System.err.println("💡 Убедитесь, что сервер запущен на порту 8000");
        }
    }

    private static String formatJson(String raw) {
        if (raw == null || raw.isEmpty()) return "(пустой ответ)";
        return raw.replaceAll("(?<=\\{|\\[|,)\\s*(?=\"|\\{|\\[)", "\n  ")
                .replaceAll("(?<=,)(?!\\s)", " ")
                .replaceAll("(?<=\\}|\\])(?!\\n)", "\n");
    }
}