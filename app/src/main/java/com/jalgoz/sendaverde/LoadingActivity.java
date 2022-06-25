package com.jalgoz.sendaverde;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.jalgoz.sendaverde.databinding.ActivityLoadingBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

public class LoadingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityLoadingBinding binding = ActivityLoadingBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        final int DURATION = 2000;

        // Para tener los datos sin conexión
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        // Para mantener siempre actualizados los datos
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);
        databaseReference.keepSynced(true);

        new Handler().postDelayed(() -> {
            // Codigo que se ejecutará
            Intent intent = new Intent(LoadingActivity.this, MainActivityAdmin.class);
            startActivity(intent);
            finish();
        }, DURATION);
    }
}