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
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.databinding.ActivityMainAdminBinding;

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
}