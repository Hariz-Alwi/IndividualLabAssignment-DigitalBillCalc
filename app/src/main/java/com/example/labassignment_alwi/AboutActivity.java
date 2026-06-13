package com.example.labassignment_alwi;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView textViewGithub;
    Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        textViewGithub = findViewById(R.id.textViewGithub);
        buttonBack = findViewById(R.id.buttonBack);

        textViewGithub.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/Hariz-Alwi/electric-bill-calculator"));
            startActivity(intent);
        });

        buttonBack.setOnClickListener(v -> finish());
    }
}