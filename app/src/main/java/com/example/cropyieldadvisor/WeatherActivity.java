package com.example.cropyieldadvisor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherActivity extends AppCompatActivity {

    private EditText etCity;
    private Button btnGetWeather;
    private TextView tvWeatherResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        etCity = findViewById(R.id.etCity);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        tvWeatherResult = findViewById(R.id.tvWeatherResult);

        btnGetWeather.setOnClickListener(v -> fetchLocationAndWeather());
    }

    private void fetchLocationAndWeather() {
        final String locationName = etCity.getText().toString().trim();
        if (locationName.isEmpty()) {
            tvWeatherResult.setText("Please enter a city or village name");
            return;
        }

        tvWeatherResult.setText("Searching location...");
        btnGetWeather.setEnabled(false);

        new Thread(() -> {
            String result;
            try {
                // Restricted to India using countryCode=IN
                String geoUrlStr = "https://geocoding-api.open-meteo.com/v1/search?name=" + locationName.replace(" ", "+") + "&count=1&countryCode=IN";
                URL geoUrl = new URL(geoUrlStr);
                HttpURLConnection geoConn = (HttpURLConnection) geoUrl.openConnection();
                geoConn.setRequestMethod("GET");

                BufferedReader geoReader = new BufferedReader(new InputStreamReader(geoConn.getInputStream()));
                StringBuilder geoSb = new StringBuilder();
                String line;
                while ((line = geoReader.readLine()) != null) {
                    geoSb.append(line);
                }
                geoReader.close();
                geoConn.disconnect();

                JSONObject geoJson = new JSONObject(geoSb.toString());
                if (!geoJson.has("results")) {
                    final String err = "Location not found in India. Check spelling.";
                    runOnUiThread(() -> {
                        tvWeatherResult.setText(err);
                        btnGetWeather.setEnabled(true);
                    });
                    return;
                }

                JSONArray results = geoJson.getJSONArray("results");
                JSONObject loc = results.getJSONObject(0);
                double lat = loc.getDouble("latitude");
                double lon = loc.getDouble("longitude");
                String fullName = loc.getString("name");
                String admin1 = loc.optString("admin1", ""); // State name
                String country = loc.optString("country", "");

                // Step 2: Fetch live weather using the retrieved coordinates
                String weatherUrlStr = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current=temperature_2m,relative_humidity_2m,weather_code";
                URL weatherUrl = new URL(weatherUrlStr);
                HttpURLConnection weatherConn = (HttpURLConnection) weatherUrl.openConnection();
                weatherConn.setRequestMethod("GET");

                BufferedReader weatherReader = new BufferedReader(new InputStreamReader(weatherConn.getInputStream()));
                StringBuilder weatherSb = new StringBuilder();
                while ((line = weatherReader.readLine()) != null) {
                    weatherSb.append(line);
                }
                weatherReader.close();
                weatherConn.disconnect();

                JSONObject weatherJson = new JSONObject(weatherSb.toString());
                JSONObject current = weatherJson.getJSONObject("current");
                double temp = current.getDouble("temperature_2m");
                double humidity = current.getDouble("relative_humidity_2m");

                result = "Location: " + fullName + (!admin1.isEmpty() ? ", " + admin1 : "") + (!country.isEmpty() ? ", " + country : "") + "\n\n" +
                        "🌡 Temperature: " + temp + " °C\n" +
                        "💧 Humidity: " + humidity + "%\n" +
                        "☁ Status: Live data fetched successfully";

            } catch (Exception e) {
                result = "Error: " + e.getMessage();
            }

            final String finalResult = result;
            runOnUiThread(() -> {
                tvWeatherResult.setText(finalResult);
                btnGetWeather.setEnabled(true);
            });
        }).start();
    }
}