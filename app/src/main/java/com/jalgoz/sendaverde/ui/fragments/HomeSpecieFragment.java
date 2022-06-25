package com.jalgoz.sendaverde.ui.fragments;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.LoadingActivity;
import com.jalgoz.sendaverde.MainActivityAdmin;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentHomeSpecieBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class HomeSpecieFragment extends Fragment {

    private FragmentHomeSpecieBinding binding;

    private TextView tvSpecie, tvNameSci, tvStateConservation, tvName, tvFeeding, tvFunFacts,
            tvViews, tvCode, tvEnabled;
    private ShapeableImageView ivSpecie;
    private RelativeLayout contentEmpty;
    private LinearLayout content;
    private LinearLayout llOnlyAdmin;


    private int views;
    private boolean enabled;
    private String name, specie, nameSci, feeding, stateConservation, funFacts, type, image, code;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeSpecieBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        content = binding.content;
        contentEmpty = binding.contentEmpty;

        contentEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        llOnlyAdmin = binding.llOnlyAdmin;
        ivSpecie = binding.ivSpecie;
        tvSpecie = binding.tvSpecie;
        tvNameSci = binding.tvNameSci;
        tvName = binding.tvName;
        tvFeeding = binding.tvFeeding;
        tvViews = binding.tvViews;
        tvCode = binding.tvCode;
        tvEnabled = binding.tvEnabled;
        tvStateConservation = binding.tvStateConservation;
        tvFunFacts = binding.tvFunFacts;

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private void showAdmin() {
        if (getArguments() != null) {
            llOnlyAdmin.setVisibility(View.VISIBLE);

            image = getArguments().getString(Constants.SPECIE_IMAGE);
            nameSci = getArguments().getString(Constants.SPECIE_NAME_SCI);
            specie = getArguments().getString(Constants.SPECIE);
            stateConservation = getArguments().getString(Constants.SPECIE_STATE_CONSERVATION);
            feeding = getArguments().getString(Constants.SPECIE_FEEDING);
            funFacts = getArguments().getString(Constants.SPECIE_FUN_FACTS);
            views = getArguments().getInt(Constants.SPECIE_VIEWS);
            code = getArguments().getString(Constants.SPECIE_CODE_QR);
            enabled = getArguments().getBoolean(Constants.SPECIE_ENABLED);
            type = getArguments().getString(Constants.SPECIE_TYPE_DATA);

            if (type.equals(getString(R.string.text_animal))) name = getArguments().getString(Constants.SPECIE_NAME);

            setData();
        }
    }

    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        llOnlyAdmin.setVisibility(View.GONE);

        if (singletonSpecies.isEnabled()) {
            contentEmpty.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);
            speciesList = singletonSpecies.getSpeciesList();

            image = speciesList.get(Constants.ZERO).getImagen();
            nameSci = speciesList.get(Constants.ZERO).getNombreCientifico();
            specie = speciesList.get(Constants.ZERO).getEspecie();
            stateConservation = speciesList.get(Constants.ZERO).getEstadoConservacion();
            feeding = speciesList.get(Constants.ZERO).getComida();
            funFacts = speciesList.get(Constants.ZERO).getDatosCuriosos();
            views = speciesList.get(Constants.ZERO).getVistas();
            type = speciesList.get(Constants.ZERO).getTipoDato();

            if (type.equals(getString(R.string.text_animal))) name = speciesList.get(Constants.ZERO).getNombre();

            setData();
        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("SetTextI18n")
    private void setData() {
        tvNameSci.setText(nameSci);
        tvSpecie.setText(specie);
        tvStateConservation.setText(stateConservation);
        tvFeeding.setText(feeding);
        tvFunFacts.setText(funFacts);
        tvViews.setText(views + " " + getString(R.string.text_times_visited));

        if (getArguments() != null) {
            tvCode.setText(code);
            if (enabled) tvEnabled.setText(getString(R.string.si));
            else tvEnabled.setText(getString(R.string.no));
        }

        if (type.equals(getString(R.string.text_animal))) {
            tvName.setVisibility(View.VISIBLE);
            tvName.setText(name);
        } else {
            tvName.setVisibility(View.GONE);
        }

        try {
            Picasso.get().load(image).centerCrop().fit().placeholder(R.drawable.img).into(ivSpecie);
        } catch (Exception e){
            Picasso.get().load(R.drawable.img).into(ivSpecie);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}