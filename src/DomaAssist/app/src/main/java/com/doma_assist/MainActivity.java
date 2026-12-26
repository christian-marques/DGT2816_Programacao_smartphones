package com.doma_assist;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Remove a barra de título
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Carrega a interface principal
        setContentView(R.layout.activity_main);
    }
}