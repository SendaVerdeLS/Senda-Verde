package com.jalgoz.sendaverde;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class LoadingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        final int DURATION = 2000;

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Codigo que se ejecutará
                Intent intent = new Intent(LoadingActivity.this, MainActivityAdmin.class);
                startActivity(intent);
                finish();
            }
        }, DURATION);
    }
}