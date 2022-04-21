package com.jalgoz.sendaverde;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.os.Bundle;
import android.view.View;

import com.google.android.material.navigation.NavigationView;
import com.jalgoz.sendaverde.databinding.ActivityMainAdminBinding;

public class MainActivityAdmin extends AppCompatActivity {

    private ActivityMainAdminBinding binding;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainAdminBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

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
    }

    // Para navegar hace atras
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_admin);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}