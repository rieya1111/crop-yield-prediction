package com.example.cropyieldadvisor;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class YieldActivity extends AppCompatActivity {

    // Your laptop's IP (change it if ipconfig shows a different one)
    private static final String API_URL = "http://10.5.90.92:5000/predict_yield";

    // Exact names the model was trained on
    private static final String[] CROPS = {
            "Arecanut", "Arhar/Tur", "Bajra", "Banana", "Barley", "Black pepper",
            "Cardamom", "Cashewnut", "Castor seed", "Coconut", "Coriander",
            "Cotton(lint)", "Cowpea(Lobia)", "Dry chillies", "Garlic", "Ginger",
            "Gram", "Groundnut", "Guar seed", "Horse-gram", "Jowar", "Jute",
              "Khesari", "Linseed", "Maize", "Masoor", "Mesta", "Moong(Green Gram)",
            "Moth", "Niger seed", "Oilseeds total", "Onion", "Other  Rabi pulses",
            "Other Cereals", "Other Kharif pulses", "Peas & beans (Pulses)",
            "Potato", "Ragi", "Rapeseed &Mustard", "Rice", "Safflower", "Sannhamp",
            "Sesamum", "Small millets", "Soyabean", "Sugarcane", "Sunflower",
            "Sweet potato", "Tapioca", "Tobacco", "Turmeric", "Urad", "Wheat",
            "other oilseeds"
    };

    private static final String[] SEASONS = {
            "Autumn", "Kharif", "Rabi", "Summer", "Whole Year", "Winter"
    };

    private static final String[] STATES = {
            "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
            "Delhi", "Goa", "Gujarat", "Haryana", "Himachal Pradesh",
            "Jammu and Kashmir", "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh",
            "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha",
            "Puducherry", "Punjab", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
            "Uttar Pradesh", "Uttarakhand", "West Bengal"
    };

    private MaterialAutoCompleteTextView acCrop, acSeason, acState;
    private EditText etArea, etRainfall, etFertilizer, etPesticide;
    private Button btnYield;
    private TextView tvYieldResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yield);

        acCrop = findViewById(R.id.acCrop);
        acSeason = findViewById(R.id.acSeason);
        acState = findViewById(R.id.acState);
        etArea = findViewById(R.id.etArea);
        etRainfall = findViewById(R.id.etRainfall);
        etFertilizer = findViewById(R.id.etFertilizer);
        etPesticide = findViewById(R.id.etPesticide);
        btnYield = findViewById(R.id.btnYield);
        tvYieldResult = findViewById(R.id.tvYieldResult);

        acCrop.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, CROPS));
        acSeason.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, SEASONS));
        acState.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, STATES));

        btnYield.setOnClickListener(v -> predictYield());
    }

    private void predictYield() {
        final String crop = acCrop.getText().toString();
        final String season = acSeason.getText().toString();
        final String state = acState.getText().toString();
        final String area = etArea.getText().toString().trim();
        final String rain = etRainfall.getText().toString().trim();
        final String fert = etFertilizer.getText().toString().trim();
        final String pest = etPesticide.getText().toString().trim();

        if (crop.isEmpty() || season.isEmpty() || state.isEmpty()
                || area.isEmpty() || rain.isEmpty() || fert.isEmpty() || pest.isEmpty()) {
            tvYieldResult.setText("Please fill all fields");
            return;
        }

        tvYieldResult.setText("Estimating...");
        btnYield.setEnabled(false);

        new Thread(() -> {
            String result;
            try {
                JSONObject body = new JSONObject();
                body.put("Crop", crop);
                body.put("Season", season);
                body.put("State", state);
                body.put("Area", Double.parseDouble(area));
                body.put("Annual_Rainfall", Double.parseDouble(rain));
                body.put("Fertilizer", Double.parseDouble(fert));
                body.put("Pesticide", Double.parseDouble(pest));

                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setDoOutput(true);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes("UTF-8"));
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300)
                        ? conn.getInputStream() : conn.getErrorStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                conn.disconnect();

                JSONObject json = new JSONObject(sb.toString());
                if (code == 200) {
                    result = "Predicted yield: " + json.getDouble("predicted_yield");
                } else {
                    result = "Error: " + json.optString("error", "Something went wrong");
                }
            } catch (Exception e) {
                result = "Could not connect: " + e.getMessage();
            }

            final String finalResult = result;
            runOnUiThread(() -> {
                tvYieldResult.setText(finalResult);
                btnYield.setEnabled(true);
            });
        }).start();
    }
}