package com.jalgoz.sendaverde;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.jalgoz.sendaverde.utils.Constants;

public class LoadingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        final int DURATION = 2000;

        // Para mantener los datos aun cuando la aplicación este sin conexión
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);
        databaseReference.keepSynced(true);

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