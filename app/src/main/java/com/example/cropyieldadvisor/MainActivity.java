package com.example.cropyieldadvisor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Crop module is ready
        findViewById(R.id.cardCrop).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CropActivity.class)));

        // Yield module is ready
        findViewById(R.id.cardYield).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, YieldActivity.class)));

        // Weather module is ready
        findViewById(R.id.cardWeather).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, WeatherActivity.class)));

        // Other modules are still to be built
        int[] comingSoon = {
                R.id.cardSoil, R.id.cardScheme,
                R.id.cardMarket, R.id.cardAdvisory
        };
        for (int id : comingSoon) {
            findViewById(id).setOnClickListener(v ->
                    Toast.makeText(MainActivity.this, "Coming soon", Toast.LENGTH_SHORT).show());
        }
    }
}