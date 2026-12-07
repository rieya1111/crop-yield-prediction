package com.example.cropyieldadvisor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class CropActivity extends AppCompatActivity {

    // Your laptop's IP (change it if ipconfig shows a different one)
    private static final String API_URL = "http://10.5.90.92:5000/predict";

    private EditText etN, etP, etK, etTemp, etHumidity, etPh, etRainfall;
    private Button btnPredict;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop);

        etN = findViewById(R.id.etN);
        etP = findViewById(R.id.etP);
        etK = findViewById(R.id.etK);
        etTemp = findViewById(R.id.etTemp);
        etHumidity = findViewById(R.id.etHumidity);
        etPh = findViewById(R.id.etPh);
        etRainfall = findViewById(R.id.etRainfall);
        btnPredict = findViewById(R.id.btnPredict);
        tvResult = findViewById(R.id.tvResult);

        btnPredict.setOnClickListener(v -> predictCrop());
    }

    private void predictCrop() {
        final String n = etN.getText().toString().trim();
        final String p = etP.getText().toString().trim();
        final String k = etK.getText().toString().trim();
        final String temp = etTemp.getText().toString().trim();
        final String hum = etHumidity.getText().toString().trim();
        final String ph = etPh.getText().toString().trim();
        final String rain = etRainfall.getText().toString().trim();

        if (n.isEmpty() || p.isEmpty() || k.isEmpty() || temp.isEmpty()
                || hum.isEmpty() || ph.isEmpty() || rain.isEmpty()) {
            tvResult.setText("Please fill all 7 fields");
            return;
        }

        tvResult.setText("Predicting...");
        btnPredict.setEnabled(false);

        new Thread(() -> {
            String result;
            try {
                JSONObject body = new JSONObject();
                body.put("N", Double.parseDouble(n));
                body.put("P", Double.parseDouble(p));
                body.put("K", Double.parseDouble(k));
                body.put("temperature", Double.parseDouble(temp));
                body.put("humidity", Double.parseDouble(hum));
                body.put("ph", Double.parseDouble(ph));
                body.put("rainfall", Double.parseDouble(rain));

                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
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
                    result = "Recommended crop: " + json.getString("recommended_crop");
                } else {
                    result = "Error: " + json.optString("error", "Something went wrong");
                }
            } catch (Exception e) {
                result = "Could not connect: " + e.getMessage();
            }

            final String finalResult = result;
            runOnUiThread(() -> {
                tvResult.setText(finalResult);
                btnPredict.setEnabled(true);
            });
        }).start();
    }
}