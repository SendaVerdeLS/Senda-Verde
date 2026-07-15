package com.jalgoz.sendaverde;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.app.ActionBar;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavHostController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.jalgoz.sendaverde.databinding.ActivityMainBinding;
import com.jalgoz.sendaverde.ui.fragments.HomeSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.ImageSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.InfoSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.LocationSpecieFragment;
import com.jalgoz.sendaverde.ui.user.about.AboutFragment;
import com.jalgoz.sendaverde.ui.user.ar.ARFragment;
import com.jalgoz.sendaverde.ui.user.login.LoginFragment;
import com.jalgoz.sendaverde.ui.user.qr.QRFragment;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private NavHostFragment navHostFragment;

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        com.jalgoz.sendaverde.databinding.ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Para inflar el actionBar
        setSupportActionBar(binding.appBarMain.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home_user, R.id.nav_information_user, R.id.nav_gallery_user, R.id.nav_location_user, /* R.id.nav_ar_user, */
                R.id.nav_qr, R.id.nav_about_user, R.id.nav_login)
                .setOpenableLayout(drawer)
                .build();

        // Para cambiar de fragmento a fragmento programaticamente / En el content_main.xml cambiar de fragment a FrameLayout
        navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main);
        assert navHostFragment != null;
        NavController navController = navHostFragment.getNavController();

        //NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main );
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // Implementar para crear otro tipo de evento en el navigationDrawer
        navigationView.setNavigationItemSelectedListener(item -> {
            Fragment fragment;
            ActionBar actionBar = getSupportActionBar();
            switch (item.getItemId()) {
                case R.id.nav_qr:
                    fragment = new QRFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_qr);
                    break;

                case R.id.nav_home_user:
                    fragment = new HomeSpecieFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_home);
                    break;

                case R.id.nav_information_user:
                    fragment = new InfoSpecieFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_information);
                    break;

                case R.id.nav_gallery_user:
                    fragment = new ImageSpecieFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_gallery);
                    break;

                /* case R.id.nav_ar_user:
                    fragment = new ARFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_augmented_reality);
                    break; */

                case R.id.nav_location_user:
                    fragment = new LocationSpecieFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_location);
                    break;

                case R.id.nav_about_user:
                    fragment = new AboutFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_about);
                    break;

                case R.id.nav_login:
                    fragment = new LoginFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();

                    actionBar.setTitle(R.string.menu_login);
                    break;

                case R.id.nav_share_user:
                    shareApp();
                    break;
            }


            NavigationUI.onNavDestinationSelected(item, navController);
            //This is for closing the drawer after acting on it
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = navHostFragment.getNavController();
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void shareApp() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.app_name));

            String message = getString(R.string.share_message) + "\n" + getString(R.string.link_app);
            intent.putExtra(Intent.EXTRA_TEXT, message);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}