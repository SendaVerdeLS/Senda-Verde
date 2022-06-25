package com.jalgoz.sendaverde.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentLocationSpecieBinding;
import com.jalgoz.sendaverde.dialogs.DialogImageFragment;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;

import java.util.List;

public class LocationSpecieFragment extends Fragment {
    private FragmentLocationSpecieBinding binding;

    private TextView tvLocation;

    private RelativeLayout contentEmpty;
    private LinearLayout content;

   @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
       binding = FragmentLocationSpecieBinding.inflate(inflater, container, false);
       View view = binding.getRoot();

       init();

       // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        FloatingActionButton fabInfoMap = binding.fabInfoMap;

        fabInfoMap.setOnClickListener(fabInfoMapListener);

        content = binding.content;
        contentEmpty = binding.contentEmpty;

        tvLocation = binding.tvLocation;

        contentEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private final View.OnClickListener fabInfoMapListener = view -> {
        DialogImageFragment dialogImageFragment = new DialogImageFragment();
        dialogImageFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
    };

    private void showAdmin() {
       if (getArguments() != null) {

       }
    }

    @SuppressLint("SetTextI18n")
    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            contentEmpty.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);

            speciesList = singletonSpecies.getSpeciesList();
            tvLocation.setText(getString(R.string.your_location_is ) + " " + speciesList.get(Constants.ZERO).getUbicacion()
                    + getString(R.string.habitat_of) + " " + speciesList.get(Constants.ZERO).getEspecie());

        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}