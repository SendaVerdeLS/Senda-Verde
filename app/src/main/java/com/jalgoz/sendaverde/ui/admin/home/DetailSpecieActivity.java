package com.jalgoz.sendaverde.ui.admin.home;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityDetailSpecieBinding;
import com.jalgoz.sendaverde.ui.fragments.HomeSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.ImageSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.InfoSpecieFragment;
import com.jalgoz.sendaverde.ui.fragments.LocationSpecieFragment;

public class DetailSpecieActivity extends AppCompatActivity {

    private ActivityDetailSpecieBinding binding;

    private HomeSpecieFragment homeSpecieFragment;
    private ImageSpecieFragment imageSpecieFragment;
    private InfoSpecieFragment infoSpecieFragment;
    private LocationSpecieFragment locationSpecieFragment;
    private Bundle bundle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailSpecieBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        ActionBar actionBar = getSupportActionBar();

        assert actionBar != null;
        actionBar.setTitle(getString(R.string.detail_specie));
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);

        init();
    }

    @SuppressLint("NonConstantResourceId")
    private void init() {
        BottomNavigationView bnvDetails = binding.bnvDetails;

        homeSpecieFragment = new HomeSpecieFragment();
        imageSpecieFragment = new ImageSpecieFragment();
        infoSpecieFragment = new InfoSpecieFragment();
        locationSpecieFragment = new LocationSpecieFragment();

        bundle = getIntent().getExtras();
        homeSpecieFragment.setArguments(bundle);
        setFragment(homeSpecieFragment);

        bnvDetails.setOnItemSelectedListener(item -> {

            switch (item.getItemId()) {
                case R.id.menu_nb_home:
                    homeSpecieFragment.setArguments(bundle);
                    setFragment(homeSpecieFragment);
                    return true;

                case R.id.menu_nb_info:
                    infoSpecieFragment.setArguments(bundle);
                    setFragment(infoSpecieFragment);
                    return true;

                case R.id.menu_nb_image:
                    imageSpecieFragment.setArguments(bundle);
                    setFragment(imageSpecieFragment);
                    return true;

                case R.id.menu_nb_location:
                    locationSpecieFragment.setArguments(bundle);
                    setFragment(locationSpecieFragment);
                    return true;
            }

            return false;
        });
    }

    private void setFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.fl_contain_detail, fragment);
        fragmentTransaction.commit();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}