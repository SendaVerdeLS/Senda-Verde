package com.jalgoz.sendaverde.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentInfoSpecieBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;

import java.util.List;

public class InfoSpecieFragment extends Fragment {

    private FragmentInfoSpecieBinding binding;

    private TextView tvSpecie, tvNameSci, tvOrder, tvThreat, tvStateConservation, tvLifeExpectancy,
            tvName, tvAge, tvSex, tvHistory, tvSize, tvFeeding, tvGestationPeriod, tvFunFacts, tvLabelHistory;
    private ConstraintLayout clOnlyAnimal;

    private String name, specie, nameSci, size, feeding, order, gestationPeriod, threat,
            stateConservation, sex, lifeExpectancy, history, funFacts, type;
    private int age;

    private RelativeLayout contentEmpty;
    private LinearLayout content;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentInfoSpecieBinding.inflate(inflater, container, false);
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

        clOnlyAnimal = binding.clOnlyAnimal;
        tvLabelHistory = binding.tvLabelHistory;
        tvSpecie = binding.tvSpecie;
        tvNameSci = binding.tvNameSci;
        tvOrder = binding.tvOrder;
        tvThreat = binding.tvThreat;
        tvStateConservation = binding.tvStateConservation;
        tvLifeExpectancy = binding.tvLifeExpectancy;
        tvName = binding.tvName;
        tvAge = binding.tvAge;
        tvSex = binding.tvSex;
        tvHistory = binding.tvHistory;
        tvSize = binding.tvSize;
        tvFeeding = binding.tvFeeding;
        tvGestationPeriod = binding.tvGestationPeriod;
        tvFunFacts = binding.tvFunFacts;

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private void showAdmin() {
       if (getArguments() != null) {
           type = getArguments().getString(Constants.SPECIE_TYPE_DATA);

           specie = getArguments().getString(Constants.SPECIE);
           nameSci = getArguments().getString(Constants.SPECIE_NAME_SCI);
           order = getArguments().getString(Constants.SPECIE_ORDER);
           threat = getArguments().getString(Constants.SPECIE_THREAT);
           stateConservation = getArguments().getString(Constants.SPECIE_STATE_CONSERVATION);
           lifeExpectancy = getArguments().getString(Constants.SPECIE_LIFE_EXPECTANCY);
           size = getArguments().getString(Constants.SPECIE_SIZE);
           feeding = getArguments().getString(Constants.SPECIE_FEEDING);
           gestationPeriod = getArguments().getString(Constants.SPECIE_GESTATION_PERIOD);
           funFacts = getArguments().getString(Constants.SPECIE_FUN_FACTS);

           if (type.equals(getString(R.string.text_animal))) {
               name = getArguments().getString(Constants.SPECIE_NAME);
               age = getArguments().getInt(Constants.SPECIE_AGE);
               sex = getArguments().getString(Constants.SPECIE_SEX);
               history = getArguments().getString(Constants.SPECIE_HISTORY);
           }

           setData();
       }
    }

    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            contentEmpty.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);

            speciesList = singletonSpecies.getSpeciesList();

            type = speciesList.get(Constants.ZERO).getTipoDato();
            specie = speciesList.get(Constants.ZERO).getEspecie();
            nameSci = speciesList.get(Constants.ZERO).getNombreCientifico();
            order = speciesList.get(Constants.ZERO).getOrdenAlimenticio();
            threat = speciesList.get(Constants.ZERO).getAmezana();
            stateConservation = speciesList.get(Constants.ZERO).getEstadoConservacion();
            lifeExpectancy = speciesList.get(Constants.ZERO).getExpectativaVida();
            size = speciesList.get(Constants.ZERO).getTamanio();
            feeding = speciesList.get(Constants.ZERO).getComida();
            gestationPeriod = speciesList.get(Constants.ZERO).getPeriodoGestacion();
            funFacts = speciesList.get(Constants.ZERO).getDatosCuriosos();

            if (type.equals(getString(R.string.text_animal))) {
                name = speciesList.get(Constants.ZERO).getNombre();
                age = speciesList.get(Constants.ZERO).getEdad();
                sex = speciesList.get(Constants.ZERO).getSexo();
                history = speciesList.get(Constants.ZERO).getHistoria();
            }

            setData();
        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("SetTextI18n")
    private void setData() {
        tvSpecie.setText(specie);
        tvNameSci.setText(nameSci);
        tvOrder.setText(order);
        tvThreat.setText(threat);
        tvStateConservation.setText(stateConservation);
        tvFeeding.setText(feeding);
        tvFunFacts.setText(funFacts);

        // Controlamos los campos que no tengan datos
        if (size.isEmpty()) tvSize.setText(R.string.without_information);
        else tvSize.setText(size);

        if (lifeExpectancy.isEmpty()) tvLifeExpectancy.setText(R.string.without_information);
        else tvLifeExpectancy.setText(lifeExpectancy);

        if (gestationPeriod.isEmpty()) tvGestationPeriod.setText(R.string.without_information);
        else tvGestationPeriod.setText(gestationPeriod);

        if (type.equals(getString(R.string.text_animal))) {
            clOnlyAnimal.setVisibility(View.VISIBLE);
            tvHistory.setVisibility(View.VISIBLE);
            tvLabelHistory.setVisibility(View.VISIBLE);

            tvName.setText(name);
            tvSex.setText(sex);
            tvHistory.setText(history);

            String ageString = age == Constants.NULL ? "" : String.valueOf(age);
            if (ageString.isEmpty() ) tvAge.setText(R.string.without_information);
            else tvAge.setText(ageString + " " + getString(R.string.text_years));
        } else {
            clOnlyAnimal.setVisibility(View.GONE);
            tvHistory.setVisibility(View.GONE);
            tvLabelHistory.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}