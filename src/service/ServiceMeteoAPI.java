package service;

import modele.MeteoData;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ServiceMeteoAPI {
    private final HttpClient httpClient;

    public ServiceMeteoAPI() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public MeteoData getMeteoAutomatique() {
        try {
            // 1. Récupérer la localisation via IP
            HttpRequest locationRequest = HttpRequest.newBuilder()
                    .uri(URI.create("http://ip-api.com/json"))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> locationResponse = httpClient.send(locationRequest,
                    HttpResponse.BodyHandlers.ofString());
            JSONObject locationJson = new JSONObject(locationResponse.body());

            // Vérifier si la requête de localisation a réussi
            if (!"success".equals(locationJson.optString("status"))) {
                System.err.println("Échec de la géolocalisation IP: " + locationJson.optString("message"));
                return getMeteoFallback("Localisation inconnue");
            }

            double lat = locationJson.getDouble("lat");
            double lon = locationJson.getDouble("lon");
            String ville = locationJson.optString("city", "Inconnue");

            // 2. Récupérer la météo via Open-Meteo
            String weatherUrl = String.format(
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current_weather=true",
                    lat, lon);

            // Correction de la virgule pour le format float dans l'URL si nécessaire
            // (locale US pour les points)
            weatherUrl = weatherUrl.replace(',', '.');

            HttpRequest weatherRequest = HttpRequest.newBuilder()
                    .uri(URI.create(weatherUrl))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> weatherResponse = httpClient.send(weatherRequest,
                    HttpResponse.BodyHandlers.ofString());

            if (weatherResponse.statusCode() != 200) {
                System.err.println("Erreur Open-Meteo: " + weatherResponse.statusCode());
                return getMeteoFallback(ville);
            }

            JSONObject weatherJson = new JSONObject(weatherResponse.body());
            JSONObject currentWeather = weatherJson.getJSONObject("current_weather");

            double temp = currentWeather.getDouble("temperature");
            int weatherCode = currentWeather.getInt("weathercode");
            String description = getWeatherDescription(weatherCode);

            return new MeteoData(temp, description, ville);

        } catch (Exception e) {
            e.printStackTrace();
            return getMeteoFallback("Erreur Connect.");
        }
    }

    private MeteoData getMeteoFallback(String ville) {
        return new MeteoData(22.0, "Ensoleillé", ville);
    }

    private String getWeatherDescription(int code) {
        // Codes WMO de Open-Meteo
        return switch (code) {
            case 0 -> "Ciel dégagé";
            case 1, 2, 3 -> "Partiellement nuageux";
            case 45, 48 -> "Brouillard";
            case 51, 53, 55 -> "Bruine";
            case 61, 63, 65 -> "Pluie";
            case 71, 73, 75 -> "Neige";
            case 95, 96, 99 -> "Orage";
            default -> "Nuageux";
        };
    }
}