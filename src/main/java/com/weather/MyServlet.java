package com.weather;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Scanner;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

@WebServlet("/MyServlet")
public class MyServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String city = request.getParameter("city");

        if (city == null || city.trim().isEmpty()) {
            request.setAttribute("error", "Please enter a valid city name.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
            return;
        }
        city = city.trim();

        String apiKey = System.getenv("OPENWEATHER_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            request.setAttribute("error", "Server API key is not configured.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
            return;
        }

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.name());
        String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + apiKey.trim();

        HttpURLConnection connection = null;
        try {
            URL url = new URL(apiUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int statusCode = connection.getResponseCode();
            if (statusCode == 404) {
                request.setAttribute("error", "City not found. Please check the spelling and try again.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            } else if (statusCode == 401) {
                request.setAttribute("error", "Invalid API key configuration on server.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            } else if (statusCode != 200) {
                request.setAttribute("error", "Weather service error (HTTP " + statusCode + "). Please try again.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            StringBuilder responseContent = new StringBuilder();
            try (InputStream inputStream = connection.getInputStream();
                 InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                 Scanner scanner = new Scanner(reader)) {
                while (scanner.hasNextLine()) {
                    responseContent.append(scanner.nextLine());
                }
            }

            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(responseContent.toString(), JsonObject.class);

            // City ke exact timezone offset se local date & time calculate karo
            int timezoneOffset = jsonObject.has("timezone") ? jsonObject.get("timezone").getAsInt() : 19800;
            ZoneOffset cityOffset = ZoneOffset.ofTotalSeconds(timezoneOffset);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy | hh:mm a", Locale.ENGLISH);
            String date = Instant.now().atOffset(cityOffset).format(formatter);

            double temperatureKelvin = jsonObject.getAsJsonObject("main").get("temp").getAsDouble();
            int temperatureCelsius = (int) (temperatureKelvin - 273.15);

            int humidity = jsonObject.getAsJsonObject("main").get("humidity").getAsInt();
            double windSpeed = jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();

            String weatherCondition = jsonObject.getAsJsonArray("weather")
                    .get(0).getAsJsonObject()
                    .get("main").getAsString();

            request.setAttribute("date", date);
            request.setAttribute("city", city);
            request.setAttribute("temperature", temperatureCelsius);
            request.setAttribute("weatherCondition", weatherCondition);
            request.setAttribute("humidity", humidity);
            request.setAttribute("windSpeed", windSpeed);
            request.setAttribute("weatherData", responseContent.toString());

        } catch (Exception e) {
            request.setAttribute("error", "Unable to fetch weather data right now. Please try again.");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}