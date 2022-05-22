package com.jalgoz.sendaverde.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.imageview.ShapeableImageView;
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

        if (getArguments() == null) showUser();
        else showAdmin();
    }

    private void showAdmin() {
        llOnlyAdmin.setVisibility(View.VISIBLE);

        assert getArguments() != null;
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

    private void showUser() {
        llOnlyAdmin.setVisibility(View.GONE);

        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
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