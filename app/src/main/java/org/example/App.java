package org.example;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class App extends Application {

    private TextField cityInput;
    private VBox weatherBox;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Weather App - Open-Meteo Free API");

        // Background Image
        Image bgImage = new Image("https://images.unsplash.com/photo-1507525428034-b723cf961d3e");
        BackgroundImage bg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(1.0, 1.0, true, true, false, false)
        );

        // Title
        Label title = new Label("Weather Checker");
        title.setFont(Font.font("Arial", 36));
        title.setTextFill(Color.WHITE);
        title.setEffect(new DropShadow(5, Color.BLACK));

        // City input
        cityInput = new TextField();
        cityInput.setPromptText("Enter city (e.g., London)");
        cityInput.setFont(Font.font(16));
        cityInput.setMaxWidth(250);

        // Fetch button
        Button fetchBtn = new Button("Get Weather");
        fetchBtn.setFont(Font.font(16));
        fetchBtn.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white;");
        fetchBtn.setEffect(new DropShadow(5, Color.BLACK));
        fetchBtn.setOnAction(e -> fetchWeather(cityInput.getText()));

        // Input Box
        HBox inputBox = new HBox(10, cityInput, fetchBtn);
        inputBox.setAlignment(Pos.CENTER);

        // Weather Box (card style)
        weatherBox = new VBox(10);
        weatherBox.setAlignment(Pos.TOP_LEFT);
        weatherBox.setPadding(new Insets(20));
        weatherBox.setBackground(new Background(new BackgroundFill(
                Color.rgb(255, 255, 255, 0.85),
                new CornerRadii(15),
                Insets.EMPTY
        )));
        weatherBox.setEffect(new DropShadow(10, Color.BLACK));
        weatherBox.setMaxWidth(400);

        // Main layout
        VBox root = new VBox(30, title, inputBox, weatherBox);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setBackground(new Background(bg));

        // Scene
        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void fetchWeather(String city) {
        try {
            // Geocoding API
            String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + city;
            JsonObject geoData = getJsonFromUrl(geoUrl);

            if (geoData == null || !geoData.has("results")) {
                weatherBox.getChildren().clear();
                weatherBox.getChildren().add(new Label("City not found."));
                return;
            }

            JsonObject location = geoData.getAsJsonArray("results").get(0).getAsJsonObject();
            double lat = location.get("latitude").getAsDouble();
            double lon = location.get("longitude").getAsDouble();
            String name = location.get("name").getAsString();
            String country = location.get("country").getAsString();

            // Open-Meteo Current Weather
            String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + lat
                    + "&longitude=" + lon + "&current_weather=true";
            JsonObject weatherData = getJsonFromUrl(weatherUrl);

            if (weatherData != null && weatherData.has("current_weather")) {
                JsonObject current = weatherData.getAsJsonObject("current_weather");

                double temp = current.get("temperature").getAsDouble();
                double wind = current.get("windspeed").getAsDouble();
                double windDir = current.get("winddirection").getAsDouble();
                int weatherCode = current.get("weathercode").getAsInt();
                String time = current.get("time").getAsString();

                // Clear old content
                weatherBox.getChildren().clear();

                // Add new info
                weatherBox.getChildren().addAll(
                        createWeatherLabel("Weather in " + name + ", " + country, 20, Color.DARKBLUE),
                        createWeatherLabel("Temperature: " + temp + " °C", 16, Color.BLACK),
                        createWeatherLabel("Wind Speed: " + wind + " km/h", 16, Color.BLACK),
                        createWeatherLabel("Wind Direction: " + windDir + "°", 16, Color.BLACK),
                        createWeatherLabel("Weather Code: " + weatherCode, 16, Color.BLACK),
                        createWeatherLabel("Time: " + time, 16, Color.BLACK)
                );

            } else {
                weatherBox.getChildren().clear();
                weatherBox.getChildren().add(new Label("Weather data not available."));
            }

        } catch (Exception ex) {
            weatherBox.getChildren().clear();
            weatherBox.getChildren().add(new Label("Error fetching weather: " + ex.getMessage()));
        }
    }

    private Label createWeatherLabel(String text, int size, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", size));
        label.setTextFill(color);
        return label;
    }

    private JsonObject getJsonFromUrl(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
