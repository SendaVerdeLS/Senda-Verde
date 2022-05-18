package com.jalgoz.sendaverde;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.jalgoz.sendaverde.databinding.ActivityMainAdminBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

public class MainActivityAdmin extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ActivityMainAdminBinding binding;
    private AppBarConfiguration appBarConfiguration;

    private FirebaseAuth auth;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainAdminBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        // Para saber si se inicio sesión
        auth = FirebaseAuth.getInstance();
        // Para obtener los datos administrador loggeado
        user = auth.getCurrentUser();

        // Inflamos el actionBar o appBar
        setSupportActionBar(binding.layoutAppbarAdmin.toolbarAdmin);

        DrawerLayout drawerLayout = binding.drawerLayoutAdmin;
        NavigationView navigationView = binding.navViewAdmin;

        // Configuramos el appBar con el Navigation Drawer y la opcion de nav_home_admin
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home_admin, R.id.nav_profile, R.id.nav_add_admin, R.id.nav_list_admin, R.id.nav_about_admin)
                .setOpenableLayout(drawerLayout).build();

        // Configuramos que mostrará al hacer click en una opcion del Navigation Drawer
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_admin);

        // Configuramos la navegación del actionBar y el navigation drawer
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_logout) logout();
            if (item.getItemId() == R.id.nav_share_admin) {

            }

            NavigationUI.onNavDestinationSelected(item, navController);
            //This is for closing the drawer after acting on it
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        init();
    }

    private void init () {
        View headerLayout = binding.navViewAdmin.getHeaderView(0);
        TextView tvUserName, tvUserEmail;
        ShapeableImageView ivUserPhoto;

        tvUserName = headerLayout.findViewById(R.id.tv_user_name);
        tvUserEmail = headerLayout.findViewById(R.id.tv_user_email);
        ivUserPhoto = headerLayout.findViewById(R.id.iv_user_photo);

        if (user != null) {

            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

            /*databaseReference.child(user.getUid()).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
               @Override
               public void onComplete(@NonNull Task<DataSnapshot> task) {
                   if (task.isSuccessful()) {
                       Log.d("Firebase2", String.valueOf(task.getResult().getValue()));
                   }
               }
            });*/

            databaseReference.child(user.getUid()).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                  if (snapshot.exists()) {
                      String name = snapshot.child(Constants.ADMIN_NAME).getValue().toString() + " " + snapshot.child(Constants.ADMIN_LAST_NAME).getValue().toString();
                      String email = snapshot.child(Constants.ADMIN_EMAIL).getValue().toString();
                      String image = snapshot.child(Constants.ADMIN_PHOTO).getValue().toString();

                      tvUserName.setText(name);
                      tvUserEmail.setText(email);

                      try {
                          Picasso.get().load(image).placeholder(R.drawable.logolsv).centerCrop().fit().into(ivUserPhoto);
                      } catch (Exception e) {
                          Picasso.get().load(R.drawable.logolsv).centerCrop().fit().into(ivUserPhoto);
                      }
                  }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(MainActivityAdmin.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.nav_logout:
                logout(); // Cerramos sesión
                break;

            case R.id.nav_share_user:
                break;
        }

        return true;
    }

    private void authLogin () {
        if (user == null) {
            sendActivityMain();
        }
    }

    private void logout() {
        auth.signOut(); // Cerramos sesión

        Toast.makeText(this, getString(R.string.successful_logout), Toast.LENGTH_SHORT).show();
        sendActivityMain();
    }

    private void sendActivityMain() {
        Intent intent = new Intent(MainActivityAdmin.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    // Para navegar hace atras
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_admin);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    protected void onStart() {
        authLogin();
        super.onStart();
    }

    @Override
    protected void onResume() {
        init();
        super.onResume();
    }
}